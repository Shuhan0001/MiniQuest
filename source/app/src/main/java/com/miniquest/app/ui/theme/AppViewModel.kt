package com.miniquest.app.ui.theme

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.miniquest.app.MiniQuestApplication
import com.miniquest.app.data.QuestLibrary
import com.miniquest.app.data.QuestRepository
import com.miniquest.app.data.StepSensorManager
import com.miniquest.app.model.Difficulty
import com.miniquest.app.model.Quest
import com.miniquest.app.model.QuestType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
class AppViewModel(
    application: Application,
    private val repository: QuestRepository,
    private val sensorManager: StepSensorManager
) : AndroidViewModel(application) {
    private val _allQuests = MutableStateFlow<List<Quest>>(emptyList())
    val allQuests: StateFlow<List<Quest>> = _allQuests

    val playerStats = repository.playerStats.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val currentSteps = sensorManager.stepFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val hasSensor = sensorManager.hasStepSensor
    var showSplashScreen by mutableStateOf(true)
        private set
    fun dismissSplashScreen() {
        showSplashScreen = false
    }

    private val _showEmergencyAlert = MutableStateFlow<Boolean>(false)
    val showEmergencyAlert: StateFlow<Boolean> = _showEmergencyAlert

    private val hfToken = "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"
    private val hfRouterUrl = "https://router.huggingface.co/v1/chat/completions"
    private val routerModels = listOf(
        "google/gemma-2-2b-it",
        "Qwen/Qwen2.5-1.5B-Instruct",
        "tiiuae/falcon-7b-instruct"
    )

    private val offlineGrimoire = listOf(
        "Trust yourself",
        "Magic Mouse will always be with u",
        "Try to work harder babe!"
    )

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val _wizardReply = MutableStateFlow<String?>(null)
    val wizardReply: StateFlow<String?> = _wizardReply
    private val _isWizardThinking = MutableStateFlow(false)
    val isWizardThinking: StateFlow<Boolean> = _isWizardThinking

    init {
        createNotificationChannel()
        viewModelScope.launch {
            repository.initPlayerIfNeeded()
            repository.allQuests.collect { dbQuests ->
                if (_allQuests.value.isEmpty() || _allQuests.value.size != dbQuests.size) {
                    _allQuests.value = dbQuests
                }
            }
        }
        startEmergencyEventLoop()
    }
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Emergency Quests"
            val descriptionText = "Notifications for urgent tasks"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel("emergency_channel", name, importance).apply {
                description = descriptionText
            }
            val notificationManager = getApplication<Application>().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    private fun sendEmergencyNotification(questTitle: String) {
        val context = getApplication<Application>()
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = NotificationCompat.Builder(context, "emergency_channel")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("EMERGENCY QUEST!")
            .setContentText(questTitle)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .build()
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
    private fun startEmergencyEventLoop() {
        viewModelScope.launch {
            Log.d("MiniQuest", "Emergency Loop Started")
            delay(5000)
            while (true) {
                delay(15_000)
                Log.d("MiniQuest", "Triggering Emergency Event!")

                val baseQuest = QuestLibrary.generateRandomQuest()
                val emergency = baseQuest.copy(
                    title = "! " + baseQuest.title,
                    description = "URGENT! " + baseQuest.description,
                    difficulty = Difficulty.HARD,
                    goldReward = (baseQuest.goldReward * 2).coerceAtLeast(50),
                    expReward = (baseQuest.expReward * 2).coerceAtLeast(100)
                )

                repository.addQuest(emergency)

                // Trigger an in-app pop-up
                _showEmergencyAlert.value = true

                // Trigger system notification pop-up
                sendEmergencyNotification(emergency.title)
            }
        }
    }

    fun dismissEmergencyAlert() {
        _showEmergencyAlert.value = false
    }

    fun moveQuest(fromIndex: Int, toIndex: Int) {
        val currentList = _allQuests.value.toMutableList()
        if (fromIndex in currentList.indices && toIndex in currentList.indices) {
            val item = currentList.removeAt(fromIndex)
            currentList.add(toIndex, item)
            _allQuests.value = currentList
        }
    }

    fun addRandomAdventure() {
        viewModelScope.launch {
            val quest = QuestLibrary.generateRandomQuest()
            repository.addQuest(quest)
        }
    }

    fun addRoutineQuest(customTitle: String, difficulty: Difficulty = Difficulty.EASY) {
        viewModelScope.launch {
            val (exp, gold) = when (difficulty) {
                Difficulty.EASY -> 10 to 5
                Difficulty.MEDIUM -> 20 to 15
                Difficulty.HARD -> 50 to 40
                Difficulty.EPIC -> 100 to 100
            }
            val quest = Quest(
                title = if (customTitle.isBlank()) "Routine Task" else customTitle,
                description = "Daily routine",
                type = QuestType.ROUTINE,
                difficulty = difficulty,
                expReward = exp,
                goldReward = gold
            )
            repository.addQuest(quest)
        }
    }

    fun completeQuest(quest: Quest) {
        viewModelScope.launch { repository.completeQuest(quest) }
        val currentList = _allQuests.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == quest.id }
        if (index != -1) {
            val updatedQuest = currentList[index].copy(isCompleted = true)
            currentList[index] = updatedQuest
            _allQuests.value = currentList
        }
    }

    fun deleteQuest(quest: Quest) {
        viewModelScope.launch { repository.deleteQuest(quest) }
        val currentList = _allQuests.value.toMutableList()
        currentList.removeAll { it.id == quest.id }
        _allQuests.value = currentList
    }

    fun clearCompletedQuests() {
        viewModelScope.launch {
            val quests = allQuests.value
            quests.filter { it.isCompleted }.forEach { quest ->
                repository.deleteQuest(quest)
            }
        }
    }

    fun spendGold(cost: Int): Boolean {
        val currentStats = playerStats.value ?: return false
        if (currentStats.gold >= cost) {
            viewModelScope.launch {
                val newStats = currentStats.copy(gold = currentStats.gold - cost)
                repository.updatePlayerStats(newStats)
            }
            return true
        }
        return false
    }

    fun claimEnergy() {
        val stepsToClaim = currentSteps.value
        if (stepsToClaim <= 0) return
        val currentStats = playerStats.value ?: return
        viewModelScope.launch {
            val xpGain = (stepsToClaim / 10) * 5
            val goldGain = (stepsToClaim / 10) * 2
            if (xpGain == 0 && stepsToClaim > 0) return@launch
            var newExp = currentStats.currentExp + xpGain
            var newLevel = currentStats.level
            val newGold = currentStats.gold + goldGain
            if (newExp >= currentStats.maxExp) {
                newLevel += 1
                newExp -= currentStats.maxExp
            }
            val newStats = currentStats.copy(currentExp = newExp, level = newLevel, gold = newGold)
            repository.updatePlayerStats(newStats)
            sensorManager.resetSteps()
        }
    }

    fun clearWizardChat() {
        _wizardReply.value = null
        _isWizardThinking.value = false
    }

    fun askGrandWizard(userQuestion: String) {
        viewModelScope.launch {
            _isWizardThinking.value = true
            _wizardReply.value = "..."

            var finalResult: String? = null

            if (!hfToken.contains("my") && hfToken.startsWith("hf")) {
                for (modelId in routerModels) {
                    val (success, result) = tryRouterModel(modelId, userQuestion)
                    if (success && !result.isNullOrBlank()) {
                        finalResult = result
                        break
                    }
                }
            }

            if (finalResult != null) {
                _wizardReply.value = finalResult
            } else {
                _wizardReply.value = offlineGrimoire.random()
            }

            _isWizardThinking.value = false
        }
    }

    private suspend fun tryRouterModel(modelId: String, question: String): Pair<Boolean, String> {
        return withContext(Dispatchers.IO) {
            try {
                val payload = JSONObject().apply {
                    put("model", modelId)
                    val messages = JSONArray().apply {
                        put(JSONObject().apply {
                            put("role", "system")
                            put("content", "You are the Wizard Mouse in a daily manage app. You are friendly and helpful. Give short support or advice in English (under 20 words).")
                        })
                        put(JSONObject().apply {
                            put("role", "user")
                            put("content", question)
                        })
                    }
                    put("messages", messages)
                    val parameters = JSONObject()
                    put("parameters", parameters)
                }
                val body = payload.toString().toRequestBody("application/json".toMediaType())
                val request = Request.Builder()
                    .url(hfRouterUrl)
                    .addHeader("Authorization", "Bearer $hfToken")
                    .addHeader("Content-Type", "application/json")
                    .post(body)
                    .build()
                client.newCall(request).execute().use { response ->
                    val code = response.code
                    val bodyStr = response.body?.string() ?: ""
                    if (!response.isSuccessful) return@withContext false to "HTTP $code: $bodyStr"

                    try {
                        val jsonObj = JSONObject(bodyStr)
                        if (jsonObj.has("choices")) {
                            val choices = jsonObj.getJSONArray("choices")
                            if (choices.length() > 0) {
                                val firstChoice = choices.getJSONObject(0)
                                if (firstChoice.has("message")) {
                                    val msg = firstChoice.getJSONObject("message")
                                    val content = msg.optString("content", "")
                                    if (content.isNotBlank()) return@withContext true to content.trim()
                                }
                            }
                        }
                        return@withContext false to "Empty response content"
                    } catch (e: Exception) {
                        return@withContext false to "Parse error: ${e.message}"
                    }
                }
            } catch (e: Exception) {
                false to "Network error: ${e.message}"
            }
        }
    }

    fun clickCharacterBonus(): Int {
        if (Math.random() < 0.1) {
            val bonus = (1..5).random()
            val current = playerStats.value ?: return 0
            viewModelScope.launch {
                val newStats = current.copy(gold = current.gold + bonus)
                repository.updatePlayerStats(newStats)
            }
            return bonus
        }
        return 0
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>,
                extras: CreationExtras
            ): T {
                val application = checkNotNull(extras[APPLICATION_KEY]) as MiniQuestApplication
                return AppViewModel(application, application.repository, application.sensorManager) as T
            }
        }
    }
}