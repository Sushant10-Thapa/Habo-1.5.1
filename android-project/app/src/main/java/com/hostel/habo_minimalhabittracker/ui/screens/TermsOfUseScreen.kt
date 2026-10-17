package com.hostel.habo_minimalhabittracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hostel.habo_minimalhabittracker.ui.theme.themeBackground
import com.hostel.habo_minimalhabittracker.ui.theme.themeOnBackground
import com.hostel.habo_minimalhabittracker.ui.theme.themeOnSurfaceMuted
import com.hostel.habo_minimalhabittracker.ui.theme.themeOnSurfaceVariant
import com.hostel.habo_minimalhabittracker.ui.theme.themeSurface

@Composable
fun TermsOfUseScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(themeBackground())
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = themeOnBackground())
            }
            Text(
                text = "Terms of Use",
                style = MaterialTheme.typography.headlineMedium,
                color = themeOnBackground(),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text(
                "Last updated: October 2026",
                style = MaterialTheme.typography.bodySmall,
                color = themeOnSurfaceMuted()
            )
            Spacer(modifier = Modifier.height(16.dp))

            TermsSection(
                "1. Acceptance",
                "By downloading or using Habo — Habit Tracker, you agree to these terms. " +
                    "If you do not agree, please do not use the app."
            )
            TermsSection(
                "2. What Habo does",
                "Habo helps you build habits through check-ins, counters, focus timers, " +
                    "streaks and ranks. It is a personal organization tool, not a medical, " +
                    "health, or professional advice product."
            )
            TermsSection(
                "3. Your data",
                "Your habits and history belong to you and are stored only on your device. " +
                    "You may export or erase them at any time from Settings. Erasing data is " +
                    "permanent and cannot be undone."
            )
            TermsSection(
                "4. Acceptable use",
                "You agree not to misuse the app, attempt to disrupt it, or use it for any " +
                    "unlawful purpose."
            )
            TermsSection(
                "5. No warranties",
                "The app is provided \"as is\" without warranties of any kind. We do not " +
                    "guarantee that reminders, streaks or statistics will always be available " +
                    "or error-free."
            )
            TermsSection(
                "6. Limitation of liability",
                "To the maximum extent permitted by law, we are not liable for any indirect, " +
                    "incidental or consequential damages arising from your use of the app, " +
                    "including lost data or missed reminders."
            )
            TermsSection(
                "7. Changes",
                "We may update these terms occasionally. Continued use of the app after an " +
                    "update means you accept the new terms."
            )
            TermsSection(
                "8. Contact",
                "Questions about these terms: sushantxetri113@gmail.com"
            )
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun TermsSection(title: String, content: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = themeSurface())
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = themeOnBackground(),
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                color = themeOnSurfaceVariant(),
                lineHeight = 24.sp
            )
        }
    }
}
