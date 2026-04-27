package com.build.nutriai.util

import com.build.nutriai.data.local.entity.DailyLog
import com.build.nutriai.data.local.entity.UserProfile

/**
 * Advanced rule-based insight engine.
 * Generates contextual health feedback without AI.
 */
object InsightEngine {

    fun generateDailyScore(log: DailyLog, profile: UserProfile): Int {
        if (profile.dailyCalorieGoal == 0) return 0
        val calRatio = log.caloriesConsumed.toFloat() / profile.dailyCalorieGoal
        // Score is highest when close to 100% of goal
        return when {
            calRatio > 1.1f -> (100 - ((calRatio - 1.1f) * 100)).toInt().coerceAtLeast(0)
            calRatio < 0.5f -> (calRatio * 100).toInt()
            else -> 100
        }
    }

    fun getInsights(log: DailyLog, profile: UserProfile): List<String> {
        val insights = mutableListOf<String>()
        
        // 1. Calorie Logic
        val calPercent = if (profile.dailyCalorieGoal > 0) (log.caloriesConsumed * 100 / profile.dailyCalorieGoal) else 0
        when {
            calPercent < 50 -> insights.add("Low energy intake. Your body needs fuel to function! ⚡")
            calPercent in 80..110 -> insights.add("Perfect calorie balance! You're hitting your target zone. 🎯")
            calPercent > 120 -> insights.add("You've exceeded your calorie target. Try lighter meals for the rest of the day. 🥗")
        }

        // 2. Protein Logic
        val proteinPercent = if (profile.proteinGoal > 0) (log.proteinConsumed * 100 / profile.proteinGoal) else 0
        if (proteinPercent < 70) {
            insights.add("Protein is 30%+ low. Muscle recovery needs protein! Add eggs, chicken, or lentils. 🥚")
        }

        // 3. Hydration Logic
        if (log.waterIntakeMl < 1500) {
            insights.add("Dehydration alert! Drink 2 more glasses of water to boost metabolism. 💧")
        } else if (log.waterIntakeMl >= 2500) {
            insights.add("Hydration master! Your water intake is optimal. ✨")
        }

        // 4. Macro Balance
        if (log.fatConsumed > profile.fatGoal * 1.5) {
            insights.add("High fat day detected. Consider switching to complex carbs for energy tomorrow. 🥑")
        }

        return insights
    }
}
