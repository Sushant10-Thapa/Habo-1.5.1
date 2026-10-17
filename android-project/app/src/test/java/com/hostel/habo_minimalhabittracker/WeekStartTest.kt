package com.hostel.habo_minimalhabittracker

import com.hostel.habo_minimalhabittracker.viewmodel.TodayViewModel
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class WeekStartTest {

    private val wednesday = LocalDate.of(2026, 10, 7) // Wednesday

    @Test
    fun `monday-first week starts on monday`() {
        assertEquals(LocalDate.of(2026, 10, 5), TodayViewModel.weekStartFor(wednesday, mondayFirst = true))
    }

    @Test
    fun `sunday-first week starts on sunday`() {
        assertEquals(LocalDate.of(2026, 10, 4), TodayViewModel.weekStartFor(wednesday, mondayFirst = false))
    }

    @Test
    fun `sunday itself is week start in sunday-first mode and week end in monday-first`() {
        val sunday = LocalDate.of(2026, 10, 4)
        assertEquals(sunday, TodayViewModel.weekStartFor(sunday, mondayFirst = false))
        assertEquals(LocalDate.of(2026, 9, 28), TodayViewModel.weekStartFor(sunday, mondayFirst = true))
    }
}
