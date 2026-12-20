package com.deargormint.android.data

import com.deargormint.android.model.LocationSample
import com.deargormint.android.model.MotionSample
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

class RideFileSystem(filesDirectory: File) {
    val rootDirectory: File = File(filesDirectory, "Khadda").apply { mkdirs() }

    fun fileFor(relativePath: String): File = File(rootDirectory, relativePath)
}

class RideDataWriter(
    rideId: String,
    fileSystem: RideFileSystem,
) {
    val motionCSVRelativePath: String
    val locationCSVRelativePath: String

    private val motionStream: FileOutputStream
    private val locationStream: FileOutputStream
    private val motionBuffer = StringBuilder()
    private val locationBuffer = StringBuilder()
    private var isFinished = false
    private val flushThreshold = 64 * 1_024

    init {
        val relativeDirectory = "Rides/$rideId"
        val rideDirectory = fileSystem.fileFor(relativeDirectory).apply { mkdirs() }
        if (!rideDirectory.isDirectory) {
            throw IllegalStateException("Could not create the ride directory.")
        }

        motionCSVRelativePath = "$relativeDirectory/motion.csv"
        locationCSVRelativePath = "$relativeDirectory/location.csv"

        val motionFile = File(rideDirectory, "motion.csv")
        val locationFile = File(rideDirectory, "location.csv")
        motionStream = FileOutputStream(motionFile, false)
        locationStream = FileOutputStream(locationFile, false)

        motionStream.write(MotionCSV.HEADER.toByteArray(Charsets.UTF_8))
        locationStream.write(LocationCSV.HEADER.toByteArray(Charsets.UTF_8))
    }

    @Synchronized
    fun append(sample: MotionSample) {
        if (isFinished) return
        motionBuffer.append(MotionCSV.row(sample))
        if (motionBuffer.length >= flushThreshold) {
            flushMotion()
        }
    }

    @Synchronized
    fun append(sample: LocationSample) {
        if (isFinished) return
        locationBuffer.append(LocationCSV.row(sample))
        if (locationBuffer.length >= flushThreshold) {
            flushLocation()
        }
    }

    @Synchronized
    fun finish() {
        if (isFinished) return
        try {
            flushMotion()
            flushLocation()
            motionStream.fd.sync()
            locationStream.fd.sync()
        } finally {
            motionStream.close()
            locationStream.close()
            isFinished = true
        }
    }

    private fun flushMotion() {
        if (motionBuffer.isEmpty()) return
        motionStream.write(motionBuffer.toString().toByteArray(Charsets.UTF_8))
        motionBuffer.setLength(0)
    }

    private fun flushLocation() {
        if (locationBuffer.isEmpty()) return
        locationStream.write(locationBuffer.toString().toByteArray(Charsets.UTF_8))
        locationBuffer.setLength(0)
    }
}

private object MotionCSV {
    val HEADER: String = listOf(
        "elapsed_s",
        "user_accel_x_g", "user_accel_y_g", "user_accel_z_g",
        "gravity_x_g", "gravity_y_g", "gravity_z_g",
        "rotation_x_rad_s", "rotation_y_rad_s", "rotation_z_rad_s",
        "pitch_rad", "roll_rad", "yaw_rad", "vertical_accel_m_s2",
    ).joinToString(",") + "\n"

    fun row(sample: MotionSample): String = listOf(
        sample.elapsedTime,
        sample.userAccelerationX, sample.userAccelerationY, sample.userAccelerationZ,
        sample.gravityX, sample.gravityY, sample.gravityZ,
        sample.rotationX, sample.rotationY, sample.rotationZ,
        sample.pitch, sample.roll, sample.yaw, sample.verticalAcceleration,
    ).joinToString(",") { CSVNumber.string(it) } + "\n"
}

private object LocationCSV {
    val HEADER: String = listOf(
        "elapsed_s", "latitude", "longitude", "altitude_m",
        "horizontal_accuracy_m", "speed_m_s", "course_degrees",
    ).joinToString(",") + "\n"

    fun row(sample: LocationSample): String = listOf(
        CSVNumber.string(sample.elapsedTime),
        CSVNumber.string(sample.latitude),
        CSVNumber.string(sample.longitude),
        CSVNumber.string(sample.altitude),
        CSVNumber.string(sample.horizontalAccuracy),
        sample.speedMetersPerSecond?.let(CSVNumber::string) ?: "",
        sample.course?.let(CSVNumber::string) ?: "",
    ).joinToString(",") + "\n"
}

private object CSVNumber {
    fun string(value: Double): String = String.format(Locale.US, "%.8f", value)
}
