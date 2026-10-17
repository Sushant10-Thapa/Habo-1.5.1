package com.hostel.habo_minimalhabittracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "achievements")
data class Achievement(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val habitId: Long,
    val type: String,
    val streakThreshold: Int,
    val achievedAt: Long = System.currentTimeMillis(),
    val badgeEmoji: String = "🔥"
)

enum class AchievementType(val threshold: Int, val emoji: String, val title: String) {
    BEGINNER(3, "🛡️", "Bronze Rank"),
    CONSISTENT(7, "⚔️", "Silver Rank"),
    GOLD(14, "👑", "Gold Rank"),
    MASTER(30, "💠", "Platinum Rank"),
    DIAMOND(60, "💎", "Diamond Rank"),
    CENTURION(100, "🔮", "Master Rank"),
    MYTHIC(180, "🌌", "Mythic Rank"),
    LEGEND(365, "🏆", "Legend Rank")
}
