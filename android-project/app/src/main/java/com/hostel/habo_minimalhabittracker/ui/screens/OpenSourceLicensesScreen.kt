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
import com.hostel.habo_minimalhabittracker.ui.theme.themeAccent
import com.hostel.habo_minimalhabittracker.ui.theme.themeBackground
import com.hostel.habo_minimalhabittracker.ui.theme.themeOnBackground
import com.hostel.habo_minimalhabittracker.ui.theme.themeOnSurfaceMuted
import com.hostel.habo_minimalhabittracker.ui.theme.themeSurface

private data class Library(val name: String, val author: String, val license: String)

private val libraries = listOf(
    Library("AndroidX Core, Activity, Lifecycle", "The Android Open Source Project", "Apache License 2.0"),
    Library("Jetpack Compose (UI, Material 3, Navigation)", "The Android Open Source Project", "Apache License 2.0"),
    Library("Room Persistence Library", "The Android Open Source Project", "Apache License 2.0"),
    Library("DataStore", "The Android Open Source Project", "Apache License 2.0"),
    Library("WorkManager", "The Android Open Source Project", "Apache License 2.0"),
    Library("Dagger Hilt", "Google", "Apache License 2.0"),
    Library("Kotlin & Coroutines", "JetBrains", "Apache License 2.0"),
    Library("Material Symbols & Icons", "Google", "Apache License 2.0"),
    Library("Inter typeface", "Rasmus Andersson", "SIL Open Font License 1.1"),
)

@Composable
fun OpenSourceLicensesScreen(onBack: () -> Unit) {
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
                text = "Open source",
                style = MaterialTheme.typography.headlineMedium,
                color = themeOnBackground(),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text(
                "Habo is built on the shoulders of these open-source projects.",
                style = MaterialTheme.typography.bodyMedium,
                color = themeOnSurfaceMuted()
            )
            Spacer(modifier = Modifier.height(16.dp))
            libraries.forEach { lib ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = themeSurface())
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            lib.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = themeOnBackground(),
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(lib.author, style = MaterialTheme.typography.bodySmall, color = themeOnSurfaceMuted())
                        Text(lib.license, style = MaterialTheme.typography.labelMedium, color = themeAccent())
                    }
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
