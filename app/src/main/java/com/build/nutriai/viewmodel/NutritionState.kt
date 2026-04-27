package com.build.nutriai.viewmodel

import com.build.nutriai.data.local.entity.DailyLog
import com.build.nutriai.data.local.entity.UserProfile

/**
 * Centralized state for the entire NutriAI system.
 * This ensures data flow is reactive across all screens.
 */
data class NutritionState(
    val intake: MacroStats = MacroStats(),
    val target: MacroStats = MacroStats(),
    val remaining: MacroStats = MacroStats(),
    val insights: List<String> = emptyList(),
    val score: Int = 0,
    val streak: Int = 0,
    val xp: Int = 0,
    val level: String = "Beginner",
    val isLoading: Boolean = false,
    val scoreCategory: String = "Poor" // Poor, Moderate, Good
)

data class MacroStats(
    val calories: Int = 0,
    val protein: Int = 0,
    val carbs: Int = 0,
    val fat: Int = 0
)

fun MacroMacroStats() = MacroStats()
