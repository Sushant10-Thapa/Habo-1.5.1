package com.hostel.habo_minimalhabittracker.notification

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.ExistingWorkPolicy
import androidx.work.workDataOf
import com.hostel.habo_minimalhabittracker.data.model.Habit
import com.hostel.habo_minimalhabittracker.domain.HabitReminderPlan

class NotificationScheduler(private val context: Context) {
    fun scheduleReminder(reminderTime: String = "09:00") {
        val target = runCatching { LocalTime.parse(reminderTime) }.getOrDefault(LocalTime.of(9, 0))
        val now = LocalDateTime.now()
        var next = now.toLocalDate().atTime(target)
        if (!next.isAfter(now)) next = next.plusDays(1)
        val initialDelay = Duration.between(now.atZone(java.time.ZoneId.systemDefault()), next.atZone(java.time.ZoneId.systemDefault())).toMinutes().coerceAtLeast(1)

        val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelay, TimeUnit.MINUTES)
            .addTag(WORK_NAME)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancelReminder() {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    fun syncHabitReminders(habits: List<Habit>, enabled: Boolean) {
        WorkManager.getInstance(context).cancelAllWorkByTag(HABIT_TAG)
        if (enabled) habits.filter { !it.archived && it.reminderTime.isNotBlank() }.forEach { scheduleHabitReminder(it) }
    }

    fun scheduleHabitReminder(habit: Habit, append: Boolean = false) {
        val now = LocalDateTime.now()
        val next = HabitReminderPlan.next(habit, now) ?: return
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(Duration.between(now.atZone(java.time.ZoneId.systemDefault()), next.atZone(java.time.ZoneId.systemDefault())).toMillis().coerceAtLeast(1000), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(KEY_HABIT_ID to habit.id)).addTag(HABIT_TAG).build()
        WorkManager.getInstance(context).enqueueUniqueWork("habit_reminder_${habit.id}", if (append) ExistingWorkPolicy.APPEND_OR_REPLACE else ExistingWorkPolicy.REPLACE, request)
    }

    companion object {
        private const val WORK_NAME = "daily_habit_reminder"
        private const val HABIT_TAG = "per_habit_reminder"
        const val KEY_HABIT_ID = "habit_id"
    }
}
