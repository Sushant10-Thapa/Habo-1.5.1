package com.hostel.habo_minimalhabittracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hostel.habo_minimalhabittracker.data.model.Habit
import com.hostel.habo_minimalhabittracker.ui.components.*
import com.hostel.habo_minimalhabittracker.viewmodel.HabitLibraryViewModel

@Composable
fun HabitsListScreen(onAddHabit: () -> Unit, onEditHabit: (Long) -> Unit, onHabitDetail: (Long) -> Unit) {
    val vm: HabitLibraryViewModel = hiltViewModel()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val c = MaterialTheme.colorScheme
    var query by rememberSaveable { mutableStateOf("") }
    var kind by rememberSaveable { mutableStateOf("ALL") }
    var deleting by remember { mutableStateOf<Habit?>(null) }
    val visible = remember(state.habits, query, kind) { state.habits.filter {
        (kind == "ALL" || it.trackingType == kind) && it.name.contains(query.trim(), ignoreCase = true)
    } }
    Box(Modifier.fillMaxSize().background(c.background), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 840.dp).fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Your habits", style = MaterialTheme.typography.headlineLarge, color = c.onBackground, fontWeight = FontWeight.Bold)
                    Text("${state.habits.size} active · All your routines, in one place", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                }
                FilledTonalButton(onClick = onAddHabit, contentPadding = PaddingValues(horizontal = 12.dp), shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Outlined.Add, null, Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)); Text("New")
                }
            }
            OutlinedTextField(query, { query = it }, singleLine = true, placeholder = { Text("Search habits") },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Outlined.Close, "Clear search") } },
                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("ALL" to "All", "CHECK" to "Check-in", "COUNT" to "Count", "TIMER" to "Timer")) { (key, label) ->
                    FilterChip(selected = kind == key, onClick = { kind = key }, label = { Text(label) })
                }
            }
            when {
                state.loading -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                state.error != null && state.habits.isEmpty() -> Column(Modifier.padding(20.dp)) {
                    Text(state.error!!, color = c.error); TextButton(onClick = vm::load) { Text("Try again") }
                }
                visible.isEmpty() -> Column(Modifier.fillMaxWidth().weight(1f).padding(24.dp), verticalArrangement = Arrangement.Center) {
                    Icon(Icons.Outlined.CheckCircle, null, Modifier.size(36.dp), tint = c.primary)
                    Spacer(Modifier.height(12.dp))
                    Text(if (state.habits.isEmpty()) "Start with one habit." else "No matching habits", style = MaterialTheme.typography.headlineSmall, color = c.onBackground)
                    Spacer(Modifier.height(8.dp))
                    Text(if (state.habits.isEmpty()) "Something small that you want to make time for." else "Try a different name or tracking type.", color = c.onSurfaceVariant)
                    if (state.habits.isEmpty()) TextButton(onClick = onAddHabit) { Text("Create a habit") }
                    else TextButton(onClick = { query = ""; kind = "ALL" }) { Text("Clear filters") }
                }
                else -> LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(visible, key = { it.id }) { habit ->
                        LibraryRow(habit, { onHabitDetail(habit.id) }, { onEditHabit(habit.id) }, { vm.archive(habit) }, { deleting = habit })
                    }
                }
            }
            state.error?.let { message ->
                if (state.habits.isNotEmpty()) Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(message, Modifier.weight(1f), color = c.error); TextButton(onClick = vm::clearError) { Text("Dismiss") }
                }
            }
        }
    }
    deleting?.let { habit -> AlertDialog(onDismissRequest = { deleting = null },
        title = { Text("Delete ${habit.name}?") }, text = { Text("This also deletes its check-in history. To keep that history, archive the habit instead.") },
        confirmButton = { TextButton(onClick = { vm.delete(habit); deleting = null }) { Text("Delete habit", color = c.error) } },
        dismissButton = { TextButton(onClick = { deleting = null }) { Text("Keep habit") } }) }
}

@Composable
private fun LibraryRow(habit: Habit, onOpen: () -> Unit, onEdit: () -> Unit, onArchive: () -> Unit, onDelete: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    val c = MaterialTheme.colorScheme
    Surface(onClick = onOpen, shape = RoundedCornerShape(12.dp), color = c.surface, border = BorderStroke(1.dp, c.outlineVariant)) {
        Row(Modifier.fillMaxWidth().padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HabitGlyph(habit.emoji)
            Column(Modifier.weight(1f)) {
                Text(habit.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = c.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text("${habitScheduleLabel(habit)} · ${habitGoalLabel(habit)}", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Box {
                IconButton(onClick = { menu = true }) { Icon(Icons.Outlined.MoreVert, "Options for ${habit.name}", tint = c.onSurfaceVariant) }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(text = { Text("Edit habit") }, onClick = { menu = false; onEdit() }, leadingIcon = { Icon(Icons.Outlined.Edit, null) })
                    DropdownMenuItem(text = { Text("Archive") }, onClick = { menu = false; onArchive() }, leadingIcon = { Icon(Icons.Outlined.Archive, null) })
                    DropdownMenuItem(text = { Text("Delete", color = c.error) }, onClick = { menu = false; onDelete() }, leadingIcon = { Icon(Icons.Outlined.DeleteOutline, null, tint = c.error) })
                }
            }
        }
    }
}
