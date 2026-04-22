package com.build.nutriai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "Guest",
    val age: Int = 0,
    val gender: String = "Other",
    val height: Float = 0f,
    val weight: Float = 0f,
    val targetWeight: Float = 0f,
    val goal: String = "Maintain",
    val activityLevel: String = "Sedentary",
    val dietaryPreference: String = "None",
    val workoutDaysPerWeek: Int = 0,
    val dailyCalorieGoal: Int = 2000,
    val proteinGoal: Int = 150,
    val carbsGoal: Int = 250,
    val fatGoal: Int = 70,
    val fiberGoal: Int = 25,
    val streak: Int = 0,
    val lastLogDate: String = ""
)
