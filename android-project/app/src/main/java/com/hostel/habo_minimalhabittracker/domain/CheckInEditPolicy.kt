package com.hostel.habo_minimalhabittracker.domain

import java.time.LocalDate

/** Calendar-day rule: local midnight, not 24 hours since the last check-in. */
object CheckInEditPolicy {
    fun canEdit(date: LocalDate, today: LocalDate = LocalDate.now()): Boolean = date == today

    fun requireEditable(date: String, today: LocalDate = LocalDate.now()) {
        val parsed = runCatching { LocalDate.parse(date) }.getOrNull()
        if (parsed == null || !canEdit(parsed, today)) throw CheckInLockedException()
    }
}

class CheckInLockedException : IllegalStateException(
    "Only today's check-ins can be changed. Past days are read-only."
)
