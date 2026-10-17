package com.hostel.habo_minimalhabittracker.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.hostel.habo_minimalhabittracker.HabitApp
import com.hostel.habo_minimalhabittracker.data.backup.BackupUtil
import com.hostel.habo_minimalhabittracker.data.export.ExportUtil
import com.hostel.habo_minimalhabittracker.data.model.Habit
import com.hostel.habo_minimalhabittracker.data.model.HabitRecord
import com.hostel.habo_minimalhabittracker.data.preferences.UserPreferences
import com.hostel.habo_minimalhabittracker.data.repository.HabitRepository
import com.hostel.habo_minimalhabittracker.notification.NotificationScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class SettingsUiState(
    val themeMode: String = "dark",
    val notificationsEnabled: Boolean = true,
    val reminderTime: String = "09:00",
    val weekStartsOnMonday: Boolean = true,
    val showWeeklyView: Boolean = true,
    val lastBackupDate: String = "",
    val isExporting: Boolean = false,
    val isBackingUp: Boolean = false,
    val isRestoring: Boolean = false,
    val message: String? = null,
    val accentColor: String = com.hostel.habo_minimalhabittracker.data.preferences.UserPreferences.DEFAULT_ACCENT_HEX,
    val freezeCount: Int = 3,
    val remindUntilCompleted: Boolean = false,
    val useDynamicColor: Boolean = false,
    val isDeletingData: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    application: Application
) : AndroidViewModel(application) {

    private val app = application as HabitApp
    private val repository = app.repository
    private val userPreferences = app.userPreferences

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            userPreferences.themeMode.collect { theme ->
                _uiState.update { it.copy(themeMode = theme) }
            }
        }
        viewModelScope.launch {
            userPreferences.notificationsEnabled.collect { enabled ->
                _uiState.update { it.copy(notificationsEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            userPreferences.reminderTime.collect { time ->
                _uiState.update { it.copy(reminderTime = time) }
            }
        }
        viewModelScope.launch {
            userPreferences.weekStartsOnMonday.collect { startsOnMonday ->
                _uiState.update { it.copy(weekStartsOnMonday = startsOnMonday) }
            }
        }
        viewModelScope.launch {
            userPreferences.showWeeklyView.collect { show ->
                _uiState.update { it.copy(showWeeklyView = show) }
            }
        }
        viewModelScope.launch {
            userPreferences.lastBackupDate.collect { date ->
                _uiState.update { it.copy(lastBackupDate = date) }
            }
        }
        viewModelScope.launch {
            userPreferences.accentColor.collect { color ->
                _uiState.update { it.copy(accentColor = color) }
            }
        }
        viewModelScope.launch {
            userPreferences.freezeCount.collect { count ->
                _uiState.update { it.copy(freezeCount = count) }
            }
        }
        viewModelScope.launch {
            userPreferences.remindUntilCompleted.collect { enabled ->
                _uiState.update { it.copy(remindUntilCompleted = enabled) }
            }
        }
        viewModelScope.launch {
            userPreferences.useDynamicColor.collect { enabled ->
                _uiState.update { it.copy(useDynamicColor = enabled) }
            }
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            userPreferences.setThemeMode(mode)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setNotificationsEnabled(enabled)
            val context = getApplication<HabitApp>()
            if (enabled) {
                NotificationScheduler(context).scheduleReminder(_uiState.value.reminderTime)
            } else {
                NotificationScheduler(context).cancelReminder()
            }
        }
    }

    fun setReminderTime(time: String) {
        viewModelScope.launch {
            userPreferences.setReminderTime(time)
            if (_uiState.value.notificationsEnabled) {
                val context = getApplication<HabitApp>()
                NotificationScheduler(context).scheduleReminder(time)
            }
        }
    }

    fun setWeekStartsOnMonday(startsOnMonday: Boolean) {
        viewModelScope.launch {
            userPreferences.setWeekStartsOnMonday(startsOnMonday)
        }
    }

    fun setShowWeeklyView(show: Boolean) {
        viewModelScope.launch {
            userPreferences.setShowWeeklyView(show)
        }
    }

    fun setAccentColor(color: String) {
        viewModelScope.launch {
            // Picking an accent explicitly means the user wants *their* color,
            // so a manual pick always wins over Material You.
            userPreferences.setUseDynamicColor(false)
            userPreferences.setAccentColor(color)
        }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setUseDynamicColor(enabled)
        }
    }

    fun setFreezeCount(count: Int) {
        viewModelScope.launch {
            userPreferences.setFreezeCount(count)
        }
    }

    fun setRemindUntilCompleted(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setRemindUntilCompleted(enabled)
        }
    }

    fun exportData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }

            try {
                val habits = repository.getAllActiveHabits().first()
                val archivedHabits = repository.getArchivedHabits().first()
                val allHabits = habits + archivedHabits

                val records = mutableListOf<HabitRecord>()
                allHabits.forEach { habit ->
                    val habitRecords = repository.getRecordsForHabit(habit.id).first()
                    records.addAll(habitRecords)
                }

                val context = getApplication<HabitApp>()
                val uri = ExportUtil.exportHabitsToCsv(context, allHabits, records)

                if (uri != null) {
                    ExportUtil.shareCsvFile(context, uri)
                    val timestamp = SimpleDateFormat("MMM d, yyyy HH:mm", Locale.getDefault()).format(Date())
                    userPreferences.setLastBackupDate(timestamp)
                    _uiState.update { it.copy(message = "Data exported successfully!") }
                } else {
                    _uiState.update { it.copy(message = "Failed to export data") }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(message = "Unable to export data safely") }
            } finally {
                _uiState.update { it.copy(isExporting = false) }
            }
        }
    }

    fun backupData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBackingUp = true) }

            try {
                val habits = repository.getAllActiveHabits().first()
                val archivedHabits = repository.getArchivedHabits().first()
                val allHabits = habits + archivedHabits

                val records = mutableListOf<HabitRecord>()
                allHabits.forEach { habit ->
                    val habitRecords = repository.getRecordsForHabit(habit.id).first()
                    records.addAll(habitRecords)
                }

                val json = BackupUtil.createBackupJson(allHabits, records)
                val context = getApplication<HabitApp>()

                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                val fileName = "habit_backup_$timestamp.json"
                context.openFileOutput(fileName, Context.MODE_PRIVATE).use { outputStream ->
                    outputStream.write(json.toByteArray())
                }

                val timestampDisplay = SimpleDateFormat("MMM d, yyyy HH:mm", Locale.getDefault()).format(Date())
                userPreferences.setLastBackupDate(timestampDisplay)
                _uiState.update { it.copy(message = "Backup created successfully!") }
            } catch (_: Exception) {
                _uiState.update { it.copy(message = "Unable to create backup") }
            } finally {
                _uiState.update { it.copy(isBackingUp = false) }
            }
        }
    }

    fun restoreData(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRestoring = true) }

            try {
                val context = getApplication<HabitApp>()
                val json = BackupUtil.readJsonFromUri(context, uri)

                if (json == null) {
                    _uiState.update { it.copy(message = "Failed to read backup file") }
                    return@launch
                }

                val backupData = BackupUtil.parseBackupJson(json)

                if (backupData == null) {
                    _uiState.update { it.copy(message = "Invalid backup file format") }
                    return@launch
                }

                context.database.withTransaction {
                    val restoredIds = mutableMapOf<Long, Long>()
                    backupData.habits.forEach { habit ->
                        restoredIds[habit.id] = context.database.habitDao().insertHabit(habit.copy(id = 0))
                    }
                    backupData.records.forEach { record ->
                        val restoredHabitId = restoredIds[record.habitId] ?: return@forEach
                        context.database.habitRecordDao().insertRecord(record.copy(id = 0, habitId = restoredHabitId))
                    }
                }

                _uiState.update { it.copy(message = "Data restored successfully!") }
            } catch (_: Exception) {
                _uiState.update { it.copy(message = "Restore failed; no partial data was kept") }
            } finally {
                _uiState.update { it.copy(isRestoring = false) }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    /**
     * Play-policy data deletion: wipes the local database and every preference,
     * then cancels scheduled reminders. The app returns to first-run state.
     */
    fun deleteAllData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isDeletingData = true) }
            try {
                val context = getApplication<HabitApp>()
                NotificationScheduler(context).cancelReminder()
                context.database.clearAllTables()
                userPreferences.clearAll()
                _uiState.value = SettingsUiState(message = "All data erased. Habo is back to a fresh start.")
            } catch (_: Exception) {
                _uiState.update { it.copy(isDeletingData = false, message = "Unable to erase data right now") }
            }
        }
    }
}
