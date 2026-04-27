package com.build.nutriai.util

import android.util.Log
import com.build.nutriai.viewmodel.NutritionState
import java.time.LocalTime

/**
 * Advanced Pseudo-RAG Knowledge Base (Production Grade).
 * Features: Scored retrieval, Context-aware injection, Tone system, and Explainability.
 */
object KnowledgeBase {

    private const val TAG = "KnowledgeBase"

    data class KnowledgeItem(
        val category: String,
        val keywords: List<String>,
        val responses: List<String>,
        val reason: String // Why this suggestion is made
    )

    private val knowledgeItems = listOf(
        KnowledgeItem(
            category = "protein",
            keywords = listOf("protein", "muscle", "repair", "recovery", "chicken", "eggs", "tofu", "whey", "paneer", "lentils", "build"),
            responses = listOf(
                "Protein is your body's building blocks. Aim for 1.6g-2.2g per kg.",
                "To build muscle effectively, don't miss your protein targets.",
                "Quality protein sources like eggs and lean meats are essential for recovery."
            ),
            reason = "Based on your goal to build muscle or maintain lean mass, protein is the most critical macro for tissue repair."
        ),
        KnowledgeItem(
            category = "calories",
            keywords = listOf("calories", "energy", "cals", "intake", "eating", "food", "tdee", "hungry", "starving"),
            responses = listOf(
                "Energy balance is the foundation of weight management. Your calories are your fuel.",
                "Tracking calories helps you understand exactly how much energy you're providing your body.",
                "Think of calories as your daily energy budget. Use it wisely!"
            ),
            reason = "Calorie tracking is the scientifically proven way to manage body weight by controlling energy balance."
        ),
        KnowledgeItem(
            category = "weight_loss",
            keywords = listOf("weight loss", "fat loss", "cut", "lose weight", "shredded", "lean", "obese", "fat"),
            responses = listOf(
                "Fat loss is a marathon, not a sprint. Consistency in a deficit is key.",
                "Focus on high-volume foods like leafy greens to keep hunger away during your cut.",
                "Cardio is great for health, but weight loss is primarily driven by your diet."
            ),
            reason = "You asked about weight loss. A sustainable calorie deficit of 300-500 kcal is the most reliable approach."
        ),
        KnowledgeItem(
            category = "workout",
            keywords = listOf("workout", "gym", "exercise", "training", "lift", "weights", "sets", "reps", "routine"),
            responses = listOf(
                "Progressive overload is the secret to getting stronger. Add weight or reps over time.",
                "Rest is when the growth happens. Ensure you're getting 7-9 hours of sleep.",
                "Don't ego lift. Form always comes before weight."
            ),
            reason = "Exercise signals your body to adapt. Consistent training paired with recovery drives physical transformation."
        ),
        KnowledgeItem(
            category = "consistency",
            keywords = listOf("consistency", "streak", "habit", "motivation", "every day", "regular", "lazy", "tired"),
            responses = listOf(
                "Motivation gets you started, but habit keeps you going.",
                "Your streak isn't just a number; it's proof of your dedication.",
                "One bad meal won't ruin your progress, just like one good meal won't make it. Stay consistent."
            ),
            reason = "Long-term results are a byproduct of daily habits. Your current streak is a leading indicator of success."
        )
    )

    fun getOfflineResponse(message: String, state: NutritionState): Pair<String, String>? {
        val tokens = preprocess(message)
        if (tokens.isEmpty()) return null

        Log.d(TAG, "Processing tokens: $tokens")

        val match = knowledgeItems
            .map { it to calculateScore(tokens, it) }
            .onEach { Log.d(TAG, "Category: ${it.first.category}, Score: ${it.second}") }
            .filter { it.second > 0 }
            .maxByOrNull { it.second }
            ?.first ?: return null

        val baseResponse = match.responses.random()
        val dynamicContext = getDynamicContext(match.category, state)
        val timeContext = getTimeContext()

        val finalResponse = "$timeContext $baseResponse $dynamicContext"
        return finalResponse to match.reason
    }

    private fun preprocess(query: String): List<String> {
        return query.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), "")
            .split(" ")
            .filter { it.isNotBlank() && it.length > 2 }
    }

    private fun calculateScore(tokens: List<String>, item: KnowledgeItem): Int {
        var score = 0
        for (token in tokens) {
            if (item.keywords.contains(token)) score += 20
            else if (item.keywords.any { it.contains(token) }) score += 5
        }
        return score
    }

    private fun getDynamicContext(category: String, state: NutritionState): String {
        return when (category) {
            "protein" -> {
                val pPercent = if (state.target.protein > 0) (state.intake.protein * 100 / state.target.protein) else 100
                if (pPercent < 70) {
                    "Currently, your protein is ${100 - pPercent}% below target. Try adding eggs or chicken to your next meal! 🍗"
                } else {
                    "Your protein intake is looking solid at $pPercent%. Keep it up! 💪"
                }
            }
            "calories" -> {
                val cPercent = if (state.target.calories > 0) (state.intake.calories * 100 / state.target.calories) else 100
                if (cPercent > 105) {
                    "You've exceeded your daily energy target. Switch to high-volume veggies for now. 🥗"
                } else {
                    "You have ${state.remaining.calories} kcal remaining. Plan a balanced meal! 🎯"
                }
            }
            "consistency" -> {
                if (state.streak > 5) "Your ${state.streak}-day streak puts you in the 'Elite' category. Don't let it break! 🔥"
                else "You're on a ${state.streak}-day streak. Every day counts! 🚀"
            }
            else -> ""
        }
    }

    private fun getTimeContext(): String {
        val hour = LocalTime.now().hour
        return when (hour) {
            in 5..10 -> "Good morning! ☀️"
            in 11..16 -> "Hope your day is going well! 🌤️"
            in 17..21 -> "Good evening! 🌙"
            else -> "Late night check-in! 🌌"
        }
    }
}
