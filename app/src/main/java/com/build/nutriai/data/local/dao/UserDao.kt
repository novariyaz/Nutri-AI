package com.build.nutriai.data.local.dao

import androidx.room.*
import com.build.nutriai.data.local.entity.DailyLog
import com.build.nutriai.data.local.entity.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Upsert
    suspend fun saveUserProfile(profile: UserProfile)

    @Query("SELECT * FROM daily_logs WHERE date = :date")
    fun getDailyLog(date: String): Flow<DailyLog?>

    @Upsert
    suspend fun saveDailyLog(log: DailyLog)

    @Query("SELECT * FROM daily_logs ORDER BY date DESC LIMIT 10")
    fun getRecentLogs(): Flow<List<DailyLog>>

    @Query("SELECT * FROM daily_logs ORDER BY date DESC LIMIT 1")
    suspend fun getLastLog(): DailyLog?
}
