package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AsyncUiState
import com.example.data.DataStreamState
import com.example.data.NutritionChatMessage
import com.example.data.VoiceChatManager
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.NutritionSafetyBanner
import com.example.ui.localization.LocalNutriStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatAssistantScreen(
    messagesState: DataStreamState<List<NutritionChatMessage>>,
    streamState: AsyncUiState<String>,
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit
) {
    val strings = LocalNutriStrings.current
    val isHindi = strings.languageCode == "hi"
    val context = LocalContext.current

    val voiceManager = remember(context) { VoiceChatManager(context) }
    val isListening by voiceManager.isListening.collectAsStateWithLifecycle()
    val partialTranscript by voiceManager.partialTranscript.collectAsStateWithLifecycle()
    val isSpeaking by voiceManager.isSpeaking.collectAsStateWithLifecycle()
    val speakingMessageId by voiceManager.speakingMessageId.collectAsStateWithLifecycle()

    var autoSpeakEnabled by rememberSaveable { mutableStateOf(false) }
    var voiceFeedbackError by remember { mutableStateOf<String?>(null) }
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val messages = (messagesState as? DataStreamState.Success)?.data.orEmpty()
    val isBusy = streamState is AsyncUiState.Loading || streamState is AsyncUiState.Streaming

    // Track whether the user sent a message during this session so we only auto-read NEW replies
    var awaitingReplyForTts by remember { mutableStateOf(false) }
    var lastSpokenAssistantKey by remember { mutableStateOf<String?>(null) }

    DisposableEffect(voiceManager) {
        onDispose {
            voiceManager.release()
        }
    }

    // Stop speaking immediately when user turns off the speaker toggle
    LaunchedEffect(autoSpeakEnabled) {
        if (!autoSpeakEnabled) {
            voiceManager.stopSpeaking()
        }
    }

    // Auto-read aloud newly completed AI assistant responses when speaker toggle is enabled
    LaunchedEffect(messages, isBusy, autoSpeakEnabled) {
        if (!isBusy && awaitingReplyForTts) {
            val latest = messages.lastOrNull()
            if (latest != null && latest.role == "assistant") {
                val msgKey = latest.id.ifBlank { latest.content.hashCode().toString() }
                if (msgKey != lastSpokenAssistantKey) {
                    lastSpokenAssistantKey = msgKey
                    awaitingReplyForTts = false
                    if (autoSpeakEnabled) {
                        val lang = latest.language.ifBlank { strings.languageCode }
                        voiceManager.speak(latest.content, lang, msgKey)
                    }
                }
            }
        }
    }

    fun dispatchQuestion(question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || isBusy) return
        voiceFeedbackError = null
        voiceManager.stopSpeaking()
        awaitingReplyForTts = true
        onSendMessage(trimmed)
    }

    fun startVoiceRecognition() {
        voiceFeedbackError = null
        if (!voiceManager.isSpeechRecognitionAvailable()) {
            voiceFeedbackError = strings.voiceUnavailable
            return
        }
        voiceManager.startListening(
            languageCode = strings.languageCode,
            onResult = { spokenText ->
                inputText = spokenText
                dispatchQuestion(spokenText)
                inputText = ""
            },
            onError = { errorCode ->
                voiceFeedbackError = when (errorCode) {
                    SpeechRecognizer.ERROR_NO_MATCH,
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> strings.voiceNoSpeech
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> strings.voicePermissionDenied
                    else -> strings.voiceUnavailable
                }
            }
        )
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceRecognition()
        } else {
            voiceFeedbackError = strings.voicePermissionDenied
        }
    }

    val starterPrompts = if (isHindi) {
        listOf(
            "शाकाहारी भारतीय खाने में प्रोटीन कैसे बढ़ाएं?",
            "शाम की चाय के साथ स्वस्थ भारतीय स्नैक्स बताएं",
            "संतुलित भारतीय थाली कैसी होनी चाहिए?",
            "रोज़ पर्याप्त पानी पीने के आसान उपाय"
        )
    } else {
        listOf(
            "How can I build a balanced Indian vegetarian plate?",
            "Healthy Indian evening snack ideas instead of fried food",
            "Easy high-protein Indian dinner ideas",
            "Simple tips for staying hydrated all day"
        )
    }

    LaunchedEffect(messages.size, (streamState as? AsyncUiState.Streaming)?.partialText?.length) {
        val totalItems = messages.size + if (isBusy) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Header Row with Speaker Toggle & Clear Chat
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHindi) "AI पोषण सहायक" else "AI Nutrition Assistant",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = strings.chatSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Speaker Auto-Read Toggle Pill
                    val toggleBg by animateColorAsState(
                        targetValue = if (autoSpeakEnabled) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        label = "ttsToggleBg"
                    )
                    val toggleTint by animateColorAsState(
                        targetValue = if (autoSpeakEnabled) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        label = "ttsToggleTint"
                    )
                    Surface(
                        modifier = Modifier
                            .testTag("chat_tts_toggle_button")
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { autoSpeakEnabled = !autoSpeakEnabled },
                        shape = RoundedCornerShape(999.dp),
                        color = toggleBg,
                        border = BorderStroke(
                            1.dp,
                            if (autoSpeakEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (autoSpeakEnabled) {
                                    Icons.AutoMirrored.Filled.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Filled.VolumeOff
                                },
                                contentDescription = if (autoSpeakEnabled) {
                                    strings.voiceAutoSpeakOn
                                } else {
                                    strings.voiceAutoSpeakOff
                                },
                                tint = toggleTint,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (autoSpeakEnabled) strings.voiceAutoSpeakOn else strings.voiceAutoSpeakOff,
                                style = MaterialTheme.typography.labelMedium,
                                color = toggleTint
                            )
                        }
                    }

                    if (messages.isNotEmpty()) {
                        TextButton(
                            onClick = {
                                voiceManager.stopSpeaking()
                                awaitingReplyForTts = false
                                onClearChat()
                            },
                            modifier = Modifier.testTag("chat_clear_button")
                        ) {
                            Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.clearChat)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            NutritionSafetyBanner()

            // Active Speaking Indicator Bar
            AnimatedVisibility(visible = isSpeaking) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.voiceSpeakingNow,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        TextButton(
                            onClick = { voiceManager.stopSpeaking() },
                            modifier = Modifier.testTag("chat_stop_speaking_button")
                        ) {
                            Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.voiceStopSpeaking)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                if (messages.isEmpty() && !isBusy) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = strings.chatEmptyTitle,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = strings.chatEmptySubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                starterPrompts.forEach { prompt ->
                                    AssistChip(
                                        onClick = { dispatchQuestion(prompt) },
                                        label = { Text(prompt) }
                                    )
                                }
                            }
                        }
                    }
                }

                items(messages, key = { it.id.ifBlank { "${it.role}_${it.content.hashCode()}" } }) { msg ->
                    val msgKey = msg.id.ifBlank { msg.content.hashCode().toString() }
                    val isThisSpeaking = isSpeaking && speakingMessageId == msgKey
                    ChatBubble(
                        isUser = msg.role == "user",
                        text = msg.content,
                        isSpeakingThis = isThisSpeaking,
                        onToggleSpeak = if (msg.role == "assistant") {
                            {
                                if (isThisSpeaking) {
                                    voiceManager.stopSpeaking()
                                } else {
                                    val lang = msg.language.ifBlank { strings.languageCode }
                                    voiceManager.speak(msg.content, lang, msgKey)
                                }
                            }
                        } else null
                    )
                }

                if (streamState is AsyncUiState.Loading) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 6.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isHindi) "NutriAI सोच रहा है..." else "NutriAI is thinking...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (streamState is AsyncUiState.Streaming) {
                    item {
                        ChatBubble(
                            isUser = false,
                            text = streamState.partialText,
                            isSpeakingThis = false,
                            onToggleSpeak = null
                        )
                    }
                }
            }

            if (voiceFeedbackError != null) {
                Spacer(modifier = Modifier.height(6.dp))
                ErrorRetryCard(message = voiceFeedbackError!!)
            }

            if (streamState is AsyncUiState.Error) {
                Spacer(modifier = Modifier.height(6.dp))
                ErrorRetryCard(message = streamState.message)
            }

            if (messagesState is DataStreamState.Error) {
                Spacer(modifier = Modifier.height(6.dp))
                ErrorRetryCard(message = messagesState.message)
            }

            // Live Speech-to-Text Listening Indicator
            AnimatedVisibility(visible = isListening) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = strings.voiceListening,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (partialTranscript.isNotBlank()) {
                                partialTranscript
                            } else {
                                "${strings.voiceListening} (${if (isHindi) "हिन्दी" else "English"})"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Composer Row: Text Field + Microphone Button + Send Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { if (it.length <= 1000) inputText = it },
                    placeholder = { Text(strings.chatInputPlaceholder) },
                    maxLines = 3,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field")
                )

                // Microphone Voice Input Button
                val pulseTransition = rememberInfiniteTransition(label = "micPulse")
                val micScale by pulseTransition.animateFloat(
                    initialValue = 1f,
                    targetValue = if (isListening) 1.12f else 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(550),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "micScale"
                )
                val micBg by animateColorAsState(
                    targetValue = if (isListening) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    label = "micBg"
                )
                val micTint by animateColorAsState(
                    targetValue = if (isListening) {
                        MaterialTheme.colorScheme.onError
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    label = "micTint"
                )

                Surface(
                    shape = CircleShape,
                    color = micBg,
                    modifier = Modifier.scale(if (isListening) micScale else 1f)
                ) {
                    IconButton(
                        onClick = {
                            if (isListening) {
                                voiceManager.stopListening()
                            } else {
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) {
                                    startVoiceRecognition()
                                } else {
                                    recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        enabled = !isBusy,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_mic_button")
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                            contentDescription = if (isListening) {
                                strings.voiceStopListening
                            } else {
                                strings.voiceMicContentDesc
                            },
                            tint = micTint
                        )
                    }
                }

                // Send Button
                Surface(
                    shape = CircleShape,
                    color = if (inputText.isNotBlank() && !isBusy) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    IconButton(
                        onClick = {
                            if (inputText.isNotBlank() && !isBusy) {
                                val toSend = inputText.trim()
                                inputText = ""
                                dispatchQuestion(toSend)
                            }
                        },
                        enabled = inputText.isNotBlank() && !isBusy,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = strings.send,
                            tint = if (inputText.isNotBlank() && !isBusy) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    isUser: Boolean,
    text: String,
    isSpeakingThis: Boolean,
    onToggleSpeak: (() -> Unit)?
) {
    val strings = LocalNutriStrings.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 520.dp),
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            color = if (isUser) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surface
            },
            border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                if (!isUser && onToggleSpeak != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = onToggleSpeak,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Icon(
                                imageVector = if (isSpeakingThis) {
                                    Icons.Filled.Stop
                                } else {
                                    Icons.AutoMirrored.Filled.VolumeUp
                                },
                                contentDescription = if (isSpeakingThis) {
                                    strings.voiceStopSpeaking
                                } else {
                                    strings.voiceReadAloud
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isSpeakingThis) strings.voiceStopSpeaking else strings.voiceReadAloud,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}
