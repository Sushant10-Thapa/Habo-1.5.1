package com.hostel.habo_minimalhabittracker.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.hostel.habo_minimalhabittracker.data.model.Achievement
import com.hostel.habo_minimalhabittracker.data.model.Habit
import com.hostel.habo_minimalhabittracker.data.model.HabitRecord

@Database(
    entities = [Habit::class, HabitRecord::class, Achievement::class],
    version = 3,
    exportSchema = false
)
abstract class HabitDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun habitRecordDao(): HabitRecordDao
    abstract fun achievementDao(): AchievementDao

    companion object {
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE habits ADD COLUMN trackingType TEXT NOT NULL DEFAULT 'CHECK'")
                db.execSQL("ALTER TABLE habits ADD COLUMN targetMinutes INTEGER NOT NULL DEFAULT 10")
                db.execSQL("UPDATE habits SET trackingType = 'COUNT' WHERE targetCount > 1")
                db.execSQL("ALTER TABLE habit_records ADD COLUMN outcome TEXT NOT NULL DEFAULT 'PENDING'")
                db.execSQL("ALTER TABLE habit_records ADD COLUMN elapsedSeconds INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE habit_records SET outcome = CASE WHEN completed = 1 THEN 'SUCCESS' ELSE 'PENDING' END")
            }
        }
    }
}
