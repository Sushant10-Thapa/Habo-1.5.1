package com.hostel.habo_minimalhabittracker.data.model

enum class HabitOutcome(val label: String, val emoji: String) {
    PENDING("Pending", "○"),
    SUCCESS("Success", "✓"),
    FAILED("Failed", "×"),
    SKIPPED("Skipped", "↷");

    companion object {
        fun from(value: String?, completed: Boolean = false): HabitOutcome =
            entries.firstOrNull { it.name == value } ?: if (completed) SUCCESS else PENDING
    }
}

enum class HabitTrackingType(val label: String, val helper: String) {
    CHECK("Simple", "One-tap daily check-in"),
    COUNT("Count", "Repeat a measurable action"),
    TIMER("Timer", "Focus until the goal is reached");

    companion object {
        fun from(value: String?): HabitTrackingType = entries.firstOrNull { it.name == value } ?: CHECK
    }
}
