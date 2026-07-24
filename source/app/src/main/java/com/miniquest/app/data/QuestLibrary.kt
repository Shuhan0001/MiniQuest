package com.miniquest.app.data

import com.miniquest.app.model.Difficulty
import com.miniquest.app.model.Quest
import com.miniquest.app.model.QuestType
import kotlin.random.Random
object QuestLibrary {

    private val adventures = listOf(
        "Pick up a drink you’ve never tried from the corner shop." to Difficulty.EASY,
        "Walk home a different way than usual." to Difficulty.MEDIUM,
        "Take a photo of the sky you find most beautiful in this city." to Difficulty.EASY,
        "Say a sincere thank you to a server and compliment them." to Difficulty.MEDIUM,
        "Take 10 minutes to sit on a park bench and stay off your phone." to Difficulty.HARD, // hard for me
        "Message an old friend you haven’t spoken to in ages." to Difficulty.MEDIUM,
        "Pop into a small shop you’ve never been in before." to Difficulty.EASY,
        "Keep brushing your teeth with your non-dominant hand (left/right)." to Difficulty.HARD,
        "Look for a little red flower in this city." to Difficulty.EASY
    )

    fun generateRandomQuest(): Quest {
        val (title, diff) = adventures.random()
        val xp = when(diff) {
            Difficulty.EASY -> 15
            Difficulty.MEDIUM -> 30
            Difficulty.HARD -> 50
            Difficulty.EPIC -> 100
        }

        val gold = xp / 2

        return Quest(
            title = title,
            description = "Break out of your usual habits and go explore!",
            type = QuestType.ADVENTURE,
            difficulty = diff,
            expReward = xp,
            goldReward = gold
        )
    }
}