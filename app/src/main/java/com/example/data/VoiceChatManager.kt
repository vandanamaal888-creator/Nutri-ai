package com.example.data

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

private const val TAG = "VoiceChatManager"

class VoiceChatManager(private val context: Context) {

    private val mainHandler = Handler(Looper.getMainLooper())

    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingSpeech: Triple<String, String, String>? = null

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _partialTranscript = MutableStateFlow("")
    val partialTranscript: StateFlow<String> = _partialTranscript.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _speakingMessageId = MutableStateFlow<String?>(null)
    val speakingMessageId: StateFlow<String?> = _speakingMessageId.asStateFlow()

    private var onFinalTranscript: ((String) -> Unit)? = null
    private var onRecognitionError: ((Int) -> Unit)? = null

    init {
        initTextToSpeech()
    }

    private fun initTextToSpeech() {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ttsReady = true
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            mainHandler.post { _isSpeaking.value = true }
                        }

                        override fun onDone(utteranceId: String?) {
                            mainHandler.post {
                                if (utteranceId?.endsWith("_last") == true) {
                                    _isSpeaking.value = false
                                    _speakingMessageId.value = null
                                }
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            mainHandler.post {
                                _isSpeaking.value = false
                                _speakingMessageId.value = null
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            mainHandler.post {
                                _isSpeaking.value = false
                                _speakingMessageId.value = null
                            }
                        }
                    })
                    pendingSpeech?.let { (text, lang, msgId) ->
                        pendingSpeech = null
                        speak(text, lang, msgId)
                    }
                } else {
                    Log.w(TAG, "TextToSpeech initialization failed with status: $status")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize TextToSpeech", e)
        }
    }

    fun isSpeechRecognitionAvailable(): Boolean =
        SpeechRecognizer.isRecognitionAvailable(context)

    fun startListening(
        languageCode: String,
        onResult: (String) -> Unit,
        onError: (Int) -> Unit
    ) {
        mainHandler.post {
            stopSpeaking()
            if (!isSpeechRecognitionAvailable()) {
                onError(SpeechRecognizer.ERROR_CLIENT)
                return@post
            }

            onFinalTranscript = onResult
            onRecognitionError = onError
            _partialTranscript.value = ""

            if (speechRecognizer == null) {
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                    setRecognitionListener(createRecognitionListener())
                }
            }

            val localeTag = if (languageCode == "hi") "hi-IN" else "en-IN"
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
            }

            try {
                _isListening.value = true
                speechRecognizer?.startListening(intent)
            } catch (e: Exception) {
                Log.e(TAG, "SpeechRecognizer startListening failed", e)
                _isListening.value = false
                onError(SpeechRecognizer.ERROR_CLIENT)
            }
        }
    }

    fun stopListening() {
        mainHandler.post {
            try {
                speechRecognizer?.stopListening()
            } catch (e: Exception) {
                Log.w(TAG, "Error stopping SpeechRecognizer: ${e.message}")
            } finally {
                _isListening.value = false
                _partialTranscript.value = ""
            }
        }
    }

    fun speak(rawText: String, languageCode: String, messageId: String = "latest") {
        val cleanText = sanitizeForSpeech(rawText)
        if (cleanText.isBlank()) return

        if (!ttsReady || tts == null) {
            pendingSpeech = Triple(cleanText, languageCode, messageId)
            return
        }

        mainHandler.post {
            val engine = tts ?: return@post
            configureTtsLocale(engine, languageCode)
            engine.stop()

            val maxChunkLen = (TextToSpeech.getMaxSpeechInputLength() - 100).coerceIn(500, 3500)
            val chunks = splitIntoSpeechChunks(cleanText, maxChunkLen)
            if (chunks.isEmpty()) return@post

            _speakingMessageId.value = messageId
            _isSpeaking.value = true

            chunks.forEachIndexed { index, chunk ->
                val mode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                val suffix = if (index == chunks.lastIndex) "_last" else "_$index"
                engine.speak(chunk, mode, null, "${messageId}$suffix")
            }
        }
    }

    fun stopSpeaking() {
        mainHandler.post {
            try {
                tts?.stop()
            } catch (e: Exception) {
                Log.w(TAG, "Error stopping TTS: ${e.message}")
            } finally {
                _isSpeaking.value = false
                _speakingMessageId.value = null
            }
        }
    }

    fun release() {
        mainHandler.post {
            try {
                speechRecognizer?.cancel()
                speechRecognizer?.destroy()
                speechRecognizer = null
            } catch (e: Exception) {
                Log.w(TAG, "Error releasing SpeechRecognizer: ${e.message}")
            }
            try {
                tts?.stop()
                tts?.shutdown()
                tts = null
                ttsReady = false
            } catch (e: Exception) {
                Log.w(TAG, "Error releasing TextToSpeech: ${e.message}")
            }
            _isListening.value = false
            _isSpeaking.value = false
            _speakingMessageId.value = null
        }
    }

    private fun configureTtsLocale(engine: TextToSpeech, languageCode: String) {
        val candidates = if (languageCode == "hi") {
            listOf(Locale.forLanguageTag("hi-IN"), Locale.forLanguageTag("hi"))
        } else {
            listOf(Locale.forLanguageTag("en-IN"), Locale.US, Locale.ENGLISH)
        }
        for (locale in candidates) {
            val res = engine.setLanguage(locale)
            if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                break
            }
        }
        engine.setSpeechRate(0.98f)
    }

    private fun sanitizeForSpeech(text: String): String {
        return text
            .replace(Regex("```[\\s\\S]*?```"), " ")
            .replace(Regex("[*_#`~>]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun splitIntoSpeechChunks(text: String, maxLen: Int): List<String> {
        if (text.length <= maxLen) return listOf(text)
        val result = mutableListOf<String>()
        var remaining = text
        while (remaining.length > maxLen) {
            val slice = remaining.substring(0, maxLen)
            val breakIdx = listOf(
                slice.lastIndexOf(". "),
                slice.lastIndexOf("। "),
                slice.lastIndexOf("! "),
                slice.lastIndexOf("? "),
                slice.lastIndexOf(' ')
            ).maxOrNull()?.takeIf { it > maxLen / 3 } ?: maxLen
            result.add(remaining.substring(0, breakIdx + 1).trim())
            remaining = remaining.substring(breakIdx + 1).trim()
        }
        if (remaining.isNotEmpty()) result.add(remaining)
        return result
    }

    private fun createRecognitionListener(): RecognitionListener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            _isListening.value = true
        }

        override fun onBeginningOfSpeech() = Unit
        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit

        override fun onEndOfSpeech() {
            _isListening.value = false
        }

        override fun onError(error: Int) {
            _isListening.value = false
            _partialTranscript.value = ""
            onRecognitionError?.invoke(error)
        }

        override fun onResults(results: Bundle?) {
            _isListening.value = false
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val spoken = matches?.firstOrNull()?.trim().orEmpty()
            _partialTranscript.value = ""
            if (spoken.isNotEmpty()) {
                onFinalTranscript?.invoke(spoken)
            } else {
                onRecognitionError?.invoke(SpeechRecognizer.ERROR_NO_MATCH)
            }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val partial = partialResults
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (partial.isNotEmpty()) {
                _partialTranscript.value = partial
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }
}
