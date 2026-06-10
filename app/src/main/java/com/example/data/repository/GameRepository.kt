package com.example.data.repository

import com.example.data.db.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.Serializable

data class GameAchievement(
    val id: String,
    val title: String,
    val description: String,
    val requirementText: String,
    val icon: String // Emoji representation
) : Serializable

object AchievementList {
    val list = listOf(
        GameAchievement(
            "first_steps",
            "First Steps",
            "Identify 10 flags correctly",
            "10 correct answers",
            "🚶"
        ),
        GameAchievement(
            "explorer",
            "Explorer",
            "Identify 50 flags correctly",
            "50 correct answers",
            "🌍"
        ),
        GameAchievement(
            "flag_enthusiast",
            "Flag Enthusiast",
            "Identify 100 flags correctly",
            "100 correct answers",
            "🎖"
        ),
        GameAchievement(
            "vexillologist",
            "Vexillologist",
            "Identify 500 flags correctly",
            "500 correct answers",
            "🚩"
        ),
        GameAchievement(
            "master_of_nations",
            "Master of Nations",
            "Accumulate a whopping total of 5,000 points",
            "5,000 points total",
            "🏆"
        ),
        GameAchievement(
            "streaker",
            "On Fire",
            "Reach a consecutive correct streak of 5",
            "5 streak 🔥",
            "🔥"
        ),
        GameAchievement(
            "legendary_streak",
            "Legendary Vexillologist",
            "Reach a consecutive correct streak of 10",
            "10 streak 🔥🔥🔥",
            "⚡"
        ),
        GameAchievement(
            "perfect_classic",
            "Perfect 10",
            "Complete a Classic mode round with 10 out of 10 correct!",
            "10/10 in Classic",
            "💯"
        )
    )
}

class GameRepository(private val database: AppDatabase) {
    private val leaderboardDao = database.leaderboardDao()
    private val userStatsDao = database.userStatsDao()
    private val unlockedAchievementDao = database.unlockedAchievementDao()

    val leaderboardFlow: Flow<List<LeaderboardEntry>> = leaderboardDao.getAllTopEntries()

    val userStatsFlow: Flow<UserStats> = userStatsDao.getUserStatsFlow().map { it ?: UserStats() }

    val unlockedAchievementsFlow: Flow<List<UnlockedAchievement>> =
        unlockedAchievementDao.getUnlockedAchievements()

    fun getLeaderboardByMode(mode: String): Flow<List<LeaderboardEntry>> =
        leaderboardDao.getTopEntriesFiltered(mode)

    suspend fun saveLeaderboardScore(playerName: String, score: Int, mode: String) {
        val entry = LeaderboardEntry(playerName = playerName, score = score, mode = mode)
        leaderboardDao.insertEntry(entry)
    }

    /**
     * Records a finished round, updates user stats, and evaluates achievements.
     * Returns a list of newly unlocked achievements to trigger celebrations.
     */
    suspend fun recordGameSession(
        score: Int,
        correctAnswers: Int,
        incorrectAnswers: Int,
        highestStreakInSession: Int,
        mode: String
    ): List<GameAchievement> {
        val currentStats = userStatsDao.getUserStats() ?: UserStats()
        
        val newHighestScore = maxOf(currentStats.highestScore, score)
        val newHighestStreak = maxOf(currentStats.highestStreak, highestStreakInSession)
        val updatedCorrectCount = currentStats.totalCorrect + correctAnswers
        val updatedIncorrectCount = currentStats.totalIncorrect + incorrectAnswers
        val updatedPoints = currentStats.totalPoints + score
        val updatedGamesPlayed = currentStats.gamesPlayed + 1

        val updatedStats = currentStats.copy(
            gamesPlayed = updatedGamesPlayed,
            totalCorrect = updatedCorrectCount,
            totalIncorrect = updatedIncorrectCount,
            highestScore = newHighestScore,
            highestStreak = newHighestStreak,
            totalPoints = updatedPoints
        )

        userStatsDao.insertOrUpdateStats(updatedStats)

        // Evaluate newly unlocked achievements
        return checkAchievements(updatedStats, correctAnswers, mode)
    }

    private suspend fun checkAchievements(
        stats: UserStats,
        sessionCorrect: Int,
        mode: String
    ): List<GameAchievement> {
        // Collect currently unlocked
        val currentUnlockedIds = mutableSetOf<String>()
        unlockedAchievementDao.getUnlockedAchievements().map { list ->
            list.forEach { currentUnlockedIds.add(it.achievementId) }
        }
        
        val newlyUnlocked = mutableListOf<GameAchievement>()

        fun tryUnlock(id: String) {
            // Check if not already in global DB records
            // Note: Since getting flow inside a suspend function isn't reactive,
            // we will query the DB or we can safely write to DB and let it auto-filter.
            // But to return precise newly unlocked achievements, we checks them against existing.
            newlyUnlocked.add(AchievementList.list.first { it.id == id })
        }

        // 1. First Steps: 10 correct
        if (stats.totalCorrect >= 10 && !currentUnlockedIds.contains("first_steps")) tryUnlock("first_steps")
        // 2. Explorer: 50 correct
        if (stats.totalCorrect >= 50 && !currentUnlockedIds.contains("explorer")) tryUnlock("explorer")
        // 3. Flag Enthusiast: 100 correct
        if (stats.totalCorrect >= 100 && !currentUnlockedIds.contains("flag_enthusiast")) tryUnlock("flag_enthusiast")
        // 4. Vexillologist: 500 correct
        if (stats.totalCorrect >= 500 && !currentUnlockedIds.contains("vexillologist")) tryUnlock("vexillologist")
        // 5. Master of Nations: 5000 points
        if (stats.totalPoints >= 5000 && !currentUnlockedIds.contains("master_of_nations")) tryUnlock("master_of_nations")
        // 6. Streaker: 5 streak
        if (stats.highestStreak >= 5 && !currentUnlockedIds.contains("streaker")) tryUnlock("streaker")
        // 7. Legendary: 10 streak
        if (stats.highestStreak >= 10 && !currentUnlockedIds.contains("legendary_streak")) tryUnlock("legendary_streak")
        // 8. Perfect Classic: 10/10 in Classic mode
        if (mode == "Classic" && sessionCorrect == 10 && !currentUnlockedIds.contains("perfect_classic")) tryUnlock("perfect_classic")

        // Write any newly unlocked achievements to persistent storage
        for (ach in newlyUnlocked) {
            unlockedAchievementDao.unlockAchievement(UnlockedAchievement(ach.id))
        }

        return newlyUnlocked
    }

    suspend fun clearLeaderboard() {
        leaderboardDao.clearLeaderboard()
    }

    suspend fun resetAllData() {
        leaderboardDao.clearLeaderboard()
        unlockedAchievementDao.clearAchievements()
        // Reset user stats
        userStatsDao.insertOrUpdateStats(UserStats())
    }
}
