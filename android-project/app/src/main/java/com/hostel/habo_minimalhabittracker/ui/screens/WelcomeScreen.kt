package com.hostel.habo_minimalhabittracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hostel.habo_minimalhabittracker.ui.components.HabitGlyph
import com.hostel.habo_minimalhabittracker.ui.components.HaboWordmark

/** A real destination, shown once for this redesign and accessible again in Settings. */
@Composable
fun WelcomeScreen(onCreateHabit: () -> Unit, onExplore: () -> Unit, onTour: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize().background(c.background), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                HaboWordmark()
                TextButton(onClick = onTour) { Text("Quick tour") }
            }
            Column(Modifier.padding(vertical = 16.dp)) {
                Text("A LITTLE, OFTEN", style = MaterialTheme.typography.labelMedium, color = c.primary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Text("Build a routine\nthat fits your life.", style = MaterialTheme.typography.displaySmall,
                    color = c.onBackground, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text("Keep track of the things you want to do more often, without making it complicated.",
                    style = MaterialTheme.typography.bodyLarge, color = c.onSurfaceVariant)
                Spacer(Modifier.height(20.dp))
                Surface(shape = RoundedCornerShape(16.dp), color = c.surface, border = BorderStroke(1.dp, c.outlineVariant)) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        listOf(Triple("📚", "Read a few pages", "10 minutes for yourself"),
                            Triple("🚶", "Get outside", "A walk around the block"),
                            Triple("💧", "Drink more water", "One glass at a time")).forEachIndexed { index, row ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                HabitGlyph(row.first)
                                Column(Modifier.weight(1f)) {
                                    Text(row.second, style = MaterialTheme.typography.titleMedium, color = c.onSurface)
                                    Text(row.third, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                                }
                                if (index == 0) Icon(Icons.Outlined.Check, null, tint = c.primary, modifier = Modifier.size(20.dp))
                            }
                            if (index < 2) HorizontalDivider(color = c.outlineVariant)
                        }
                    }
                }
            }
            Button(onClick = onCreateHabit, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text("Create my first habit", style = MaterialTheme.typography.titleMedium)
            }
            OutlinedButton(onClick = onExplore, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(top = 8.dp).heightIn(min = 48.dp)) {
                Text("Take a look around")
            }
            Text("No account needed. Your habits stay on this device.", style = MaterialTheme.typography.bodyMedium,
                color = c.onSurfaceVariant, modifier = Modifier.padding(top = 12.dp, bottom = 8.dp))
        }
    }
}
