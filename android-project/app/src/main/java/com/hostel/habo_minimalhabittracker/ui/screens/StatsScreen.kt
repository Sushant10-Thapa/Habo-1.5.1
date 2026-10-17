package com.hostel.habo_minimalhabittracker.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hostel.habo_minimalhabittracker.domain.StreakRank
import com.hostel.habo_minimalhabittracker.domain.scoreLabel
import com.hostel.habo_minimalhabittracker.ui.components.OutcomeDonut
import com.hostel.habo_minimalhabittracker.ui.components.RankPill
import com.hostel.habo_minimalhabittracker.ui.components.RankProgressCard
import com.hostel.habo_minimalhabittracker.ui.components.RankRoadmapCard
import com.hostel.habo_minimalhabittracker.ui.theme.*
import com.hostel.habo_minimalhabittracker.viewmodel.HabitStats
import com.hostel.habo_minimalhabittracker.viewmodel.StatsViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun StatsScreen(onBack: () -> Unit, onHabitDetail: (Long) -> Unit) {
    val state by hiltViewModel<StatsViewModel>().uiState.collectAsStateWithLifecycle()
    if (state.isLoading) { Box(Modifier.fillMaxSize().background(themeBackground()), contentAlignment = Alignment.Center) { CircularProgressIndicator() }; return }
    LazyColumn(
        Modifier.fillMaxSize().background(themeBackground()),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Column(Modifier.statusBarsPadding()) {
            Text("YOUR PROGRESS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text("Insights that move you", style = MaterialTheme.typography.headlineLarge, color = themeOnBackground(), fontWeight = FontWeight.Black)
            Text("Thirty days of honest signals, not judgment.", color = themeOnSurfaceMuted())
        } }
        if (state.habitStats.isEmpty()) item { EmptyInsights() } else {
            item { ScoreHero(state.overallScore, state.successCount, state.failureCount, state.skippedCount, state.totalHabits) }
            item { RankProgressCard(state.rankStreak, state.rankStreakHabit) }
            item { WeeklyTrendCard(state.weeklyTrend) }
            item { PatternCard(state.bestStreakHabit, state.bestStreak, state.mostMissedDay) }
            item { RankRoadmapCard(state.rankStreak) }
            item { Text("Habit scores", style = MaterialTheme.typography.titleLarge, color = themeOnBackground(), fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 8.dp)) }
            items(state.habitStats, key = { it.habit.id }) { HabitScoreCard(it) { onHabitDetail(it.habit.id) } }
        }
    }
}

@Composable
private fun ScoreHero(score: Int, success: Int, failed: Int, skipped: Int, habits: Int) {
    Card(colors = CardDefaults.cardColors(themeSurface()), border = androidx.compose.foundation.BorderStroke(1.dp, themeOutline()), shape = RoundedCornerShape(28.dp)) {
        Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            OutcomeDonut(success, failed, skipped, score.toString(), "HABIT SCORE")
            Column(Modifier.weight(1f)) {
                Text(scoreLabel(score), style = MaterialTheme.typography.headlineSmall, color = themeOnBackground(), fontWeight = FontWeight.Black)
                Text("Across $habits active habits", color = themeOnSurfaceMuted())
                Spacer(Modifier.height(14.dp))
                LegendRow(Success, "Success", success)
                LegendRow(Warning, "Skipped", skipped)
                LegendRow(Error, "Failed / missed", failed)
            }
        }
    }
}

@Composable
private fun LegendRow(color: Color, label: String, value: Int) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).background(color, CircleShape)); Spacer(Modifier.width(7.dp)); Text(label, style = MaterialTheme.typography.labelMedium, color = themeOnSurfaceVariant(), modifier = Modifier.weight(1f)); Text(value.toString(), color = themeOnBackground(), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun WeeklyTrendCard(values: List<Float>) {
    val animated = values.map { animateFloatAsState(it, tween(650), label = "bar").value }
    val labels = (6 downTo 0).map { LocalDate.now().minusDays(it.toLong()).format(DateTimeFormatter.ofPattern("EE")).take(1) }
    Card(colors = CardDefaults.cardColors(themeSurface()), border = androidx.compose.foundation.BorderStroke(1.dp, themeOutline()), shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(18.dp)) {
            Text("Seven-day rhythm", style = MaterialTheme.typography.titleLarge, color = themeOnBackground(), fontWeight = FontWeight.Bold)
            Text("A softer view of your momentum", color = themeOnSurfaceMuted(), style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth().height(118.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                animated.forEachIndexed { index, value ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                        Box(Modifier.width(28.dp).height((18 + value * 72).dp).clip(RoundedCornerShape(10.dp)).background(if (index == values.lastIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(.25f)))
                        Spacer(Modifier.height(7.dp)); Text(labels[index], style = MaterialTheme.typography.labelSmall, color = themeOnSurfaceMuted())
                    }
                }
            }
        }
    }
}

@Composable
private fun PatternCard(best: String, streak: Int, missed: String) {
    Card(colors = CardDefaults.cardColors(MaterialTheme.colorScheme.primary.copy(.09f)), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(.2f)), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.padding(18.dp)) {
            Text("Personal pattern", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(8.dp))
            Text(if (best.isBlank()) "Keep checking in to reveal your pattern." else "$best is your anchor with a $streak-day best streak.", color = themeOnBackground(), fontWeight = FontWeight.SemiBold)
            Text("$missed is your best opportunity for a gentler reminder.", color = themeOnSurfaceMuted(), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun HabitScoreCard(stats: HabitStats, onClick: () -> Unit) {
    val accent = hexToColor(stats.habit.colorHex)
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), colors = CardDefaults.cardColors(themeSurface()), border = androidx.compose.foundation.BorderStroke(1.dp, themeOutline()), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.padding(17.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(color = accent.copy(.14f), shape = RoundedCornerShape(15.dp)) { Box(Modifier.size(50.dp), contentAlignment = Alignment.Center) { Text(stats.habit.emoji, fontSize = 25.sp) } }
                Column(Modifier.weight(1f)) {
                    Text(stats.habit.name, color = themeOnBackground(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    RankPill(StreakRank.fromStreak(stats.currentStreak), stats.currentStreak)
                }
                Column(horizontalAlignment = Alignment.End) { Text(stats.habitScore.toString(), color = accent, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black); Text("SCORE", color = themeOnSurfaceMuted(), style = MaterialTheme.typography.labelSmall) }
                Icon(Icons.Default.ChevronRight, null, tint = themeOnSurfaceMuted())
            }
            Spacer(Modifier.height(13.dp))
            LinearProgressIndicator({ stats.habitScore / 100f }, Modifier.fillMaxWidth().height(7.dp).clip(CircleShape), color = accent, trackColor = themeSurfaceVariant())
            Spacer(Modifier.height(13.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                MiniOutcome("✓", stats.successCount, "success", Success)
                MiniOutcome("↷", stats.skippedCount, "skipped", Warning)
                MiniOutcome("×", stats.failureCount, "failed", Error)
            }
        }
    }
}

@Composable
private fun MiniOutcome(icon: String, value: Int, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("$icon $value", color = color, fontWeight = FontWeight.Bold); Text(label, color = themeOnSurfaceMuted(), style = MaterialTheme.typography.labelSmall) }
}

@Composable
private fun EmptyInsights() { Column(Modifier.fillMaxWidth().padding(vertical = 72.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text("📈", fontSize = 52.sp); Text("Your story starts after the first check-in", color = themeOnBackground(), fontWeight = FontWeight.Bold); Text("Success, skip and fail all teach you something.", color = themeOnSurfaceMuted()) } }
