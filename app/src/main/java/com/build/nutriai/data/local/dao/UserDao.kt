package com.build.nutriai.data.local.dao

import androidx.room.*
import com.build.nutriai.data.local.entity.DailyLog
import com.build.nutriai.data.local.entity.DailyTask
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

    @Query("UPDATE daily_logs SET waterIntakeMl = waterIntakeMl + :amount WHERE date = :date")
    suspend fun addWater(date: String, amount: Int)

    @Query("SELECT * FROM daily_tasks WHERE date = :date")
    fun getDailyTasks(date: String): Flow<List<DailyTask>>

    @Upsert
    suspend fun saveDailyTask(task: DailyTask)

    @Query("UPDATE daily_tasks SET isCompleted = :isCompleted WHERE id = :taskId")
    suspend fun updateTaskStatus(taskId: Int, isCompleted: Boolean)

    @Query("DELETE FROM daily_tasks WHERE date = :date")
    suspend fun deleteTasksForDate(date: String)
}
