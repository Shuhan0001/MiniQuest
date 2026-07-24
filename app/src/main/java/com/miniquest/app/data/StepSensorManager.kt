package com.miniquest.app.data

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sqrt

class StepSensorManager(private val context: Context) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val sensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    val hasStepSensor: Boolean = sensor != null
    private val prefs = context.getSharedPreferences("miniquest_steps", Context.MODE_PRIVATE)
    private var internalSteps = 0
    private fun getTodayDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    init {
        val savedDate = prefs.getString("last_date", "")
        val today = getTodayDate()

        if (savedDate == today) {
            internalSteps = prefs.getInt("steps", 0)
        } else {
            internalSteps = 0
            saveStepsToStorage()
        }
    }

    private fun saveStepsToStorage() {
        prefs.edit()
            .putInt("steps", internalSteps)
            .putString("last_date", getTodayDate())
            .apply()
    }

    private val resetSignal = MutableSharedFlow<Unit>(replay = 0, extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    fun resetSteps() {
        internalSteps = 0
        saveStepsToStorage()
        resetSignal.tryEmit(Unit)
    }

    fun stepFlow(): Flow<Int> = callbackFlow {
        if (sensor == null) {
            trySend(0)
            close()
            return@callbackFlow
        }

        trySend(internalSteps)
        var lastShakeTime: Long = 0
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    val x = it.values[0]
                    val y = it.values[1]
                    val z = it.values[2]
                    val magnitude = sqrt(x * x + y * y + z * z)
                    if (magnitude > 13) {
                        val currentTime = System.currentTimeMillis()
                        if (currentTime - lastShakeTime > 300) {
                            internalSteps++
                            saveStepsToStorage()
                            lastShakeTime = currentTime
                            trySend(internalSteps)
                        }
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)

        val resetCollector = launch {
            resetSignal.collect {
                trySend(0)
            }
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
            resetCollector.cancel()
        }
    }
}