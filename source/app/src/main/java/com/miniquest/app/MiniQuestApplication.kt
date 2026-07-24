package com.miniquest.app

import android.app.Application
import com.miniquest.app.data.AppDatabase
import com.miniquest.app.data.QuestRepository
import com.miniquest.app.data.StepSensorManager

class MiniQuestApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { QuestRepository(database.questDao(), database.playerStatsDao()) }
    val sensorManager by lazy { StepSensorManager(this) }
}