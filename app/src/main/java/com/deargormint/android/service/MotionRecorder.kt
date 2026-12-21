package com.deargormint.android.service

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.HandlerThread
import com.deargormint.android.model.MotionSample
import kotlin.math.max
import kotlin.math.sqrt

class MotionRecorder(context: Context) : SensorEventListener {
    private val sensorManager =
        context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer =
        sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER, true)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val linearAcceleration =
        sensorManager?.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)
    private val gravitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
    private val gyroscope = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    private val rotationVector =
        sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

    private var listenerThread: HandlerThread? = null
    private var sensorHandler: Handler? = null
    private var onSample: ((MotionSample) -> Unit)? = null
    private var startedAtUptimeNanos = 0L
    private var isRecording = false

    private val gravity = floatArrayOf(0f, 0f, 9.80665f)
    private var hasGravity = false
    private val rotationRate = floatArrayOf(0f, 0f, 0f)
    private val rotationMatrix = FloatArray(9)
    private val orientation = floatArrayOf(0f, 0f, 0f)
    private val registeredSensorTypes = mutableSetOf<Int>()

    val isAvailable: Boolean
        get() = sensorManager != null && (linearAcceleration != null || accelerometer != null)

    fun start(startedAtUptimeNanos: Long, onSample: (MotionSample) -> Unit) {
        check(isAvailable) { "Device motion is unavailable on this Android phone." }
        check(!isRecording) { "A motion recording is already active." }

        this.startedAtUptimeNanos = startedAtUptimeNanos
        this.onSample = onSample
        hasGravity = false
        gravity[0] = 0f
        gravity[1] = 0f
        gravity[2] = 9.80665f
        rotationRate.fill(0f)
        orientation.fill(0f)
        registeredSensorTypes.clear()

        val thread = HandlerThread("deargormint-motion").apply { start() }
        listenerThread = thread
        sensorHandler = Handler(thread.looper)
        isRecording = true

        register(linearAcceleration ?: accelerometer)
        register(gravitySensor)
        if (gravitySensor == null) {
            register(accelerometer)
        }
        register(gyroscope)
        register(rotationVector)

        if (registeredSensorTypes.isEmpty()) {
            stop()
            throw IllegalStateException("No motion sensors could be started on this device.")
        }
    }

    fun stop() {
        if (sensorManager != null) {
            sensorManager.unregisterListener(this)
        }
        registeredSensorTypes.clear()
        onSample = null
        isRecording = false
        listenerThread?.quitSafely()
        listenerThread = null
        sensorHandler = null
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (!isRecording) return

        when (event.sensor.type) {
            Sensor.TYPE_GRAVITY -> {
                event.values.copyInto(gravity, endIndex = 3)
                hasGravity = true
            }

            Sensor.TYPE_ACCELEROMETER -> {
                if (gravitySensor == null) {
                    if (!hasGravity) {
                        event.values.copyInto(gravity, endIndex = 3)
                        hasGravity = true
                    } else {
                        for (index in 0..2) {
                            gravity[index] = 0.8f * gravity[index] + 0.2f * event.values[index]
                        }
                    }
                }
                if (linearAcceleration == null) {
                    emitSample(
                        timestampNanos = event.timestamp,
                        linearX = event.values[0] - gravity[0],
                        linearY = event.values[1] - gravity[1],
                        linearZ = event.values[2] - gravity[2],
                    )
                }
            }

            Sensor.TYPE_LINEAR_ACCELERATION -> {
                emitSample(
                    timestampNanos = event.timestamp,
                    linearX = event.values[0],
                    linearY = event.values[1],
                    linearZ = event.values[2],
                )
            }

            Sensor.TYPE_GYROSCOPE -> {
                event.values.copyInto(rotationRate, endIndex = 3)
            }

            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientation)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun register(sensor: Sensor?) {
        if (sensor == null || sensor.type in registeredSensorTypes) return
        val manager = sensorManager ?: return
        val handler = sensorHandler ?: return
        if (manager.registerListener(this, sensor, 10_000, handler)) {
            registeredSensorTypes += sensor.type
        }
    }

    private fun emitSample(
        timestampNanos: Long,
        linearX: Float,
        linearY: Float,
        linearZ: Float,
    ) {
        val gravityMagnitude = sqrt(
            gravity[0] * gravity[0] + gravity[1] * gravity[1] + gravity[2] * gravity[2]
        )
        val gx = if (gravityMagnitude > 0f) gravity[0] / gravityMagnitude else 0f
        val gy = if (gravityMagnitude > 0f) gravity[1] / gravityMagnitude else 0f
        val gz = if (gravityMagnitude > 0f) gravity[2] / gravityMagnitude else 1f
        val verticalAcceleration = linearX * gx + linearY * gy + linearZ * gz
        val elapsedTime = max(0.0, (timestampNanos - startedAtUptimeNanos) / 1_000_000_000.0)

        onSample?.invoke(
            MotionSample(
                elapsedTime = elapsedTime,
                userAccelerationX = (linearX / 9.80665f).toDouble(),
                userAccelerationY = (linearY / 9.80665f).toDouble(),
                userAccelerationZ = (linearZ / 9.80665f).toDouble(),
                gravityX = gx.toDouble(),
                gravityY = gy.toDouble(),
                gravityZ = gz.toDouble(),
                rotationX = rotationRate[0].toDouble(),
                rotationY = rotationRate[1].toDouble(),
                rotationZ = rotationRate[2].toDouble(),
                pitch = orientation[1].toDouble(),
                roll = orientation[2].toDouble(),
                yaw = orientation[0].toDouble(),
                verticalAcceleration = verticalAcceleration.toDouble(),
            )
        )
    }
}
