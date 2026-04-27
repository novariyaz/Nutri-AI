package com.build.nutriai.data.repository

import android.content.Context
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
        localFallback: () -> T,
        aiBlock: suspend (String) -> Resource<T>
    ): Resource<T> {
        val freeModels = listOf(
            "v1beta/models/gemini-1.5-flash:generateContent",
            "v1/models/gemini-1.5-flash:generateContent"
        )

        if (DecisionEngine.shouldUseAI(context)) {
            for (modelPath in freeModels) {
                val result = aiBlock(modelPath)
                if (result is Resource.Success) return result
                if (result is Resource.Error && result.message?.contains("429") == true) {
                    DecisionEngine.reportRateLimitHit()
                    break
                }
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

    suspend fun chatWithBot(message: String, state: NutritionState): Resource<String> {
        val offline = KnowledgeBase.getOfflineResponse(message, state)
        if (offline != null) return Resource.Success(offline.first)

        return withHybridLogic(localFallback = { "I'm learning more every day! Keep focusing on your goals. 💪" }) { path ->
            val request = GeminiRequest(contents = listOf(Content(parts = listOf(Part(text = message)))))
            try {
                val response = geminiApi.generateContent(path, apiKey, request)
                if (response.isSuccessful) Resource.Success(response.body()?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "")
                else Resource.Error("API Error: ${response.code()}")
            } catch (e: Exception) { Resource.Error("Connection error") }
        }
    }

    suspend fun generateInsights(profile: UserProfile, logs: List<DailyLog>): Resource<String> {
        val logsSummary = logs.takeLast(7).joinToString("\n") { log ->
            "Date: ${log.date}, Cals: ${log.caloriesConsumed}, P: ${log.proteinConsumed}g, W: ${log.waterIntakeMl}ml"
        }
        val prompt = "User Profile: $profile\nLogs:\n$logsSummary\nAnalyze and provide 3 specific health insights and a grocery list. Use Markdown."
        
        return withHybridLogic(localFallback = { "📊 Focus on consistency. Your average intake looks stable!" }) { path ->
            val request = GeminiRequest(contents = listOf(Content(parts = listOf(Part(text = prompt)))))
            try {
                val response = geminiApi.generateContent(path, apiKey, request)
                if (response.isSuccessful) Resource.Success(response.body()?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "")
                else Resource.Error("Error")
            } catch (e: Exception) { Resource.Error("Connection error") }
        }
    }

    suspend fun generatePlan(
        profile: UserProfile,
        type: String,
        duration: String = "1 week",
        foodType: String = "Mixed",
        budget: String = "Standard"
    ): Resource<String> {
        val prompt = if (type == "diet") {
            """
            Role: Expert Clinical Dietitian.
            Task: Generate a highly detailed and scientific $duration diet plan.
            User Profile:
            - Age/Gender: ${profile.age}y ${profile.gender}
            - Weight/Height: ${profile.weight}kg, ${profile.height}cm
            - Activity Level: ${profile.activityLevel}
            - Main Goal: ${profile.goal}
            - Dietary Preference: $foodType
            - Daily Budget: ₹$budget
            - Daily Targets: ${profile.dailyCalorieGoal} kcal, ${profile.proteinGoal}g Protein, ${profile.carbsGoal}g Carbs, ${profile.fatGoal}g Fats.

            Requirements:
            1. Provide a day-by-day meal plan for $duration.
            2. For each day, list Breakfast, Lunch, Dinner, and 2 Snacks.
            3. Include specific ingredients and estimated portion sizes (in grams or cups).
            4. Ensure the total daily calories and macros match the user's targets closely.
            5. Provide 3 specific nutritional tips for achieving the ${profile.goal} goal.
            6. Use clean Markdown formatting with bold headers and bullet points.
            """.trimIndent()
        } else {
            """
            Role: Certified Strength & Conditioning Specialist.
            Task: Generate an elite 6-day workout routine with 1 rest day.
            User Profile:
            - Goal: ${profile.goal}
            - Experience Level: ${profile.experienceLevel}
            - Weight/Height: ${profile.weight}kg, ${profile.height}cm
            - Commitment: ${profile.workoutDaysPerWeek} days per week.

            Requirements:
            1. Provide a complete weekly schedule.
            2. For each workout session, list:
               - Exercise Name
               - Exact Sets and Reps (or Rep range)
               - Recommended Rest intervals
               - RPE (Rate of Perceived Exertion) target for each lift.
            3. Include a specific dynamic warm-up and a static cool-down/stretching routine.
            4. Explain the 'Progressive Overload' strategy for this specific plan.
            5. Use clean Markdown formatting.
            """.trimIndent()
        }

        val local = if (type == "diet") {
            """
            🍎 **Local Balanced Diet Template** (Offline Mode)
            
            - **Breakfast**: Oats with milk and 1 banana OR 3 egg whites with whole grain toast.
            - **Lunch**: 150g grilled chicken/paneer, 1 bowl brown rice, and a large green salad.
            - **Snack 1**: A handful of almonds and 1 apple.
            - **Dinner**: 1 bowl lentils (dal), 2 rotis, and mixed stir-fry vegetables.
            - **Snack 2**: 1 scoop whey protein OR 1 cup curd/Greek yogurt.
            
            *Targets: Aim for ${profile.dailyCalorieGoal} kcal and ${profile.proteinGoal}g protein.*
            """.trimIndent()
        } else {
            LogicEngine.generateWorkout(profile.experienceLevel)
        }

        return withHybridLogic(localFallback = { local }) { path ->
            val request = GeminiRequest(contents = listOf(Content(parts = listOf(Part(text = prompt)))))
            try {
                val response = geminiApi.generateContent(path, apiKey, request)
                if (response.isSuccessful) Resource.Success(response.body()?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "")
                else Resource.Error("Error")
            } catch (e: Exception) { Resource.Error("Connection error") }
        }
    }

    suspend fun scanFood(base64Image: String, isBarcode: Boolean = false): Resource<String> {
        val prompt = "Identify the food or product in this image. Return JSON: {name, calories, protein, carbs, fat}"
        return withHybridLogic(localFallback = { "{\"name\": \"AI Busy\", \"calories\": 0, \"protein\": 0, \"carbs\": 0, \"fat\": 0}" }) { path ->
            val request = GeminiRequest(contents = listOf(Content(parts = listOf(Part(text = prompt), Part(inline_data = InlineData(mime_type = "image/jpeg", data = base64Image))))))
            try {
                val response = geminiApi.generateContent(path, apiKey, request)
                if (response.isSuccessful) Resource.Success(response.body()?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "")
                else Resource.Error("Error")
            } catch (e: Exception) { Resource.Error("Connection error") }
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
