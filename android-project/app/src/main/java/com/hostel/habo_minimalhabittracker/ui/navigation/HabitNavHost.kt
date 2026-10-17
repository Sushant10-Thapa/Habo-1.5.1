package com.hostel.habo_minimalhabittracker.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.hostel.habo_minimalhabittracker.HabitApp
import com.hostel.habo_minimalhabittracker.ui.screens.AddEditHabitScreen
import com.hostel.habo_minimalhabittracker.ui.screens.ArchivedHabitsScreen
import com.hostel.habo_minimalhabittracker.ui.screens.HabitDetailScreen
import com.hostel.habo_minimalhabittracker.ui.screens.HabitsListScreen
import com.hostel.habo_minimalhabittracker.ui.screens.OnboardingScreen
import com.hostel.habo_minimalhabittracker.ui.screens.OpenSourceLicensesScreen
import com.hostel.habo_minimalhabittracker.ui.screens.PrivacyPolicyScreen
import com.hostel.habo_minimalhabittracker.ui.screens.TermsOfUseScreen
import com.hostel.habo_minimalhabittracker.ui.screens.SettingsScreen
import com.hostel.habo_minimalhabittracker.ui.screens.SplashScreen
import com.hostel.habo_minimalhabittracker.ui.screens.StatsScreen
import com.hostel.habo_minimalhabittracker.ui.screens.WelcomeScreen
import com.hostel.habo_minimalhabittracker.ui.screens.TodayScreen
import com.hostel.habo_minimalhabittracker.ui.theme.themeBackground
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun HabitNavHost() {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val bottomRoutes = setOf(Screen.Today.route, Screen.Stats.route, Screen.HabitsList.route, Screen.Settings.route)
    Scaffold(
        containerColor = themeBackground(),
        bottomBar = {
            if (route in bottomRoutes) HabitBottomNavigation(route) { target ->
                if (target != route) navController.navigate(target) {
                    popUpTo(Screen.Today.route) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            NavHost(navController, startDestination = Screen.Splash.route) {
                composable(Screen.Splash.route) {
                    val context = LocalContext.current
                    val scope = rememberCoroutineScope()
                    SplashScreen {
                        val app = context.applicationContext as HabitApp
                        scope.launch {
                            val seen = kotlinx.coroutines.withTimeoutOrNull(1500) { app.userPreferences.welcomeV2Seen.first() } ?: false
                            navController.navigate(if (seen) Screen.Today.route else Screen.Welcome.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    }
                }
                composable(Screen.Welcome.route) {
                    val context = LocalContext.current
                    val scope = rememberCoroutineScope()
                    val finish: (Boolean) -> Unit = { create ->
                        scope.launch {
                            val prefs = (context.applicationContext as HabitApp).userPreferences
                            prefs.setWelcomeV2Seen()
                            prefs.setOnboardingCompleted(true)
                            navController.navigate(Screen.Today.route) {
                                popUpTo(navController.graph.id) { inclusive = false }
                                launchSingleTop = true
                            }
                            if (create) navController.navigate(Screen.AddHabit.route)
                        }
                    }
                    WelcomeScreen(onCreateHabit = { finish(true) }, onExplore = { finish(false) },
                        onTour = { navController.navigate(Screen.Onboarding.route) })
                }
                composable(Screen.Onboarding.route) {
                    val context = LocalContext.current
                    val scope = rememberCoroutineScope()
                    OnboardingScreen { openAddHabit ->
                        scope.launch {
                            val prefs = (context.applicationContext as HabitApp).userPreferences
                            prefs.setOnboardingCompleted(true)
                            prefs.setWelcomeV2Seen()
                            navController.navigate(Screen.Today.route) {
                                popUpTo(navController.graph.id) { inclusive = false }
                                launchSingleTop = true
                            }
                            if (openAddHabit) navController.navigate(Screen.AddHabit.route)
                        }
                    }
                }
                composable(Screen.Today.route) {
                    TodayScreen(
                        onAddHabit = { navController.navigate(Screen.AddHabit.route) },
                        onEditHabit = { navController.navigate(Screen.EditHabit.createRoute(it)) },
                        onHabitDetail = { navController.navigate(Screen.HabitDetail.createRoute(it)) },
                        onNavigateToStats = { navController.navigate(Screen.Stats.route) },
                        onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
                    )
                }
                composable(Screen.Stats.route) { StatsScreen({ navController.popBackStack() }) { navController.navigate(Screen.HabitDetail.createRoute(it)) } }
                composable(Screen.Settings.route) {
                    SettingsScreen(
                        onBack = { navController.popBackStack() },
                        onArchivedHabits = { navController.navigate(Screen.ArchivedHabits.route) },
                        onWelcome = { navController.navigate(Screen.Welcome.route) },
                        onPrivacyPolicy = { navController.navigate(Screen.PrivacyPolicy.route) },
                        onTermsOfUse = { navController.navigate(Screen.TermsOfUse.route) },
                        onOpenSourceLicenses = { navController.navigate(Screen.OpenSourceLicenses.route) }
                    )
                }
                composable(Screen.AddHabit.route) { AddEditHabitScreen(null) { navController.popBackStack() } }
                composable(Screen.EditHabit.route, arguments = listOf(navArgument("habitId") { type = NavType.LongType })) { stack ->
                    AddEditHabitScreen(stack.arguments?.getLong("habitId")) { navController.popBackStack() }
                }
                composable(Screen.HabitDetail.route, arguments = listOf(navArgument("habitId") { type = NavType.LongType })) { stack ->
                    val id = stack.arguments?.getLong("habitId") ?: return@composable
                    HabitDetailScreen(id, { navController.popBackStack() }) { navController.navigate(Screen.EditHabit.createRoute(id)) }
                }
                composable(Screen.ArchivedHabits.route) { ArchivedHabitsScreen({ navController.popBackStack() }) { navController.popBackStack() } }
                composable(Screen.HabitsList.route) {
                    HabitsListScreen(
                        onAddHabit = { navController.navigate(Screen.AddHabit.route) },
                        onEditHabit = { navController.navigate(Screen.EditHabit.createRoute(it)) },
                        onHabitDetail = { navController.navigate(Screen.HabitDetail.createRoute(it)) }
                    )
                }
                composable(Screen.PrivacyPolicy.route) { PrivacyPolicyScreen { navController.popBackStack() } }
                composable(Screen.TermsOfUse.route) { TermsOfUseScreen { navController.popBackStack() } }
                composable(Screen.OpenSourceLicenses.route) { OpenSourceLicensesScreen { navController.popBackStack() } }
            }
        }
    }
}
