package com.example.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LeaderboardDao {
    @Query("SELECT * FROM leaderboard ORDER BY score DESC LIMIT 50")
    fun getAllTopEntries(): Flow<List<LeaderboardEntry>>

    @Query("SELECT * FROM leaderboard WHERE mode = :mode ORDER BY score DESC LIMIT 20")
    fun getTopEntriesFiltered(mode: String): Flow<List<LeaderboardEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: LeaderboardEntry)

    @Query("DELETE FROM leaderboard")
    suspend fun clearLeaderboard()
}

@Dao
interface UserStatsDao {
    @Query("SELECT * FROM user_stats WHERE id = 1")
    fun getUserStatsFlow(): Flow<UserStats?>

    @Query("SELECT * FROM user_stats WHERE id = 1")
    suspend fun getUserStats(): UserStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateStats(stats: UserStats)
}

@Dao
interface UnlockedAchievementDao {
    @Query("SELECT * FROM unlocked_achievements")
    fun getUnlockedAchievements(): Flow<List<UnlockedAchievement>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun unlockAchievement(achievement: UnlockedAchievement)

    @Query("DELETE FROM unlocked_achievements")
    suspend fun clearAchievements()
}
