package com.hostel.habo_minimalhabittracker.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferences(private val context: Context) {

    companion object {
        private val THEME_MODE = stringPreferencesKey("theme_mode")
        private val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        private val REMINDER_TIME = stringPreferencesKey("reminder_time")
        private val WEEK_STARTS_ON_MONDAY = booleanPreferencesKey("week_starts_on_monday")
        private val SHOW_WEEKLY_VIEW = booleanPreferencesKey("show_weekly_view")
        private val LAST_BACKUP_DATE = stringPreferencesKey("last_backup_date")
        private val FREEZE_COUNT = intPreferencesKey("freeze_count")
        private val ACCENT_COLOR = stringPreferencesKey("accent_color")
        private val SHOW_MILESTONE_ANIMATION = booleanPreferencesKey("show_milestone_animation")
        private val REMIND_UNTIL_COMPLETED = booleanPreferencesKey("remind_until_completed")
        private val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        private val WELCOME_V2_SEEN = booleanPreferencesKey("welcome_v2_seen")
        private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")

        /** Brand accent used until the user picks one. */
        const val DEFAULT_ACCENT_HEX = "#8B7CFF"
    }

    val themeMode: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[THEME_MODE] ?: "system"
    }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[NOTIFICATIONS_ENABLED] ?: true
    }

    val reminderTime: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[REMINDER_TIME] ?: "09:00"
    }

    val weekStartsOnMonday: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[WEEK_STARTS_ON_MONDAY] ?: true
    }

    val showWeeklyView: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[SHOW_WEEKLY_VIEW] ?: true
    }

    val lastBackupDate: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[LAST_BACKUP_DATE] ?: ""
    }

    val freezeCount: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[FREEZE_COUNT] ?: 3
    }

    val accentColor: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[ACCENT_COLOR] ?: DEFAULT_ACCENT_HEX
    }

    val showMilestoneAnimation: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[SHOW_MILESTONE_ANIMATION] ?: true
    }

    val remindUntilCompleted: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[REMIND_UNTIL_COMPLETED] ?: false
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[THEME_MODE] = mode
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun setReminderTime(time: String) {
        context.dataStore.edit { preferences ->
            preferences[REMINDER_TIME] = time
        }
    }

    suspend fun setWeekStartsOnMonday(startsOnMonday: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[WEEK_STARTS_ON_MONDAY] = startsOnMonday
        }
    }

    suspend fun setShowWeeklyView(show: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[SHOW_WEEKLY_VIEW] = show
        }
    }

    suspend fun setLastBackupDate(date: String) {
        context.dataStore.edit { preferences ->
            preferences[LAST_BACKUP_DATE] = date
        }
    }

    suspend fun setFreezeCount(count: Int) {
        context.dataStore.edit { preferences ->
            preferences[FREEZE_COUNT] = count
        }
    }

    suspend fun setAccentColor(color: String) {
        context.dataStore.edit { preferences ->
            preferences[ACCENT_COLOR] = color
        }
    }

    suspend fun setShowMilestoneAnimation(show: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[SHOW_MILESTONE_ANIMATION] = show
        }
    }

    suspend fun setRemindUntilCompleted(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[REMIND_UNTIL_COMPLETED] = enabled
        }
    }

    val useDynamicColor: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[USE_DYNAMIC_COLOR] ?: false
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[USE_DYNAMIC_COLOR] = enabled
        }
    }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[ONBOARDING_COMPLETED] ?: false
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETED] = completed
        }
    }

    val welcomeV2Seen: Flow<Boolean> = context.dataStore.data.map { it[WELCOME_V2_SEEN] ?: false }
    suspend fun setWelcomeV2Seen() { context.dataStore.edit { it[WELCOME_V2_SEEN] = true } }

    /** Wipes every stored preference. Used by "Delete all my data". */
    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}