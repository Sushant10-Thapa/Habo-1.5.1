package com.hostel.habo_minimalhabittracker.data.export

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.hostel.habo_minimalhabittracker.data.model.Habit
import com.hostel.habo_minimalhabittracker.data.model.HabitRecord
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportUtil {
    fun exportHabitsToCsv(context: Context, habits: List<Habit>, records: List<HabitRecord>): Uri? = try {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val directory = File(context.cacheDir, "exports").apply { mkdirs() }
        directory.listFiles()?.filter(File::isFile)?.forEach(File::delete)
        val file = File(directory, "habits_export_$timestamp.csv")
        FileWriter(file).use { writer ->
            writer.append(csvRow("Habit Name", "Emoji", "Frequency", "Tracking Type", "Target", "Unit", "Timer Minutes", "Note", "Date", "Outcome", "Completed", "Count", "Elapsed Seconds"))
            val grouped = records.groupBy { it.habitId }
            habits.forEach { habit ->
                val habitRecords = grouped[habit.id].orEmpty()
                if (habitRecords.isEmpty()) writer.append(csvRow(habit.name, habit.emoji, habit.frequency, habit.trackingType, habit.targetCount, habit.unit, habit.targetMinutes, habit.note, "", "", "", "", ""))
                else habitRecords.forEach { record -> writer.append(csvRow(habit.name, habit.emoji, habit.frequency, habit.trackingType, habit.targetCount, habit.unit, habit.targetMinutes, habit.note, record.date, record.outcome, record.completed, record.count, record.elapsedSeconds)) }
            }
        }
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    } catch (_: Exception) { null }

    private fun escapeCsv(value: String): String {
        val neutralized = if (value.firstOrNull() in setOf('=', '+', '-', '@', '\t', '\r')) "'$value" else value
        val escaped = neutralized.replace("\"", "\"\"")
        return if (escaped.any { it == ',' || it == '\"' || it == '\n' || it == '\r' }) "\"$escaped\"" else escaped
    }
    private fun csvRow(vararg values: Any?): String = values.joinToString(",") { escapeCsv(it?.toString().orEmpty()) } + "\n"
    fun shareCsvFile(context: Context, uri: Uri) {
        val send = Intent(Intent.ACTION_SEND).apply { type = "text/csv"; putExtra(Intent.EXTRA_STREAM, uri); clipData = ClipData.newRawUri("Habit export", uri); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        context.startActivity(Intent.createChooser(send, "Share habits data").apply { addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK) })
    }
}
