package com.build.nutriai.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.build.nutriai.data.local.dao.UserDao
import com.build.nutriai.data.local.entity.DailyLog
import com.build.nutriai.data.local.entity.DailyTask
import com.build.nutriai.data.local.entity.UserProfile
import com.build.nutriai.data.remote.FoodApiService
import com.build.nutriai.data.remote.GeminiApiService
import com.build.nutriai.data.remote.model.*
import com.build.nutriai.util.*
import com.build.nutriai.viewmodel.NutritionState
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class NutriRepository(
    private val userDao: UserDao,
    private val geminiApi: GeminiApiService,
    private val foodApi: FoodApiService,
    private val context: Context
) {
    private var apiKey: String = ""

    fun setApiKeys(primary: String, backup: String = "") {
        this.apiKey = primary
    }

    private suspend fun <T> withHybridLogic(
        modelPath: String = "v1beta/models/gemini-1.5-flash:generateContent",
        localFallback: () -> T,
        aiBlock: suspend (String) -> Resource<T>
    ): Resource<T> {
        if (DecisionEngine.shouldUseAI(context)) {
            val result = aiBlock(modelPath)
            if (result is Resource.Success) return result
            if (result is Resource.Error && result.message?.contains("429") == true) {
                DecisionEngine.reportRateLimitHit()
            }
        }
        return Resource.Success(localFallback())
    }

    fun getUserProfile(): Flow<UserProfile?> = userDao.getUserProfile()
    suspend fun saveUserProfile(profile: UserProfile) = withContext(Dispatchers.IO) { userDao.saveUserProfile(profile) }
    fun getTodayLog(): Flow<DailyLog?> = userDao.getDailyLog(LocalDate.now().toString())
    suspend fun saveDailyLog(log: DailyLog) = withContext(Dispatchers.IO) { userDao.saveDailyLog(log) }
    fun getRecentLogs(): Flow<List<DailyLog>> = userDao.getRecentLogs()
    suspend fun getLastLog(): DailyLog? = withContext(Dispatchers.IO) { userDao.getLastLog() }
    suspend fun addWater(date: String, amountMl: Int) = withContext(Dispatchers.IO) { userDao.addWater(date, amountMl) }
    fun getDailyTasks(): Flow<List<DailyTask>> = userDao.getDailyTasks(LocalDate.now().toString())
    suspend fun saveDailyTask(task: DailyTask) = withContext(Dispatchers.IO) { userDao.saveDailyTask(task) }
    suspend fun updateTaskStatus(taskId: Int, isCompleted: Boolean) = withContext(Dispatchers.IO) { userDao.updateTaskStatus(taskId, isCompleted) }

    suspend fun generateDailyTasks(profile: UserProfile) = withContext(Dispatchers.IO) {
        val today = LocalDate.now().toString()
        userDao.deleteTasksForDate(today)
        val tasks = mutableListOf(
            DailyTask(date = today, title = "Stay Hydrated", description = "Drink at least 2500ml", type = "WATER", targetValue = 2500),
            DailyTask(date = today, title = "Protein Goal", description = "Reach ${profile.proteinGoal}g protein", type = "PROTEIN", targetValue = profile.proteinGoal),
            DailyTask(date = today, title = "Calorie Goal", description = "Stay within ${profile.dailyCalorieGoal} kcal", type = "CALORIES", targetValue = profile.dailyCalorieGoal)
        )
        tasks.forEach { userDao.saveDailyTask(it) }
    }

    /**
     * Hybrid Chat: Checks KnowledgeBase (Offline RAG) first, then Gemini
     */
    suspend fun chatWithBot(message: String, state: NutritionState): Resource<String> {
        // 1. Check Local Knowledge Base (Advanced Pseudo-RAG)
        val offline = KnowledgeBase.getOfflineResponse(message, state)
        if (offline != null) return Resource.Success(offline.first) // Just return the message text for generic calls

        // 2. Fallback to AI
        return withHybridLogic(localFallback = { "I'm currently working offline, but remember: consistency is the secret ingredient to any transformation! 💪" }) { path ->
            val request = GeminiRequest(contents = listOf(Content(parts = listOf(Part(text = message)))))
            val response = geminiApi.generateContent(path, apiKey, request)
            if (response.isSuccessful) Resource.Success(response.body()?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "")
            else Resource.Error("AI Error")
        }
    }

    suspend fun generateInsights(profile: UserProfile, logs: List<DailyLog>): Resource<String> {
        val logsSummary = logs.takeLast(7).joinToString("\n") { log ->
            "Date: ${log.date}, Calories: ${log.caloriesConsumed}, P: ${log.proteinConsumed}g, C: ${log.carbsConsumed}g, F: ${log.fatConsumed}g, Water: ${log.waterIntakeMl}ml"
        }
        
        val prompt = """
            You are a world-class Health & Nutrition Analyst. Provide a deep, actionable analysis of the user's data.
            
            USER PROFILE:
            - Goal: ${profile.goal}
            - Metrics: ${profile.age}y, ${profile.gender}, ${profile.weight}kg, ${profile.height}cm
            - Activity Level: ${profile.activityLevel}
            - Targets: ${profile.dailyCalorieGoal} kcal (P:${profile.proteinGoal}g, C:${profile.carbsGoal}g, F:${profile.fatGoal}g)
            
            RECENT LOGS (Last 7 Days):
            $logsSummary
            
            REQUIRED FORMAT (Markdown):
            # Nutrient Analysis
            - [Detailed feedback on macro/micro balance based on goals]
            - [Specific warnings or optimizations for energy levels]
            
            # Smart Grocery List
            - [List 5-7 specific food items the user should buy this week to fix their nutrient gaps]
            
            Keep the tone professional, motivating, and highly specific to their ${profile.goal} goal.
        """.trimIndent()

        val local = "📊 Your average intake is solid. Keep hitting those targets! 💪"
        return withHybridLogic(localFallback = { local }) { path ->
            val request = GeminiRequest(contents = listOf(Content(parts = listOf(Part(text = prompt)))))
            val response = geminiApi.generateContent(path, apiKey, request)
            if (response.isSuccessful) Resource.Success(response.body()?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "")
            else Resource.Error("Error")
        }
    }

    suspend fun generatePlan(
        profile: UserProfile,
        type: String,
        duration: String = "1 Week",
        foodType: String = "Both",
        budget: String = "500"
    ): Resource<String> {
        val prompt = if (type == "diet") {
            """
            You are a Professional Clinical Dietitian. Generate a highly specific, scientific $duration diet plan.
            
            USER CONTEXT:
            - Goal: ${profile.goal}
            - Preferences: $foodType
            - Daily Budget: ₹$budget
            - Stats: ${profile.age}y, ${profile.weight}kg, ${profile.height}cm
            - Targets: ${profile.dailyCalorieGoal} kcal, ${profile.proteinGoal}g Protein
            
            PLAN REQUIREMENTS:
            1. Provide a detailed day-by-day breakdown for $duration.
            2. Include exact portion sizes in grams/cups.
            3. Ensure meals are within the ₹$budget daily budget.
            4. Explain the scientific reason for these specific food choices for a ${profile.goal} goal.
            5. Use Markdown formatting with bold headers and bullet points.
            """.trimIndent()
        } else {
            """
            You are a Certified Strength & Conditioning Specialist. Generate the best possible workout routine.
            
            USER PROFILE:
            - Goal: ${profile.goal}
            - Experience: ${profile.experienceLevel}
            - Commitment: ${profile.workoutDaysPerWeek} days/week
            - Weight/Height: ${profile.weight}kg, ${profile.height}cm
            
            PLAN REQUIREMENTS (Markdown):
            - Complete weekly schedule.
            - Exercise name, exact Sets, Reps, and RPE (Intensity).
            - Specific Rest periods.
            - Warm-up and mobility routine.
            - Progressive Overload strategy specific to their ${profile.experienceLevel} level.
            """.trimIndent()
        }

        val local = if (type == "diet") {
            "Focus on ${profile.proteinGoal}g protein. Plan: Eggs/Chicken for protein, Rice/Oats for carbs, Veggies for fiber. Keep total calories near ${profile.dailyCalorieGoal}."
        } else {
            LogicEngine.generateWorkout(profile.experienceLevel)
        }

        return withHybridLogic(localFallback = { local }) { path ->
            val request = GeminiRequest(contents = listOf(Content(parts = listOf(Part(text = prompt)))))
            val response = geminiApi.generateContent(path, apiKey, request)
            if (response.isSuccessful) Resource.Success(response.body()?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "")
            else Resource.Error("Error")
        }
    }

    suspend fun scanFood(base64Image: String, isBarcode: Boolean = false): Resource<String> {
        return withHybridLogic(localFallback = { "{\"name\": \"Manual Search Required\", \"calories\": 0, \"protein\": 0, \"carbs\": 0, \"fat\": 0}" }) { path ->
            val prompt = "Identify food in image. JSON format only."
            val request = GeminiRequest(contents = listOf(Content(parts = listOf(Part(text = prompt), Part(inline_data = InlineData(mime_type = "image/jpeg", data = base64Image))))))
            val response = geminiApi.generateContent(path, apiKey, request)
            if (response.isSuccessful) Resource.Success(response.body()?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "")
            else Resource.Error("Error")
        }
    }

    suspend fun getProductByBarcode(barcode: String): Resource<String> = withContext(Dispatchers.IO) {
        try {
            val response = foodApi.getProductByBarcode(barcode)
            if (response.isSuccessful && response.body()?.status == 1) {
                val p = response.body()?.product
                Resource.Success(JSONObject().apply { put("name", p?.product_name); put("calories", p?.nutriments?.energy_100g?.toInt()); put("protein", p?.nutriments?.proteins_100g?.toInt()) }.toString())
            } else Resource.Error("Not found")
        } catch (e: Exception) { Resource.Error("Offline") }
    }
}
