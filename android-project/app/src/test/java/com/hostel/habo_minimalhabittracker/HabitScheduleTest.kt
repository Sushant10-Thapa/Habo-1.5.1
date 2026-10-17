package com.hostel.habo_minimalhabittracker

import com.hostel.habo_minimalhabittracker.data.model.Habit
import com.hostel.habo_minimalhabittracker.domain.HabitSchedule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class HabitScheduleTest {
    @Test
    fun weekdaysExcludeWeekend() {
        val habit = Habit(name = "Walk", frequency = "WEEKDAYS")
        assertTrue(HabitSchedule.isScheduled(habit, LocalDate.of(2026, 9, 9)))
        assertFalse(HabitSchedule.isScheduled(habit, LocalDate.of(2026, 9, 12)))
    }

    @Test
    fun customScheduleUsesSelectedDays() {
        val habit = Habit(name = "Gym", frequency = "CUSTOM", customDays = "1,3,5")
        assertTrue(HabitSchedule.isScheduled(habit, LocalDate.of(2026, 9, 9)))
        assertFalse(HabitSchedule.isScheduled(habit, LocalDate.of(2026, 9, 10)))
    }

    @Test
    fun previousScheduledDateSkipsWeekend() {
        val habit = Habit(name = "Journal", frequency = "WEEKDAYS")
        assertEquals(
            LocalDate.of(2026, 9, 11),
            HabitSchedule.previousScheduledDate(habit, LocalDate.of(2026, 9, 14))
        )
    }
}
