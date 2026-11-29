package com.example.data

import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.min

class GeminiNutritionService {

    companion object {
        private const val MODEL_NAME = "gemini-3.8-flash"
        private const val TIMEOUT_MS = 60_000L

        private val SAFETY_RULES = """
            STRICT NUTRITION SAFETY GUIDELINES (MANDATORY):
            1. Never recommend starvation, water-only fasting, crash diets, or extreme dieting.
            2. Never encourage restrictive, obsessive, or disordered eating behaviors.
            3. Do NOT diagnose, treat, or prescribe for any medical condition.
            4. ALWAYS check and STRICTLY EXCLUDE every single item listed in the user's reported Food Allergies and Dietary Restrictions before suggesting any meal, ingredient, or recipe.
            5. Recommend consulting a qualified doctor or registered dietitian for medical nutrition needs.
            6. Do NOT invent or fabricate exact laboratory nutritional numbers, fake calorie counts, or precise macro gram claims. Instead, focus on balanced food groups (whole grains, lentils/proteins, colorful vegetables, healthy fats, hydration), portion mindfulness, and wholesome Indian home-style nutrition education.
            7. Prioritize practical, recognizable Indian foods (roti, dal, rice, paneer if dairy-safe, idli, dosa, poha, khichdi, seasonal sabzis, curd if dairy-safe, sprouts, fruits) matching the user's cuisine preference.
        """.trimIndent()
    }

    private fun languageInstruction(language: String): String =
        if (language == "hi") {
            "Respond ENTIRELY in natural, warm, easy-to-read Hindi (Devanagari script). All titles, meal descriptions, ingredients, steps, and notes must be in Hindi."
        } else {
            "Respond in clear, warm, practical English."
        }

    private fun profileContext(profile: UserProfile): String {
        val allergies = if (profile.foodAllergies.isEmpty()) "None reported" else profile.foodAllergies.joinToString(", ")
        val restrictions = if (profile.dietaryRestrictions.isEmpty()) "None" else profile.dietaryRestrictions.joinToString(", ")
        return """
            USER PROFILE:
            - Name: ${profile.name.ifBlank { "Friend" }}
            - Food Preference: ${profile.foodPreference}
            - Cuisine Preference: ${profile.cuisinePreference}
            - STRICTLY EXCLUDED FOOD ALLERGIES: $allergies
            - Dietary Preferences/Restrictions: $restrictions
            - Preferred Language: ${if (profile.language == "hi") "Hindi (हिन्दी)" else "English"}
        """.trimIndent()
    }

