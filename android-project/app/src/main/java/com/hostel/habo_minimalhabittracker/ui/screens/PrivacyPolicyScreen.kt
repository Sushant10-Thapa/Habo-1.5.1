package com.hostel.habo_minimalhabittracker.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.hostel.habo_minimalhabittracker.ui.theme.*

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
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
                text = "Privacy, simply",
                style = MaterialTheme.typography.headlineMedium,
                color = themeOnBackground(),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            // Header card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "🔒", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Your Privacy Matters",
                        style = MaterialTheme.typography.titleLarge,
                        color = themeOnBackground(),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Last updated: October 2026",
                        style = MaterialTheme.typography.bodySmall,
                        color = themeOnSurfaceMuted()
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Privacy sections
            PrivacySection(
                title = "1. Data Collection",
                content = "Habit Tracker collects minimal data necessary for the app to function:\n\n" +
                        "• Habit names and descriptions you create\n" +
                        "• Completion records and streaks\n" +
                        "• App settings and preferences\n\n" +
                        "We do NOT collect personal information, location data, or any identifying information."
            )

            Spacer(modifier = Modifier.height(16.dp))

            PrivacySection(
                title = "2. Data Storage",
                content = "All your data is stored locally on your device:\n\n" +
                        "• Habits, records, and settings are saved in a local database\n" +
                        "• No data is transmitted to external servers\n" +
                        "• No cloud synchronization is performed\n" +
                        "• You can export or delete your data at any time"
            )

            Spacer(modifier = Modifier.height(16.dp))

            PrivacySection(
                title = "3. Data Sharing",
                content = "We do not share your data with anyone:\n\n" +
                        "• No third-party analytics services\n" +
                        "• No advertising networks\n" +
                        "• No data brokers\n" +
                        "• No social media integrations"
            )

            Spacer(modifier = Modifier.height(16.dp))

            PrivacySection(
                title = "4. Data Export & Deletion",
                content = "You have full control over your data:\n\n" +
                        "• Export your habits as CSV files\n" +
                        "• Create JSON backups of all data\n" +
                        "• Share exports with yourself via other apps\n" +
                        "• Permanently erase everything with Settings → Delete All My Data"
            )

            Spacer(modifier = Modifier.height(16.dp))

            PrivacySection(
                title = "5. Permissions",
                content = "The app requires the following permissions:\n\n" +
                        "• Notifications: To send habit reminders (optional)\n" +
                        "• Storage: To export and backup your data\n\n" +
                        "These permissions are used solely for app functionality and are not abused."
            )

            Spacer(modifier = Modifier.height(16.dp))

            PrivacySection(
                title = "6. Children's Privacy",
                content = "This app is not directed at children under 13. We do not knowingly collect personal information from children. If you are a parent or guardian and believe your child has provided us with personal information, please contact us."
            )

            Spacer(modifier = Modifier.height(16.dp))

            PrivacySection(
                title = "7. Changes to This Policy",
                content = "We may update this privacy policy from time to time. We will notify you of any changes by posting the new privacy policy on this page. You are advised to review this privacy policy periodically for any changes."
            )

            Spacer(modifier = Modifier.height(16.dp))

            PrivacySection(
                title = "8. Contact Us",
                content = "If you have any questions about this Privacy Policy or want to request data deletion, please contact us:\n\n" +
                        "Email: sushantxetri113@gmail.com"
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Footer
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = themeSurface())
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Your data, your control.",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "We believe in transparency and user privacy. Your habit data stays on your device and is never shared with third parties.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = themeOnSurfaceMuted(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun PrivacySection(
    title: String,
    content: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = themeSurface())
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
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
