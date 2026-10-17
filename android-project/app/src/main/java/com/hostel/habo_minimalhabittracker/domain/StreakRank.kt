package com.hostel.habo_minimalhabittracker.domain

/** A rank is derived from the habit's current streak, so no database migration is needed. */
enum class StreakRank(
    val minimumDays: Int,
    val displayName: String,
    val monogram: String,
    val tagline: String
) {
    ROOKIE(0, "Rookie", "R", "Show up once. Then do it again."),
    BRONZE(3, "Bronze", "B", "The spark is real."),
    SILVER(7, "Silver", "S", "One full week. You are locked in."),
    GOLD(14, "Gold", "G", "Consistency is becoming your identity."),
    PLATINUM(30, "Platinum", "P", "A full month of undeniable momentum."),
    DIAMOND(60, "Diamond", "D", "Built under pressure. Hard to break."),
    MASTER(100, "Master", "M", "Triple digits. This is discipline."),
    MYTHIC(180, "Mythic", "X", "Rare focus. Extraordinary follow-through."),
    LEGEND(365, "Legend", "L", "A year of proof. You became the habit.");

    companion object {
        fun fromStreak(streak: Int): StreakRank {
            val safeStreak = streak.coerceAtLeast(0)
            return entries.lastOrNull { safeStreak >= it.minimumDays } ?: ROOKIE
        }
    }
}

data class StreakRankProgress(
    val streak: Int,
    val current: StreakRank,
    val next: StreakRank?,
    val progressToNext: Float,
    val daysToNext: Int
)

fun streakRankProgress(streak: Int): StreakRankProgress {
    val safeStreak = streak.coerceAtLeast(0)
    val current = StreakRank.fromStreak(safeStreak)
    val next = StreakRank.entries.getOrNull(current.ordinal + 1)
    val progress = if (next == null) {
        1f
    } else {
        val range = (next.minimumDays - current.minimumDays).coerceAtLeast(1)
        ((safeStreak - current.minimumDays).toFloat() / range).coerceIn(0f, 1f)
    }
    return StreakRankProgress(
        streak = safeStreak,
        current = current,
        next = next,
        progressToNext = progress,
        daysToNext = next?.let { (it.minimumDays - safeStreak).coerceAtLeast(0) } ?: 0
    )
}
