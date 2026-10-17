package com.hostel.habo_minimalhabittracker.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.app.NotificationManagerCompat
import com.hostel.habo_minimalhabittracker.HabitApp
import com.hostel.habo_minimalhabittracker.data.model.Habit
import com.hostel.habo_minimalhabittracker.domain.HabitDraftValidation
import com.hostel.habo_minimalhabittracker.ui.components.*
import com.hostel.habo_minimalhabittracker.ui.theme.HabitColorHex
import com.hostel.habo_minimalhabittracker.ui.theme.hexToColor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditHabitScreen(habitId: Long?, onBack: () -> Unit) {
    val context = LocalContext.current
    val repository = (context.applicationContext as HabitApp).repository
    val c = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var step by rememberSaveable(habitId) { mutableIntStateOf(0) }
    var name by rememberSaveable(habitId) { mutableStateOf("") }
    var emoji by rememberSaveable(habitId) { mutableStateOf("✨") }
    var color by rememberSaveable(habitId) { mutableStateOf(HabitColorHex.first()) }
    var type by rememberSaveable(habitId) { mutableStateOf("CHECK") }
    var target by rememberSaveable(habitId) { mutableStateOf("8") }
    var minutes by rememberSaveable(habitId) { mutableStateOf("10") }
    var unit by rememberSaveable(habitId) { mutableStateOf("glasses") }
    var frequency by rememberSaveable(habitId) { mutableStateOf("DAILY") }
    var daysCsv by rememberSaveable(habitId) { mutableStateOf("") }
    var reminder by rememberSaveable(habitId) { mutableStateOf("") }
    var note by rememberSaveable(habitId) { mutableStateOf("") }
    var hydrated by rememberSaveable(habitId) { mutableStateOf(false) }
    var dirty by rememberSaveable(habitId) { mutableStateOf(false) }
    var existing by remember(habitId) { mutableStateOf<Habit?>(null) }
    var loading by remember(habitId) { mutableStateOf(habitId != null) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var retry by remember { mutableIntStateOf(0) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var appearance by remember { mutableStateOf(false) }
    var leave by remember { mutableStateOf(false) }
    var permissionMessage by remember { mutableStateOf<String?>(null) }
    val days = daysCsv.split(',').mapNotNull(String::toIntOrNull).filter { it in 1..7 }.toSet()
    val scroll = rememberScrollState()
    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionMessage = if (granted) null else "Notifications are off. You can allow them in Android settings."
    }
    fun back() { if (!saving) { if (step > 0) { step = 0; error = null } else if (dirty) leave = true else onBack() } }
    BackHandler { back() }
    LaunchedEffect(step) { scroll.scrollTo(0) }
    LaunchedEffect(habitId, retry) {
        if (habitId == null) return@LaunchedEffect
        loading = true; loadError = null
        try {
            val h = repository.getHabitById(habitId)
            if (h == null) loadError = "This habit is no longer available."
            else {
                existing = h
                if (!hydrated) {
                    name = h.name; emoji = h.emoji; color = h.colorHex; type = h.trackingType
                    target = h.targetCount.toString(); minutes = h.targetMinutes.toString(); unit = h.unit
                    frequency = h.frequency; daysCsv = h.customDays; reminder = h.reminderTime; note = h.note; hydrated = true
                }
            }
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { loadError = "Couldn't load this habit. Please try again." }
        finally { loading = false }
    }
    Box(Modifier.fillMaxSize().background(c.background).imePadding(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 680.dp).fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { back() }, enabled = !saving) { Icon(Icons.Outlined.ArrowBack, "Back") }
                Text(if (habitId == null) "New habit" else "Edit habit", style = MaterialTheme.typography.titleLarge,
                    color = c.onBackground, modifier = Modifier.weight(1f))
                Text("${step + 1} of 2", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant, modifier = Modifier.padding(end = 16.dp))
            }
            Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(2) { index -> Box(Modifier.weight(1f).height(3.dp).clip(CircleShape).background(if (index <= step) c.primary else c.outlineVariant)) }
            }
            Column(Modifier.weight(1f, fill = false).verticalScroll(scroll).padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (loading) CircularProgressIndicator(Modifier.size(28.dp))
                loadError?.let { message ->
                    Text(message, color = c.error); TextButton(onClick = { retry++ }) { Text("Try again") }
                }
                Text(if (step == 0) "What would you like to do?" else "Make it part of your week.",
                    style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = c.onBackground)
                if (step == 0) {
                    OutlinedTextField(name, { name = it.take(120); dirty = true; error = null },
                        label = { Text("Habit name") }, placeholder = { Text("e.g. Read before bed") }, singleLine = true,
                        enabled = !loading && loadError == null && !saving, shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences), modifier = Modifier.fillMaxWidth())
                    if (habitId == null) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Read" to "📚", "Walk" to "🚶", "Hydrate" to "💧").forEach { (label, icon) ->
                                SuggestionChip(onClick = {
                                    name = when (label) { "Read" -> "Read a few pages"; "Walk" -> "Go for a walk"; else -> "Drink water" }
                                    emoji = icon; dirty = true; error = null
                                    if (label == "Hydrate") { type = "COUNT"; target = "8"; unit = "glasses" }
                                    else if (label == "Walk") { type = "TIMER"; minutes = "20" } else type = "CHECK"
                                }, label = { Text(label) }, icon = { Icon(habitSymbol(icon), null, Modifier.size(16.dp)) })
                            }
                        }
                    }
                    SectionLabel("How will you track it?")
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("CHECK" to "Check-in", "COUNT" to "Count", "TIMER" to "Timer").forEach { (key, label) ->
                            val selected = type == key
                            Surface(onClick = { type = key; dirty = true; error = null }, modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp), color = if (selected) c.primaryContainer else c.surface,
                                border = BorderStroke(1.dp, if (selected) c.primary else c.outlineVariant)) {
                                Column(Modifier.padding(vertical = 12.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(when (key) { "COUNT" -> Icons.Outlined.Add; "TIMER" -> Icons.Outlined.Timer; else -> Icons.Outlined.CheckCircle },
                                        null, Modifier.size(20.dp), tint = if (selected) c.onPrimaryContainer else c.onSurfaceVariant)
                                    Spacer(Modifier.height(6.dp))
                                    Text(label, style = MaterialTheme.typography.bodyMedium, color = if (selected) c.onPrimaryContainer else c.onSurface)
                                }
                            }
                        }
                    }
                    when (type) {
                        "COUNT" -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(target, { target = it.filter(Char::isDigit).take(4); dirty = true; error = null },
                                label = { Text("Daily target") }, singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                            OutlinedTextField(unit, { unit = it.take(40); dirty = true; error = null }, label = { Text("Unit") },
                                placeholder = { Text("pages, glasses") }, singleLine = true, modifier = Modifier.weight(1.4f), shape = RoundedCornerShape(12.dp))
                        }
                        "TIMER" -> OutlinedTextField(minutes, { minutes = it.filter(Char::isDigit).take(3); dirty = true; error = null },
                            label = { Text("Minutes per session") }, supportingText = { Text("Complete the timer to record a successful session.") }, singleLine = true,
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        else -> Text("A single tap records your daily check-in.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                    }
                    HorizontalDivider(color = c.outlineVariant)
                    Surface(onClick = { appearance = true }, shape = RoundedCornerShape(12.dp), color = c.surface,
                        border = BorderStroke(1.dp, c.outlineVariant)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            HabitGlyph(emoji)
                            Column(Modifier.weight(1f)) {
                                Text("Make it yours", style = MaterialTheme.typography.titleMedium, color = c.onSurface)
                                Text("Choose an icon and colour", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                            }
                            Box(Modifier.size(16.dp).clip(CircleShape).background(hexToColor(color)))
                            Icon(Icons.Outlined.ChevronRight, null, tint = c.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    }
                } else {
                    SectionLabel("Repeat")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("DAILY" to "Every day", "WEEKDAYS" to "Weekdays", "WEEKENDS" to "Weekends", "WEEKLY" to "Weekly", "CUSTOM" to "Custom").forEach { (key, label) ->
                            FilterChip(selected = frequency == key, onClick = {
                                frequency = key; dirty = true; error = null
                                if (key == "WEEKLY" && daysCsv.isBlank()) daysCsv = LocalDate.now().dayOfWeek.value.toString()
                            }, label = { Text(label) })
                        }
                    }
                    if (frequency in setOf("WEEKLY", "CUSTOM")) {
                        Text("Choose days", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                        FlowRow {
                            listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEachIndexed { i, label ->
                                val day = i + 1
                                FilterChip(selected = day in days, onClick = {
                                    daysCsv = (if (day in days) days - day else days + day).sorted().joinToString(","); dirty = true; error = null
                                }, label = { Text(label) }, modifier = Modifier.padding(end = 4.dp).heightIn(min = 48.dp))
                            }
                        }
                    }
                    HorizontalDivider(color = c.outlineVariant)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Reminder", style = MaterialTheme.typography.titleMedium, color = c.onSurface)
                            Text("Optional. Make room for your habit.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                        }
                        Switch(checked = reminder.isNotBlank(), onCheckedChange = { enabled ->
                            reminder = if (enabled) "09:00" else ""; dirty = true
                            if (enabled && Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            else if (enabled && !NotificationManagerCompat.from(context).areNotificationsEnabled()) permissionMessage = "Notifications are off. You can allow them in Android settings."
                        })
                    }
                    if (reminder.isNotBlank()) {
                        OutlinedButton(onClick = {
                            val parts = reminder.split(':')
                            TimePickerDialog(context, { _, h, m -> reminder = String.format(Locale.ROOT, "%02d:%02d", h, m); dirty = true },
                                parts.getOrNull(0)?.toIntOrNull() ?: 9, parts.getOrNull(1)?.toIntOrNull() ?: 0, android.text.format.DateFormat.is24HourFormat(context)).show()
                        }, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                            Icon(Icons.Outlined.Schedule, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text(reminder)
                        }
                        Text("Delivery may be delayed by Android's battery settings.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                    }
                    permissionMessage?.let { message ->
                        Text(message, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                        TextButton(onClick = { context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)) }) { Text("Open notification settings") }
                    }
                    OutlinedTextField(note, { note = it.take(2000); dirty = true }, label = { Text("Note (optional)") },
                        placeholder = { Text("A useful reminder to yourself") }, minLines = 2, maxLines = 4,
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                }
                error?.let { Text(it, color = c.error, style = MaterialTheme.typography.bodyMedium) }
            }
            Surface(color = c.background) {
                Button(onClick = {
                    error = HabitDraftValidation.identity(name, type, target, minutes, unit)
                    if (error != null) { step = 0; return@Button }
                    if (step == 0) { step = 1; return@Button }
                    error = HabitDraftValidation.schedule(frequency, days)
                    if (error != null) return@Button
                    saving = true
                    val h = (existing ?: Habit(name = name.trim())).copy(name = name.trim(), emoji = emoji, colorHex = color,
                        trackingType = type, targetCount = if (type == "COUNT") target.toInt() else 1,
                        unit = if (type == "COUNT") unit.trim() else "", targetMinutes = minutes.toIntOrNull()?.coerceIn(1, 360) ?: 10,
                        frequency = frequency, customDays = days.sorted().joinToString(","), reminderTime = reminder,
                        reminderDays = when (frequency) { "WEEKDAYS" -> "1,2,3,4,5"; "WEEKENDS" -> "6,7"; "WEEKLY", "CUSTOM" -> days.sorted().joinToString(","); else -> "1,2,3,4,5,6,7" }, note = note.trim())
                    scope.launch {
                        try {
                            if (habitId == null) repository.insertHabit(h) else repository.updateHabit(h)
                            dirty = false; onBack()
                        } catch (e: CancellationException) { throw e }
                        catch (e: Exception) { error = "Couldn't save this habit. Your changes are still here. Please try again." }
                        finally { saving = false }
                    }
                }, enabled = !loading && loadError == null && !saving,
                    shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp).heightIn(min = 52.dp)) {
                    if (saving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = c.onPrimary)
                    else Text(if (step == 0) "Continue" else if (habitId == null) "Create habit" else "Save changes", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
    if (appearance) AlertDialog(onDismissRequest = { appearance = false }, title = { Text("Make it yours") },
        text = {
            Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Icon", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    habitIconChoices.forEach { (value, label) ->
                        IconToggleButton(checked = emoji == value, onCheckedChange = { emoji = value; dirty = true },
                            colors = IconButtonDefaults.iconToggleButtonColors(checkedContainerColor = c.primaryContainer, checkedContentColor = c.onPrimaryContainer)) {
                            Icon(habitSymbol(value), label)
                        }
                    }
                }
                Text("Colour", style = MaterialTheme.typography.titleMedium)
                FlowRow {
                    HabitColorHex.forEachIndexed { index, hex ->
                        IconToggleButton(checked = color == hex, onCheckedChange = { color = hex; dirty = true },
                            modifier = Modifier.semantics { contentDescription = "Colour ${index + 1}" }) {
                            Box(Modifier.size(28.dp).clip(CircleShape).background(hexToColor(hex)), contentAlignment = Alignment.Center) {
                                if (color == hex) Icon(Icons.Outlined.Check, "Colour ${index + 1}, selected", tint = Color(0xFF191D2B), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }, confirmButton = { TextButton(onClick = { appearance = false }) { Text("Done") } })
    if (leave) AlertDialog(onDismissRequest = { leave = false }, title = { Text("Discard your changes?") },
        text = { Text("Your habit hasn't been saved yet.") },
        confirmButton = { TextButton(onClick = { leave = false; onBack() }) { Text("Discard", color = c.error) } },
        dismissButton = { TextButton(onClick = { leave = false }) { Text("Keep editing") } })
}
