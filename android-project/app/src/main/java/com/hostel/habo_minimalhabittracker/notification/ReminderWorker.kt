package com.hostel.habo_minimalhabittracker.notification

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.hostel.habo_minimalhabittracker.HabitApp
import com.hostel.habo_minimalhabittracker.MainActivity
import com.hostel.habo_minimalhabittracker.R
import com.hostel.habo_minimalhabittracker.domain.HabitSchedule
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = runCatching {
        val app = applicationContext as HabitApp
        val habitId = inputData.getLong(NotificationScheduler.KEY_HABIT_ID, -1L)
        if (habitId > 0) {
            val habit = app.repository.getHabitById(habitId) ?: return Result.success()
            if (habit.archived || habit.reminderTime.isBlank()) return Result.success()
            val today = LocalDate.now()
            if (app.userPreferences.notificationsEnabled.first() &&
                NotificationManagerCompat.from(applicationContext).areNotificationsEnabled() &&
                HabitSchedule.isScheduled(habit, today) && app.repository.getRecord(habit.id, today.toString())?.completed != true) {
                showNotification(listOf(habit.name), 0, habit.id.hashCode())
            }
            NotificationScheduler(applicationContext).scheduleHabitReminder(habit, append = true)
            return Result.success()
        }
        if (!app.userPreferences.notificationsEnabled.first()) return Result.success()
        if (!NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()) return Result.success()

        val today = LocalDate.now()
        val todayString = today.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val dueHabits = app.repository.getAllActiveHabits().first()
            .filter { HabitSchedule.isScheduled(it, today) && it.reminderTime.isBlank() }
        val incomplete = dueHabits.filter { app.repository.getRecord(it.id, todayString)?.completed != true }
        if (incomplete.isNotEmpty()) {
            val freezes = app.userPreferences.freezeCount.first()
            val bestStreak = incomplete.maxOf { app.repository.calculateStreak(it.id, freezes) }
            showNotification(incomplete.map { "${it.emoji} ${it.name}" }, bestStreak)
        }

        // "Remind until completed": one bounded follow-up pass later in the day.
        val isFollowUp = inputData.getBoolean(KEY_FOLLOW_UP, false)
        if (!isFollowUp && incomplete.isNotEmpty() && app.userPreferences.remindUntilCompleted.first()) {
            val followUp = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(3, java.util.concurrent.TimeUnit.HOURS)
                .setInputData(workDataOf(KEY_FOLLOW_UP to true))
                .build()
            WorkManager.getInstance(applicationContext)
                .enqueueUniqueWork(FOLLOW_UP_WORK, ExistingWorkPolicy.REPLACE, followUp)
        }
        Result.success()
    }.getOrElse { Result.retry() }

    private fun showNotification(habits: List<String>, bestStreak: Int = 0, notificationId: Int = NOTIFICATION_ID) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU &&
            androidx.core.content.ContextCompat.checkSelfPermission(
                applicationContext, android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) return
        NotificationHelper.createNotificationChannel(applicationContext)
        val openApp = PendingIntent.getActivity(
            applicationContext,
            0,
            Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val count = habits.size
        val title = when {
            bestStreak >= 3 -> "Time for your habits"
            count == 1 -> "One habit is waiting"
            else -> "$count habits are waiting"
        }
        val publicVersion = NotificationCompat.Builder(applicationContext, NotificationHelper.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Habit reminder")
            .setContentText("Open Habo to view today's habits")
            .build()
        val notification = NotificationCompat.Builder(applicationContext, NotificationHelper.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(habits.take(2).joinToString(" • "))
            .setStyle(NotificationCompat.BigTextStyle().bigText(habits.take(5).joinToString("\n")))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(publicVersion)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(applicationContext).notify(notificationId, notification)
    }

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val KEY_FOLLOW_UP = "follow_up"
        private const val FOLLOW_UP_WORK = "habit_reminder_follow_up"
    }
}
