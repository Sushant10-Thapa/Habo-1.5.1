package com.hostel.habo_minimalhabittracker.domain

import com.hostel.habo_minimalhabittracker.data.model.HabitOutcome
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class StreakCalculatorTest {

    private val today: LocalDate = LocalDate.of(2026, 10, 5)
    private val daily: (LocalDate) -> Boolean = { true }
    private val previous: (LocalDate) -> LocalDate = { it.minusDays(1) }

    @Test
    fun `consecutive successes count up`() {
        val outcomes = mapOf(
            today to HabitOutcome.SUCCESS,
            today.minusDays(1) to HabitOutcome.SUCCESS,
            today.minusDays(2) to HabitOutcome.SUCCESS,
        )
        assertEquals(3, StreakCalculator.currentStreak(outcomes, daily, previous, today))
    }

    @Test
    fun `explicit failure breaks the streak even with freezes`() {
        val outcomes = mapOf(
            today to HabitOutcome.SUCCESS,
            today.minusDays(1) to HabitOutcome.FAILED,
            today.minusDays(2) to HabitOutcome.SUCCESS,
        )
        assertEquals(
            1,
            StreakCalculator.currentStreak(outcomes, daily, previous, today, freezeAllowance = 3)
        )
    }

    @Test
    fun `unmarked days are bridged by freezes without extending the streak`() {
        val outcomes = mapOf(
            today to HabitOutcome.SUCCESS,
            today.minusDays(1) to HabitOutcome.SUCCESS,
            // day -2 unmarked (forgot)
            today.minusDays(3) to HabitOutcome.SUCCESS,
        )
        assertEquals(3, StreakCalculator.currentStreak(outcomes, daily, previous, today, freezeAllowance = 1))
    }

    @Test
    fun `running out of freezes breaks the streak`() {
        val outcomes = mapOf(
            today to HabitOutcome.SUCCESS,
            // two unmarked days, only one freeze
            today.minusDays(3) to HabitOutcome.SUCCESS,
        )
        assertEquals(1, StreakCalculator.currentStreak(outcomes, daily, previous, today, freezeAllowance = 1))
        assertEquals(2, StreakCalculator.currentStreak(outcomes, daily, previous, today, freezeAllowance = 2))
    }

    @Test
    fun `skipped days neither extend nor break`() {
        val outcomes = mapOf(
            today to HabitOutcome.SUCCESS,
            today.minusDays(1) to HabitOutcome.SKIPPED,
            today.minusDays(2) to HabitOutcome.SUCCESS,
        )
        assertEquals(2, StreakCalculator.currentStreak(outcomes, daily, previous, today))
    }

    @Test
    fun `failing today zeroes the streak`() {
        val outcomes = mapOf(
            today to HabitOutcome.FAILED,
            today.minusDays(1) to HabitOutcome.SUCCESS,
        )
        assertEquals(0, StreakCalculator.currentStreak(outcomes, daily, previous, today, freezeAllowance = 3))
    }

    @Test
    fun `open today starts from yesterday`() {
        val outcomes = mapOf(
            today.minusDays(1) to HabitOutcome.SUCCESS,
            today.minusDays(2) to HabitOutcome.SUCCESS,
        )
        assertEquals(2, StreakCalculator.currentStreak(outcomes, daily, previous, today))
    }
}
