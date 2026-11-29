package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class NutriRepository(private val db: FirebaseFirestore) {

    // CRITICAL: Always initialize Firestore using R.string.firestore_database_id
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    private fun <T> Flow<T>.handleStreamErrors(
        uid: String,
        operation: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operation, path)
        }
        throw error
    }

    // --- 1. USER PROFILE ---
    fun observeUserProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .handleStreamErrors(uid, OperationType.GET, path)
        )
    }

    suspend fun saveUserProfile(profile: UserProfile): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path

            val sanitizedName = profile.name.trim().ifBlank {
                auth.currentUser?.displayName?.trim()?.ifBlank { "NutriAI Member" } ?: "NutriAI Member"
            }.take(80)
            val sanitizedLang = if (profile.language == "hi") "hi" else "en"
            val sanitizedPref = FoodPreference.fromRaw(profile.foodPreference).name
            val sanitizedCuisine = CuisinePreference.fromRaw(profile.cuisinePreference).name
            val sanitizedAllergies = profile.foodAllergies.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(25)
            val sanitizedRestrictions = profile.dietaryRestrictions.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(20)
            val sanitizedGoal = profile.dailyWaterGoalMl.coerceIn(500L, 6000L)

            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                val updates = mapOf(
                    "name" to sanitizedName,
                    "language" to sanitizedLang,
                    "foodPreference" to sanitizedPref,
                    "foodAllergies" to sanitizedAllergies,
                    "dietaryRestrictions" to sanitizedRestrictions,
                    "cuisinePreference" to sanitizedCuisine,
                    "dailyWaterGoalMl" to sanitizedGoal,
                    "onboardingCompleted" to profile.onboardingCompleted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "name" to sanitizedName,
                    "language" to sanitizedLang,
                    "foodPreference" to sanitizedPref,
                    "foodAllergies" to sanitizedAllergies,
                    "dietaryRestrictions" to sanitizedRestrictions,
                    "cuisinePreference" to sanitizedCuisine,
                    "dailyWaterGoalMl" to sanitizedGoal,
                    "onboardingCompleted" to profile.onboardingCompleted,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateLanguage(languageCode: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val safeLang = if (languageCode == "hi") "hi" else "en"
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "language" to safeLang,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val defaultName = auth.currentUser?.displayName?.trim()?.ifBlank { "NutriAI Member" } ?: "NutriAI Member"
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "name" to defaultName.take(80),
                        "language" to safeLang,
                        "foodPreference" to FoodPreference.VEGETARIAN.name,
                        "foodAllergies" to emptyList<String>(),
                        "dietaryRestrictions" to emptyList<String>(),
                        "cuisinePreference" to CuisinePreference.PAN_INDIAN.name,
                        "dailyWaterGoalMl" to 2500L,
                        "onboardingCompleted" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- 2. SAVED MEAL PLANS ---
    fun observeMealPlans(): Flow<List<SavedMealPlan>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/mealPlans"
        emitAll(
            db.collection("users").document(uid).collection("mealPlans")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SavedMealPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveMealPlan(plan: SavedMealPlan): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/mealPlans"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("mealPlans").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to plan.title.trim().ifBlank { "Balanced Daily Meal Plan" }.take(120),
                "goalFocus" to plan.goalFocus.trim().ifBlank { "Balanced Energy" }.take(80),
                "language" to (if (plan.language == "hi") "hi" else "en"),
                "breakfast" to plan.breakfast.trim().ifBlank { "-" }.take(600),
                "lunch" to plan.lunch.trim().ifBlank { "-" }.take(600),
                "snacks" to plan.snacks.trim().ifBlank { "-" }.take(600),
                "dinner" to plan.dinner.trim().ifBlank { "-" }.take(600),
                "nutritionNote" to plan.nutritionNote.trim().take(1000),
                "excludedAllergens" to plan.excludedAllergens.map { it.trim() }.filter { it.isNotEmpty() }.take(25),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteMealPlan(planId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/mealPlans/$planId"
        return try {
            val uid = requireUserId()
            require(planId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("mealPlans").document(planId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- 3. WEEKLY DIET CHARTS ---
    fun observeWeeklyCharts(): Flow<List<WeeklyDietChart>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/weeklyCharts"
        emitAll(
            db.collection("users").document(uid).collection("weeklyCharts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(5)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WeeklyDietChart::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveWeeklyChart(
        title: String,
        language: String,
        cuisineStyle: String,
        days: List<WeeklyDayMeal>,
        wellnessNote: String
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/weeklyCharts"
        return try {
            val uid = requireUserId()
            val safeDays = days.take(7).ifEmpty {
                listOf(WeeklyDayMeal("Monday", "Poha", "Dal & Roti", "Fruit", "Khichdi", "Stay hydrated"))
            }
            val docRef = db.collection("users").document(uid).collection("weeklyCharts").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to title.trim().ifBlank { "7-Day Indian Diet Chart" }.take(120),
                "language" to (if (language == "hi") "hi" else "en"),
                "cuisineStyle" to cuisineStyle.trim().ifBlank { CuisinePreference.PAN_INDIAN.name }.take(60),
                "days" to safeDays.map { it.toFirestoreMap() },
                "wellnessNote" to wellnessNote.trim().take(1000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // --- 4. WATER LOGS ---
    fun observeWaterLogs(): Flow<List<WaterLog>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/waterLogs"
        emitAll(
            db.collection("users").document(uid).collection("waterLogs")
                .orderBy("dateKey", Query.Direction.DESCENDING)
                .limit(14)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WaterLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun updateWaterLog(dateKey: String, deltaMl: Long, goalMl: Long): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/waterLogs/$dateKey"
        return try {
            val uid = requireUserId()
            require(dateKey.length in 8..16) { "Invalid dateKey" }
            val docRef = db.collection("users").document(uid).collection("waterLogs").document(dateKey)
            docPath = docRef.path
            val safeGoal = goalMl.coerceIn(500L, 6000L)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val currentMl = (snap.data?.get("totalMl") as? Number)?.toLong() ?: 0L
                val newTotal = (currentMl + deltaMl).coerceIn(0L, 10000L)
                val newGlasses = (newTotal / 250L).coerceIn(0L, 50L)
                docRef.update(
                    mapOf(
                        "totalMl" to newTotal,
                        "goalMl" to safeGoal,
                        "glassesCount" to newGlasses,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val newTotal = deltaMl.coerceIn(0L, 10000L)
                val newGlasses = (newTotal / 250L).coerceIn(0L, 50L)
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "dateKey" to dateKey,
                        "totalMl" to newTotal,
                        "goalMl" to safeGoal,
                        "glassesCount" to newGlasses,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- 5. FOOD SCANS ---
    fun observeFoodScans(): Flow<List<FoodScanRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/foodScans"
        emitAll(
            db.collection("users").document(uid).collection("foodScans")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(15)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FoodScanRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveFoodScan(record: FoodScanRecord): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/foodScans"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("foodScans").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "dishName" to record.dishName.trim().ifBlank { "Analyzed Meal" }.take(120),
                "visibleIngredients" to record.visibleIngredients.map { it.trim() }.filter { it.isNotEmpty() }.take(30),
                "allergyAlerts" to record.allergyAlerts.map { it.trim() }.filter { it.isNotEmpty() }.take(25),
                "nutritionInsights" to record.nutritionInsights.trim().ifBlank { "Balanced whole-food meal." }.take(1500),
                "healthyPairingTip" to record.healthyPairingTip.trim().take(600),
                "language" to (if (record.language == "hi") "hi" else "en"),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // --- 6. SAVED RECIPES ---
    fun observeSavedRecipes(): Flow<List<SavedRecipe>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/recipes"
        emitAll(
            db.collection("users").document(uid).collection("recipes")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(25)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SavedRecipe::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveRecipe(recipe: SavedRecipe): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/recipes"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("recipes").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to recipe.title.trim().ifBlank { "Nutritious Indian Recipe" }.take(120),
                "cuisine" to recipe.cuisine.trim().ifBlank { "Indian" }.take(60),
                "mealType" to recipe.mealType.trim().ifBlank { "Meal" }.take(40),
                "prepMinutes" to recipe.prepMinutes.coerceIn(1L, 360L),
                "ingredients" to recipe.ingredients.map { it.trim() }.filter { it.isNotEmpty() }.take(40),
                "steps" to recipe.steps.map { it.trim() }.filter { it.isNotEmpty() }.take(30),
                "nutritionHighlight" to recipe.nutritionHighlight.trim().take(600),
                "language" to (if (recipe.language == "hi") "hi" else "en"),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteRecipe(recipeId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/recipes/$recipeId"
        return try {
            val uid = requireUserId()
            require(recipeId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("recipes").document(recipeId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- 7. AI CHAT MESSAGES ---
    fun observeChatMessages(): Flow<List<NutritionChatMessage>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/chatMessages"
        emitAll(
            db.collection("users").document(uid).collection("chatMessages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limit(60)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(NutritionChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun addChatMessage(role: String, content: String, language: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/chatMessages"
        return try {
            val uid = requireUserId()
            val safeRole = if (role == "assistant") "assistant" else "user"
            val safeContent = content.trim().take(4000)
            require(safeContent.isNotEmpty())
            val docRef = db.collection("users").document(uid).collection("chatMessages").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "role" to safeRole,
                    "content" to safeContent,
                    "language" to (if (language == "hi") "hi" else "en"),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearChatHistory(): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/chatMessages"
        return try {
            val uid = requireUserId()
            path = "users/$uid/chatMessages"
            val col = db.collection("users").document(uid).collection("chatMessages")
            val docs = col.get().await()
            val batch = db.batch()
            docs.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
