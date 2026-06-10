package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leaderboard")
data class LeaderboardEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val playerName: String,
    val score: Int,
    val mode: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Int = 1, // Singleton row for the local player profile
    val gamesPlayed: Int = 0,
    val totalCorrect: Int = 0,
    val totalIncorrect: Int = 0,
    val highestScore: Int = 0,
    val currentStreak: Int = 0,
    val highestStreak: Int = 0,
    val totalPoints: Int = 0
)

@Entity(tableName = "unlocked_achievements")
data class UnlockedAchievement(
    @PrimaryKey val achievementId: String,
    val unlockedAt: Long = System.currentTimeMillis()
)
