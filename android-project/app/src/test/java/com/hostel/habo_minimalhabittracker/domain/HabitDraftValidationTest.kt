package com.hostel.habo_minimalhabittracker.domain

import org.junit.Assert.*
import org.junit.Test

class HabitDraftValidationTest {
    private fun check(name: String = "Read", type: String = "CHECK", count: String = "8", min: String = "10", unit: String = "pages") =
        HabitDraftValidation.identity(name, type, count, min, unit)
    @Test fun acceptsSimpleHabit() { assertNull(check()) }
    @Test fun rejectsBlankName() { assertNotNull(check(name = "  ")) }
    @Test fun rejectsLongName() { assertNotNull(check(name = "x".repeat(121))) }
    @Test fun acceptsCountBounds() { assertNull(check(type = "COUNT", count = "1")); assertNull(check(type = "COUNT", count = "1000")) }
    @Test fun rejectsBadCounts() { listOf("", "0", "1001", "-1", "oops").forEach { assertNotNull(check(type = "COUNT", count = it)) } }
    @Test fun rejectsMissingUnit() { assertNotNull(check(type = "COUNT", unit = " ")) }
    @Test fun acceptsTimerBounds() { assertNull(check(type = "TIMER", min = "1")); assertNull(check(type = "TIMER", min = "360")) }
    @Test fun rejectsBadMinutes() { listOf("", "0", "361", "-1").forEach { assertNotNull(check(type = "TIMER", min = it)) } }
    @Test fun allowsDailyWithoutSelectedDays() { assertNull(HabitDraftValidation.schedule("DAILY", emptySet())) }
    @Test fun rejectsCustomWithoutValidDays() { assertNotNull(HabitDraftValidation.schedule("CUSTOM", setOf(0, 8))) }
    @Test fun acceptsCustomDays() { assertNull(HabitDraftValidation.schedule("CUSTOM", setOf(1, 3, 5))) }
}
