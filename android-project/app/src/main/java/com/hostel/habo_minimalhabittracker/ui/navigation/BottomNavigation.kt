package com.hostel.habo_minimalhabittracker.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hostel.habo_minimalhabittracker.ui.theme.themeOnSurfaceMuted
import com.hostel.habo_minimalhabittracker.ui.theme.themeSurface

private data class NavItem(val route: String, val label: String, val selected: ImageVector, val idle: ImageVector)

@Composable
fun HabitBottomNavigation(currentRoute: String?, onNavigate: (String) -> Unit) {
    val items = listOf(
        NavItem(Screen.Today.route, "Today", Icons.Filled.CheckCircle, Icons.Outlined.CheckCircle),
        NavItem(Screen.Stats.route, "Insights", Icons.Filled.BarChart, Icons.Outlined.BarChart),
        NavItem(Screen.HabitsList.route, "Habits", Icons.Filled.List, Icons.Outlined.List),
        NavItem(Screen.Settings.route, "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
    )
    NavigationBar(
        containerColor = themeSurface(),
        tonalElevation = 0.dp,
        modifier = Modifier
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.route) },
                icon = { Icon(if (selected) item.selected else item.idle, item.label) },
                label = { Text(item.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary, selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = .14f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant, unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
