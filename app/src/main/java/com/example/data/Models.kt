package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class FoodPreference(val labelEn: String, val labelHi: String) {
    VEGETARIAN("Vegetarian", "शाकाहारी"),
    EGGETARIAN("Eggetarian", "अंडाहारी"),
    NON_VEGETARIAN("Non-Vegetarian", "मांसाहारी"),
    VEGAN("Vegan (Plant-Based)", "वीगन (वनस्पति आधारित)"),
    JAIN("Jain (No Root Veg)", "जैन भोजन");

    fun label(isHindi: Boolean): String = if (isHindi) labelHi else labelEn

    companion object {
        fun fromRaw(raw: String?): FoodPreference =
            entries.firstOrNull { it.name == raw } ?: VEGETARIAN
    }
}

enum class CuisinePreference(val labelEn: String, val labelHi: String) {
    PAN_INDIAN("Pan-Indian Mix", "अखिल भारतीय मिश्रण"),
    NORTH_INDIAN("North Indian", "उत्तर भारतीय"),
    SOUTH_INDIAN("South Indian", "दक्षिण भारतीय"),
    GUJARATI("Gujarati", "गुजराती"),
    MAHARASHTRIAN("Maharashtrian", "महाराष्ट्रीयन"),
    BENGALI("Bengali", "बंगाली"),
    FUSION("Modern Indian & Global", "मॉडर्न भारतीय और ग्लोबल");

    fun label(isHindi: Boolean): String = if (isHindi) labelHi else labelEn

    companion object {
        fun fromRaw(raw: String?): CuisinePreference =
            entries.firstOrNull { it.name == raw } ?: PAN_INDIAN
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val language: String = "en",
    val foodPreference: String = FoodPreference.VEGETARIAN.name,
    val foodAllergies: List<String> = emptyList(),
    val dietaryRestrictions: List<String> = emptyList(),
    val cuisinePreference: String = CuisinePreference.PAN_INDIAN.name,
    val dailyWaterGoalMl: Long = 2500L,
    val onboardingCompleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedMealPlan(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val goalFocus: String = "",
    val language: String = "en",
    val breakfast: String = "",
    val lunch: String = "",
    val snacks: String = "",
    val dinner: String = "",
    val nutritionNote: String = "",
    val excludedAllergens: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WeeklyDayMeal(
    val day: String = "",
    val breakfast: String = "",
    val lunch: String = "",
    val snacks: String = "",
    val dinner: String = "",
    val tip: String = ""
) {
    fun toFirestoreMap(): Map<String, String> = mapOf(
        "day" to day.take(40),
        "breakfast" to breakfast.take(300),
        "lunch" to lunch.take(300),
        "snacks" to snacks.take(300),
        "dinner" to dinner.take(300),
        "tip" to tip.take(240)
    )

    companion object {
        fun fromMap(map: Map<String, Any?>): WeeklyDayMeal = WeeklyDayMeal(
            day = map["day"] as? String ?: "",
            breakfast = map["breakfast"] as? String ?: "",
            lunch = map["lunch"] as? String ?: "",
            snacks = map["snacks"] as? String ?: "",
            dinner = map["dinner"] as? String ?: "",
            tip = map["tip"] as? String ?: ""
        )
    }
}

@Keep
@IgnoreExtraProperties
data class WeeklyDietChart(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val language: String = "en",
    val cuisineStyle: String = CuisinePreference.PAN_INDIAN.name,
    val days: List<Map<String, Any?>> = emptyList(),
    val wellnessNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedDays(): List<WeeklyDayMeal> = days.map { WeeklyDayMeal.fromMap(it) }
}

@Keep
@IgnoreExtraProperties
data class WaterLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val totalMl: Long = 0L,
    val goalMl: Long = 2500L,
    val glassesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FoodScanRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dishName: String = "",
    val visibleIngredients: List<String> = emptyList(),
    val allergyAlerts: List<String> = emptyList(),
    val nutritionInsights: String = "",
    val healthyPairingTip: String = "",
    val language: String = "en",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedRecipe(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val cuisine: String = "",
    val mealType: String = "",
    val prepMinutes: Long = 20L,
    val ingredients: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    val nutritionHighlight: String = "",
    val language: String = "en",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NutritionChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "user",
    val content: String = "",
    val language: String = "en",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface AsyncUiState<out T> {
    data object Idle : AsyncUiState<Nothing>
    data object Loading : AsyncUiState<Nothing>
    data class Streaming(val partialText: String) : AsyncUiState<Nothing>
    data class Success<T>(val data: T) : AsyncUiState<T>
    data class Error(val message: String) : AsyncUiState<Nothing>
}

sealed interface DataStreamState<out T> {
    data object Loading : DataStreamState<Nothing>
    data class Success<T>(val data: T) : DataStreamState<T>
    data class Error(val message: String) : DataStreamState<Nothing>
}
