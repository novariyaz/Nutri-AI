package com.build.nutriai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.mutableStateListOf
import com.build.nutriai.BuildConfig
import com.build.nutriai.data.local.entity.DailyLog
import com.build.nutriai.data.local.entity.DailyTask
import com.build.nutriai.data.local.entity.UserProfile
import com.build.nutriai.data.repository.NutriRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

import com.build.nutriai.util.Resource

class MainViewModel(private val repository: NutriRepository) : ViewModel() {

    private val _chatMessages = mutableStateListOf<ChatMessage>()
    val chatMessages: List<ChatMessage> = _chatMessages

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading

    private val _errorState = MutableStateFlow<String?>(null)
    val errorState: StateFlow<String?> = _errorState

    val dailyTasks: StateFlow<List<DailyTask>> = repository.getDailyTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _completedTask = MutableSharedFlow<DailyTask?>(replay = 0)
    val completedTask: SharedFlow<DailyTask?> = _completedTask

    fun clearCompletedTask() {
        viewModelScope.launch {
            _completedTask.emit(null)
        }
    }

    init {
        _chatMessages.add(ChatMessage("Hello! I'm your AI nutrition & fitness assistant. Ask me anything about diet, workouts, or health! 💪", isBot = true))
    }

    val userProfile: StateFlow<UserProfile?> = repository.getUserProfile()
        .onEach { profile ->
            if (profile != null) {
                repository.setApiKeys(
                    primary = BuildConfig.API_KEY,
                    backup = profile.backupApiKey
                )
            }
        }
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

    private fun shouldUseAI(task: String): Boolean {
        // In a real app, this could check for subscription status or API quota
        return BuildConfig.API_KEY.isNotBlank()
    }

    fun calculateNutritionGoals(profile: UserProfile): UserProfile {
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

        val tdee = (bmr * activityMultiplier).toInt()
        
        val adjustedCalories = when (profile.goal.lowercase()) {
            "weight loss" -> tdee - 400
            "weight gain" -> tdee + 400
            else -> tdee
        }

        val proteinGoal = (profile.weight * 2.0).toInt()
        val fatGoal = (adjustedCalories * 0.25 / 9).toInt()
        val remainingCalories = adjustedCalories - (proteinGoal * 4) - (fatGoal * 9)
        val carbsGoal = remainingCalories / 4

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
                repository.saveDailyLog(DailyLog(today))
                repository.generateDailyTasks(profile)
                
                val yesterday = LocalDate.now().minusDays(1).toString()
                val newStreak = if (lastLog?.date == yesterday) {
                    if (lastLog.caloriesConsumed > 0) profile.streak + 1 else profile.streak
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
            try {
                val currentLog = todayLog.value
                val updatedLog = currentLog.copy(
                    caloriesConsumed = currentLog.caloriesConsumed + calories,
                    proteinConsumed = currentLog.proteinConsumed + protein,
                    carbsConsumed = currentLog.carbsConsumed + carbs,
                    fatConsumed = currentLog.fatConsumed + fat
                )
                repository.saveDailyLog(updatedLog)
            } catch (e: Exception) {
                _errorState.value = "Failed to log meal: ${e.localizedMessage}"
            }
        }
    }

    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            repository.addWater(todayLog.value.date, amountMl)
            // Small delay to ensure DB update is reflected in todayLog flow
            kotlinx.coroutines.delay(100)
            checkTaskCompletion()
        }
    }

    fun completeTask(task: DailyTask) {
        viewModelScope.launch {
            repository.updateTaskStatus(task.id, true)
            _completedTask.emit(task)
            checkAllTasksCompleted()
        }
    }

    private fun checkAllTasksCompleted() {
        viewModelScope.launch {
            val tasks = dailyTasks.value
            if (tasks.isNotEmpty() && tasks.all { it.isCompleted || it.type == "WORKOUT" }) { // Workout might be manual
                val profile = userProfile.value ?: return@launch
                repository.saveUserProfile(profile.copy(streak = profile.streak + 1))
            }
        }
    }

    private fun checkTaskCompletion() {
        viewModelScope.launch {
            val log = todayLog.value
            val tasks = dailyTasks.value
            val profile = userProfile.value ?: return@launch

            tasks.forEach { task ->
                if (!task.isCompleted) {
                    val isNowCompleted = when (task.type) {
                        "WATER" -> log.waterIntakeMl >= task.targetValue
                        "PROTEIN" -> log.proteinConsumed >= task.targetValue
                        "CALORIES" -> log.caloriesConsumed <= task.targetValue && log.caloriesConsumed > 0
                        else -> false
                    }
                    if (isNowCompleted) {
                        completeTask(task)
                    }
                }
            }
        }
    }

    private val _dietPlan = MutableStateFlow<Resource<String>?>(null)
    val dietPlan: StateFlow<Resource<String>?> = _dietPlan

    private val _workoutPlan = MutableStateFlow<Resource<String>?>(null)
    val workoutPlan: StateFlow<Resource<String>?> = _workoutPlan

    private val _insights = MutableStateFlow<Resource<String>?>(null)
    val insights: StateFlow<Resource<String>?> = _insights

    fun generateInsights() {
        val profile = userProfile.value ?: return
        viewModelScope.launch {
            _insights.value = Resource.Loading()
            val logs = recentLogs.value
            val response = repository.generateInsights(profile, logs)
            _insights.value = response
        }
    }

    fun generateDietPlan(duration: String = "1 Week", foodType: String = "Both", budget: String = "500") {
        val profile = userProfile.value ?: return
        
        viewModelScope.launch {
            _dietPlan.value = Resource.Loading()
            val response = repository.generatePlan(
                profile = profile,
                type = "diet",
                duration = duration,
                foodType = foodType,
                budget = budget
            )
            _dietPlan.value = response
        }
    }

    fun generateWorkoutPlan() {
        val profile = userProfile.value ?: return
        viewModelScope.launch {
            _workoutPlan.value = Resource.Loading()
            val response = repository.generatePlan(
                profile = profile,
                type = "workout",
                duration = "1 Week"
            )
            _workoutPlan.value = response
        }
    }

    fun clearDietPlan() {
        _dietPlan.value = null
    }

    fun clearWorkoutPlan() {
        _workoutPlan.value = null
    }

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            try {
                repository.saveUserProfile(profile)
            } catch (e: Exception) {
                _errorState.value = "Failed to update profile"
            }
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
            val response = repository.chatWithBot(message)
            _isChatLoading.value = false
            when (response) {
                is Resource.Success -> {
                    _chatMessages.add(ChatMessage(response.data ?: "No response", isBot = true))
                }
                is Resource.Error -> {
                    _chatMessages.add(ChatMessage("Error: ${response.message}", isBot = true))
                }
                else -> {}
            }
        }
    }

    fun scanImage(base64Image: String, isBarcode: Boolean = false, onResult: (Resource<String>) -> Unit) {
        viewModelScope.launch {
            val response = repository.scanFood(base64Image, isBarcode)
            onResult(response)
        }
    }

    fun getProductByBarcode(barcode: String, onResult: (Resource<String>) -> Unit) {
        viewModelScope.launch {
            onResult(Resource.Loading())
            val response = repository.getProductByBarcode(barcode)
            onResult(response)
        }
    }

    fun clearError() {
        _errorState.value = null
    }
}

data class ChatMessage(val text: String, val isBot: Boolean)
