package com.hostel.habo_minimalhabittracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val emoji: String = "✨",
    val colorHex: String = "#8B7CFF",
    val frequency: String = "DAILY",
    val customDays: String = "",
    val targetCount: Int = 1,
    val unit: String = "",
    val trackingType: String = "CHECK", // CHECK, COUNT, TIMER
    val targetMinutes: Int = 10,
    val reminderTime: String = "",
    val reminderDays: String = "1,2,3,4,5,6,7",
    val note: String = "",
    val archived: Boolean = false,
    val order: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
