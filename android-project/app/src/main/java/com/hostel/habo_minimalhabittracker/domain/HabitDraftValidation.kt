package com.hostel.habo_minimalhabittracker.domain

/** Validation has no UI dependency so malformed targets cannot silently become 1. */
object HabitDraftValidation {
    fun identity(name: String, type: String, target: String, minutes: String, unit: String): String? = when {
        name.isBlank() -> "Give your habit a name."
        name.trim().length > 120 -> "Keep the name under 120 characters."
        type == "COUNT" && (target.toIntOrNull()?.let { it in 1..1000 } != true) -> "Choose a target from 1 to 1,000."
        type == "COUNT" && unit.isBlank() -> "Add a unit, such as pages or glasses."
        type == "TIMER" && (minutes.toIntOrNull()?.let { it in 1..360 } != true) -> "Choose a duration from 1 to 360 minutes."
        else -> null
    }
    fun schedule(frequency: String, days: Set<Int>): String? =
        if (frequency in setOf("CUSTOM", "WEEKLY") && days.none { it in 1..7 }) "Choose at least one day." else null
}