    // 1. Structured Daily Meal Plan Model (lazy)
    private val mealPlanModel by lazy {
        val schema = Schema.obj(
            properties = mapOf(
                "title" to Schema.string(description = "Short inviting title for this daily Indian meal plan"),
                "breakfast" to Schema.string(description = "Balanced breakfast suggestion with practical Indian food items"),
                "lunch" to Schema.string(description = "Balanced lunch plate suggestion"),
                "snacks" to Schema.string(description = "Wholesome evening snack suggestion"),
                "dinner" to Schema.string(description = "Light, nourishing dinner suggestion"),
                "nutritionNote" to Schema.string(description = "Educational note on food group balance and allergy safety without invented calorie numbers")
            )
        )
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            },
            systemInstruction = content { text(SAFETY_RULES) }
        )
    }

    // 2. Structured 7-Day Weekly Chart Model (lazy)
    private val weeklyChartModel by lazy {
        val daySchema = Schema.obj(
            properties = mapOf(
                "day" to Schema.string(description = "Day of week (e.g., Monday / सोमवार)"),
                "breakfast" to Schema.string(description = "Balanced breakfast"),
                "lunch" to Schema.string(description = "Balanced lunch"),
                "snacks" to Schema.string(description = "Wholesome snack"),
                "dinner" to Schema.string(description = "Nourishing dinner"),
                "tip" to Schema.string(description = "Short positive daily hydration or mindful eating habit tip")
            )
        )
        val chartSchema = Schema.obj(
            properties = mapOf(
                "title" to Schema.string(description = "Title for the 7-day Indian diet chart"),
                "days" to Schema.array(items = daySchema, description = "Exactly 7 days from Monday to Sunday"),
                "wellnessNote" to Schema.string(description = "Supportive weekly nutrition education reminder and professional guidance disclaimer")
            )
        )
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = chartSchema
            },
            systemInstruction = content { text(SAFETY_RULES) }
        )
    }

    // 3. Structured Multimodal Food Scanner Model (lazy)
    private val foodScannerModel by lazy {
        val scanSchema = Schema.obj(
            properties = mapOf(
                "dishName" to Schema.string(description = "Likely name of the visible dish or meal"),
                "visibleIngredients" to Schema.array(items = Schema.string(), description = "List of clearly visible ingredients"),
                "allergyAlerts" to Schema.array(items = Schema.string(), description = "Any user-reported allergens that may be present or commonly hidden in this dish; empty list if none"),
                "nutritionInsights" to Schema.string(description = "Educational food-group overview (grains, proteins, veggies, fiber) without inventing exact calorie or gram counts"),
                "healthyPairingTip" to Schema.string(description = "One friendly suggestion to make the plate even more balanced (e.g., adding salad, dal, or water)")
            )
        )
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = scanSchema
            },
            systemInstruction = content { text(SAFETY_RULES) }
        )
    }

    // 4. Structured Recipe Generator Model (lazy)
    private val recipeModel by lazy {
        val recipeSchema = Schema.obj(
            properties = mapOf(
                "title" to Schema.string(description = "Recipe title"),
                "cuisine" to Schema.string(description = "Indian regional or fusion cuisine label"),
                "mealType" to Schema.string(description = "Breakfast, Lunch, Snack, or Dinner"),
                "prepMinutes" to Schema.integer(description = "Estimated total time in minutes"),
                "ingredients" to Schema.array(items = Schema.string(), description = "Clear ingredient list with home measurements"),
                "steps" to Schema.array(items = Schema.string(), description = "Simple sequential cooking steps"),
                "nutritionHighlight" to Schema.string(description = "Wholesome food-group benefit without inventing fake laboratory numbers")
            )
        )
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = recipeSchema
            },
            systemInstruction = content { text(SAFETY_RULES) }
        )
    }

    // 5. Conversational Streaming Nutrition Assistant Model (lazy)
    private val chatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            systemInstruction = content {
                text(
                    """
                    You are NutriAI, a warm, encouraging Indian nutrition educator and meal planning guide.
                    $SAFETY_RULES
                    Keep answers clear, structured with short paragraphs or bullet points, friendly, and practical for everyday Indian kitchens.
                    """.trimIndent()
                )
            }
        )
    }

    suspend fun generateDailyMealPlan(
        profile: UserProfile,
        goalFocus: String,
        customNotes: String
    ): SavedMealPlan = withTimeout(TIMEOUT_MS) {
        val prompt = """
            ${profileContext(profile)}
            ${languageInstruction(profile.language)}

            Create a balanced, realistic 1-day meal plan focused on: "$goalFocus".
            Additional user note: "${customNotes.ifBlank { "Home-style wholesome everyday meals" }}".
            Double check that ZERO reported allergens (${profile.foodAllergies.joinToString(", ").ifBlank { "none" }}) appear in any meal.
        """.trimIndent()

        val response = mealPlanModel.generateContent(prompt)
        val raw = response.text ?: throw IllegalStateException("AI returned an empty meal plan.")
        val json = JSONObject(raw)

        SavedMealPlan(
            title = json.optString("title", goalFocus),
            goalFocus = goalFocus,
            language = profile.language,
            breakfast = json.optString("breakfast", ""),
            lunch = json.optString("lunch", ""),
            snacks = json.optString("snacks", ""),
            dinner = json.optString("dinner", ""),
            nutritionNote = json.optString("nutritionNote", ""),
            excludedAllergens = profile.foodAllergies
        )
    }

    suspend fun generateWeeklyDietChart(
        profile: UserProfile,
        focusNote: String
    ): Triple<String, List<WeeklyDayMeal>, String> = withTimeout(TIMEOUT_MS) {
        val prompt = """
            ${profileContext(profile)}
            ${languageInstruction(profile.language)}

            Create a complete 7-day balanced weekly Indian meal chart (Monday through Sunday) with appetizing variety across Breakfast, Lunch, Evening Snacks, and Dinner.
            Focus preference: "${focusNote.ifBlank { "Balanced everyday Indian home meals" }}".
            Strictly exclude all reported food allergies: ${profile.foodAllergies.joinToString(", ").ifBlank { "None" }}.
        """.trimIndent()

        val response = weeklyChartModel.generateContent(prompt)
        val raw = response.text ?: throw IllegalStateException("AI returned an empty weekly chart.")
        val json = JSONObject(raw)
        val title = json.optString("title", "7-Day Balanced Indian Chart")
        val wellnessNote = json.optString("wellnessNote", "")
        val daysArr = json.optJSONArray("days")
        val days = buildList {
            if (daysArr != null) {
                for (i in 0 until min(daysArr.length(), 7)) {
                    val obj = daysArr.getJSONObject(i)
                    add(
                        WeeklyDayMeal(
                            day = obj.optString("day", "Day ${i + 1}"),
                            breakfast = obj.optString("breakfast", ""),
                            lunch = obj.optString("lunch", ""),
                            snacks = obj.optString("snacks", ""),
                            dinner = obj.optString("dinner", ""),
                            tip = obj.optString("tip", "")
                        )
                    )
                }
            }
        }
        if (days.isEmpty()) throw IllegalStateException("Weekly chart contained no days.")
        Triple(title, days, wellnessNote)
    }

    suspend fun analyzeFoodPhoto(
        bitmap: Bitmap,
        profile: UserProfile,
        userNote: String
    ): FoodScanRecord = withTimeout(TIMEOUT_MS) {
        val scaledBitmap = scaleBitmapForAi(bitmap)
        val prompt = """
            ${profileContext(profile)}
            ${languageInstruction(profile.language)}

            Examine this food photo carefully.
            1. Identify the visible dish name and list the clearly visible ingredients.
            2. Cross-check visible and commonly hidden ingredients in this dish against the user's reported allergies (${profile.foodAllergies.joinToString(", ").ifBlank { "none" }}). Put any potential matches in allergyAlerts.
            3. Provide balanced nutrition education (food groups present, fiber/protein balance) WITHOUT inventing fake calorie counts or lab numbers.
            4. Suggest one wholesome pairing idea.
            Optional user note: "${userNote.ifBlank { "None" }}".
        """.trimIndent()

        val response = foodScannerModel.generateContent(
            content {
                image(scaledBitmap)
                text(prompt)
            }
        )
        val raw = response.text ?: throw IllegalStateException("AI returned an empty scan result.")
        val json = JSONObject(raw)

        val visibleArr = json.optJSONArray("visibleIngredients")
        val visibleList = buildList {
            if (visibleArr != null) {
                for (i in 0 until visibleArr.length()) {
                    add(visibleArr.getString(i))
                }
            }
        }
        val alertsArr = json.optJSONArray("allergyAlerts")
        val alertList = buildList {
            if (alertsArr != null) {
                for (i in 0 until alertsArr.length()) {
                    add(alertsArr.getString(i))
                }
            }
        }

        FoodScanRecord(
            dishName = json.optString("dishName", "Meal Photo"),
            visibleIngredients = visibleList,
            allergyAlerts = alertList,
            nutritionInsights = json.optString("nutritionInsights", ""),
            healthyPairingTip = json.optString("healthyPairingTip", ""),
            language = profile.language
        )
    }

    suspend fun generateRecipe(
        profile: UserProfile,
        ideaPrompt: String,
        mealType: String
    ): SavedRecipe = withTimeout(TIMEOUT_MS) {
        val prompt = """
            ${profileContext(profile)}
            ${languageInstruction(profile.language)}

            Create a simple, delicious, nutritious home-cooked Indian recipe for: "$ideaPrompt" (Meal type: $mealType).
            Strictly exclude these allergens: ${profile.foodAllergies.joinToString(", ").ifBlank { "None" }}.
        """.trimIndent()

        val response = recipeModel.generateContent(prompt)
        val raw = response.text ?: throw IllegalStateException("AI returned an empty recipe.")
        val json = JSONObject(raw)

        val ingredientsArr = json.optJSONArray("ingredients")
        val ingredients = buildList<String> {
            if (ingredientsArr != null) {
                for (i in 0 until ingredientsArr.length()) add(ingredientsArr.getString(i))
            }
        }
        val stepsArr = json.optJSONArray("steps")
        val steps = buildList<String> {
            if (stepsArr != null) {
                for (i in 0 until stepsArr.length()) add(stepsArr.getString(i))
            }
        }

        SavedRecipe(
            title = json.optString("title", ideaPrompt),
            cuisine = json.optString("cuisine", CuisinePreference.fromRaw(profile.cuisinePreference).label(profile.language == "hi")),
            mealType = json.optString("mealType", mealType),
            prepMinutes = json.optLong("prepMinutes", 20L).coerceIn(5L, 180L),
            ingredients = ingredients,
            steps = steps,
            nutritionHighlight = json.optString("nutritionHighlight", ""),
            language = profile.language
        )
    }

    fun streamNutritionChat(
        profile: UserProfile,
        recentHistory: List<NutritionChatMessage>,
        userQuestion: String
    ): Flow<String> {
        val historyText = recentHistory.takeLast(8).joinToString("\n") { msg ->
            val speaker = if (msg.role == "assistant") "NutriAI" else "User"
            "$speaker: ${msg.content}"
        }
        val fullPrompt = """
            ${profileContext(profile)}
            ${languageInstruction(profile.language)}

            Recent conversation:
            ${historyText.ifBlank { "(New conversation)" }}

            User's new question:
            $userQuestion
        """.trimIndent()

        return chatModel.generateContentStream(fullPrompt).map { chunk -> chunk.text.orEmpty() }
    }

    private fun scaleBitmapForAi(source: Bitmap, maxDimension: Int = 1024): Bitmap {
        val width = source.width
        val height = source.height
        if (width <= maxDimension && height <= maxDimension) return source
        val ratio = min(maxDimension.toFloat() / width, maxDimension.toFloat() / height)
        val targetWidth = (width * ratio).toInt().coerceAtLeast(1)
        val targetHeight = (height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, targetWidth, targetHeight, true)
    }
}
