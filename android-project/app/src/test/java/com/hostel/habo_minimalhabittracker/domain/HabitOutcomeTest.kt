package com.hostel.habo_minimalhabittracker.domain

import com.hostel.habo_minimalhabittracker.data.model.HabitOutcome
import com.hostel.habo_minimalhabittracker.data.model.HabitTrackingType
import org.junit.Assert.assertEquals
import org.junit.Test

class HabitOutcomeTest {
    @Test fun oldCompletedRecordBecomesSuccess() { assertEquals(HabitOutcome.SUCCESS, HabitOutcome.from(null, true)) }
    @Test fun oldIncompleteRecordBecomesPending() { assertEquals(HabitOutcome.PENDING, HabitOutcome.from(null, false)) }
    @Test fun invalidTrackingTypeFallsBackSafely() { assertEquals(HabitTrackingType.CHECK, HabitTrackingType.from("UNKNOWN")) }
}
