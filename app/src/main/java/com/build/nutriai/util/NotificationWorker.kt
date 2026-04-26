package com.build.nutriai.util

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.build.nutriai.data.local.NutriDatabase
import com.build.nutriai.data.local.entity.DailyTask
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalTime

class NotificationWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val database = NutriDatabase.getInstance(applicationContext)
        val userDao = database.userDao()
        val userProfile = userDao.getUserProfile().first() ?: return Result.success()
        val today = LocalDate.now().toString()
        
        var tasks = userDao.getDailyTasks(today).first()
        if (tasks.isEmpty()) {
            // Generate basic tasks if missing
            val newTasks = listOf(
                DailyTask(date = today, title = "Stay Hydrated", description = "Drink at least 2500ml of water", type = "WATER", targetValue = 2500),
                DailyTask(date = today, title = "Protein Goal", description = "Reach ${userProfile.proteinGoal}g of protein", type = "PROTEIN", targetValue = userProfile.proteinGoal),
                DailyTask(date = today, title = "Calorie Control", description = "Stay within ${userProfile.dailyCalorieGoal} kcal", type = "CALORIES", targetValue = userProfile.dailyCalorieGoal)
            )
            newTasks.forEach { userDao.saveDailyTask(it) }
            tasks = newTasks
        }
        
        val allCompleted = tasks.all { it.isCompleted }
        val currentHour = LocalTime.now().hour

        when {
            // Morning: 5-6 AM
            currentHour in 5..6 -> {
                val message = NotificationHelper.getMorningMessage()
                NotificationHelper.showNotification(applicationContext, "Good Morning! ☀️", message)
            }
            
            // Evening: Last 5 hours (assuming day ends at midnight, so 19:00 to 23:59)
            currentHour in 19..23 && !allCompleted -> {
                val hoursLeft = 24 - currentHour
                val level = NotificationHelper.getAggressionLevel(hoursLeft)
                val message = NotificationHelper.getRandomMessage(level, userProfile.notificationMode)
                
                val title = when (level) {
                    0 -> "Friendly Reminder ✨"
                    1 -> "Checking In... 🤔"
                    2 -> "Don't Forget! 😬"
                    else -> "FINAL WARNING 👹"
                }
                
                NotificationHelper.showNotification(applicationContext, title, message)
            }
        }

        return Result.success()
    }
}
