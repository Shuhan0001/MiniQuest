package com.miniquest.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.miniquest.app.model.PlayerStats
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerStatsDao {
    @Query("SELECT * FROM player_stats WHERE id = 0")
    fun getPlayerStats(): Flow<PlayerStats?>
    @Query("SELECT * FROM player_stats WHERE id = 0")
    suspend fun getPlayerStatsSync(): PlayerStats?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateStats(stats: PlayerStats)
}