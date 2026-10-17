package com.hostel.habo_minimalhabittracker

import android.app.Application
import com.hostel.habo_minimalhabittracker.data.db.HabitDatabase
import com.hostel.habo_minimalhabittracker.data.preferences.UserPreferences
import com.hostel.habo_minimalhabittracker.data.repository.HabitRepository
import com.hostel.habo_minimalhabittracker.notification.NotificationHelper
import com.hostel.habo_minimalhabittracker.notification.NotificationScheduler
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class HabitApp : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Inject lateinit var database: HabitDatabase
    @Inject lateinit var repository: HabitRepository
    @Inject lateinit var userPreferences: UserPreferences

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
        scheduleReminders()
        applicationScope.launch {
            combine(repository.getAllActiveHabits(), userPreferences.notificationsEnabled) { habits, enabled -> habits to enabled }
                .collect { (habits, enabled) -> NotificationScheduler(this@HabitApp).syncHabitReminders(habits, enabled) }
        }
    }

    private fun scheduleReminders() {
        applicationScope.launch {
            if (userPreferences.notificationsEnabled.first()) {
                NotificationScheduler(this@HabitApp).scheduleReminder(userPreferences.reminderTime.first())
            }
        }
    }
}
