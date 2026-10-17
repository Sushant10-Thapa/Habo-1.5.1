package com.hostel.habo_minimalhabittracker.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hostel.habo_minimalhabittracker.ui.components.HaboWordmark
import kotlinx.coroutines.launch

private data class WelcomePage(val label: String, val title: String, val body: String)

private val welcomePages = listOf(
    WelcomePage("START SMALL", "Better habits.\nOne day at a time.",
        "Make space for what matters. Choose a habit, set your pace, and start with today."),
    WelcomePage("KEEP IT HONEST", "A check-in,\nnot a judgment.",
        "Done, skipped, or missed. Record how your day went and see what works for you."),
    WelcomePage("SEE YOUR PROGRESS", "Consistency\nyou can see.",
        "Follow your streaks and discover patterns in your habits. Progress builds over time."),
    WelcomePage("FIND YOUR RHYTHM", "Your routine.\nYour reminder.",
        "Set reminders for a time that works for you. Notifications are optional, and always in your control.")
)

@Composable
fun OnboardingScreen(onFinished: (openAddHabit: Boolean) -> Unit) {
    val pager = rememberPagerState(pageCount = { welcomePages.size })
    val scope = rememberCoroutineScope()
    val last = pager.currentPage == welcomePages.lastIndex
    var permissionGranted by remember { mutableStateOf(false) }
    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permissionGranted = it
    }
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 520.dp).fillMaxSize().padding(horizontal = 20.dp, vertical = 8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                HaboWordmark()
                TextButton(onClick = { onFinished(false) }) {
                    Text("Skip", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { index ->
                val page = welcomePages[index]
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(page.label, style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text(page.title, style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text(page.body, style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(20.dp))
                    WelcomePreview(index)
                    if (index == welcomePages.lastIndex && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                            enabled = !permissionGranted,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp)
                        ) { Text(if (permissionGranted) "Notifications enabled" else "Enable notifications") }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.clearAndSetSemantics { }) {
                    welcomePages.forEachIndexed { index, _ ->
                        Box(Modifier.size(if (pager.currentPage == index) 24.dp else 6.dp, 6.dp)
                            .clip(CircleShape).background(if (pager.currentPage == index) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant))
                    }
                }
                Text("${pager.currentPage + 1} of ${welcomePages.size}",
                    modifier = Modifier.clearAndSetSemantics { contentDescription = "Page ${pager.currentPage + 1} of ${welcomePages.size}" },
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(
                onClick = {
                    if (last) onFinished(true)
                    else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp), shape = RoundedCornerShape(12.dp)
            ) { Text(if (last) "Create my first habit" else "Continue", style = MaterialTheme.typography.titleMedium) }
            TextButton(onClick = { onFinished(false) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text("Explore Habo first", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Static product examples, deliberately excluded from touch and accessibility controls. */
@Composable
private fun WelcomePreview(page: Int) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = RoundedCornerShape(20.dp), color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant), modifier = Modifier.fillMaxWidth().clearAndSetSemantics { }) {
        Column(Modifier.padding(16.dp)) {
            Text(when (page) {
                0 -> "YOUR FIRST HABIT"
                1 -> "DAILY CHECK-IN"
                2 -> "YOUR CONSISTENCY"
                else -> "A MOMENT FOR YOU"
            }, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            Spacer(Modifier.height(20.dp))
            when (page) {
                0 -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(colors.primaryContainer), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Check, null, tint = colors.onPrimaryContainer, modifier = Modifier.size(22.dp))
                        }
                        Column {
                            Text("Read a little", style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                            Text("10 minutes · Every day", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    ExampleWeek(5)
                }
                1 -> {
                    Text("How did today go?", style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Done", "Skipped", "Missed").forEachIndexed { i, text ->
                            Surface(Modifier.weight(1f), shape = RoundedCornerShape(8.dp),
                                color = if (i == 0) colors.primary else colors.surfaceVariant) {
                                Text(text, modifier = Modifier.padding(vertical = 14.dp), textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (i == 0) colors.onPrimary else colors.onSurfaceVariant)
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("A fresh start, every day.", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                }
                2 -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("7", style = MaterialTheme.typography.displayLarge, color = colors.primary, fontWeight = FontWeight.Bold)
                        Column {
                            Text("day streak", style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                            Text("One check-in at a time.", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    ExampleWeek(7)
                }
                else -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(colors.primaryContainer), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Notifications, null, tint = colors.onPrimaryContainer)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Read a little", style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                            Text("Today, 8:00 PM", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    HorizontalDivider(color = colors.outlineVariant)
                    Spacer(Modifier.height(12.dp))
                    Text("A reminder, on your terms.", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun ExampleWeek(completed: Int) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("M", "T", "W", "T", "F", "S", "S").forEachIndexed { i, day ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(day, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth().height(30.dp).clip(RoundedCornerShape(6.dp))
                    .background(if (i < completed) colors.primary else colors.surfaceVariant), contentAlignment = Alignment.Center) {
                    if (i < completed) Icon(Icons.Outlined.Check, null, tint = colors.onPrimary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
