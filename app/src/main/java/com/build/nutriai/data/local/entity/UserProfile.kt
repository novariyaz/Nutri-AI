package com.build.nutriai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val age: Int = 0,
    val gender: String = "",
    val height: Float = 0f,
    val weight: Float = 0f,
    val targetWeight: Float = 0f,
    val goal: String = "",
    val activityLevel: String = "",
    val dietaryPreference: String = "",
    val workoutDaysPerWeek: Int = 0,
    val experienceLevel: String = "Beginner",
    val dailyCalorieGoal: Int = 2000,
    val proteinGoal: Int = 150,
    val carbsGoal: Int = 250,
    val fatGoal: Int = 70,
    val fiberGoal: Int = 25,
    val streak: Int = 0,
    val lastLogDate: String = "",
    val notificationMode: String = "balanced", // "gentle", "balanced", "aggressive"
    val backupApiKey: String = ""
)
