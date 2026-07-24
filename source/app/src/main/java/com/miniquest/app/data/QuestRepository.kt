package com.miniquest.app.data

import com.miniquest.app.model.PlayerStats
import com.miniquest.app.model.Quest
import kotlinx.coroutines.flow.Flow

class QuestRepository(private val questDao: QuestDao, private val playerStatsDao: PlayerStatsDao) {

    val allQuests: Flow<List<Quest>> = questDao.getAllQuests()
    val playerStats: Flow<PlayerStats?> = playerStatsDao.getPlayerStats()

    suspend fun addQuest(quest: Quest) {
        questDao.insertQuest(quest)
    }
    suspend fun initPlayerIfNeeded() {
        val existingPlayer = playerStatsDao.getPlayerStatsSync()
        if (existingPlayer == null) {
            playerStatsDao.insertOrUpdateStats(PlayerStats())
        }
    }

    suspend fun updatePlayerStats(stats: PlayerStats) {
        playerStatsDao.insertOrUpdateStats(stats)
    }

    suspend fun completeQuest(quest: Quest) {
        if (quest.isCompleted) return
        questDao.updateQuest(quest.copy(isCompleted = true))
        val currentPlayer = playerStatsDao.getPlayerStatsSync() ?: PlayerStats()
        var newExp = currentPlayer.currentExp + quest.expReward
        var newLevel = currentPlayer.level
        val newGold = currentPlayer.gold + quest.goldReward
        if (newExp >= currentPlayer.maxExp) {
            newLevel += 1
            newExp -= currentPlayer.maxExp
        }

        val updatedPlayer = currentPlayer.copy(
            currentExp = newExp,
            level = newLevel,
            gold = newGold
        )
        playerStatsDao.insertOrUpdateStats(updatedPlayer)
    }

    suspend fun deleteQuest(quest: Quest) {
        questDao.deleteQuest(quest)
    }
}