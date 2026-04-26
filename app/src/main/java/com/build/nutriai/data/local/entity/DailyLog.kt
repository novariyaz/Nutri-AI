package com.build.nutriai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_logs")
data class DailyLog(
    @PrimaryKey val date: String, // Format: YYYY-MM-DD
    val caloriesConsumed: Int = 0,
    val caloriesBurned: Int = 0,
    val proteinConsumed: Int = 0,
    val carbsConsumed: Int = 0,
    val fatConsumed: Int = 0,
    val fiberConsumed: Int = 0,
    val waterIntakeMl: Int = 0
)
