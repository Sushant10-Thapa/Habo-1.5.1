package com.hostel.habo_minimalhabittracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hostel.habo_minimalhabittracker.data.model.HabitTrackingType
import com.hostel.habo_minimalhabittracker.domain.scoreLabel
import com.hostel.habo_minimalhabittracker.ui.components.OutcomeDonut
import com.hostel.habo_minimalhabittracker.ui.components.RankProgressCard
import com.hostel.habo_minimalhabittracker.ui.theme.*
import com.hostel.habo_minimalhabittracker.viewmodel.StatsViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun HabitDetailScreen(habitId: Long, onBack: () -> Unit, onEdit: () -> Unit) {
    val state by hiltViewModel<StatsViewModel>().uiState.collectAsStateWithLifecycle()
    val stats = state.habitStats.find { it.habit.id == habitId }
    Column(Modifier.fillMaxSize().background(themeBackground()).verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }; Spacer(Modifier.weight(1f)); IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Edit", tint = MaterialTheme.colorScheme.primary) }
        }
        if (stats == null) { Box(Modifier.fillMaxWidth().height(360.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }; return@Column }
        val habit = stats.habit; val accent = hexToColor(habit.colorHex); val type = HabitTrackingType.from(habit.trackingType)
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(color = accent.copy(.15f), shape = RoundedCornerShape(28.dp), border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(.28f))) { Box(Modifier.size(92.dp), contentAlignment = Alignment.Center) { Text(habit.emoji, fontSize = 44.sp) } }
            Spacer(Modifier.height(13.dp)); Text(habit.name, style = MaterialTheme.typography.headlineLarge, color = themeOnBackground(), fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
            Text("${frequencyLabel(habit.frequency, habit.customDays)} • ${type.label}", color = themeOnSurfaceMuted())
            if (type == HabitTrackingType.TIMER) Text("${habit.targetMinutes}-minute focus goal", color = accent, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(22.dp))
            RankProgressCard(stats.currentStreak, habit.name)
            Spacer(Modifier.height(14.dp))
            Card(colors = CardDefaults.cardColors(themeSurface()), border = androidx.compose.foundation.BorderStroke(1.dp, themeOutline()), shape = RoundedCornerShape(26.dp)) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(15.dp)) {
                    OutcomeDonut(stats.successCount, stats.failureCount, stats.skippedCount, stats.habitScore.toString(), "SCORE")
                    Column(Modifier.weight(1f)) {
                        Text(scoreLabel(stats.habitScore), style = MaterialTheme.typography.titleLarge, color = themeOnBackground(), fontWeight = FontWeight.Black)
                        Text("30-day habit score", color = themeOnSurfaceMuted())
                        Spacer(Modifier.height(12.dp)); BreakdownLine(Success, "Success", stats.successCount); BreakdownLine(Warning, "Skipped", stats.skippedCount); BreakdownLine(Error, "Failed / missed", stats.failureCount)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DetailStat("🔥", stats.currentStreak, "Current", accent, Modifier.weight(1f)); DetailStat("⚡", stats.longestStreak, "Best", Warning, Modifier.weight(1f)); DetailStat("✓", stats.totalCompletions, "Wins", Success, Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            Card(colors = CardDefaults.cardColors(themeSurface()), border = androidx.compose.foundation.BorderStroke(1.dp, themeOutline()), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Monthly rhythm", color = themeOnBackground(), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge); Text("${(stats.completionRate30Days * 100).toInt()}%", color = accent, fontWeight = FontWeight.Black) }
                    Text("Every mark is information, not a verdict.", color = themeOnSurfaceMuted(), style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(16.dp)); HabitCalendarHeatmap(stats.completedDates, accent)
                }
            }
            if (habit.note.isNotBlank()) { Spacer(Modifier.height(14.dp)); Surface(color = MaterialTheme.colorScheme.primary.copy(.09f), shape = RoundedCornerShape(20.dp), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(.18f)), modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(17.dp)) { Text("WHY THIS MATTERS", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall); Text(habit.note, color = themeOnBackground()) } } }
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable private fun BreakdownLine(color: Color, label: String, value: Int) { Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(8.dp).background(color, CircleShape)); Spacer(Modifier.width(7.dp)); Text(label, color = themeOnSurfaceVariant(), style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f)); Text(value.toString(), color = themeOnBackground(), fontWeight = FontWeight.Bold) } }
@Composable private fun DetailStat(icon: String, value: Int, label: String, color: Color, modifier: Modifier) { Card(modifier, colors = CardDefaults.cardColors(themeSurface()), border = androidx.compose.foundation.BorderStroke(1.dp, themeOutline()), shape = RoundedCornerShape(18.dp)) { Column(Modifier.fillMaxWidth().padding(vertical = 15.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text(icon); Text(value.toString(), color = color, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black); Text(label, color = themeOnSurfaceMuted(), style = MaterialTheme.typography.labelSmall) } } }

@Composable
private fun HabitCalendarHeatmap(completedDates: Set<String>, habitColor: Color) {
    val today = LocalDate.now(); val month = YearMonth.now(); val offset = month.atDay(1).dayOfWeek.value % 7
    Text(today.format(DateTimeFormatter.ofPattern("MMMM yyyy")), color = themeOnSurfaceVariant(), fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(10.dp)); Row(Modifier.fillMaxWidth()) { listOf("S","M","T","W","T","F","S").forEach { Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, color = themeOnSurfaceMuted(), style = MaterialTheme.typography.labelSmall) } }
    val rows = (offset + month.lengthOfMonth() + 6) / 7
    repeat(rows) { r -> Row(Modifier.fillMaxWidth()) { repeat(7) { c ->
        val day = r * 7 + c - offset + 1
        if (day !in 1..month.lengthOfMonth()) Spacer(Modifier.weight(1f).padding(3.dp)) else {
            val date = month.atDay(day); val done = date.toString() in completedDates; val isToday = date == today
            Box(Modifier.weight(1f).padding(3.dp).aspectRatio(1f).clip(RoundedCornerShape(9.dp)).background(if (done) habitColor else if (isToday) habitColor.copy(.15f) else themeSurfaceVariant()).border(if (isToday) 1.dp else 0.dp, if (isToday) habitColor else Color.Transparent, RoundedCornerShape(9.dp)), contentAlignment = Alignment.Center) {
                Text(day.toString(), color = if (done) Color.White else if (date.isAfter(today)) themeOnSurfaceMuted().copy(.35f) else themeOnSurfaceVariant(), style = MaterialTheme.typography.labelSmall, fontWeight = if (done || isToday) FontWeight.Bold else FontWeight.Normal)
            }
        }
    } } }
}

private fun frequencyLabel(frequency: String, customDays: String): String = when (frequency) {
    "DAILY" -> "Every day"; "WEEKDAYS" -> "Weekdays"; "WEEKENDS" -> "Weekends"; "WEEKLY" -> "Weekly"
    "CUSTOM" -> customDays.split(",").mapNotNull { listOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun").getOrNull((it.toIntOrNull() ?: 0) - 1) }.joinToString(", ")
    else -> frequency
}
