package com.hostel.habo_minimalhabittracker.data.backup

import android.content.Context
import android.net.Uri
import com.hostel.habo_minimalhabittracker.data.model.Habit
import com.hostel.habo_minimalhabittracker.data.model.HabitOutcome
import com.hostel.habo_minimalhabittracker.data.model.HabitRecord
import com.hostel.habo_minimalhabittracker.data.model.HabitTrackingType
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.time.LocalDate

object BackupUtil {
    private const val SUPPORTED_VERSION = 2
    private const val MAX_BACKUP_BYTES = 10 * 1024 * 1024
    private const val MAX_HABITS = 2_000
    private const val MAX_RECORDS = 100_000
    private const val MAX_COUNTER_VALUE = 1_000_000
    private const val MAX_TIMER_SECONDS = 360 * 60
    private val allowedFrequencies = setOf("DAILY", "WEEKLY", "WEEKDAYS", "WEEKENDS", "CUSTOM")
    private val colorPattern = Regex("^#[0-9A-Fa-f]{6}$")
    private val timePattern = Regex("^(?:[01]\\d|2[0-3]):[0-5]\\d$")

    fun createBackupJson(habits: List<Habit>, records: List<HabitRecord>): String {
        val root = JSONObject()
        val habitsArray = JSONArray()
        habits.forEach { habit -> habitsArray.put(JSONObject().apply {
            put("id", habit.id); put("name", habit.name); put("emoji", habit.emoji); put("colorHex", habit.colorHex)
            put("frequency", habit.frequency); put("customDays", habit.customDays); put("targetCount", habit.targetCount); put("unit", habit.unit)
            put("trackingType", habit.trackingType); put("targetMinutes", habit.targetMinutes)
            put("reminderTime", habit.reminderTime); put("reminderDays", habit.reminderDays); put("note", habit.note)
            put("archived", habit.archived); put("order", habit.order); put("createdAt", habit.createdAt)
        }) }
        val recordsArray = JSONArray()
        records.forEach { record -> recordsArray.put(JSONObject().apply {
            put("id", record.id); put("habitId", record.habitId); put("date", record.date); put("completed", record.completed); put("count", record.count)
            put("outcome", record.outcome); put("elapsedSeconds", record.elapsedSeconds); put("completedAt", record.completedAt)
        }) }
        root.put("habits", habitsArray); root.put("records", recordsArray); root.put("version", SUPPORTED_VERSION); root.put("exportDate", System.currentTimeMillis())
        return root.toString(2)
    }

