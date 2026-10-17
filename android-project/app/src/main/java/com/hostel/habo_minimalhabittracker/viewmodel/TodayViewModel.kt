package com.hostel.habo_minimalhabittracker.viewmodel

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hostel.habo_minimalhabittracker.data.model.Achievement
import com.hostel.habo_minimalhabittracker.data.model.Habit
import com.hostel.habo_minimalhabittracker.data.model.HabitOutcome
import com.hostel.habo_minimalhabittracker.data.model.HabitRecord
import com.hostel.habo_minimalhabittracker.data.model.HabitTrackingType
import com.hostel.habo_minimalhabittracker.data.preferences.UserPreferences
import com.hostel.habo_minimalhabittracker.data.repository.HabitRepository
import com.hostel.habo_minimalhabittracker.domain.HabitSchedule
import com.hostel.habo_minimalhabittracker.domain.CheckInLockedException
import com.hostel.habo_minimalhabittracker.domain.CheckInEditPolicy
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class HabitWithStatus(
    val habit: Habit,
    val isCompleted: Boolean,
    val count: Int,
    val streak: Int,
    val outcome: HabitOutcome = HabitOutcome.PENDING,
    val elapsedSeconds: Int = 0,
    val weeklyCheckins: Map<Int, Boolean> = emptyMap(),
    val achievements: List<Achievement> = emptyList()
)

data class TimerUiState(
    val habitId: Long,
    val date: LocalDate,
    val habitName: String,
    val emoji: String,
    val accentHex: String,
    val totalSeconds: Int,
    val remainingSeconds: Int,
    val isRunning: Boolean = false
) {
    val elapsedSeconds: Int get() = totalSeconds - remainingSeconds
    val progress: Float get() = if (totalSeconds == 0) 0f else elapsedSeconds.toFloat() / totalSeconds
}

data class TodayUiState(
    val habits: List<HabitWithStatus> = emptyList(),
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val isLoading: Boolean = true,
    val selectedDate: LocalDate = LocalDate.now(),
    val today: LocalDate = LocalDate.now(),
    val freezeCount: Int = 3,
    val motivationalMessage: String = "",
    val rankStreak: Int = 0,
    val rankHabitName: String = "",
    val dailyScore: Int = 0,
    val showWeeklyView: Boolean = true,
    val weekStartsOnMonday: Boolean = true,
    val showMilestoneAnimation: Boolean = true
)

