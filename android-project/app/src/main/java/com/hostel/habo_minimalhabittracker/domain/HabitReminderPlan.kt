package com.hostel.habo_minimalhabittracker.domain

import com.hostel.habo_minimalhabittracker.data.model.Habit
import java.time.LocalDateTime
import java.time.LocalTime

object HabitReminderPlan {
    fun next(habit: Habit, now: LocalDateTime): LocalDateTime? {
        if (habit.archived || habit.reminderTime.isBlank()) return null
        val time = runCatching { LocalTime.parse(habit.reminderTime) }.getOrNull() ?: return null
        return (0L..7L).asSequence().map { now.toLocalDate().plusDays(it).atTime(time) }
            .firstOrNull { it.isAfter(now) && HabitSchedule.isScheduled(habit, it.toLocalDate()) }
    }
}
