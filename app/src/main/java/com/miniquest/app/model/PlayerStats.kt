package com.miniquest.app.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_stats")
data class PlayerStats(
    @PrimaryKey
    val id: Int = 0,

    val level: Int = 1,
    val currentExp: Int = 0,
    val maxExp: Int = 100,

    val gold: Int = 0,

    // useless for now
    val strength: Int = 1,
    val intelligence: Int = 1,
    val charisma: Int = 1
)