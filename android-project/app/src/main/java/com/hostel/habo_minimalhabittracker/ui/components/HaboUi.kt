package com.hostel.habo_minimalhabittracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hostel.habo_minimalhabittracker.data.model.Habit
import com.hostel.habo_minimalhabittracker.data.model.HabitTrackingType

fun habitSymbol(value: String): ImageVector = when (value) {
    "📚", "📖" -> Icons.Outlined.MenuBook
    "💧" -> Icons.Outlined.WaterDrop
    "🏃", "🚶", "🚴" -> Icons.Outlined.DirectionsWalk
    "🧘", "🌿" -> Icons.Outlined.SelfImprovement
    "💪" -> Icons.Outlined.FitnessCenter
    "🌙", "🛌" -> Icons.Outlined.Bedtime
    "🎧", "🎵" -> Icons.Outlined.Headphones
    "✍️", "🧠" -> Icons.Outlined.EditNote
    "🍎", "🥗" -> Icons.Outlined.Restaurant
    else -> Icons.Outlined.CheckCircle
}

val habitIconChoices = listOf("📚" to "Reading", "💧" to "Water", "🚶" to "Walking",
    "🧘" to "Mindfulness", "💪" to "Exercise", "🌙" to "Sleep", "🎧" to "Focus",
    "✍️" to "Writing", "🍎" to "Nutrition", "✨" to "General")

@Composable
fun HabitGlyph(value: String, modifier: Modifier = Modifier) {
    Box(modifier.size(40.dp).clip(RoundedCornerShape(10.dp))
        .background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
        Icon(habitSymbol(value), null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(21.dp))
    }
}

fun habitScheduleLabel(habit: Habit): String = when (habit.frequency) {
    "DAILY" -> "Every day"
    "WEEKDAYS" -> "Weekdays"
    "WEEKENDS" -> "Weekends"
    else -> habit.customDays.split(',').mapNotNull(String::toIntOrNull).sorted()
        .mapNotNull { listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").getOrNull(it - 1) }
        .joinToString(", ").ifBlank { "Custom schedule" }
}

fun habitGoalLabel(habit: Habit): String = when (HabitTrackingType.from(habit.trackingType)) {
    HabitTrackingType.CHECK -> "Daily check-in"
    HabitTrackingType.COUNT -> "${habit.targetCount} ${habit.unit.ifBlank { "times" }}"
    HabitTrackingType.TIMER -> "${habit.targetMinutes} min"
}

@Composable
fun SectionLabel(title: String, supporting: String? = null) {
    Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground,
        fontWeight = FontWeight.SemiBold)
    if (supporting != null) {
        Spacer(Modifier.height(4.dp))
        Text(supporting, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
