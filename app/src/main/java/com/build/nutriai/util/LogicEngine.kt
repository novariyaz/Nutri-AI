package com.build.nutriai.util

import com.build.nutriai.data.local.entity.UserProfile
import kotlin.math.roundToInt

/**
 * Pure logic engine for offline fitness calculations.
 * No AI required.
 */
object LogicEngine {

    /**
     * Mifflin-St Jeor Equation
     */
    fun calculateTDEE(profile: UserProfile): Int {
        val bmr = if (profile.gender.equals("male", ignoreCase = true)) {
            (10 * profile.weight) + (6.25 * profile.height) - (5 * profile.age) + 5
        } else {
            (10 * profile.weight) + (6.25 * profile.height) - (5 * profile.age) - 161
        }

        val activityMultiplier = when (profile.activityLevel.lowercase()) {
            "sedentary" -> 1.2
            "lightly active" -> 1.375
            "moderately active" -> 1.55
            "very active" -> 1.725
            "extra active" -> 1.9
            else -> 1.2
        }

        val maintenanceCalories = bmr * activityMultiplier
        
        return when (profile.goal.lowercase()) {
            "weight loss", "cut" -> (maintenanceCalories - 400).roundToInt()
            "weight gain", "bulk" -> (maintenanceCalories + 400).roundToInt()
            else -> maintenanceCalories.roundToInt()
        }
    }

    fun calculateMacros(calories: Int, weight: Float): Triple<Int, Int, Int> {
        // Protein = 2g per kg
        val protein = (weight * 2.0).roundToInt()
        // Fats = 25% of calories
        val fat = (calories * 0.25 / 9).roundToInt()
        // Carbs = Remaining
        val proteinCalories = protein * 4
        val fatCalories = fat * 9
        val carbs = ((calories - proteinCalories - fatCalories) / 4).coerceAtLeast(0)
        
        return Triple(protein, carbs, fat)
    }

    /**
     * Offline Workout Generator based on Experience Level
     */
    fun generateWorkout(experience: String): String {
        return when (experience.lowercase()) {
            "beginner" -> """
                🏋️ **PPL Routine (Push/Pull/Legs)**
                
                **Day 1: Push (Chest, Shoulders, Triceps)**
                - Bench Press: 3 x 8-12
                - Overhead Press: 3 x 10
                - Tricep Pushdowns: 3 x 12
                
                **Day 2: Pull (Back, Biceps)**
                - Lat Pulldowns: 3 x 10
                - Seated Rows: 3 x 10
                - Bicep Curls: 3 x 12
                
                **Day 3: Legs**
                - Squats: 3 x 10
                - Leg Press: 3 x 12
                - Calf Raises: 3 x 15
                
                *Note: Rest 60-90s between sets. Add 2.5kg each week.*
            """.trimIndent()
            
            "intermediate" -> """
                🔥 **Upper/Lower Split**
                
                **Upper A:**
                - Incline Bench: 4 x 8
                - Pull Ups: 3 x Max
                - Lateral Raises: 3 x 15
                
                **Lower A:**
                - Squats: 4 x 6-8
                - Romanian Deadlift: 3 x 10
                - Leg Extensions: 3 x 12
                
                *Focus on Progressive Overload.*
            """.trimIndent()
            
            else -> """
                💪 **Bro Split (High Volume)**
                
                **Mon:** Chest & Triceps
                **Tue:** Back & Biceps
                **Wed:** Legs
                **Thu:** Shoulders
                **Fri:** Arms/Core
                
                *Heavy compound movements followed by isolation.*
            """.trimIndent()
        }
    }
}
