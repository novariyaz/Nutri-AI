package com.build.nutriai.util

import android.util.Log
import com.build.nutriai.data.local.entity.DailyLog
import com.build.nutriai.data.local.entity.UserProfile

/**
 * Advanced rule-based insight engine.
 * Generates contextual health feedback without AI.
 */
object InsightEngine {

    fun generateDailyScore(log: DailyLog, profile: UserProfile): Int {
        return try {
            if (profile.dailyCalorieGoal <= 0) return 0
            val consumed = log.caloriesConsumed.toFloat()
            val goal = profile.dailyCalorieGoal.toFloat()
            
            // Percentage of goal reached
            val percentage = (consumed / goal) * 100
            
            when {
                percentage > 115f -> (100 - (percentage - 115)).toInt().coerceIn(0, 100)
                percentage < 30f -> percentage.toInt().coerceIn(0, 100)
                else -> 100
            }
        } catch (e: Exception) {
            Log.e("InsightEngine", "Error generating score", e)
            0
        }
    }

    fun getInsights(log: DailyLog, profile: UserProfile): List<String> {
        val insights = mutableListOf<String>()
        try {
            val goal = profile.dailyCalorieGoal
            if (goal > 0) {
                val calPercent = (log.caloriesConsumed * 100 / goal)
                when {
                    calPercent < 40 -> insights.add("Energy alert: You've only hit $calPercent% of your target. Your body needs fuel! ⚡")
                    calPercent in 85..110 -> insights.add("Perfect balance! You're hitting your calorie target zone with precision. 🎯")
                    calPercent > 115 -> insights.add("Energy surplus: You're at $calPercent% of your goal. Focus on fiber-rich veggies now. 🥗")
                }
            }

            if (profile.proteinGoal > 0) {
                val pPercent = (log.proteinConsumed * 100 / profile.proteinGoal)
                if (pPercent < 65) {
                    insights.add("Protein Gap: You're ${100 - pPercent}% below your recovery target. Add egg whites or chicken! 🥚")
                } else if (pPercent >= 90) {
                    insights.add("Muscle Fuel: Excellent protein intake! Your recovery is well-supported. 💪")
                }
            }

            if (log.waterIntakeMl < 1500) {
                insights.add("Hydration alert: Drink 2 more glasses of water to maintain metabolic speed. 💧")
            } else if (log.waterIntakeMl >= 2500) {
                insights.add("Hydration Master: Your water intake is optimal for digestion and skin health. ✨")
            }
            
        } catch (e: Exception) {
            Log.e("InsightEngine", "Error generating insights", e)
        }
        return insights
    }
}
