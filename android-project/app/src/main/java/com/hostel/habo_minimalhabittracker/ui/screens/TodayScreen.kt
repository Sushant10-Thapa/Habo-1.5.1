package com.hostel.habo_minimalhabittracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hostel.habo_minimalhabittracker.data.model.Achievement
import com.hostel.habo_minimalhabittracker.data.model.HabitOutcome
import com.hostel.habo_minimalhabittracker.data.model.HabitTrackingType
import com.hostel.habo_minimalhabittracker.domain.StreakRank
import com.hostel.habo_minimalhabittracker.ui.components.*
import com.hostel.habo_minimalhabittracker.viewmodel.HabitWithStatus
import com.hostel.habo_minimalhabittracker.viewmodel.TodayViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun TodayScreen(onAddHabit: () -> Unit, onEditHabit: (Long) -> Unit, onHabitDetail: (Long) -> Unit,
    onNavigateToStats: () -> Unit, onNavigateToSettings: () -> Unit) {
    val vm: TodayViewModel = hiltViewModel()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val timer by vm.timerState.collectAsStateWithLifecycle()
    val c = MaterialTheme.colorScheme
    val snackbar = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current
    var filter by rememberSaveable { mutableStateOf("All") }
    var achievement by remember { mutableStateOf<Achievement?>(null) }
    LaunchedEffect(Unit) { vm.achievementEvent.collect { achievement = it } }
    LaunchedEffect(Unit) { vm.timerFinished.collect { snackbar.showSnackbar("$it completed") } }
    LaunchedEffect(Unit) { vm.checkInMessage.collect { snackbar.showSnackbar(it) } }
    val visible = remember(state.habits, filter) { state.habits.filter {
        when (filter) { "To do" -> it.outcome != HabitOutcome.SUCCESS; "Done" -> it.outcome == HabitOutcome.SUCCESS; else -> true }
    } }
    Box(Modifier.fillMaxSize().background(c.background), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 840.dp).fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(if (state.selectedDate == state.today) "Today" else state.selectedDate.format(DateTimeFormatter.ofPattern("EEE, d MMM")),
                        style = MaterialTheme.typography.headlineLarge, color = c.onBackground, fontWeight = FontWeight.Bold)
                    Text(state.selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")), style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                }
                IconButton(onClick = onAddHabit) { Icon(Icons.Outlined.Add, "Create a habit", tint = c.primary) }
                IconButton(onClick = onNavigateToSettings) { Icon(Icons.Outlined.Settings, "Settings", tint = c.onSurfaceVariant) }
            }
            if (state.isLoading) Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            else LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (state.showWeeklyView) item { CompactWeek(state.selectedDate, state.today, state.weekStartsOnMonday, vm::selectDate) }
                if (state.selectedDate != state.today) item {
                    Surface(color = c.surfaceVariant, shape = RoundedCornerShape(10.dp)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Outlined.Lock, null, Modifier.size(18.dp), tint = c.onSurfaceVariant)
                            Text("Past check-ins are read-only. Only today can be updated.",
                                style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                        }
                    }
                }
                item {
                    Surface(shape = RoundedCornerShape(12.dp), color = c.surface, border = BorderStroke(1.dp, c.outlineVariant)) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${state.completedCount} of ${state.totalCount} complete", style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold, color = c.onSurface, modifier = Modifier.weight(1f))
                                IconButton(onClick = onNavigateToStats, modifier = Modifier.size(44.dp)) { Icon(Icons.Outlined.BarChart, "View insights", tint = c.primary) }
                            }
                            LinearProgressIndicator(progress = { if (state.totalCount == 0) 0f else state.completedCount.toFloat() / state.totalCount },
                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape), color = c.primary, trackColor = c.surfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            Text(when {
                                state.totalCount == 0 -> "Nothing scheduled for this day."
                                state.completedCount == state.totalCount -> "All done. Enjoy the rest of your day."
                                else -> "${state.totalCount - state.completedCount} left. Take them one at a time."
                            }, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                        }
                    }
                }
                if (state.habits.isNotEmpty()) item {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("All", "To do", "Done").forEach { label -> FilterChip(selected = filter == label, onClick = { filter = label }, label = { Text(label) }) }
                    }
                }
                if (state.habits.isEmpty()) item {
                    Column(Modifier.fillMaxWidth().padding(vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("A little room for something good.", style = MaterialTheme.typography.headlineSmall, color = c.onBackground)
                        Text("Add a habit, or find your existing routines in Habits.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                        TextButton(onClick = onAddHabit) { Icon(Icons.Outlined.Add, null, Modifier.size(18.dp)); Text(" Create a habit") }
                    }
                } else if (visible.isEmpty()) item {
                    Text(if (filter == "Done") "Your completed habits will appear here." else "You're up to date with this list.",
                        modifier = Modifier.padding(vertical = 16.dp), color = c.onSurfaceVariant)
                }
                items(visible, key = { it.habit.id }) { row ->
                    CompactDailyCard(row, state.selectedDate == state.today,
                        { onHabitDetail(row.habit.id) }, { onEditHabit(row.habit.id) },
                        { outcome -> haptic.performHapticFeedback(HapticFeedbackType.LongPress); vm.markOutcome(row.habit.id, outcome) },
                        { vm.incrementCount(row.habit.id, row.habit.targetCount) }, { vm.decrementCount(row.habit.id, row.habit.targetCount) },
                        { vm.openTimer(row.habit.id) })
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(16.dp))
    }
    timer?.let { HabitTimerSheet(it, vm::toggleTimer, vm::resetTimer, vm::closeTimer) }
    if (state.showMilestoneAnimation) achievement?.let { unlocked ->
        val rank = StreakRank.fromStreak(unlocked.streakThreshold)
        AlertDialog(onDismissRequest = { achievement = null }, title = { Text("${rank.displayName} unlocked") },
            text = { Text("${unlocked.streakThreshold} successful days. That's a routine worth keeping.") },
            confirmButton = { TextButton(onClick = { achievement = null }) { Text("Nice") } })
    }
}

