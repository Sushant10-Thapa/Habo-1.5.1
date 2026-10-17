package com.hostel.habo_minimalhabittracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hostel.habo_minimalhabittracker.data.model.Habit
import com.hostel.habo_minimalhabittracker.data.model.HabitOutcome
import com.hostel.habo_minimalhabittracker.data.repository.HabitRepository
import com.hostel.habo_minimalhabittracker.domain.HabitSchedule
import com.hostel.habo_minimalhabittracker.domain.habitScore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class HabitStats(
    val habit: Habit,
    val currentStreak: Int,
    val longestStreak: Int,
    val totalCompletions: Int,
    val completionRate30Days: Float,
    val completedDates: Set<String>,
    val successCount: Int = 0,
    val failureCount: Int = 0,
    val skippedCount: Int = 0,
    val skippedDates: Set<String> = emptySet(),
    val habitScore: Int = 0,
    val last7Days: List<Boolean> = emptyList()
)

data class StatsUiState(
    val habitStats: List<HabitStats> = emptyList(),
    val overallCompletionRate: Float = 0f,
    val overallScore: Int = 0,
    val totalHabits: Int = 0,
    val totalCheckIns: Int = 0,
    val successCount: Int = 0,
    val failureCount: Int = 0,
    val skippedCount: Int = 0,
    val weeklyTrend: List<Float> = List(7) { 0f },
    val isLoading: Boolean = true,
    val mostMissedDay: String = "",
    val bestStreakHabit: String = "",
    val bestStreak: Int = 0,
    val rankStreakHabit: String = "",
    val rankStreak: Int = 0
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val repository: HabitRepository,
    private val userPreferences: com.hostel.habo_minimalhabittracker.data.preferences.UserPreferences
) : ViewModel() {
    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    init { loadStats() }

    private fun loadStats() {
        viewModelScope.launch {
            repository.getAllActiveHabits().collectLatest { habits ->
                val stats = habits.map { computeStats(it) }
                val leader = stats.maxByOrNull { it.currentStreak }
                val best = stats.maxByOrNull { it.longestStreak }
                _uiState.update {
                    it.copy(
                        habitStats = stats.sortedByDescending { row -> row.habitScore },
                        overallCompletionRate = stats.map { row -> row.completionRate30Days }.averageOrZero(),
                        overallScore = stats.map { row -> row.habitScore }.averageOrZeroInt(),
                        totalHabits = habits.size,
                        totalCheckIns = stats.sumOf { row -> row.totalCompletions },
                        successCount = stats.sumOf { row -> row.successCount },
                        failureCount = stats.sumOf { row -> row.failureCount },
                        skippedCount = stats.sumOf { row -> row.skippedCount },
                        weeklyTrend = computeWeeklyTrend(habits, stats),
                        isLoading = false,
                        mostMissedDay = computeMostMissedDay(habits, stats),
                        bestStreakHabit = best?.habit?.name.orEmpty(),
                        bestStreak = best?.longestStreak ?: 0,
                        rankStreakHabit = leader?.habit?.name.orEmpty(),
                        rankStreak = leader?.currentStreak ?: 0
                    )
                }
            }
        }
    }

    private suspend fun computeStats(habit: Habit): HabitStats {
        val today = LocalDate.now()
        val created = Instant.ofEpochMilli(habit.createdAt).atZone(ZoneId.systemDefault()).toLocalDate()
        val start = maxOf(created, today.minusDays(29))
        val scheduled = HabitSchedule.scheduledDatesBetween(habit, start, today)
        val records = repository.getRecordsInRange(habit.id, start.toString(), today.toString()).first().associateBy { it.date }
        val successDates = records.values.filter { HabitOutcome.from(it.outcome, it.completed) == HabitOutcome.SUCCESS }.map { it.date }.toSet()
        val success = scheduled.count { it.toString() in successDates }
        val skippedDates = records.values.filter { HabitOutcome.from(it.outcome, it.completed) == HabitOutcome.SKIPPED }.map { it.date }.toSet()
        val skipped = scheduled.count { it.toString() in skippedDates }
        val failure = scheduled.filter { it.isBefore(today) }.count { date ->
            val outcome = records[date.toString()]?.let { HabitOutcome.from(it.outcome, it.completed) }
            outcome !in setOf(HabitOutcome.SUCCESS, HabitOutcome.SKIPPED)
        }
        val rate = if (scheduled.isEmpty()) 0f else success.toFloat() / scheduled.size
        val freezes = userPreferences.freezeCount.first()
        val current = repository.calculateStreak(habit.id, freezes)
        return HabitStats(
            habit = habit,
            currentStreak = current,
            longestStreak = repository.calculateLongestStreak(habit.id),
            totalCompletions = repository.getTotalCompletions(habit.id),
            completionRate30Days = rate,
            completedDates = successDates,
            successCount = success,
            failureCount = failure,
            skippedCount = skipped,
            skippedDates = skippedDates,
            habitScore = habitScore(success, failure, skipped, current, rate),
            last7Days = (6 downTo 0).map { offset ->
                val date = today.minusDays(offset.toLong())
                !HabitSchedule.isScheduled(habit, date) || date.toString() in successDates
            }
        )
    }

    private fun computeWeeklyTrend(habits: List<Habit>, stats: List<HabitStats>): List<Float> {
        val today = LocalDate.now()
        return (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val due = habits.filter { HabitSchedule.isScheduled(it, date) }
            if (due.isEmpty()) 0f else due.count { habit -> stats.firstOrNull { it.habit.id == habit.id }?.completedDates?.contains(date.toString()) == true }.toFloat() / due.size
        }
    }

    private fun computeMostMissedDay(habits: List<Habit>, stats: List<HabitStats>): String {
        val today = LocalDate.now()
        val missed = mutableMapOf<Int, Int>()
        habits.forEach { habit ->
            val habitStats = stats.firstOrNull { it.habit.id == habit.id }
            val completed = habitStats?.completedDates.orEmpty()
            val skipped = habitStats?.skippedDates.orEmpty()
            val created = Instant.ofEpochMilli(habit.createdAt).atZone(ZoneId.systemDefault()).toLocalDate()
            HabitSchedule.scheduledDatesBetween(habit, maxOf(created, today.minusDays(29)), today.minusDays(1)).forEach { date ->
                if (date.toString() !in completed && date.toString() !in skipped) missed[date.dayOfWeek.value] = missed.getOrDefault(date.dayOfWeek.value, 0) + 1
            }
        }
        return when (missed.maxByOrNull { it.value }?.key) {
            1 -> "Monday"; 2 -> "Tuesday"; 3 -> "Wednesday"; 4 -> "Thursday"; 5 -> "Friday"; 6 -> "Saturday"; 7 -> "Sunday"; else -> "None yet"
        }
    }

    private fun List<Float>.averageOrZero(): Float = if (isEmpty()) 0f else average().toFloat()
    private fun List<Int>.averageOrZeroInt(): Int = if (isEmpty()) 0 else average().toInt()
}
