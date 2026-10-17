package com.hostel.habo_minimalhabittracker.data.db

import androidx.room.*
import com.hostel.habo_minimalhabittracker.data.model.Achievement
import kotlinx.coroutines.flow.Flow

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements WHERE habitId = :habitId ORDER BY achievedAt DESC")
    fun getAchievementsForHabit(habitId: Long): Flow<List<Achievement>>

    @Query("SELECT * FROM achievements WHERE habitId = :habitId AND type = :type LIMIT 1")
    suspend fun getAchievement(habitId: Long, type: String): Achievement?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievement(achievement: Achievement)

    @Delete
    suspend fun deleteAchievement(achievement: Achievement)

    @Query("SELECT * FROM achievements ORDER BY achievedAt DESC LIMIT 50")
    fun getAllAchievements(): Flow<List<Achievement>>
}