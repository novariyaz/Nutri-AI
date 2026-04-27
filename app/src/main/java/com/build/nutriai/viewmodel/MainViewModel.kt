package com.build.nutriai.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.mutableStateListOf
import com.build.nutriai.BuildConfig
import com.build.nutriai.data.local.entity.DailyLog
import com.build.nutriai.data.local.entity.DailyTask
import com.build.nutriai.data.local.entity.UserProfile
import com.build.nutriai.data.repository.NutriRepository
import com.build.nutriai.util.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

class MainViewModel(private val repository: NutriRepository) : ViewModel() {

    private val TAG = "MainViewModel"

    private val _chatMessages = mutableStateListOf<ChatMessage>()
    val chatMessages: List<ChatMessage> = _chatMessages

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading

    private val _errorState = MutableStateFlow<String?>(null)
    val errorState: StateFlow<String?> = _errorState

    private val _nutritionState = MutableStateFlow(NutritionState())
    val nutritionState: StateFlow<NutritionState> = _nutritionState.asStateFlow()

    val dailyTasks: StateFlow<List<DailyTask>> = repository.getDailyTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _completedTask = MutableSharedFlow<DailyTask?>(replay = 0)
    val completedTask: SharedFlow<DailyTask?> = _completedTask

    private val _dietPlan = MutableStateFlow<Resource<String>?>(null)
    val dietPlan: StateFlow<Resource<String>?> = _dietPlan

    private val _workoutPlan = MutableStateFlow<Resource<String>?>(null)
    val workoutPlan: StateFlow<Resource<String>?> = _workoutPlan

