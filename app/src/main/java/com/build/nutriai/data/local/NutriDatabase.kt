package com.build.nutriai.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.build.nutriai.data.local.dao.UserDao
import com.build.nutriai.data.local.entity.DailyLog
import com.build.nutriai.data.local.entity.UserProfile

@Database(entities = [UserProfile::class, DailyLog::class], version = 1, exportSchema = false)
abstract class NutriDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
}
