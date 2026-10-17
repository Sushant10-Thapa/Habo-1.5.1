package com.hostel.habo_minimalhabittracker.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.hostel.habo_minimalhabittracker.data.model.Habit
import com.hostel.habo_minimalhabittracker.ui.theme.*
import com.hostel.habo_minimalhabittracker.viewmodel.TodayViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchivedHabitsScreen(
    onBack: () -> Unit,
    onRestoreHabit: (Long) -> Unit
) {
    val viewModel: TodayViewModel = hiltViewModel()
    var archivedHabits by remember { mutableStateOf<List<Habit>>(emptyList()) }
    var showRestoreDialog by remember { mutableStateOf<Habit?>(null) }

    LaunchedEffect(Unit) {
        archivedHabits = viewModel.getArchivedHabits()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(themeBackground())
    ) {
        // Top bar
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
                text = "Past habits",
                style = MaterialTheme.typography.headlineMedium,
                color = themeOnBackground(),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        if (archivedHabits.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "📦", fontSize = 64.sp, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "No past habits yet",
                        style = MaterialTheme.typography.headlineSmall,
                        color = themeOnBackground(),
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Habits you archive will appear here.\nYou can restore them anytime.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = themeOnSurfaceMuted(),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(archivedHabits) { habit ->
                    ArchivedHabitCard(
                        habit = habit,
                        onRestore = { showRestoreDialog = habit },
                        onDelete = { viewModel.deleteHabit(habit) }
                    )
                }
            }
        }
    }

    // Restore confirmation dialog
    showRestoreDialog?.let { habit ->
        AlertDialog(
            onDismissRequest = { showRestoreDialog = null },
            containerColor = themeSurfaceElevated(),
            title = {
                Text("Restore Habit", color = themeOnBackground(), fontWeight = FontWeight.SemiBold)
            },
            text = {
                Text(
                    "Restore \"${habit.name}\" to your active habits?",
                    color = themeOnSurfaceVariant()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.restoreHabit(habit.id)
                    showRestoreDialog = null
                    onRestoreHabit(habit.id)
                }) {
                    Text("Restore", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreDialog = null }) {
                    Text("Cancel", color = themeOnSurfaceVariant())
                }
            }
        )
    }
}

@Composable
private fun ArchivedHabitCard(
    habit: Habit,
    onRestore: () -> Unit,
    onDelete: () -> Unit
) {
    val habitColor = hexToColor(habit.colorHex)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = themeSurface()),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Emoji
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(habitColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(habit.emoji, fontSize = 24.sp)
            }

            // Name + frequency
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    habit.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = themeOnBackground(),
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    frequencyLabel(habit.frequency, habit.customDays),
                    style = MaterialTheme.typography.bodySmall,
                    color = themeOnSurfaceMuted()
                )
            }

            // Actions
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onRestore) {
                    Icon(
                        Icons.Default.Restore,
                        contentDescription = "Restore",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private fun frequencyLabel(frequency: String, customDays: String): String {
    return when (frequency) {
        "DAILY" -> "Every day"
        "WEEKDAYS" -> "Weekdays (Mon-Fri)"
        "WEEKENDS" -> "Weekends (Sat-Sun)"
        "WEEKLY" -> "Once a week"
        "CUSTOM" -> {
            val dayNames = customDays.split(",").mapNotNull {
                when (it.trim()) {
                    "1" -> "Mon"; "2" -> "Tue"; "3" -> "Wed"; "4" -> "Thu"
                    "5" -> "Fri"; "6" -> "Sat"; "7" -> "Sun"; else -> null
                }
            }
            dayNames.joinToString(", ")
        }
        else -> frequency
    }
}
