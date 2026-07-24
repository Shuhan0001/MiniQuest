package com.miniquest.app.model

import androidx.room.Entity
import androidx.room.PrimaryKey
enum class QuestType {
    ROUTINE,
    ADVENTURE
}
@Entity(tableName = "quests")
data class Quest(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String = "",
    val type: QuestType,
    val difficulty: Difficulty,
    val expReward: Int,
    val goldReward: Int = 0,
    val isCompleted: Boolean = false,
    val createdDate: Long = System.currentTimeMillis()
)