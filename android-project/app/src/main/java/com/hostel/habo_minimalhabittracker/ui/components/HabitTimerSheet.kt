package com.hostel.habo_minimalhabittracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hostel.habo_minimalhabittracker.ui.theme.hexToColor
import com.hostel.habo_minimalhabittracker.ui.theme.themeOnBackground
import com.hostel.habo_minimalhabittracker.ui.theme.themeOnSurfaceMuted
import com.hostel.habo_minimalhabittracker.ui.theme.themeSurface
import com.hostel.habo_minimalhabittracker.ui.theme.themeSurfaceVariant
import com.hostel.habo_minimalhabittracker.viewmodel.TimerUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitTimerSheet(
    state: TimerUiState,
    onToggle: () -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val accent = hexToColor(state.accentHex)
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = themeSurface(), dragHandle = null) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("FOCUS SESSION", style = MaterialTheme.typography.labelMedium, color = accent, fontWeight = FontWeight.Bold)
                    Text(state.habitName, style = MaterialTheme.typography.headlineSmall, color = themeOnBackground(), fontWeight = FontWeight.Black)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Close timer", tint = themeOnSurfaceMuted()) }
            }
            Spacer(Modifier.height(28.dp))
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.size(220.dp),
                    color = themeSurfaceVariant(),
                    strokeWidth = 14.dp
                )
                CircularProgressIndicator(
                    progress = { state.progress.coerceIn(0f, 1f) },
                    modifier = Modifier.size(220.dp),
                    color = accent,
                    trackColor = Color.Transparent,
                    strokeWidth = 14.dp
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.emoji, fontSize = 34.sp)
                    Text(formatTimer(state.remainingSeconds), style = MaterialTheme.typography.displaySmall, color = themeOnBackground(), fontWeight = FontWeight.Black)
                    Text(if (state.isRunning) "Stay with it" else "Ready when you are", color = themeOnSurfaceMuted(), textAlign = TextAlign.Center)
                }
            }
            Spacer(Modifier.height(30.dp))
            Button(
                onClick = onToggle,
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().height(58.dp)
            ) {
                Icon(if (state.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow, null)
                Text(if (state.isRunning) "  Pause" else if (state.elapsedSeconds > 0) "  Resume focus" else "  Start focus", fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = onReset, modifier = Modifier.padding(top = 8.dp)) {
                Icon(Icons.Default.Refresh, null, Modifier.size(18.dp), tint = themeOnSurfaceMuted())
                Text(" Reset session", color = themeOnSurfaceMuted())
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}

private fun formatTimer(seconds: Int): String = "%02d:%02d".format(seconds / 60, seconds % 60)
