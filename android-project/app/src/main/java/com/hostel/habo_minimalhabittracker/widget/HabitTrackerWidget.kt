package com.hostel.habo_minimalhabittracker.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.hostel.habo_minimalhabittracker.HabitApp
import com.hostel.habo_minimalhabittracker.MainActivity
import com.hostel.habo_minimalhabittracker.R
import com.hostel.habo_minimalhabittracker.data.db.HabitDatabase
import com.hostel.habo_minimalhabittracker.data.model.HabitRecord
import com.hostel.habo_minimalhabittracker.domain.HabitSchedule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class HabitTrackerWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TOGGLE_HABIT) {
            val habitId = intent.getLongExtra("habitId", -1)
            if (habitId != -1L) {
                toggleHabitFromWidget(context, habitId)
            }
        }
    }

    companion object {
        private const val ACTION_TOGGLE_HABIT = "com.hostel.habo_minimalhabittracker.TOGGLE_HABIT"

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val app = context.applicationContext as HabitApp
                    val database = app.database
                    val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                    val today = LocalDate.now()
                    val todayStr = today.format(dateFormatter)
                    val habits = database.habitDao().getAllActiveHabits().first()
                        .filter { HabitSchedule.isScheduled(it, today) }

                    val recordDao = database.habitRecordDao()
                    val incompleteHabits = habits.filter { habit ->
                        val record = recordDao.getRecord(habit.id, todayStr)
                        record == null || !record.completed
                    }
                    val completedCount = habits.size - incompleteHabits.size

                    val views = RemoteViews(context.packageName, R.layout.habit_tracker_widget)

                    views.setTextViewText(R.id.widget_title, "Today's Habits")
                    views.setTextViewText(
                        R.id.widget_progress,
                        "$completedCount/${habits.size} completed"
                    )

                    val habitNames = incompleteHabits.take(3).joinToString("\n") { habit ->
                        "• ${habit.emoji} ${habit.name}"
                    }
                    views.setTextViewText(R.id.widget_habits, if (habitNames.isNotEmpty()) habitNames else "All caught up! 🎉")

                    val intent = Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    val pendingIntent = PendingIntent.getActivity(
                        context,
                        0,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

                    if (incompleteHabits.isNotEmpty()) {
                        views.setViewVisibility(R.id.widget_quick_complete, android.view.View.VISIBLE)
                        val firstHabit = incompleteHabits[0]
                        views.setTextViewText(R.id.widget_quick_complete, "${firstHabit.emoji} Complete")
                        setupToggleIntent(context, views, firstHabit.id)
                    } else {
                        views.setViewVisibility(R.id.widget_quick_complete, android.view.View.GONE)
                    }

                    appWidgetManager.updateAppWidget(appWidgetId, views)
                } catch (_: Exception) {
                    // Keep widget failures private; the next scheduled update can recover.
                }
            }
        }

        private fun setupToggleIntent(context: Context, views: RemoteViews, habitId: Long) {
            val toggleIntent = Intent(context, HabitTrackerWidget::class.java).apply {
                action = ACTION_TOGGLE_HABIT
                putExtra("habitId", habitId)
            }
            val togglePendingIntent = PendingIntent.getBroadcast(
                context,
                habitId.toInt(),
                toggleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_quick_complete, togglePendingIntent)
        }

        private fun toggleHabitFromWidget(context: Context, habitId: Long) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val app = context.applicationContext as HabitApp
                    val database = app.database
                    val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                    val today = LocalDate.now()
                    val todayStr = today.format(dateFormatter)
                    
                    val habit = database.habitDao().getHabitById(habitId) ?: return@launch
                    if (habit.archived || !HabitSchedule.isScheduled(habit, today)) return@launch
                    // Timer habits must finish their focus countdown in the app; the widget cannot bypass the goal.
                    if (habit.trackingType == "TIMER") return@launch
                    val existing = database.habitRecordDao().getRecord(habitId, todayStr)
                    val safeTarget = habit.targetCount.coerceAtLeast(1)
                    val nextCount = if (safeTarget > 1) ((existing?.count ?: 0) + 1).coerceAtMost(safeTarget) else 1
                    // Drop a widget action whose DAO reads crossed local midnight.
                    if (LocalDate.now() != today) return@launch
                    if (existing == null) {
                        database.habitRecordDao().insertRecord(
                            HabitRecord(
                                habitId = habitId,
                                date = todayStr,
                                completed = nextCount >= safeTarget,
                                count = nextCount,
                                outcome = if (nextCount >= safeTarget) "SUCCESS" else "PENDING"
                            )
                        )
                    } else {
                        database.habitRecordDao().updateRecord(
                            existing.copy(
                                completed = nextCount >= safeTarget,
                                count = nextCount,
                                outcome = if (nextCount >= safeTarget) "SUCCESS" else "PENDING"
                            )
                        )
                    }
                    
                    val appWidgetManager = AppWidgetManager.getInstance(context)
                    val component = android.content.ComponentName(context, HabitTrackerWidget::class.java)
                    val appWidgetIds = appWidgetManager.getAppWidgetIds(component)
                    for (id in appWidgetIds) {
                        updateWidget(context, appWidgetManager, id)
                    }
                } catch (_: Exception) {
                    // Ignore invalid or stale widget actions without leaking internal state.
                }
            }
        }

        fun triggerUpdate(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val component = android.content.ComponentName(context, HabitTrackerWidget::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(component)
            for (appWidgetId in appWidgetIds) {
                updateWidget(context, appWidgetManager, appWidgetId)
            }
        }
    }
}
