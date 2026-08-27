package com.example.hardware

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.example.data.model.MotionSensitivity
import kotlin.math.abs
import kotlin.math.sqrt

class MotionTheftDetector(
    context: Context,
    private val onMotionDetected: (delta: Float) -> Unit,
    private val onTelemetryUpdate: (accel: Float) -> Unit = {}
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val proximitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_PROXIMITY)

    private var isArmed: Boolean = false
    private var armingTimestamp: Long = 0L
    private var gracePeriodMs: Long = 5000L
    private var sensitivity: MotionSensitivity = MotionSensitivity.MEDIUM

    private var lastX = 0f
    private var lastY = 0f
    private var lastZ = 0f
    private var isInitialized = false

    fun startListening(sensitivity: MotionSensitivity = MotionSensitivity.MEDIUM, gracePeriodSeconds: Int = 5) {
        this.sensitivity = sensitivity
        this.gracePeriodMs = gracePeriodSeconds * 1000L
        this.armingTimestamp = System.currentTimeMillis()
        this.isArmed = true
        this.isInitialized = false

        accelerometer?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        proximitySensor?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    fun stopListening() {
        isArmed = false
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (!isArmed || event == null) return

        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            if (!isInitialized) {
                lastX = x
                lastY = y
                lastZ = z
                isInitialized = true
                return
            }

            val deltaX = abs(x - lastX)
            val deltaY = abs(y - lastY)
            val deltaZ = abs(z - lastZ)
            val delta = sqrt((deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ).toDouble()).toFloat()

            lastX = x
            lastY = y
            lastZ = z

            onTelemetryUpdate(delta)

            val elapsedSinceArm = System.currentTimeMillis() - armingTimestamp
            if (elapsedSinceArm > gracePeriodMs) {
                if (delta > sensitivity.threshold) {
                    onMotionDetected(delta)
                }
            }
        } else if (event.sensor.type == Sensor.TYPE_PROXIMITY) {
            val distance = event.values[0]
            val maxRange = event.sensor.maximumRange
            val elapsedSinceArm = System.currentTimeMillis() - armingTimestamp
            if (elapsedSinceArm > gracePeriodMs && distance >= maxRange) {
                // Device pulled out of pocket/bag
                onMotionDetected(9.9f)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
