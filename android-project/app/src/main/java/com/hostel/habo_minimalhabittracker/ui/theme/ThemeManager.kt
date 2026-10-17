package com.hostel.habo_minimalhabittracker.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import com.hostel.habo_minimalhabittracker.HabitApp

@Composable
fun rememberThemeMode(): String {
    val context = LocalContext.current
    val app = context.applicationContext as HabitApp
    val themeMode by app.userPreferences.themeMode.collectAsState(initial = "system")
    return themeMode
}

@Composable
fun isDarkTheme(): Boolean = when (rememberThemeMode()) {
    "dark" -> true
    "light" -> false
    "system" -> isSystemInDarkTheme()
    else -> isSystemInDarkTheme()
}

/** The currently stored accent hex (defaults to the brand accent). */
@Composable
fun rememberAccentHex(): String {
    val context = LocalContext.current
    val app = context.applicationContext as HabitApp
    val accent by app.userPreferences.accentColor.collectAsState(initial = DefaultAccentHex)
    return accent
}

/** Whether Material You dynamic color is enabled *and* available (Android 12+). */
@Composable
fun rememberDynamicColorEnabled(): Boolean {
    val context = LocalContext.current
    val app = context.applicationContext as HabitApp
    val enabled by app.userPreferences.useDynamicColor.collectAsState(initial = false)
    return enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
}
