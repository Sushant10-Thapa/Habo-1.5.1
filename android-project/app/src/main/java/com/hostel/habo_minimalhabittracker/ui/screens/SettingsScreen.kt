package com.hostel.habo_minimalhabittracker.ui.screens

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.hilt.navigation.compose.hiltViewModel
import com.hostel.habo_minimalhabittracker.ui.theme.*
import com.hostel.habo_minimalhabittracker.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onArchivedHabits: () -> Unit = {},
    onWelcome: () -> Unit = {},
    onPrivacyPolicy: () -> Unit = {},
    onTermsOfUse: () -> Unit = {},
    onOpenSourceLicenses: () -> Unit = {}
) {
    val viewModel: SettingsViewModel = hiltViewModel()
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val notificationPermission = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted -> viewModel.setNotificationsEnabled(granted) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showFreezeDialog by remember { mutableStateOf(false) }
    var showDeleteDataDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(themeBackground())) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = themeOnBackground())
            }
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = themeOnBackground(),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Appearance section
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text("Make Habo work for you.", color = themeOnSurfaceMuted(), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 16.dp))
            SettingsSectionHeader("Appearance")
            
            // Theme selector
            SettingsItem(
                icon = "🎨",
                title = "Theme",
                subtitle = when (uiState.themeMode) {
                    "dark" -> "Dark mode"
                    "light" -> "Light mode"
                    "system" -> "Follow system"
                    else -> "Dark mode"
                },
                trailing = {
                    Icon(Icons.Default.ChevronRight, null, tint = themeOnSurfaceMuted())
                },
                onClick = { showThemeDialog = true }
            )

            // Weekly view toggle
            SettingsItem(
                icon = "📅",
                title = "Weekly View",
                subtitle = "Show weekly calendar on today screen",
                trailing = {
                    Switch(
                        checked = uiState.showWeeklyView,
                        onCheckedChange = { viewModel.setShowWeeklyView(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            )

            // Week starts on Monday
            SettingsItem(
                icon = "📆",
                title = "Week Starts on Monday",
                subtitle = "Toggle week start day",
                trailing = {
                    Switch(
                        checked = uiState.weekStartsOnMonday,
                        onCheckedChange = { viewModel.setWeekStartsOnMonday(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            )

            // Accent color selector
            var showAccentColorDialog by remember { mutableStateOf(false) }
            SettingsItem(
                icon = "🎨",
                title = "Accent Color",
                subtitle = if (uiState.useDynamicColor) "Paused while Dynamic Color is on" else "Personalize your theme",
                trailing = {
                    Icon(Icons.Default.ChevronRight, null, tint = themeOnSurfaceMuted())
                },
                onClick = { showAccentColorDialog = true }
            )

            // Accent color dialog
            if (showAccentColorDialog) {
                AlertDialog(
                    onDismissRequest = { showAccentColorDialog = false },
                    containerColor = themeSurfaceElevated(),
                    title = {
                        Text("Select Accent Color", color = themeOnBackground(), fontWeight = FontWeight.SemiBold)
                    },
                    text = {
                        AccentColorPicker(
                            selectedColor = uiState.accentColor,
                            onColorSelected = {
                                viewModel.setAccentColor(it)
                                showAccentColorDialog = false
                            }
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { showAccentColorDialog = false }) {
                            Text("Cancel", color = themeOnSurfaceVariant())
                        }
                    }
                )
            }

            // Material You dynamic color (Android 12+)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                SettingsItem(
                    icon = "🌈",
                    title = "Dynamic Color",
                    subtitle = if (uiState.useDynamicColor) "Using wallpaper colors (Material You)" else "Off — using your accent color",
                    trailing = {
                        Switch(
                            checked = uiState.useDynamicColor,
                            onCheckedChange = { viewModel.setUseDynamicColor(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            SettingsSectionHeader("Notifications")
            
            // Notifications toggle
            SettingsItem(
                icon = "🔔",
                title = "Notifications",
                subtitle = if (uiState.notificationsEnabled) "Enabled" else "Disabled",
                trailing = {
                    Switch(
                        checked = uiState.notificationsEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled && android.os.Build.VERSION.SDK_INT >= 33 &&
                                androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED)
                                notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                            else viewModel.setNotificationsEnabled(enabled)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            )

            SettingsItem(
                icon = "⚙",
                title = "Android notification settings",
                subtitle = "Manage permission and notification channels",
                trailing = { Icon(Icons.Default.ChevronRight, null, tint = themeOnSurfaceVariant()) },
                onClick = { context.startActivity(Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)) }
            )

            // Reminder time
            if (uiState.notificationsEnabled) {
                SettingsItem(
                    icon = "⏰",
                    title = "Reminder Time",
                    subtitle = uiState.reminderTime,
                    trailing = {
                        Icon(Icons.Default.ChevronRight, null, tint = themeOnSurfaceMuted())
                    },
                    onClick = { showTimePicker = true }
                )
            }

            // Remind until completed toggle
            SettingsItem(
                icon = "🔁",
                title = "Remind Until Completed",
                subtitle = "One follow-up reminder after 3 hours",
                trailing = {
                    Switch(
                        checked = uiState.remindUntilCompleted,
                        onCheckedChange = { viewModel.setRemindUntilCompleted(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            )

            // Streak freeze
            SettingsItem(
                icon = "❄️",
                title = "Streak Freezes",
                subtitle = "Available: ${uiState.freezeCount}",
                trailing = {
                    Icon(Icons.Default.ChevronRight, null, tint = themeOnSurfaceMuted())
                },
                onClick = { showFreezeDialog = true }
            )

            Spacer(modifier = Modifier.height(20.dp))
            SettingsSectionHeader("Data")
            
            // Export data
            SettingsItem(
                icon = "📤",
                title = "Export Data",
                subtitle = "Export habits as CSV file",
                trailing = {
                    if (uiState.isExporting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.ChevronRight, null, tint = themeOnSurfaceMuted())
                    }
                },
                onClick = { viewModel.exportData() }
            )

            // Backup data
            SettingsItem(
                icon = "💾",
                title = "Backup Data",
                subtitle = if (uiState.lastBackupDate.isNotEmpty()) "Last backup: ${uiState.lastBackupDate}" else "Create JSON backup",
                trailing = {
                    if (uiState.isBackingUp) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.ChevronRight, null, tint = themeOnSurfaceMuted())
                    }
                },
                onClick = { viewModel.backupData() }
            )

            // Archived habits
            SettingsItem(
                icon = "🗄️",
                title = "Archived Habits",
                subtitle = "View and restore archived habits",
                trailing = {
                    Icon(Icons.Default.ChevronRight, null, tint = themeOnSurfaceMuted())
                },
                onClick = onArchivedHabits
            )

            // Delete all data (Play policy: user data deletion)
            SettingsItem(
                icon = "🗑️",
                title = "Delete All My Data",
                subtitle = "Erase every habit, record and setting",
                trailing = {
                    if (uiState.isDeletingData) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Error,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.ChevronRight, null, tint = themeOnSurfaceMuted())
                    }
                },
                onClick = { showDeleteDataDialog = true }
            )

            Spacer(modifier = Modifier.height(20.dp))
            SettingsSectionHeader("About")
            SettingsItem(icon = "◉", title = "Welcome to Habo", subtitle = "Open the welcome screen and quick tour",
                trailing = { Icon(Icons.Default.ChevronRight, null, tint = themeOnSurfaceVariant()) }, onClick = onWelcome)
            
            SettingsItem(
                icon = "📱",
                title = "App Version",
                subtitle = com.hostel.habo_minimalhabittracker.BuildConfig.VERSION_NAME,
                trailing = {}
            )
            SettingsItem(
                icon = "⭐",
                title = "Rate the App",
                subtitle = "Love using it? Leave a review!",
                trailing = {
                    Icon(Icons.Default.ChevronRight, null, tint = themeOnSurfaceMuted())
                },
                onClick = {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            data = Uri.parse("market://details?id=${context.packageName}")
                            setPackage("com.android.vending")
                        }
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        // If Play Store not available, open in browser
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            data = Uri.parse("https:" + "//play.google.com/store/apps/details?id=" + context.packageName)
                        }
                        context.startActivity(intent)
                    }
                }
            )
            SettingsItem(
                icon = "🔒",
                title = "Privacy Policy",
                subtitle = "Your data stays on your device",
                trailing = {
                    Icon(Icons.Default.ChevronRight, null, tint = themeOnSurfaceMuted())
                },
                onClick = onPrivacyPolicy
            )
            SettingsItem(
                icon = "📜",
                title = "Terms of Use",
                subtitle = "The simple rules of using Habo",
                trailing = {
                    Icon(Icons.Default.ChevronRight, null, tint = themeOnSurfaceMuted())
                },
                onClick = onTermsOfUse
            )
            SettingsItem(
                icon = "📚",
                title = "Open Source Licenses",
                subtitle = "Libraries that power Habo",
                trailing = {
                    Icon(Icons.Default.ChevronRight, null, tint = themeOnSurfaceMuted())
                },
                onClick = onOpenSourceLicenses
            )
        }

        Spacer(modifier = Modifier.height(40.dp))
        Text(
            "Made with ❤️ for better habits",
            style = MaterialTheme.typography.labelSmall,
            color = themeOnSurfaceMuted(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }

    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .navigationBarsPadding()
    )
    }

    // Theme dialog
    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            containerColor = themeSurfaceElevated(),
            title = {
                Text("Select Theme", color = themeOnBackground(), fontWeight = FontWeight.SemiBold)
            },
            text = {
                Column {
                    ThemeOption("Dark", "dark", uiState.themeMode) { viewModel.setThemeMode("dark"); showThemeDialog = false }
                    ThemeOption("Light", "light", uiState.themeMode) { viewModel.setThemeMode("light"); showThemeDialog = false }
                    ThemeOption("System", "system", uiState.themeMode) { viewModel.setThemeMode("system"); showThemeDialog = false }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) {
                    Text("Cancel", color = themeOnSurfaceVariant())
                }
            }
        )
    }

    // Time picker dialog
    if (showTimePicker) {
        val timeParts = uiState.reminderTime.split(":")
        val hour = timeParts.getOrNull(0)?.toIntOrNull() ?: 9
        val minute = timeParts.getOrNull(1)?.toIntOrNull() ?: 0
        
        TimePickerDialog(
            initialHour = hour,
            initialMinute = minute,
            onDismiss = { showTimePicker = false },
            onTimeSelected = { h, m ->
                viewModel.setReminderTime(String.format("%02d:%02d", h, m))
                showTimePicker = false
            }
        )
    }

    // Freeze count dialog
    if (showFreezeDialog) {
        AlertDialog(
            onDismissRequest = { showFreezeDialog = false },
            containerColor = themeSurfaceElevated(),
            title = {
                Text("Streak Freezes", color = themeOnBackground(), fontWeight = FontWeight.SemiBold)
            },
            text = {
                Column {
                    Text(
                        "Freezes forgive forgotten days: up to this many unmarked days in a row won't break your streaks. Explicitly failed days still count.",
                        color = themeOnSurfaceVariant()
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        IconButton(
                            onClick = { viewModel.setFreezeCount((uiState.freezeCount - 1).coerceAtLeast(0)) },
                            enabled = uiState.freezeCount > 0
                        ) { Icon(Icons.Default.Remove, "Fewer freezes", tint = themeOnBackground()) }
                        Text(
                            "${uiState.freezeCount}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 22.dp)
                        )
                        IconButton(
                            onClick = { viewModel.setFreezeCount((uiState.freezeCount + 1).coerceAtMost(10)) },
                            enabled = uiState.freezeCount < 10
                        ) { Icon(Icons.Default.Add, "More freezes", tint = themeOnBackground()) }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFreezeDialog = false }) {
                    Text("Done", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    // Delete-all-data confirmation
    if (showDeleteDataDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDataDialog = false },
            containerColor = themeSurfaceElevated(),
            title = {
                Text("Erase everything?", color = themeOnBackground(), fontWeight = FontWeight.SemiBold)
            },
            text = {
                Text(
                    "This permanently deletes all habits, history, streaks, achievements and settings from this device. This cannot be undone.",
                    color = themeOnSurfaceVariant()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteAllData()
                    showDeleteDataDialog = false
                }) {
                    Text("Delete everything", color = Error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDataDialog = false }) {
                    Text("Keep my data", color = themeOnSurfaceVariant())
                }
            }
        )
    }
}

@Composable
private fun ThemeOption(
    label: String,
    value: String,
    currentValue: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RadioButton(
            selected = value == currentValue,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = MaterialTheme.colorScheme.primary,
                unselectedColor = themeOnSurfaceVariant()
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = themeOnBackground()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onTimeSelected: (Int, Int) -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = themeSurfaceElevated(),
        title = {
            Text("Select Reminder Time", color = themeOnBackground(), fontWeight = FontWeight.SemiBold)
        },
        text = {
            TimePicker(
                state = timePickerState,
                colors = TimePickerDefaults.colors(
                    selectorColor = MaterialTheme.colorScheme.primary,
                    containerColor = themeSurfaceVariant()
                )
            )
        },
        confirmButton = {
            TextButton(onClick = { onTimeSelected(timePickerState.hour, timePickerState.minute) }) {
                Text("OK", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = themeOnSurfaceVariant())
            }
        }
    )
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
    )
}

@Composable
private fun SettingsItem(
    icon: String,
    title: String,
    subtitle: String,
    trailing: @Composable () -> Unit,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(themeSurface())
            .border(1.dp, themeOutline(), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(icon, fontSize = 20.sp)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = themeOnBackground())
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = themeOnSurfaceMuted())
        }
        trailing()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccentColorPicker(
    selectedColor: String,
    onColorSelected: (String) -> Unit
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HabitColorHex.forEach { hex ->
            val color = hexToColor(hex)
            val isSelected = hex == selectedColor
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (isSelected) 3.dp else 1.dp,
                        color = if (isSelected) Color.White else themeOutline(),
                        shape = CircleShape
                    )
                    .clickable { onColorSelected(hex) },
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Selected",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
