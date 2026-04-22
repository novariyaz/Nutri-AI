package com.build.nutriai.data.repository

import com.build.nutriai.data.local.dao.UserDao
import com.build.nutriai.data.local.entity.DailyLog
import com.build.nutriai.data.local.entity.UserProfile
import com.build.nutriai.data.remote.GeminiApiService
import com.build.nutriai.data.remote.model.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.util.Base64

class NutriRepository(
    private val userDao: UserDao,
    private val geminiApi: GeminiApiService
) {
    fun getUserProfile(): Flow<UserProfile?> = userDao.getUserProfile()
    
    suspend fun saveUserProfile(profile: UserProfile) = userDao.saveUserProfile(profile)

    fun getTodayLog(): Flow<DailyLog?> {
        val today = LocalDate.now().toString()
        return userDao.getDailyLog(today)
    }

    suspend fun saveDailyLog(log: DailyLog) = userDao.saveDailyLog(log)

    fun getRecentLogs(): Flow<List<DailyLog>> = userDao.getRecentLogs()

    suspend fun getLastLog(): DailyLog? = userDao.getLastLog()

    suspend fun chatWithBot(apiKey: String, message: String): String? {
        val request = GeminiRequest(
            contents = listOf(Content(parts = listOf(Part(text = message))))
        )
        return try {
            val response = geminiApi.generateContent(apiKey, request)
            if (response.isSuccessful) {
                response.body()?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            } else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun scanFood(apiKey: String, base64Image: String): String? {
        val prompt = "Identify the food in this image. Return ONLY a JSON object with keys: name, calories, protein, carbs, fat, fiber. Use numbers for values."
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
        return try {
            val response = geminiApi.generateContent(apiKey, request)
            if (response.isSuccessful) {
                response.body()?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            } else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun generatePlan(apiKey: String, profile: UserProfile, type: String): String? {
        val prompt = if (type == "diet") {
            "Generate a 1-week healthy diet plan for a ${profile.age} year old ${profile.gender} weighing ${profile.weight}kg with a goal of ${profile.goal}. Dietary preference: ${profile.dietaryPreference}. Provide daily meals with calorie estimates."
        } else {
            "Generate a weekly workout routine for a ${profile.goal} goal, working out ${profile.workoutDaysPerWeek} days per week. Include exercises, sets, and reps."
        }

        val request = GeminiRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt))))
        )
        return try {
            val response = geminiApi.generateContent(apiKey, request)
            if (response.isSuccessful) {
                response.body()?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            } else null
        } catch (e: Exception) {
            null
        }
    }
}