    /** Strict, bounded parsing retained for internal compatibility and recovery tooling. */
    fun parseBackupJson(json: String): BackupData? {
        if (json.length > MAX_BACKUP_BYTES) return null
        return try {
            val root = JSONObject(json)
            val version = requireInt(root, "version", 1, SUPPORTED_VERSION)
            val exportDate = requireLong(root, "exportDate", 0, System.currentTimeMillis() + 86_400_000L)
            val habitsArray = root.getJSONArray("habits"); val recordsArray = root.getJSONArray("records")
            require(habitsArray.length() <= MAX_HABITS); require(recordsArray.length() <= MAX_RECORDS)
            val habitIds = mutableSetOf<Long>(); val habits = ArrayList<Habit>(habitsArray.length())
            for (index in 0 until habitsArray.length()) {
                val source = habitsArray.getJSONObject(index); val id = requireLong(source, "id", 1, Long.MAX_VALUE); require(habitIds.add(id))
                val frequency = requireString(source, "frequency", 12, false); require(frequency in allowedFrequencies)
                val customDays = requireString(source, "customDays", 13, true); validateDays(customDays, frequency == "CUSTOM")
                val reminderDays = requireString(source, "reminderDays", 13, true); validateDays(reminderDays, false)
                val reminderTime = requireString(source, "reminderTime", 5, true); require(reminderTime.isEmpty() || timePattern.matches(reminderTime))
                val colorHex = requireString(source, "colorHex", 7, false); require(colorPattern.matches(colorHex))
                val targetCount = requireInt(source, "targetCount", 1, MAX_COUNTER_VALUE)
                val trackingType = if (version >= 2) requireString(source, "trackingType", 8, false) else if (targetCount > 1) HabitTrackingType.COUNT.name else HabitTrackingType.CHECK.name
                require(trackingType in HabitTrackingType.entries.map { it.name })
                habits += Habit(
                    id = id, name = requireString(source, "name", 120, false).trim(), emoji = requireString(source, "emoji", 16, false), colorHex = colorHex,
                    frequency = frequency, customDays = customDays, targetCount = targetCount, unit = requireString(source, "unit", 40, true), trackingType = trackingType,
                    targetMinutes = if (version >= 2) requireInt(source, "targetMinutes", 1, 360) else 10,
                    reminderTime = reminderTime, reminderDays = reminderDays, note = requireString(source, "note", 2_000, true), archived = requireBoolean(source, "archived"),
                    order = requireInt(source, "order", 0, 100_000), createdAt = requireLong(source, "createdAt", 0, System.currentTimeMillis() + 86_400_000L)
                )
            }
            val uniqueCheckIns = mutableSetOf<Pair<Long, String>>(); val records = ArrayList<HabitRecord>(recordsArray.length()); val latestAllowedDate = LocalDate.now().plusDays(1)
            for (index in 0 until recordsArray.length()) {
                val source = recordsArray.getJSONObject(index); val habitId = requireLong(source, "habitId", 1, Long.MAX_VALUE); require(habitId in habitIds)
                val dateText = requireString(source, "date", 10, false); val date = LocalDate.parse(dateText); require(!date.isAfter(latestAllowedDate) && date.year >= 1970); require(uniqueCheckIns.add(habitId to dateText))
                val completed = requireBoolean(source, "completed")
                val outcome = if (version >= 2) requireString(source, "outcome", 8, false) else if (completed) HabitOutcome.SUCCESS.name else HabitOutcome.PENDING.name
                require(outcome in HabitOutcome.entries.map { it.name }); require(completed == (outcome == HabitOutcome.SUCCESS.name))
                records += HabitRecord(
                    id = requireLong(source, "id", 1, Long.MAX_VALUE), habitId = habitId, date = dateText, completed = completed,
                    count = requireInt(source, "count", 0, MAX_COUNTER_VALUE), outcome = outcome,
                    elapsedSeconds = if (version >= 2) requireInt(source, "elapsedSeconds", 0, MAX_TIMER_SECONDS) else 0,
                    completedAt = requireLong(source, "completedAt", 0, System.currentTimeMillis() + 86_400_000L)
                )
            }
            BackupData(habits, records, version, exportDate)
        } catch (_: Exception) { null }
    }

    fun readJsonFromUri(context: Context, uri: Uri): String? = try {
        context.contentResolver.openInputStream(uri)?.use { input ->
            val output = ByteArrayOutputStream(); val buffer = ByteArray(DEFAULT_BUFFER_SIZE); var total = 0
            while (true) { val read = input.read(buffer); if (read < 0) break; total += read; if (total > MAX_BACKUP_BYTES) return null; output.write(buffer, 0, read) }
            output.toString(Charsets.UTF_8.name())
        }
    } catch (_: Exception) { null }

    private fun requireString(source: JSONObject, key: String, maxLength: Int, allowEmpty: Boolean): String { val value = source.get(key) as? String ?: error("Invalid $key"); require(value.length <= maxLength); if (!allowEmpty) require(value.isNotBlank()); return value }
    private fun requireLong(source: JSONObject, key: String, minimum: Long, maximum: Long): Long { val number = source.get(key) as? Number ?: error("Invalid $key"); val value = number.toLong(); require(value in minimum..maximum); return value }
    private fun requireInt(source: JSONObject, key: String, minimum: Int, maximum: Int) = requireLong(source, key, minimum.toLong(), maximum.toLong()).toInt()
    private fun requireBoolean(source: JSONObject, key: String): Boolean = source.get(key) as? Boolean ?: error("Invalid $key")
    private fun validateDays(value: String, required: Boolean) { if (value.isEmpty()) { require(!required); return }; val days = value.split(','); require(days.size <= 7 && days.distinct().size == days.size && days.all { it.toIntOrNull()?.let { day -> day in 1..7 } == true }) }
}

data class BackupData(val habits: List<Habit>, val records: List<HabitRecord>, val version: Int, val exportDate: Long)