@HiltViewModel
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class TodayViewModel @Inject constructor(
    private val repository: HabitRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val _today = MutableStateFlow(LocalDate.now())
    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()
    private val _uiState = MutableStateFlow(TodayUiState())
    val uiState: StateFlow<TodayUiState> = _uiState.asStateFlow()
    private val _timerState = MutableStateFlow<TimerUiState?>(null)
    val timerState: StateFlow<TimerUiState?> = _timerState.asStateFlow()
    private val _achievementEvent = MutableSharedFlow<Achievement>(extraBufferCapacity = 3)
    val achievementEvent: SharedFlow<Achievement> = _achievementEvent.asSharedFlow()
    private val _timerFinished = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val timerFinished: SharedFlow<String> = _timerFinished.asSharedFlow()
    private var timerJob: Job? = null
    private val _checkInMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val checkInMessage: SharedFlow<String> = _checkInMessage.asSharedFlow()

    private suspend fun guardedWrite(block: suspend () -> Unit) {
        try { block() } catch (locked: CheckInLockedException) {
            _today.value = LocalDate.now()
            _checkInMessage.tryEmit(locked.message.orEmpty())
        }
    }

    private fun expireTimerIfNeeded(): Boolean {
        val session = _timerState.value ?: return false
        if (CheckInEditPolicy.canEdit(session.date)) return false
        timerJob?.cancel()
        timerJob = null
        _timerState.value = null
        _checkInMessage.tryEmit("A new day has started. Start a new timer for today.")
        return true
    }

    private val recordsForSelectedDate: Flow<List<HabitRecord>> = _selectedDate.flatMapLatest { date ->
        repository.getRecordsForDate(date.format(formatter))
    }

    init {
        // Re-evaluate the device's local calendar date, including time-zone changes.
        // The repository independently checks every write; UI polling is not the lock.
        viewModelScope.launch {
            while (true) {
                _today.value = LocalDate.now()
                expireTimerIfNeeded()
                delay(1_000)
            }
        }
        viewModelScope.launch {
            val sources = combine(
                repository.getAllActiveHabits(),
                _selectedDate,
                recordsForSelectedDate,
                userPreferences.freezeCount,
                _today
            ) { habits, date, records, freezes, today ->
                SourceSnapshot(habits, date, records.associateBy { it.habitId }, freezes, today)
            }
            val display = combine(
                userPreferences.showWeeklyView,
                userPreferences.weekStartsOnMonday,
                userPreferences.showMilestoneAnimation
            ) { weekly, monday, milestone -> DisplayPrefs(weekly, monday, milestone) }
            combine(sources, display) { snapshot, prefs -> snapshot to prefs }
                .collectLatest { (snapshot, prefs) -> _uiState.value = buildUiState(snapshot, prefs) }
        }
    }

    private suspend fun buildUiState(snapshot: SourceSnapshot, display: DisplayPrefs): TodayUiState {
        val scheduled = snapshot.habits.filter { HabitSchedule.isScheduled(it, snapshot.date) }
        val weekStart = weekStartFor(snapshot.date, display.weekStartsOnMonday)
        val weekEnd = weekStart.plusDays(6)
        val streaks = snapshot.habits.associate { it.id to repository.calculateStreak(it.id, snapshot.freezeCount) }
        val rows = scheduled.map { habit ->
            val record = snapshot.records[habit.id]
            val week = repository.getRecordsInRange(habit.id, weekStart.toString(), weekEnd.toString()).first()
            HabitWithStatus(
                habit = habit,
                isCompleted = record?.completed == true,
                count = record?.count ?: 0,
                streak = streaks[habit.id] ?: 0,
                outcome = HabitOutcome.from(record?.outcome, record?.completed == true),
                elapsedSeconds = record?.elapsedSeconds ?: 0,
                weeklyCheckins = week.associate { LocalDate.parse(it.date).dayOfWeek.value to it.completed },
                achievements = repository.getAchievementsForHabit(habit.id).first()
            )
        }
        val success = rows.count { it.outcome == HabitOutcome.SUCCESS }
        val decided = rows.count { it.outcome != HabitOutcome.PENDING }
        val leader = snapshot.habits.maxByOrNull { streaks[it.id] ?: 0 }
        val message = when {
            rows.isEmpty() -> "A calm day. Add one tiny promise to yourself."
            success == rows.size -> "Perfect day. Let this feeling become familiar."
            success == 0 -> "Start with the two-minute version. Momentum follows action."
            else -> "${rows.size - success} opportunities left. Choose the easiest win."
        }
        return TodayUiState(
            habits = rows,
            completedCount = success,
            totalCount = rows.size,
            isLoading = false,
            selectedDate = snapshot.date,
            today = snapshot.today,
            freezeCount = snapshot.freezeCount,
            motivationalMessage = message,
            rankStreak = leader?.let { streaks[it.id] } ?: 0,
            rankHabitName = leader?.name.orEmpty(),
            showWeeklyView = display.showWeeklyView,
            weekStartsOnMonday = display.weekStartsOnMonday,
            showMilestoneAnimation = display.showMilestoneAnimation,
            dailyScore = if (rows.isEmpty()) 0 else ((success + decided * .15f) / rows.size * 100).toInt().coerceIn(0, 100)
        )
    }

    fun selectDate(date: LocalDate) { if (!date.isAfter(LocalDate.now())) _selectedDate.value = date }

    fun markOutcome(habitId: Long, outcome: HabitOutcome) {
        val row = _uiState.value.habits.firstOrNull { it.habit.id == habitId }
        if (outcome == HabitOutcome.SUCCESS && row?.habit?.let { HabitTrackingType.from(it.trackingType) } == HabitTrackingType.TIMER) return
        val date = _selectedDate.value
        viewModelScope.launch { guardedWrite {
            repository.setHabitOutcome(habitId, date.toString(), outcome)
            if (outcome == HabitOutcome.SUCCESS) checkAchievements(habitId)
        } }
    }

    fun toggleCompletion(habitId: Long) {
        val date = _selectedDate.value
        viewModelScope.launch { guardedWrite {
            if (repository.toggleHabitCompletion(habitId, date.toString())) checkAchievements(habitId)
        } }
    }

    fun incrementCount(habitId: Long, target: Int) = adjustCount(habitId, target, 1)
    fun decrementCount(habitId: Long, target: Int) = adjustCount(habitId, target, -1)
    private fun adjustCount(habitId: Long, target: Int, delta: Int) {
        val date = _selectedDate.value
        viewModelScope.launch { guardedWrite {
            if (repository.adjustHabitCount(habitId, date.toString(), target, delta) >= target) checkAchievements(habitId)
        } }
    }

    fun openTimer(habitId: Long) {
        if (_timerState.value != null && !expireTimerIfNeeded()) return
        if (_selectedDate.value != LocalDate.now()) return
        val row = _uiState.value.habits.firstOrNull { it.habit.id == habitId } ?: return
        if (HabitTrackingType.from(row.habit.trackingType) != HabitTrackingType.TIMER) return
        val total = row.habit.targetMinutes.coerceIn(1, 360) * 60
        _timerState.value = TimerUiState(
            habitId = habitId,
            date = _selectedDate.value,
            habitName = row.habit.name,
            emoji = row.habit.emoji,
            accentHex = row.habit.colorHex,
            totalSeconds = total,
            remainingSeconds = (total - row.elapsedSeconds).coerceIn(0, total)
        )
    }

    fun toggleTimer() {
        val state = _timerState.value ?: return
        if (state.isRunning) pauseTimer() else startTimer()
    }

    private fun startTimer() {
        if (expireTimerIfNeeded()) return
        val initial = _timerState.value ?: return
        if (initial.remainingSeconds <= 0) return
        timerJob?.cancel()
        val startRemaining = initial.remainingSeconds
        val startedAt = SystemClock.elapsedRealtime()
        _timerState.value = initial.copy(isRunning = true)
        timerJob = viewModelScope.launch { guardedWrite {
            var lastSecond = startRemaining
            while (true) {
                if (expireTimerIfNeeded()) break
                val elapsed = ((SystemClock.elapsedRealtime() - startedAt) / 1000L).toInt()
                val remaining = (startRemaining - elapsed).coerceAtLeast(0)
                val current = _timerState.value ?: break
                if (remaining != lastSecond) {
                    lastSecond = remaining
                    _timerState.value = current.copy(remainingSeconds = remaining, isRunning = remaining > 0)
                    if (remaining % 5 == 0 && remaining > 0) {
                        repository.setTimerProgress(current.habitId, current.date.toString(), current.totalSeconds - remaining)
                    }
                }
                if (remaining == 0) {
                    repository.completeTimer(current.habitId, current.date.toString(), current.totalSeconds)
                    checkAchievements(current.habitId)
                    _timerFinished.tryEmit(current.habitName)
                    delay(450)
                    _timerState.value = null
                    break
                }
                delay(200)
            }
        } }
    }

    fun pauseTimer() {
        if (expireTimerIfNeeded()) return
        timerJob?.cancel()
        timerJob = null
        _timerState.value?.let { state ->
            _timerState.value = state.copy(isRunning = false)
            viewModelScope.launch { guardedWrite { repository.setTimerProgress(state.habitId, state.date.toString(), state.elapsedSeconds) } }
        }
    }

    fun closeTimer() { pauseTimer(); _timerState.value = null }

    fun resetTimer() {
        if (expireTimerIfNeeded()) return
        timerJob?.cancel()
        val state = _timerState.value ?: return
        _timerState.value = state.copy(remainingSeconds = state.totalSeconds, isRunning = false)
        viewModelScope.launch { guardedWrite { repository.setTimerProgress(state.habitId, state.date.toString(), 0) } }
    }

    fun completeRemaining() {
        val date = _selectedDate.value
        val remaining = _uiState.value.habits.filterNot { it.isCompleted }
            .filter { HabitTrackingType.from(it.habit.trackingType) != HabitTrackingType.TIMER }
        viewModelScope.launch { guardedWrite {
            remaining.forEach {
                repository.setHabitOutcome(it.habit.id, date.toString(), HabitOutcome.SUCCESS)
                checkAchievements(it.habit.id)
            }
        } }
    }

    fun addHabit(habit: Habit) { viewModelScope.launch { repository.insertHabit(habit) } }
    fun updateHabit(habit: Habit) { viewModelScope.launch { repository.updateHabit(habit) } }
    fun deleteHabit(habit: Habit) { viewModelScope.launch { repository.deleteHabit(habit) } }
    fun archiveHabit(id: Long) { viewModelScope.launch { repository.setArchived(id, true) } }
    fun restoreHabit(id: Long) { viewModelScope.launch { repository.setArchived(id, false) } }
    suspend fun getArchivedHabits(): List<Habit> = repository.getArchivedHabits().first()

    private suspend fun checkAchievements(habitId: Long) {
        val previous = repository.getAchievementsForHabit(habitId).first().map { it.type }.toSet()
        repository.checkAndAwardAchievements(habitId)
        repository.getAchievementsForHabit(habitId).first().filterNot { it.type in previous }.forEach { _achievementEvent.tryEmit(it) }
    }

    override fun onCleared() { timerJob?.cancel(); super.onCleared() }

    private data class SourceSnapshot(
        val habits: List<Habit>,
        val date: LocalDate,
        val records: Map<Long, HabitRecord>,
        val freezeCount: Int,
        val today: LocalDate
    )

    private data class DisplayPrefs(
        val showWeeklyView: Boolean,
        val weekStartsOnMonday: Boolean,
        val showMilestoneAnimation: Boolean
    )

    companion object {
        /** First day of the week containing [date], honoring the user's week-start setting. */
        fun weekStartFor(date: LocalDate, mondayFirst: Boolean): LocalDate {
            val offset = if (mondayFirst) date.dayOfWeek.value - 1 else date.dayOfWeek.value % 7
            return date.minusDays(offset.toLong())
        }
    }
}
