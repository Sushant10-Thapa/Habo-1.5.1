package com.hostel.habo_minimalhabittracker.domain

import com.hostel.habo_minimalhabittracker.data.model.Habit
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Calendar rules shared by Today, streaks, reminders, and statistics. */
object HabitSchedule {
    fun scheduledDays(habit: Habit): Set<Int> = when (habit.frequency) {
        "DAILY" -> (1..7).toSet()
        "WEEKDAYS" -> (1..5).toSet()
        "WEEKENDS" -> setOf(6, 7)
        "CUSTOM" -> parsedDays(habit.customDays).ifEmpty { (1..7).toSet() }
        "WEEKLY" -> parsedDays(habit.customDays).takeIf { it.isNotEmpty() }
            ?: setOf(
                Instant.ofEpochMilli(habit.createdAt)
                    .atZone(ZoneId.systemDefault())
                    .dayOfWeek.value
            )
        else -> (1..7).toSet()
    }

    fun isScheduled(habit: Habit, date: LocalDate): Boolean =
        date.dayOfWeek.value in scheduledDays(habit)

    fun previousScheduledDate(habit: Habit, before: LocalDate): LocalDate {
        var candidate = before.minusDays(1)
        repeat(7) {
            if (isScheduled(habit, candidate)) return candidate
            candidate = candidate.minusDays(1)
        }
        return before.minusDays(1)
    }

    fun scheduledDatesBetween(habit: Habit, start: LocalDate, endInclusive: LocalDate): List<LocalDate> {
        if (start.isAfter(endInclusive)) return emptyList()
        val dates = mutableListOf<LocalDate>()
        var date = start
        while (!date.isAfter(endInclusive)) {
            if (isScheduled(habit, date)) dates += date
            date = date.plusDays(1)
        }
        return dates
    }

    private fun parsedDays(value: String): Set<Int> = value
        .split(',')
        .mapNotNull { it.trim().toIntOrNull() }
        .filter { it in 1..7 }
        .toSet()
}
