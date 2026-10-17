package com.hostel.habo_minimalhabittracker.domain

import com.hostel.habo_minimalhabittracker.data.model.HabitOutcome
import java.time.LocalDate

/**
 * Pure streak math, extracted from the repository so it can be unit-tested
 * on the JVM without Room.
 */
object StreakCalculator {

    /**
     * Counts the current run of successful scheduled days ending today (or the
     * previous scheduled day when today is still open).
     *
     * - SKIPPED days neither extend nor break the streak.
     * - Up to [freezeAllowance] unmarked scheduled days in a row are bridged by
     *   streak freezes: they don't extend the streak, but they don't break it.
     * - An explicit FAILED day always breaks the streak.
     */
    fun currentStreak(
        outcomes: Map<LocalDate, HabitOutcome>,
        isScheduled: (LocalDate) -> Boolean,
        previousScheduled: (LocalDate) -> LocalDate,
        today: LocalDate,
        freezeAllowance: Int = 0,
    ): Int {
        val todayOutcome = outcomes[today]
        if (isScheduled(today) && todayOutcome == HabitOutcome.FAILED) return 0
        var cursor = if (isScheduled(today) && todayOutcome in setOf(HabitOutcome.SUCCESS, HabitOutcome.SKIPPED)) {
            today
        } else {
            previousScheduled(today)
        }
        var streak = 0
        var freezesUsed = 0
        var safety = 0
        while (safety++ < 5000) {
            when (outcomes[cursor]) {
                HabitOutcome.SUCCESS -> streak++
                HabitOutcome.SKIPPED -> Unit
                HabitOutcome.FAILED -> break
                else -> {
                    if (freezesUsed < freezeAllowance) freezesUsed++ else break
                }
            }
            cursor = previousScheduled(cursor)
        }
        return streak
    }
}
