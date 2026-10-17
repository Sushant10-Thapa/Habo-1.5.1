package com.hostel.habo_minimalhabittracker.ui.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Welcome : Screen("welcome")
    data object Onboarding : Screen("onboarding")
    data object Today : Screen("today")
    data object Stats : Screen("stats")
    data object Settings : Screen("settings")
    data object AddHabit : Screen("add_habit")
    data object EditHabit : Screen("edit_habit/{habitId}") { fun createRoute(habitId: Long) = "edit_habit/$habitId" }
    data object HabitDetail : Screen("habit_detail/{habitId}") { fun createRoute(habitId: Long) = "habit_detail/$habitId" }
    data object ArchivedHabits : Screen("archived_habits")
    data object PrivacyPolicy : Screen("privacy_policy")
    data object TermsOfUse : Screen("terms_of_use")
    data object OpenSourceLicenses : Screen("open_source_licenses")
    data object HabitsList : Screen("habits_list")
}
