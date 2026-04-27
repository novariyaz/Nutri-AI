package com.build.nutriai.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.build.nutriai.data.local.dao.UserDao
import com.build.nutriai.data.local.entity.DailyLog
import com.build.nutriai.data.local.entity.DailyTask
import com.build.nutriai.data.local.entity.UserProfile

@Database(entities = [UserProfile::class, DailyLog::class, DailyTask::class], version = 6, exportSchema = false)
abstract class NutriDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: NutriDatabase? = null

        fun getInstance(context: Context): NutriDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NutriDatabase::class.java,
                    "nutri-db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
