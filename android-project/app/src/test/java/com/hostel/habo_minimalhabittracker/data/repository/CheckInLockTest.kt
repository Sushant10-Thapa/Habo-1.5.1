package com.hostel.habo_minimalhabittracker.data.repository

import com.hostel.habo_minimalhabittracker.data.db.*
import com.hostel.habo_minimalhabittracker.data.model.*
import com.hostel.habo_minimalhabittracker.domain.CheckInEditPolicy
import com.hostel.habo_minimalhabittracker.domain.CheckInLockedException
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.lang.reflect.Proxy
import java.time.LocalDate
import java.time.ZoneId

class CheckInLockTest {
    private val day = LocalDate.of(2026, 10, 17)
    private var today = day
    private var writes = 0
    private var onRead: () -> Unit = {}
    private val records = mutableMapOf<String, HabitRecord>()

    private inline fun <reified T> dao(crossinline call: (String, Array<out Any?>) -> Any?): T =
        Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, method, args ->
            call(method.name, args ?: emptyArray())
        } as T

    private fun repository(): HabitRepository {
        val habits = dao<HabitDao> { name, _ ->
            when (name) {
                "getHabitById" -> { onRead(); Habit(id = 1, name = "Read", targetMinutes = 1) }
                else -> error("Unexpected habit call: $name")
            }
        }
        val recordDao = dao<HabitRecordDao> { name, args ->
            when (name) {
                "getRecord" -> { onRead(); records[args[1] as String] }
                "getRecordsForHabit" -> flowOf(records.values.toList())
                "getRecordsForDate" -> flowOf(records.values.filter { it.date == args[0] })
                "insertRecord", "updateRecord" -> { writes++; (args[0] as HabitRecord).let { records[it.date] = it }; Unit }
                "deleteRecordByDate" -> { writes++; records.remove(args[1] as String); Unit }
                else -> error("Unexpected record call: $name")
            }
        }
        val achievements = dao<AchievementDao> { name, _ -> error("Unexpected achievement call: $name") }
        return HabitRepository(habits, recordDao, achievements) { today }
    }

    private fun actions(repo: HabitRepository, date: String): List<suspend () -> Unit> = listOf(
        { repo.insertRecord(HabitRecord(habitId = 1, date = date)) },
        { repo.updateRecord(HabitRecord(habitId = 1, date = date)) },
        { repo.deleteRecordByDate(1, date) },
        { repo.setHabitOutcome(1, date, HabitOutcome.SUCCESS) },
        { repo.setHabitOutcome(1, date, HabitOutcome.SKIPPED) },
        { repo.setHabitOutcome(1, date, HabitOutcome.FAILED) },
        { repo.setHabitOutcome(1, date, HabitOutcome.PENDING) },
        { repo.toggleHabitCompletion(1, date); Unit },
        { repo.incrementHabitCount(1, date, 8); Unit },
        { repo.adjustHabitCount(1, date, 8, -1); Unit },
        { repo.setHabitCount(1, date, 8, 8) },
        { repo.setTimerProgress(1, date, 30) },
        { repo.completeTimer(1, date, 60) }
    )

    private suspend fun assertLocked(action: suspend () -> Unit) {
        try { action(); fail("Expected a locked check-in") } catch (_: CheckInLockedException) { }
    }

    @Test fun allMutationsRejectPastFutureAndInvalidDates() = runBlocking {
        val repo = repository()
        for (date in listOf(day.minusDays(1).toString(), day.plusDays(1).toString(), "not-a-date")) {
            actions(repo, date).forEach { assertLocked(it) }
        }
        assertEquals(0, writes)
    }

    @Test fun todayRemainsEditableForEveryMutation() = runBlocking {
        val repo = repository()
        val actions = actions(repo, day.toString())
        actions.forEach { it() }
        assertEquals(actions.size, writes)
    }

    @Test fun midnightAfterDaoReadRejectsDerivedWrites() = runBlocking {
        // Each action starts before midnight and resumes from its read after midnight.
        val repo = repository()
        actions(repo, day.toString()).drop(3).forEach { action ->
            today = day
            onRead = { today = day.plusDays(1) }
            assertLocked(action)
        }
        assertEquals(0, writes)
    }

    @Test fun yesterdayHistoryIsStillReadableAndUnchanged() = runBlocking {
        val yesterday = day.minusDays(1).toString()
        val original = HabitRecord(habitId = 1, date = yesterday, completed = false, count = 3)
        records[yesterday] = original
        val repo = repository()
        assertEquals(original, repo.getRecord(1, yesterday))
        assertLocked { repo.setHabitOutcome(1, yesterday, HabitOutcome.SUCCESS) }
        assertEquals(original, repo.getRecord(1, yesterday))
    }

    @Test fun lockUsesCalendarMidnightNotRolling24Hours() {
        val zone = ZoneId.of("Asia/Kathmandu")
        val justBefore = day.atTime(23, 59, 59).atZone(zone)
        assertTrue(CheckInEditPolicy.canEdit(day, justBefore.toLocalDate()))
        assertFalse(CheckInEditPolicy.canEdit(day, justBefore.plusSeconds(1).toLocalDate()))
    }

    @Test fun daylightSavingDaysDoNotNeed24Hours() {
        val zone = ZoneId.of("America/New_York")
        for (date in listOf(LocalDate.of(2026, 3, 8), LocalDate.of(2026, 11, 1))) {
            val before = date.plusDays(1).atStartOfDay(zone).minusNanos(1)
            assertTrue(CheckInEditPolicy.canEdit(date, before.toLocalDate()))
            assertFalse(CheckInEditPolicy.canEdit(date, before.plusNanos(1).toLocalDate()))
        }
    }

    @Test fun currentDeviceTimeZoneDeterminesToday() {
        val instant = java.time.Instant.parse("2026-10-16T18:15:00Z")
        assertTrue(CheckInEditPolicy.canEdit(day, instant.atZone(ZoneId.of("Asia/Kathmandu")).toLocalDate()))
        assertFalse(CheckInEditPolicy.canEdit(day, instant.atZone(ZoneId.of("UTC")).toLocalDate()))
    }
}