@Composable
private fun CompactWeek(selected: LocalDate, today: LocalDate, monday: Boolean, onSelect: (LocalDate) -> Unit) {
    val c = MaterialTheme.colorScheme
    val first = TodayViewModel.weekStartFor(selected, monday)
    Column {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onSelect(selected.minusWeeks(1)) }) { Icon(Icons.Outlined.ChevronLeft, "Previous week", Modifier.size(20.dp)) }
            Text(if (first == TodayViewModel.weekStartFor(today, monday)) "This week" else first.format(DateTimeFormatter.ofPattern("d MMM")),
                style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant, modifier = Modifier.weight(1f))
            if (selected != today) TextButton(onClick = { onSelect(today) }) { Text("Today") }
            IconButton(onClick = { onSelect(minOf(selected.plusWeeks(1), today)) }, enabled = first.plusDays(6).isBefore(today)) {
                Icon(Icons.Outlined.ChevronRight, "Next week", Modifier.size(20.dp))
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items((0..6).map { first.plusDays(it.toLong()) }, key = { it.toString() }) { date ->
                val active = date == selected
                Surface(onClick = { onSelect(date) }, enabled = !date.isAfter(today), shape = RoundedCornerShape(10.dp),
                    color = if (active) c.primary else c.surface, border = BorderStroke(1.dp, if (active) c.primary else c.outlineVariant),
                    modifier = Modifier.width(44.dp).heightIn(min = 56.dp)) {
                    Column(Modifier.padding(vertical = 7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(date.format(DateTimeFormatter.ofPattern("EEEEE")), style = MaterialTheme.typography.bodySmall,
                            color = if (active) c.onPrimary else c.onSurfaceVariant)
                        Text(date.dayOfMonth.toString(), style = MaterialTheme.typography.titleMedium, color = if (active) c.onPrimary else c.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactDailyCard(row: HabitWithStatus, canEdit: Boolean, onOpen: () -> Unit, onEdit: () -> Unit,
    onOutcome: (HabitOutcome) -> Unit, plus: () -> Unit, minus: () -> Unit, onTimer: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val type = HabitTrackingType.from(row.habit.trackingType)
    val done = row.outcome == HabitOutcome.SUCCESS
    var menu by remember { mutableStateOf(false) }
    Surface(onClick = onOpen, color = c.surface, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, c.outlineVariant)) {
        Column(Modifier.padding(start = 12.dp, top = 8.dp, end = 4.dp, bottom = if (type == HabitTrackingType.CHECK) 8.dp else 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HabitGlyph(row.habit.emoji)
                Column(Modifier.weight(1f)) {
                    Text(row.habit.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = c.onSurface,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(when {
                        row.outcome == HabitOutcome.SKIPPED -> "Skipped"
                        row.outcome == HabitOutcome.FAILED -> "Missed"
                        done -> "Done" + if (row.streak > 1) " · ${row.streak} day streak" else ""
                        else -> habitGoalLabel(row.habit) + if (row.streak > 1) " · ${row.streak} day streak" else ""
                    }, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant, maxLines = 2)
                }
                if (type == HabitTrackingType.CHECK) IconToggleButton(checked = done, enabled = canEdit,
                    onCheckedChange = { onOutcome(if (it) HabitOutcome.SUCCESS else HabitOutcome.PENDING) }) {
                    Icon(if (done) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        if (done) "Reopen ${row.habit.name}" else "Mark ${row.habit.name} done", tint = if (!canEdit) c.onSurface.copy(alpha = .38f) else if (done) c.primary else c.onSurfaceVariant, modifier = Modifier.size(28.dp))
                }
                Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Outlined.MoreVert, "Options for ${row.habit.name}", tint = c.onSurfaceVariant) }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(text = { Text("Edit habit") }, onClick = { menu = false; onEdit() })
                        DropdownMenuItem(enabled = canEdit, text = { Text("Mark skipped") }, onClick = { menu = false; onOutcome(HabitOutcome.SKIPPED) })
                        DropdownMenuItem(enabled = canEdit, text = { Text("Mark missed") }, onClick = { menu = false; onOutcome(HabitOutcome.FAILED) })
                        if (row.outcome != HabitOutcome.PENDING) DropdownMenuItem(enabled = canEdit, text = { Text("Reset check-in") }, onClick = { menu = false; onOutcome(HabitOutcome.PENDING) })
                    }
                }
            }
            when (type) {
                HabitTrackingType.COUNT -> {
                    Row(Modifier.fillMaxWidth().padding(start = 2.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${row.count} / ${row.habit.targetCount} ${row.habit.unit}", style = MaterialTheme.typography.bodyMedium,
                            color = c.onSurfaceVariant, modifier = Modifier.weight(1f))
                        IconButton(onClick = minus, enabled = canEdit && row.count > 0) { Icon(Icons.Outlined.Remove, "Decrease ${row.habit.name}") }
                        FilledTonalIconButton(onClick = plus, enabled = canEdit) { Icon(Icons.Outlined.Add, "Increase ${row.habit.name}") }
                    }
                    LinearProgressIndicator(progress = { (row.count.toFloat() / row.habit.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().padding(end = 8.dp).height(4.dp).clip(CircleShape), color = c.primary, trackColor = c.surfaceVariant)
                }
                HabitTrackingType.TIMER -> {
                    OutlinedButton(onClick = onTimer, enabled = canEdit && !done, shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(end = 8.dp, top = 4.dp).heightIn(min = 44.dp)) {
                        Icon(if (done) Icons.Outlined.Check else Icons.Outlined.PlayArrow, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (done) "Session complete" else if (!canEdit) "Timer available for today only"
                            else if (row.elapsedSeconds > 0) "Continue · ${row.habit.targetMinutes} min" else "Start timer · ${row.habit.targetMinutes} min")
                    }
                }
                else -> Unit
            }
        }
    }
}
