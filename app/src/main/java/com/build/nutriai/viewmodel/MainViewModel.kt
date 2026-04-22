package com.build.nutriai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.mutableStateListOf
import com.build.nutriai.BuildConfig
import com.build.nutriai.data.local.entity.DailyLog
import com.build.nutriai.data.local.entity.UserProfile
import com.build.nutriai.data.repository.NutriRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

class MainViewModel(private val repository: NutriRepository) : ViewModel() {

    private val _chatMessages = mutableStateListOf<ChatMessage>()
    val chatMessages: List<ChatMessage> = _chatMessages

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading

    init {
        _chatMessages.add(ChatMessage("Hello! I'm your AI nutrition & fitness assistant. Ask me anything about diet, workouts, or health! 💪", isBot = true))
    }

    val userProfile: StateFlow<UserProfile?> = repository.getUserProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _isLoggedIn = MutableStateFlow<Boolean?>(null)
    val isLoggedIn: StateFlow<Boolean?> = _isLoggedIn

    fun checkLoginStatus() {
        viewModelScope.launch {
            val profile = repository.getUserProfile().first()
            _isLoggedIn.value = profile != null
        }
    }

    fun login() {
        viewModelScope.launch {
            val existingProfile = repository.getUserProfile().first()
            if (existingProfile == null) {
                repository.saveUserProfile(UserProfile(name = "Guest User"))
            }
            _isLoggedIn.value = true
        }
    }

    fun completeOnboarding(profile: UserProfile) {
        viewModelScope.launch {
            val calculatedProfile = calculateNutritionGoals(profile)
            repository.saveUserProfile(calculatedProfile)
        }
    }

    private fun calculateNutritionGoals(profile: UserProfile): UserProfile {
        // Mifflin-St Jeor Equation
        val bmr = if (profile.gender.lowercase() == "male") {
            (10 * profile.weight) + (6.25 * profile.height) - (5 * profile.age) + 5
        } else {
            (10 * profile.weight) + (6.25 * profile.height) - (5 * profile.age) - 161
        }

        val activityMultiplier = when (profile.activityLevel.lowercase()) {
            "sedentary" -> 1.2
            "light" -> 1.375
            "moderate" -> 1.55
            "active" -> 1.725
            "very active" -> 1.9
            else -> 1.2
        }

        val tdee = (bmr * activityMultiplier).toInt()
        
        val adjustedCalories = when (profile.goal.lowercase()) {
            "weight loss" -> tdee - 500
            "weight gain" -> tdee + 500
            else -> tdee
        }

        // Standard macro split: 30% Protein, 40% Carbs, 30% Fat
        val proteinGoal = (adjustedCalories * 0.3 / 4).toInt()
        val carbsGoal = (adjustedCalories * 0.4 / 4).toInt()
        val fatGoal = (adjustedCalories * 0.3 / 9).toInt()

        return profile.copy(
            dailyCalorieGoal = adjustedCalories,
            proteinGoal = proteinGoal,
            carbsGoal = carbsGoal,
            fatGoal = fatGoal
        )
    }

    val todayLog: StateFlow<DailyLog> = repository.getTodayLog()
        .map { it ?: DailyLog(LocalDate.now().toString()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailyLog(LocalDate.now().toString()))

    val recentLogs: StateFlow<List<DailyLog>> = repository.getRecentLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun checkAndResetDailyLog() {
        viewModelScope.launch {
            val today = LocalDate.now().toString()
            val lastLog = repository.getLastLog()
            val profile = repository.getUserProfile().first() ?: return@launch

            if (lastLog == null || lastLog.date != today) {
                // New Day Reset
                repository.saveDailyLog(DailyLog(today))
                
                // Streak Logic
                val yesterday = LocalDate.now().minusDays(1).toString()
                val newStreak = if (lastLog?.date == yesterday && lastLog.caloriesConsumed > 0) {
                    profile.streak + 1
                } else if (lastLog?.date == today) {
                    profile.streak
                } else {
                    0
                }
                repository.saveUserProfile(profile.copy(streak = newStreak, lastLogDate = today))
            }
        }
    }

    fun logMeal(calories: Int, protein: Int, carbs: Int, fat: Int) {
        viewModelScope.launch {
            val currentLog = todayLog.value
            val updatedLog = currentLog.copy(
                caloriesConsumed = currentLog.caloriesConsumed + calories,
                proteinConsumed = currentLog.proteinConsumed + protein,
                carbsConsumed = currentLog.carbsConsumed + carbs,
                fatConsumed = currentLog.fatConsumed + fat
            )
            repository.saveDailyLog(updatedLog)
        }
    }

    private val _dietPlan = MutableStateFlow<String?>(null)
    val dietPlan: StateFlow<String?> = _dietPlan

    private val _workoutPlan = MutableStateFlow<String?>(null)
    val workoutPlan: StateFlow<String?> = _workoutPlan

    fun generateDietPlan() {
        viewModelScope.launch {
            val profile = userProfile.value ?: return@launch
            val response = repository.generatePlan(BuildConfig.API_KEY, profile, "diet")
            _dietPlan.value = response
        }
    }

    fun generateWorkoutPlan() {
        viewModelScope.launch {
            val profile = userProfile.value ?: return@launch
            val response = repository.generatePlan(BuildConfig.API_KEY, profile, "workout")
            _workoutPlan.value = response
        }
    }

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.saveUserProfile(profile)
        }
    }

    fun updateDailyLog(log: DailyLog) {
        viewModelScope.launch {
            repository.saveDailyLog(log)
        }
    }

    fun sendMessage(message: String) {
        if (message.isBlank()) return
        
        _chatMessages.add(ChatMessage(message, isBot = false))
        _isChatLoading.value = true
        
        viewModelScope.launch {
            val response = repository.chatWithBot(BuildConfig.API_KEY, message)
            _isChatLoading.value = false
            _chatMessages.add(ChatMessage(response ?: "Sorry, I couldn't process that. Please try again.", isBot = true))
        }
    }

    fun scanImage(base64Image: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val response = repository.scanFood(BuildConfig.API_KEY, base64Image)
            onResult(response ?: "Could not analyze image.")
        }
    }
}

data class ChatMessage(val text: String, val isBot: Boolean)
