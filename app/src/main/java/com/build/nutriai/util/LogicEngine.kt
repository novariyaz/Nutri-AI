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
     * Offline Workout Generator based on Experience Level - Optimized for 6 days + 1 rest
     */
    fun generateWorkout(experience: String): String {
        return when (experience.lowercase()) {
            "beginner" -> """
                🏋️ **6-Day PPL (Push/Pull/Legs) - Beginner Edition**
                
                **Day 1 & 4: Push (Chest, Shoulders, Triceps)**
                - Bench Press: 3 x 10
                - Overhead Press: 3 x 12
                - Tricep Extensions: 3 x 15
                
                **Day 2 & 5: Pull (Back, Biceps)**
                - Lat Pulldowns: 3 x 10
                - Seated Rows: 3 x 10
                - Bicep Curls: 3 x 12
                
                **Day 3 & 6: Legs**
                - Squats: 3 x 10
                - Leg Press: 3 x 12
                - Calf Raises: 3 x 15
                
                **Day 7: Rest & Recovery** 🧘
                
                *Note: Rest 60s. Progress by 1 rep each session.*
            """.trimIndent()
            
            "intermediate" -> """
                🔥 **6-Day PPL (Push/Pull/Legs) - Intermediate**
                
                **Day 1 & 4: Push (Heavy / Hypertrophy)**
                - Incline DB Press: 4 x 8-10
                - Lateral Raises: 4 x 15
                - Skullcrushers: 3 x 12
                
                **Day 2 & 5: Pull (Width / Thickness)**
                - Pull Ups: 3 x Max
                - Barbell Rows: 4 x 8
                - Face Pulls: 3 x 15
                
                **Day 3 & 6: Legs (Quad / Posterior)**
                - Squats: 4 x 6-8
                - Romanian Deadlift: 4 x 10
                - Leg Curls: 3 x 12
                
                **Day 7: Rest & Recovery** 🛌
                
                *Focus on Progressive Overload.*
            """.trimIndent()
            
            else -> """
                💪 **6-Day Arnold Split - Elite**
                
                **Day 1 & 4:** Chest & Back
                **Day 2 & 5:** Shoulders & Arms
                **Day 3 & 6:** Legs
                **Day 7:** Total Rest 🧘
                
                *High Volume, High Intensity. 2-0-2 Tempo.*
            """.trimIndent()
        }
    }
}
