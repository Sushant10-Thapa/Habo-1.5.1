package com.hostel.habo_minimalhabittracker.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.hostel.habo_minimalhabittracker.data.model.HabitRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitRecordDao {
    @Query("SELECT * FROM habit_records WHERE habitId = :habitId ORDER BY date DESC")
    fun getRecordsForHabit(habitId: Long): Flow<List<HabitRecord>>

    @Query("SELECT * FROM habit_records WHERE date = :date")
    fun getRecordsForDate(date: String): Flow<List<HabitRecord>>

    @Query("SELECT * FROM habit_records WHERE habitId = :habitId AND date = :date LIMIT 1")
    suspend fun getRecord(habitId: Long, date: String): HabitRecord?

    @Query("SELECT * FROM habit_records WHERE habitId = :habitId AND date >= :startDate AND date <= :endDate ORDER BY date ASC")
    fun getRecordsInRange(habitId: Long, startDate: String, endDate: String): Flow<List<HabitRecord>>

    @Query("SELECT * FROM habit_records WHERE date >= :startDate AND date <= :endDate")
    fun getAllRecordsInRange(startDate: String, endDate: String): Flow<List<HabitRecord>>

    @Query("SELECT COUNT(*) FROM habit_records WHERE habitId = :habitId AND completed = 1")
    suspend fun getTotalCompletions(habitId: Long): Int

    @Query("SELECT DISTINCT date FROM habit_records WHERE habitId = :habitId AND completed = 1 ORDER BY date DESC")
    suspend fun getCompletedDates(habitId: Long): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: HabitRecord)

    @Update
    suspend fun updateRecord(record: HabitRecord)

    @Delete
    suspend fun deleteRecord(record: HabitRecord)

    @Query("DELETE FROM habit_records WHERE habitId = :habitId AND date = :date")
    suspend fun deleteRecordByDate(habitId: Long, date: String)

    @Query("SELECT * FROM habit_records WHERE habitId = :habitId AND completed = 1 ORDER BY date DESC LIMIT :limit")
    suspend fun getLastNCompletions(habitId: Long, limit: Int): List<HabitRecord>

    @Query("SELECT * FROM habit_records WHERE habitId IN (:habitIds) AND date >= :startDate AND date <= :endDate AND completed = 0")
    fun getIncompleteRecords(habitIds: List<Long>, startDate: String, endDate: String): Flow<List<HabitRecord>>
}
