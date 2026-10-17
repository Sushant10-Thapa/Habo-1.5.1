package com.hostel.habo_minimalhabittracker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HabitScoreTest {
    @Test fun noDecisionsReturnsZero() { assertEquals(0, habitScore(0, 0, 0, 0, 0f)) }
    @Test fun perfectConsistencyScoresHighly() { assertTrue(habitScore(30, 0, 0, 30, 1f) >= 95) }
    @Test fun failuresReduceScore() { assertTrue(habitScore(8, 6, 0, 1, .45f) < habitScore(12, 2, 0, 8, .75f)) }
    @Test fun skipsAreNeutralerThanFailures() { assertTrue(habitScore(8, 0, 6, 4, .6f) > habitScore(8, 6, 0, 4, .6f)) }
    @Test fun scoreIsClamped() { assertTrue(habitScore(999, 0, 0, 999, 5f) in 0..100) }
}
