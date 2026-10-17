package com.hostel.habo_minimalhabittracker.domain

import com.hostel.habo_minimalhabittracker.data.model.Habit
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDateTime

class HabitReminderPlanTest {
    private val now = LocalDateTime.of(2026, 10, 16, 10, 0) // Friday
    private fun h(time: String = "09:00", freq: String = "DAILY", days: String = "") = Habit(name = "Read", reminderTime = time, frequency = freq, customDays = days)
    @Test fun passedDailyMovesToTomorrow() { assertEquals(now.toLocalDate().plusDays(1).atTime(9,0), HabitReminderPlan.next(h(),now)) }
    @Test fun futureTimeStaysToday() { assertEquals(now.withHour(18), HabitReminderPlan.next(h("18:00"),now)) }
    @Test fun exactTimeMovesForward() { assertEquals(now.plusDays(1), HabitReminderPlan.next(h("10:00"),now)) }
    @Test fun weekdaysSkipWeekend() { assertEquals(LocalDateTime.of(2026,10,19,9,0), HabitReminderPlan.next(h(freq="WEEKDAYS"),now)) }
    @Test fun weekendUsesSaturday() { assertEquals(LocalDateTime.of(2026,10,17,9,0), HabitReminderPlan.next(h(freq="WEEKENDS"),now)) }
    @Test fun customUsesNextScheduledDay() { assertEquals(LocalDateTime.of(2026,10,20,9,0), HabitReminderPlan.next(h(freq="CUSTOM",days="2"),now)) }
    @Test fun weeklyCanAdvanceSevenDays() { assertEquals(LocalDateTime.of(2026,10,23,9,0), HabitReminderPlan.next(h(freq="WEEKLY",days="5"),now)) }
    @Test fun ignoresArchivedAndBlank() { assertNull(HabitReminderPlan.next(h().copy(archived=true),now)); assertNull(HabitReminderPlan.next(h(""),now)) }
    @Test fun ignoresInvalidTime() { assertNull(HabitReminderPlan.next(h("25:00"),now)) }
}
