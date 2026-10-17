package com.hostel.habo_minimalhabittracker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StreakRankTest {
    @Test
    fun `rank boundaries map to the expected tier`() {
        val cases = mapOf(
            0 to StreakRank.ROOKIE,
            2 to StreakRank.ROOKIE,
            3 to StreakRank.BRONZE,
            7 to StreakRank.SILVER,
            14 to StreakRank.GOLD,
            30 to StreakRank.PLATINUM,
            60 to StreakRank.DIAMOND,
            100 to StreakRank.MASTER,
            180 to StreakRank.MYTHIC,
            365 to StreakRank.LEGEND,
            900 to StreakRank.LEGEND
        )
        cases.forEach { (streak, expected) -> assertEquals(expected, StreakRank.fromStreak(streak)) }
    }

    @Test
    fun `progress reports days remaining without exceeding bounds`() {
        val progress = streakRankProgress(10)
        assertEquals(StreakRank.SILVER, progress.current)
        assertEquals(StreakRank.GOLD, progress.next)
        assertEquals(4, progress.daysToNext)
        assertEquals(3f / 7f, progress.progressToNext, 0.0001f)

        val legend = streakRankProgress(365)
        assertEquals(1f, legend.progressToNext, 0f)
        assertEquals(0, legend.daysToNext)
        assertNull(legend.next)
    }
}
