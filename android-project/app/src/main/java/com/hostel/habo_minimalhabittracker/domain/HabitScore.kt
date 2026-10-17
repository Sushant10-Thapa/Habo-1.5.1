package com.hostel.habo_minimalhabittracker.domain

import kotlin.math.roundToInt

/** A transparent 0-100 score that rewards consistency, recovery and current momentum. */
fun habitScore(
    successes: Int,
    failures: Int,
    skipped: Int,
    currentStreak: Int,
    completionRate: Float
): Int {
    val decisions = successes + failures + skipped
    if (decisions == 0) return 0
    val consistency = completionRate.coerceIn(0f, 1f) * 55f
    val resilience = (successes.toFloat() / (successes + failures).coerceAtLeast(1)) * 15f
    val momentum = (currentStreak.coerceAtMost(30) / 30f) * 20f
    val honestTracking = ((successes + skipped).toFloat() / decisions) * 10f
    return (consistency + resilience + momentum + honestTracking).roundToInt().coerceIn(0, 100)
}

fun scoreLabel(score: Int): String = when (score) {
    in 85..100 -> "Exceptional"
    in 70..84 -> "Strong"
    in 50..69 -> "Building"
    in 25..49 -> "Restarting"
    else -> "Fresh start"
}
