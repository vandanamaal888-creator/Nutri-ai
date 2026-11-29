package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AsyncUiState
import com.example.data.CuisinePreference
import com.example.data.DataStreamState
import com.example.data.FoodPreference
import com.example.data.FoodScanRecord
import com.example.data.GeminiNutritionService
import com.example.data.NutriRepository
import com.example.data.NutritionChatMessage
import com.example.data.SavedMealPlan
import com.example.data.SavedRecipe
import com.example.data.UserProfile
import com.example.data.WaterLog
import com.example.data.WeeklyDietChart
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "NutriViewModel"

class NutriViewModel(
    private val repository: NutriRepository,
    private val geminiService: GeminiNutritionService = GeminiNutritionService()
) : ViewModel() {

    private fun <T> Flow<T>.toDataStreamState(fallbackMsg: String): StateFlow<DataStreamState<T>> =
        this.map<T, DataStreamState<T>> { DataStreamState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                emit(DataStreamState.Error(rootError.message ?: fallbackMsg))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = DataStreamState.Loading
            )

    val profileState: StateFlow<DataStreamState<UserProfile?>> =
        repository.observeUserProfile().toDataStreamState("Failed to load profile")

    val mealPlansState: StateFlow<DataStreamState<List<SavedMealPlan>>> =
        repository.observeMealPlans().toDataStreamState("Failed to load meal plans")

    val weeklyChartsState: StateFlow<DataStreamState<List<WeeklyDietChart>>> =
        repository.observeWeeklyCharts().toDataStreamState("Failed to load weekly diet charts")

    val waterLogsState: StateFlow<DataStreamState<List<WaterLog>>> =
        repository.observeWaterLogs().toDataStreamState("Failed to load hydration logs")

    val foodScansState: StateFlow<DataStreamState<List<FoodScanRecord>>> =
        repository.observeFoodScans().toDataStreamState("Failed to load food scans")

    val savedRecipesState: StateFlow<DataStreamState<List<SavedRecipe>>> =
        repository.observeSavedRecipes().toDataStreamState("Failed to load saved recipes")

    val chatMessagesState: StateFlow<DataStreamState<List<NutritionChatMessage>>> =
        repository.observeChatMessages().toDataStreamState("Failed to load chat history")

    // AI generation states
    private val _mealPlanGenState = MutableStateFlow<AsyncUiState<SavedMealPlan>>(AsyncUiState.Idle)
    val mealPlanGenState: StateFlow<AsyncUiState<SavedMealPlan>> = _mealPlanGenState.asStateFlow()

    private val _weeklyChartGenState = MutableStateFlow<AsyncUiState<Unit>>(AsyncUiState.Idle)
    val weeklyChartGenState: StateFlow<AsyncUiState<Unit>> = _weeklyChartGenState.asStateFlow()

    private val _foodScanGenState = MutableStateFlow<AsyncUiState<FoodScanRecord>>(AsyncUiState.Idle)
    val foodScanGenState: StateFlow<AsyncUiState<FoodScanRecord>> = _foodScanGenState.asStateFlow()

    private val _recipeGenState = MutableStateFlow<AsyncUiState<SavedRecipe>>(AsyncUiState.Idle)
    val recipeGenState: StateFlow<AsyncUiState<SavedRecipe>> = _recipeGenState.asStateFlow()

    private val _chatStreamState = MutableStateFlow<AsyncUiState<String>>(AsyncUiState.Idle)
    val chatStreamState: StateFlow<AsyncUiState<String>> = _chatStreamState.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun currentProfileOrDefault(fallbackLanguage: String = "en"): UserProfile {
        val loaded = (profileState.value as? DataStreamState.Success)?.data
        if (loaded != null) return loaded
        val user = Firebase.auth.currentUser
        return UserProfile(
            userId = user?.uid.orEmpty(),
            name = user?.displayName?.trim()?.ifBlank { "Friend" } ?: "Friend",
            language = fallbackLanguage,
            foodPreference = FoodPreference.VEGETARIAN.name,
            cuisinePreference = CuisinePreference.PAN_INDIAN.name,
            dailyWaterGoalMl = 2500L,
            onboardingCompleted = false
        )
    }

    fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    // --- PROFILE & LANGUAGE ---
    fun saveProfile(profile: UserProfile, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.saveUserProfile(profile)
            if (result.isSuccess) {
                onSaved()
            } else {
                _statusBanner.value = result.exceptionOrNull()?.localizedMessage ?: "Could not save profile."
            }
        }
    }

    fun switchLanguage(languageCode: String) {
        viewModelScope.launch {
            val result = repository.updateLanguage(languageCode)
            if (result.isFailure) {
                _statusBanner.value = result.exceptionOrNull()?.localizedMessage ?: "Failed to update language."
            }
        }
    }

    fun updateAllergies(allergies: List<String>, onSaved: () -> Unit = {}) {
        val profile = currentProfileOrDefault()
        saveProfile(
            profile = profile.copy(
                foodAllergies = allergies.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(25)
            ),
            onSaved = onSaved
        )
    }

    // --- WATER TRACKER ---
    fun adjustTodayWater(deltaMl: Long) {
        viewModelScope.launch {
            val profile = currentProfileOrDefault()
            val result = repository.updateWaterLog(
                dateKey = todayDateKey(),
                deltaMl = deltaMl,
                goalMl = profile.dailyWaterGoalMl
            )
            if (result.isFailure) {
                _statusBanner.value = result.exceptionOrNull()?.localizedMessage ?: "Could not update hydration."
            }
        }
    }

    fun updateWaterGoal(newGoalMl: Long) {
        val profile = currentProfileOrDefault()
        saveProfile(profile.copy(dailyWaterGoalMl = newGoalMl.coerceIn(500L, 6000L)))
    }

    // --- AI MEAL PLANNER ---
    fun generateDailyMealPlan(goalFocus: String, customNotes: String, fallbackLanguage: String) {
        viewModelScope.launch {
            _mealPlanGenState.value = AsyncUiState.Loading
            try {
                val profile = currentProfileOrDefault(fallbackLanguage)
                val generated = geminiService.generateDailyMealPlan(profile, goalFocus, customNotes)
                val saveRes = repository.saveMealPlan(generated)
                if (saveRes.isFailure) {
                    _statusBanner.value = "Generated plan, but failed to save to cloud: ${saveRes.exceptionOrNull()?.localizedMessage}"
                }
                _mealPlanGenState.value = AsyncUiState.Success(generated)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Meal plan generation timed out", e)
                _mealPlanGenState.value = AsyncUiState.Error("Request timed out after 60 seconds. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Meal plan generation failed", e)
                _mealPlanGenState.value = AsyncUiState.Error(e.localizedMessage ?: "Failed to generate meal plan.")
            }
        }
    }

    fun deleteMealPlan(planId: String) {
        viewModelScope.launch {
            val res = repository.deleteMealPlan(planId)
            if (res.isFailure) {
                _statusBanner.value = res.exceptionOrNull()?.localizedMessage ?: "Could not delete meal plan."
            }
        }
    }

    // --- WEEKLY DIET CHART ---
    fun generateWeeklyChart(focusNote: String, fallbackLanguage: String) {
        viewModelScope.launch {
            _weeklyChartGenState.value = AsyncUiState.Loading
            try {
                val profile = currentProfileOrDefault(fallbackLanguage)
                val (title, days, note) = geminiService.generateWeeklyDietChart(profile, focusNote)
                val saveRes = repository.saveWeeklyChart(
                    title = title,
                    language = profile.language,
                    cuisineStyle = profile.cuisinePreference,
                    days = days,
                    wellnessNote = note
                )
                if (saveRes.isFailure) {
                    _weeklyChartGenState.value = AsyncUiState.Error(
                        saveRes.exceptionOrNull()?.localizedMessage ?: "Generated chart but failed to save."
                    )
                } else {
                    _weeklyChartGenState.value = AsyncUiState.Success(Unit)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Weekly chart timed out", e)
                _weeklyChartGenState.value = AsyncUiState.Error("Weekly chart generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Weekly chart failed", e)
                _weeklyChartGenState.value = AsyncUiState.Error(e.localizedMessage ?: "Failed to generate weekly diet chart.")
            }
        }
    }

    // --- FOOD SCANNER ---
    fun analyzeFoodBitmap(bitmap: Bitmap, userNote: String, fallbackLanguage: String) {
        viewModelScope.launch {
            _foodScanGenState.value = AsyncUiState.Loading
            try {
                val profile = currentProfileOrDefault(fallbackLanguage)
                val scanResult = geminiService.analyzeFoodPhoto(bitmap, profile, userNote)
                val saveRes = repository.saveFoodScan(scanResult)
                if (saveRes.isFailure) {
                    _statusBanner.value = "Analyzed photo, but failed to save scan history."
                }
                _foodScanGenState.value = AsyncUiState.Success(scanResult)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Food scan timed out", e)
                _foodScanGenState.value = AsyncUiState.Error("Photo analysis timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Food scan failed", e)
                _foodScanGenState.value = AsyncUiState.Error(e.localizedMessage ?: "Could not analyze food photo.")
            }
        }
    }

    fun resetFoodScanState() {
        _foodScanGenState.value = AsyncUiState.Idle
    }

    // --- AI RECIPE STUDIO ---
    fun generateNutritiousRecipe(ideaPrompt: String, mealType: String, fallbackLanguage: String) {
        if (ideaPrompt.isBlank()) return
        viewModelScope.launch {
            _recipeGenState.value = AsyncUiState.Loading
            try {
                val profile = currentProfileOrDefault(fallbackLanguage)
                val recipe = geminiService.generateRecipe(profile, ideaPrompt.trim(), mealType)
                val saveRes = repository.saveRecipe(recipe)
                if (saveRes.isFailure) {
                    _statusBanner.value = "Generated recipe, but failed to save to cloud."
                }
                _recipeGenState.value = AsyncUiState.Success(recipe)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Recipe generation timed out", e)
                _recipeGenState.value = AsyncUiState.Error("Recipe generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Recipe generation failed", e)
                _recipeGenState.value = AsyncUiState.Error(e.localizedMessage ?: "Failed to generate recipe.")
            }
        }
    }

    fun deleteSavedRecipe(recipeId: String) {
        viewModelScope.launch {
            repository.deleteRecipe(recipeId)
        }
    }

    // --- AI NUTRITION CHAT ASSISTANT (STREAMING) ---
    fun sendChatMessage(question: String, fallbackLanguage: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val profile = currentProfileOrDefault(fallbackLanguage)
            val existingMessages = (chatMessagesState.value as? DataStreamState.Success)?.data.orEmpty()

            repository.addChatMessage("user", trimmed, profile.language)
            _chatStreamState.value = AsyncUiState.Loading
            val accumulated = StringBuilder()

            try {
                withTimeout(60_000L) {
                    geminiService.streamNutritionChat(profile, existingMessages, trimmed).collect { chunk ->
                        accumulated.append(chunk)
                        _chatStreamState.value = AsyncUiState.Streaming(accumulated.toString())
                    }
                }
                val finalReply = accumulated.toString().trim()
                if (finalReply.isNotEmpty()) {
                    repository.addChatMessage("assistant", finalReply, profile.language)
                    _chatStreamState.value = AsyncUiState.Idle
                } else {
                    _chatStreamState.value = AsyncUiState.Error("NutriAI returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat streaming timed out", e)
                _chatStreamState.value = AsyncUiState.Error("Response timed out after 60 seconds. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat streaming failed", e)
                _chatStreamState.value = AsyncUiState.Error(e.localizedMessage ?: "Failed to reach NutriAI assistant.")
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            val res = repository.clearChatHistory()
            if (res.isFailure) {
                _statusBanner.value = res.exceptionOrNull()?.localizedMessage ?: "Could not clear chat."
            }
            _chatStreamState.value = AsyncUiState.Idle
        }
    }
}

class NutriViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NutriViewModel::class.java)) {
            return NutriViewModel(NutriRepository(context.applicationContext)) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