    private val _insights = MutableStateFlow<Resource<String>?>(null)
    val insights: StateFlow<Resource<String>?> = _insights
    val todayLog: StateFlow<DailyLog> = repository.getTodayLog()
        .map { it ?: DailyLog(LocalDate.now().toString()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailyLog(LocalDate.now().toString()))

    val userProfile: StateFlow<UserProfile?> = repository.getUserProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _isLoggedIn = MutableStateFlow<Boolean?>(null)
    val isLoggedIn: StateFlow<Boolean?> = _isLoggedIn

    init {
        _chatMessages.add(ChatMessage("Welcome back! I've just updated your personalized health insights. Ready to hit your goals? 🎯", isBot = true))
        observeDataChanges()
    }

    private fun observeDataChanges() {
        combine(
            repository.getUserProfile(),
            repository.getTodayLog()
        ) { profile, log ->
            if (profile != null && log != null) {
                updateNutritionState(profile, log)
            }
        }.launchIn(viewModelScope)
    }

    private fun updateNutritionState(profile: UserProfile, log: DailyLog) {
        val score = InsightEngine.generateDailyScore(log, profile)
        val scoreCategory = when {
            score >= 80 -> "Good"
            score >= 50 -> "Moderate"
            else -> "Poor"
        }

        val xp = (log.caloriesConsumed / 10) + (log.waterIntakeMl / 100) + (profile.streak * 50)
        val level = when {
            xp > 5000 -> "Elite"
            xp > 1000 -> "Consistent"
            else -> "Beginner"
        }

        val remainingCals = (profile.dailyCalorieGoal - log.caloriesConsumed).coerceAtLeast(0)
        val remainingProtein = (profile.proteinGoal - log.proteinConsumed).coerceAtLeast(0)
        val remainingCarbs = (profile.carbsGoal - log.carbsConsumed).coerceAtLeast(0)
        val remainingFat = (profile.fatGoal - log.fatConsumed).coerceAtLeast(0)

        _nutritionState.update { 
            it.copy(
                intake = MacroStats(log.caloriesConsumed, log.proteinConsumed, log.carbsConsumed, log.fatConsumed),
                target = MacroStats(profile.dailyCalorieGoal, profile.proteinGoal, profile.carbsGoal, profile.fatGoal),
                remaining = MacroStats(remainingCals, remainingProtein, remainingCarbs, remainingFat),
                insights = InsightEngine.getInsights(log, profile),
                score = score,
                streak = profile.streak,
                xp = xp,
                level = level,
                scoreCategory = scoreCategory
            )
        }
    }

    fun sendMessage(message: String) {
        if (message.isBlank()) return
        _chatMessages.add(ChatMessage(message, isBot = false))
        _isChatLoading.value = true
        
        viewModelScope.launch {
            val delayTime = if (message.length > 20) 1200L else 700L
            delay(delayTime)
            
            val offlineResponse = KnowledgeBase.getOfflineResponse(message, nutritionState.value)
            
            if (offlineResponse != null) {
                _chatMessages.add(ChatMessage(offlineResponse.first, isBot = true, reason = offlineResponse.second))
                _isChatLoading.value = false
            } else {
                val response = repository.chatWithBot(message, nutritionState.value)
                _isChatLoading.value = false
                when (response) {
                    is Resource.Success -> {
                        _chatMessages.add(ChatMessage(response.data ?: "Processing...", isBot = true))
                    }
                    is Resource.Error -> {
                        _chatMessages.add(ChatMessage("Optimizing systems. Keep going! 💪", isBot = true))
                    }
                    else -> {}
                }
            }
        }
    }

    fun logMeal(calories: Int, protein: Int, carbs: Int, fat: Int) {
        viewModelScope.launch {
            try {
                val currentLog = repository.getTodayLog().first() ?: DailyLog(LocalDate.now().toString())
                val updatedLog = currentLog.copy(
                    caloriesConsumed = currentLog.caloriesConsumed + calories,
                    proteinConsumed = currentLog.proteinConsumed + protein,
                    carbsConsumed = currentLog.carbsConsumed + carbs,
                    fatConsumed = currentLog.fatConsumed + fat
                )
                repository.saveDailyLog(updatedLog)
            } catch (e: Exception) {
                _errorState.value = "Failed to update log"
            }
        }
    }

    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            repository.addWater(LocalDate.now().toString(), amountMl)
            delay(100)
            checkTaskCompletion()
        }
    }

    fun checkAndResetDailyLog() {
        viewModelScope.launch {
            val today = LocalDate.now().toString()
            val lastLog = repository.getLastLog()
            val profile = repository.getUserProfile().first() ?: return@launch

            if (lastLog == null || lastLog.date != today) {
                repository.saveDailyLog(DailyLog(today))
                repository.generateDailyTasks(profile)
                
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

    fun completeTask(task: DailyTask) {
        viewModelScope.launch {
            repository.updateTaskStatus(task.id, true)
            _completedTask.emit(task)
        }
    }

    private fun checkTaskCompletion() {
        viewModelScope.launch {
            val log = repository.getTodayLog().first() ?: return@launch
            val tasks = dailyTasks.value
            tasks.forEach { task ->
                if (!task.isCompleted) {
                    val isNowCompleted = when (task.type) {
                        "WATER" -> log.waterIntakeMl >= task.targetValue
                        "PROTEIN" -> log.proteinConsumed >= task.targetValue
                        "CALORIES" -> log.caloriesConsumed <= task.targetValue && log.caloriesConsumed > 0
                        else -> false
                    }
                    if (isNowCompleted) completeTask(task)
                }
            }
        }
    }

    fun clearCompletedTask() { viewModelScope.launch { _completedTask.emit(null) } }

    fun checkLoginStatus() {
        viewModelScope.launch {
            val profile = repository.getUserProfile().first()
            _isLoggedIn.value = profile != null
        }
    }

    fun login() {
        viewModelScope.launch {
            val existingProfile = repository.getUserProfile().first()
            if (existingProfile == null) repository.saveUserProfile(UserProfile(name = "Champion"))
            _isLoggedIn.value = true
        }
    }

    fun completeOnboarding(profile: UserProfile) {
        viewModelScope.launch {
            val calories = LogicEngine.calculateTDEE(profile)
            val (protein, carbs, fat) = LogicEngine.calculateMacros(calories, profile.weight)
            repository.saveUserProfile(profile.copy(
                dailyCalorieGoal = calories, proteinGoal = protein, carbsGoal = carbs, fatGoal = fat
            ))
        }
    }

    fun generateInsights() {
        val profile = userProfile.value ?: return
        viewModelScope.launch {
            _insights.value = Resource.Loading()
            val logs = repository.getRecentLogs().first()
            _insights.value = repository.generateInsights(profile, logs)
        }
    }

    fun generateDietPlan(duration: String = "1 Week", foodType: String = "Both", budget: String = "500") {
        val profile = userProfile.value ?: return
        viewModelScope.launch {
            _dietPlan.value = Resource.Loading()
            _dietPlan.value = repository.generatePlan(
                profile = profile,
                type = "diet",
                duration = duration,
                foodType = foodType,
                budget = budget
            )
        }
    }

    fun generateWorkoutPlan() {
        val profile = userProfile.value ?: return
        viewModelScope.launch {
            _workoutPlan.value = Resource.Loading()
            _workoutPlan.value = repository.generatePlan(
                profile = profile,
                type = "workout"
            )
        }
    }

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch { repository.saveUserProfile(profile) }
    }

    fun scanImage(base64Image: String, isBarcode: Boolean = false, onResult: (Resource<String>) -> Unit) {
        viewModelScope.launch { onResult(repository.scanFood(base64Image, isBarcode)) }
    }

    fun getProductByBarcode(barcode: String, onResult: (Resource<String>) -> Unit) {
        viewModelScope.launch { onResult(repository.getProductByBarcode(barcode)) }
    }

    fun clearError() { _errorState.value = null }
}

data class ChatMessage(
    val text: String, 
    val isBot: Boolean,
    val reason: String? = null // Explainability feature
)
