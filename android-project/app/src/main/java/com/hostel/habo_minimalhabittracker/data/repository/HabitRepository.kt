package com.hostel.habo_minimalhabittracker.data.repository

import com.hostel.habo_minimalhabittracker.data.db.AchievementDao
import com.hostel.habo_minimalhabittracker.data.db.HabitDao
import com.hostel.habo_minimalhabittracker.data.db.HabitRecordDao
import com.hostel.habo_minimalhabittracker.data.model.Achievement
import com.hostel.habo_minimalhabittracker.data.model.AchievementType
import com.hostel.habo_minimalhabittracker.data.model.Habit
import com.hostel.habo_minimalhabittracker.data.model.HabitOutcome
import com.hostel.habo_minimalhabittracker.data.model.HabitRecord
import com.hostel.habo_minimalhabittracker.domain.HabitSchedule
import com.hostel.habo_minimalhabittracker.domain.CheckInEditPolicy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class HabitRepository(
    private val habitDao: HabitDao,
    private val recordDao: HabitRecordDao,
    private val achievementDao: AchievementDao,
    private val todayProvider: () -> LocalDate = { LocalDate.now() }
) {
    fun getAllActiveHabits(): Flow<List<Habit>> = habitDao.getAllActiveHabits()
    fun getAllHabits(): Flow<List<Habit>> = habitDao.getAllHabits()
    fun getArchivedHabits(): Flow<List<Habit>> = habitDao.getArchivedHabits()
    suspend fun getHabitById(id: Long): Habit? = habitDao.getHabitById(id)
    suspend fun insertHabit(habit: Habit): Long = habitDao.insertHabit(habit)
    suspend fun updateHabit(habit: Habit) = habitDao.updateHabit(habit)
    suspend fun deleteHabit(habit: Habit) = habitDao.deleteHabit(habit)
    suspend fun setArchived(id: Long, archived: Boolean) = habitDao.setArchived(id, archived)

    fun getRecordsForHabit(habitId: Long): Flow<List<HabitRecord>> = recordDao.getRecordsForHabit(habitId)
    fun getRecordsForDate(date: String): Flow<List<HabitRecord>> = recordDao.getRecordsForDate(date)
    fun getAllRecordsInRange(startDate: String, endDate: String): Flow<List<HabitRecord>> =
        recordDao.getAllRecordsInRange(startDate, endDate)
    fun getRecordsInRange(habitId: Long, startDate: String, endDate: String): Flow<List<HabitRecord>> =
        recordDao.getRecordsInRange(habitId, startDate, endDate)
    suspend fun getRecord(habitId: Long, date: String): HabitRecord? = recordDao.getRecord(habitId, date)
    suspend fun insertRecord(record: HabitRecord) {
        requireEditable(record.date)
        recordDao.insertRecord(record)
    }
    suspend fun updateRecord(record: HabitRecord) {
        requireEditable(record.date)
        recordDao.updateRecord(record)
    }
    suspend fun deleteRecordByDate(habitId: Long, date: String) {
        requireEditable(date)
        recordDao.deleteRecordByDate(habitId, date)
    }

    private fun requireEditable(date: String) = CheckInEditPolicy.requireEditable(date, todayProvider())
    suspend fun getCompletedDates(habitId: Long): List<String> = recordDao.getCompletedDates(habitId)
    suspend fun getTotalCompletions(habitId: Long): Int = recordDao.getTotalCompletions(habitId)

    fun getAchievementsForHabit(habitId: Long): Flow<List<Achievement>> = achievementDao.getAchievementsForHabit(habitId)
    fun getAllAchievements(): Flow<List<Achievement>> = achievementDao.getAllAchievements()
    suspend fun getAchievement(habitId: Long, type: String): Achievement? = achievementDao.getAchievement(habitId, type)
    suspend fun insertAchievement(achievement: Achievement) = achievementDao.insertAchievement(achievement)

    suspend fun setHabitOutcome(habitId: Long, date: String, outcome: HabitOutcome) {
        requireEditable(date)
        val habit = habitDao.getHabitById(habitId) ?: return
        val existing = recordDao.getRecord(habitId, date)
        val success = outcome == HabitOutcome.SUCCESS
        val record = (existing ?: HabitRecord(habitId = habitId, date = date)).copy(
            completed = success,
            count = if (success) maxOf(existing?.count ?: 0, habit.targetCount.coerceAtLeast(1)) else existing?.count ?: 0,
            outcome = outcome.name,
            completedAt = System.currentTimeMillis()
        )
        requireEditable(record.date)
        recordDao.insertRecord(record)
    }

    suspend fun toggleHabitCompletion(habitId: Long, date: String): Boolean {
        requireEditable(date)
        val existing = recordDao.getRecord(habitId, date)
        val nowSuccess = HabitOutcome.from(existing?.outcome, existing?.completed == true) != HabitOutcome.SUCCESS
        setHabitOutcome(habitId, date, if (nowSuccess) HabitOutcome.SUCCESS else HabitOutcome.PENDING)
        return nowSuccess
    }

    suspend fun incrementHabitCount(habitId: Long, date: String, target: Int): Int =
        adjustHabitCount(habitId, date, target, 1)

    suspend fun adjustHabitCount(habitId: Long, date: String, target: Int, delta: Int): Int {
        requireEditable(date)
        val existing = recordDao.getRecord(habitId, date)
        val newCount = ((existing?.count ?: 0) + delta).coerceAtLeast(0)
        setHabitCount(habitId, date, target, newCount)
        return newCount
    }

    suspend fun setHabitCount(habitId: Long, date: String, target: Int, count: Int) {
        requireEditable(date)
        val safeTarget = target.coerceAtLeast(1)
        val safeCount = count.coerceAtLeast(0)
        val existing = recordDao.getRecord(habitId, date)
        val success = safeCount >= safeTarget
        val record = (existing ?: HabitRecord(habitId = habitId, date = date)).copy(
            completed = success,
            count = safeCount,
            outcome = if (success) HabitOutcome.SUCCESS.name else HabitOutcome.PENDING.name,
            completedAt = if (success) System.currentTimeMillis() else existing?.completedAt ?: System.currentTimeMillis()
        )
        requireEditable(record.date)
        recordDao.insertRecord(record)
    }

    suspend fun setTimerProgress(habitId: Long, date: String, elapsedSeconds: Int) {
        requireEditable(date)
        val existing = recordDao.getRecord(habitId, date)
        val record = (existing ?: HabitRecord(habitId = habitId, date = date)).copy(
            elapsedSeconds = elapsedSeconds.coerceAtLeast(0),
            count = (elapsedSeconds.coerceAtLeast(0) / 60),
            outcome = existing?.outcome ?: HabitOutcome.PENDING.name
        )
        requireEditable(record.date)
        recordDao.insertRecord(record)
    }

    suspend fun completeTimer(habitId: Long, date: String, elapsedSeconds: Int) {
        requireEditable(date)
        val habit = habitDao.getHabitById(habitId) ?: return
        val existing = recordDao.getRecord(habitId, date)
        val record = (existing ?: HabitRecord(habitId = habitId, date = date)).copy(
            completed = true,
            count = habit.targetMinutes.coerceAtLeast(1),
            outcome = HabitOutcome.SUCCESS.name,
            elapsedSeconds = elapsedSeconds.coerceAtLeast(habit.targetMinutes.coerceAtLeast(1) * 60),
            completedAt = System.currentTimeMillis()
        )
        requireEditable(record.date)
        recordDao.insertRecord(record)
    }

    suspend fun checkAndAwardAchievements(habitId: Long) {
        val streak = calculateStreak(habitId)
        AchievementType.entries.forEach { type ->
            if (streak >= type.threshold && achievementDao.getAchievement(habitId, type.name) == null) {
                achievementDao.insertAchievement(
                    Achievement(habitId = habitId, type = type.name, streakThreshold = type.threshold, badgeEmoji = type.emoji)
                )
            }
        }
    }

    suspend fun getIncompleteRecordsInRange(habitIds: List<Long>, startDate: String, endDate: String): List<HabitRecord> =
        recordDao.getIncompleteRecords(habitIds, startDate, endDate).first()

    suspend fun getMissedDaysCount(habitIds: List<Long>, daysAgo: Int = 30): Map<Int, Int> {
        val now = LocalDate.now()
        val records = recordDao.getAllRecordsInRange(now.minusDays(daysAgo.toLong()).toString(), now.toString()).first()
        return records.filter { HabitOutcome.from(it.outcome, it.completed) == HabitOutcome.FAILED }
            .groupingBy { LocalDate.parse(it.date).dayOfWeek.value }.eachCount()
    }

    suspend fun getBestStreakHabit(habitIds: List<Long>): Pair<String, Int>? {
        var bestName = ""
        var best = 0
        for (habitId in habitIds) {
            val habit = habitDao.getHabitById(habitId) ?: continue
            val streak = calculateLongestStreak(habitId)
            if (streak > best) { best = streak; bestName = habit.name }
        }
        return if (best > 0) bestName to best else null
    }

    /**
     * Current streak of consecutive successful scheduled days.
     *
     * [freezeAllowance] lets up to that many *unmarked* scheduled days bridge the
     * streak without extending it (the app's "streak freeze" feature). An explicit
     * FAILED outcome always breaks the streak — freezes forgive forgetting, not
     * acknowledged failure.
     */
    suspend fun calculateStreak(habitId: Long, freezeAllowance: Int = 0): Int {
        val habit = habitDao.getHabitById(habitId) ?: return 0
        val records = recordDao.getRecordsForHabit(habitId).first().associateBy { LocalDate.parse(it.date) }
        return com.hostel.habo_minimalhabittracker.domain.StreakCalculator.currentStreak(
            outcomes = records.mapValues { HabitOutcome.from(it.value.outcome, it.value.completed) },
            isScheduled = { HabitSchedule.isScheduled(habit, it) },
            previousScheduled = { HabitSchedule.previousScheduledDate(habit, it) },
            today = LocalDate.now(),
            freezeAllowance = freezeAllowance,
        )
    }

    suspend fun calculateLongestStreak(habitId: Long): Int {
        val habit = habitDao.getHabitById(habitId) ?: return 0
        val records = recordDao.getRecordsForHabit(habitId).first()
        if (records.isEmpty()) return 0
        val byDate = records.associateBy { LocalDate.parse(it.date) }
        val first = byDate.keys.minOrNull() ?: return 0
        val scheduled = HabitSchedule.scheduledDatesBetween(habit, first, LocalDate.now())
        var current = 0
        var longest = 0
        scheduled.forEach { date ->
            when (byDate[date]?.let { HabitOutcome.from(it.outcome, it.completed) }) {
                HabitOutcome.SUCCESS -> { current++; longest = maxOf(longest, current) }
                HabitOutcome.SKIPPED -> Unit
                else -> current = 0
            }
        }
        return longest
    }
}
