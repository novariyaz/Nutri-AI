package com.build.nutriai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_tasks")
data class DailyTask(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val title: String,
    val description: String,
    val type: String, // "WATER", "CALORIES", "WORKOUT", "PROTEIN", "OTHER"
    val isCompleted: Boolean = false,
    val targetValue: Int = 0,
    val currentValue: Int = 0
)
