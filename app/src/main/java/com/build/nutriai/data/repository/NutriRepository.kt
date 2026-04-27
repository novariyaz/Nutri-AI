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
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

import com.build.nutriai.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class NutriRepository(
    private val userDao: UserDao,
    private val geminiApi: GeminiApiService,
    private val foodApi: FoodApiService,
    context: Context
) {
    private var apiKey: String = ""

    fun setApiKeys(primary: String, backup: String = "") {
        this.apiKey = primary
    }

    private suspend fun <T> callAi(modelPath: String, block: suspend (String) -> Resource<T>): Resource<T> {
        val result = block(modelPath)
        if (result is Resource.Error && result.message?.contains("429") == true) {
            return Resource.Error("Google Quota Reached: Please check if you hit the DAILY limit (1,500 requests) in AI Studio. Try again later.")
        }
        return result
    }

    // DIRECT CALL to the most stable free model to avoid wasting quota with "search" loops
    private val STABLE_MODEL_PATH = "v1/models/gemini-1.5-flash:generateContent"

    fun getUserProfile(): Flow<UserProfile?> = userDao.getUserProfile()
    
    suspend fun saveUserProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        userDao.saveUserProfile(profile)
    }

    fun getTodayLog(): Flow<DailyLog?> {
        val today = LocalDate.now().toString()
        return userDao.getDailyLog(today)
    }

    suspend fun saveDailyLog(log: DailyLog) = withContext(Dispatchers.IO) {
        userDao.saveDailyLog(log)
    }

    fun getRecentLogs(): Flow<List<DailyLog>> = userDao.getRecentLogs()

    suspend fun getLastLog(): DailyLog? = withContext(Dispatchers.IO) {
        userDao.getLastLog()
    }

    suspend fun addWater(date: String, amountMl: Int) = withContext(Dispatchers.IO) {
        userDao.addWater(date, amountMl)
    }

    fun getDailyTasks(): Flow<List<DailyTask>> {
        val today = LocalDate.now().toString()
        return userDao.getDailyTasks(today)
    }

    suspend fun saveDailyTask(task: DailyTask) = withContext(Dispatchers.IO) {
        userDao.saveDailyTask(task)
    }

    suspend fun updateTaskStatus(taskId: Int, isCompleted: Boolean) = withContext(Dispatchers.IO) {
        userDao.updateTaskStatus(taskId, isCompleted)
    }

    suspend fun generateDailyTasks(profile: UserProfile) = withContext(Dispatchers.IO) {
        val today = LocalDate.now().toString()
        userDao.deleteTasksForDate(today)
        
        val tasks = mutableListOf<DailyTask>()
        tasks.add(DailyTask(date = today, title = "Stay Hydrated", description = "Drink at least 2500ml of water", type = "WATER", targetValue = 2500))
        tasks.add(DailyTask(date = today, title = "Protein Goal", description = "Reach ${profile.proteinGoal}g of protein", type = "PROTEIN", targetValue = profile.proteinGoal))
        tasks.add(DailyTask(date = today, title = "Calorie Control", description = "Stay within ${profile.dailyCalorieGoal} kcal", type = "CALORIES", targetValue = profile.dailyCalorieGoal))
        
        if (profile.workoutDaysPerWeek > 0) {
            tasks.add(DailyTask(date = today, title = "Daily Workout", description = "Complete your scheduled workout", type = "WORKOUT"))
        }

        tasks.forEach { userDao.saveDailyTask(it) }
    }

    suspend fun chatWithBot(message: String): Resource<String> = withContext(Dispatchers.IO) {
        val systemPrompt = "You are NutriAI, a friendly and expert nutrition and fitness assistant. Provide helpful, accurate, and encouraging advice. Use emojis and Markdown formatting for clarity."
        val request = GeminiRequest(
            contents = listOf(Content(parts = listOf(Part(text = "$systemPrompt\n\nUser: $message"))))
        )
        try {
            val response = geminiApi.generateContent(STABLE_MODEL_PATH, apiKey, request)
            if (response.isSuccessful) {
                val text = response.body()?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (text != null) Resource.Success(text)
                else Resource.Error("AI response was empty.")
            } else {
                val errorBody = response.errorBody()?.string() ?: ""
                val msg = when(response.code()) {
                    429 -> "Rate limit reached! 🚦 If you've been testing a lot, you likely hit the DAILY limit (1,500 reqs). Check AI Studio dashboard."
                    404 -> "Model not found. Ensure Gemini 1.5 Flash is enabled."
                    else -> "AI Error (${response.code()}): $errorBody"
                }
                Resource.Error(msg)
            }
        } catch (e: Exception) {
            Resource.Error("Connection error: ${e.localizedMessage}")
        }
    }

    suspend fun scanFood(base64Image: String, isBarcode: Boolean = false): Resource<String> = withContext(Dispatchers.IO) {
        val prompt = if (isBarcode) {
            "Identify the product from this barcode. Return ONLY JSON object with keys: name, calories, protein, carbs, fat, fiber."
        } else {
            "Identify the food in this image. Return ONLY JSON object with keys: name, calories, protein, carbs, fat, fiber."
        }
        val request = GeminiRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(text = prompt),
                        Part(inline_data = InlineData(mime_type = "image/jpeg", data = base64Image))
                    )
                )
            )
        )
        try {
            val response = geminiApi.generateContent(STABLE_MODEL_PATH, apiKey, request)
            if (response.isSuccessful) {
                val text = response.body()?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (text != null) Resource.Success(text)
                else Resource.Error("Empty analysis")
            } else {
                Resource.Error("Error (${response.code()})")
            }
        } catch (e: Exception) {
            Resource.Error("Connection error")
        }
    }

    suspend fun generateInsights(profile: UserProfile, logs: List<DailyLog>): Resource<String> = withContext(Dispatchers.IO) {
        val logsSummary = logs.takeLast(7).joinToString("\n") { log ->
            "Date: ${log.date}, Calories: ${log.caloriesConsumed}, P: ${log.proteinConsumed}g, C: ${log.carbsConsumed}g, F: ${log.fatConsumed}g, Water: ${log.waterIntakeMl}ml"
        }
        
        val prompt = """
            You are an expert AI Health & Nutrition Coach. Analyze the user's data and provide high-quality, professional insights.
            Recent Logs: $logsSummary
            Target: ${profile.dailyCalorieGoal} kcal
            Goal: ${profile.goal}
            Provide concise Markdown insights.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt))))
        )
        try {
            val response = geminiApi.generateContent(STABLE_MODEL_PATH, apiKey, request)
            if (response.isSuccessful) {
                val text = response.body()?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (text != null) Resource.Success(text)
                else Resource.Error("No insights")
            } else {
                Resource.Error("Error (${response.code()})")
            }
        } catch (e: Exception) {
            Resource.Error("Connection error")
        }
    }

    suspend fun generatePlan(
        profile: UserProfile, 
        type: String,
        duration: String = "1 week",
        foodType: String = "Mixed",
        budget: String = "Standard"
    ): Resource<String> = withContext(Dispatchers.IO) {
        val prompt = if (type == "diet") {
            "Generate a $duration diet plan for a ${profile.weight}kg user with a goal of ${profile.goal}. Budget: $budget. Format: Markdown."
        } else {
            "Generate a $duration workout plan for a ${profile.goal} goal. Experience: ${profile.experienceLevel}. Format: Markdown."
        }

        val request = GeminiRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt))))
        )
        try {
            val response = geminiApi.generateContent(STABLE_MODEL_PATH, apiKey, request)
            if (response.isSuccessful) {
                val text = response.body()?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (text != null) Resource.Success(text)
                else Resource.Error("No plan generated")
            } else {
                Resource.Error("Error (${response.code()})")
            }
        } catch (e: Exception) {
            Resource.Error("Connection error")
        }
    }

    suspend fun getProductByBarcode(barcode: String): Resource<String> = withContext(Dispatchers.IO) {
        try {
            val response = foodApi.getProductByBarcode(barcode)
            if (response.isSuccessful && response.body()?.status == 1) {
                val product = response.body()?.product
                val json = JSONObject().apply {
                    put("name", product?.product_name ?: "Unknown Product")
                    put("calories", product?.nutriments?.energy_100g?.toInt() ?: 0)
                    put("protein", product?.nutriments?.proteins_100g?.toInt() ?: 0)
                    put("carbs", product?.nutriments?.carbohydrates_100g?.toInt() ?: 0)
                    put("fat", product?.nutriments?.fat_100g?.toInt() ?: 0)
                    put("fiber", product?.nutriments?.fiber_100g?.toInt() ?: 0)
                }
                Resource.Success(json.toString())
            } else {
                Resource.Error("Product not found in database")
            }
        } catch (e: Exception) {
            Resource.Error("Failed to connect to food database")
        }
    }
}
