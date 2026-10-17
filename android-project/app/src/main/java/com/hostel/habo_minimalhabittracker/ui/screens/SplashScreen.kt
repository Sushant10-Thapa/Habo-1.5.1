package com.hostel.habo_minimalhabittracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hostel.habo_minimalhabittracker.ui.components.HaboLogo
import kotlinx.coroutines.delay

/** A quiet brand moment, not a second onboarding screen. No motion is required. */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val latestOnFinished = rememberUpdatedState(onFinished)
    LaunchedEffect(Unit) {
        delay(650)
        latestOnFinished.value()
    }
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp)) {
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            HaboLogo(size = 96.dp)
            Spacer(Modifier.height(24.dp))
            Text("Habo", style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(8.dp))
            Text("One day at a time.", style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("HABIT TRACKER", modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp),
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
