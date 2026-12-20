package com.deargormint.android.service

import android.content.Context
import android.location.Location
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.deargormint.android.data.RideDataWriter
import com.deargormint.android.data.RideFileSystem
import com.deargormint.android.data.RideStore
import com.deargormint.android.detection.DetectionConfiguration
import com.deargormint.android.detection.ImpactDetector
import com.deargormint.android.model.ImpactEvent
import com.deargormint.android.model.LiveRideSnapshot
import com.deargormint.android.model.LocationSample
import com.deargormint.android.model.MotionSample
import com.deargormint.android.model.ProtestRateCard
import com.deargormint.android.model.RideSummary
import com.deargormint.android.model.Geometry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.math.max

enum class RideSessionState {
    IDLE,
    PREPARING,
    RECORDING,
    STOPPING,
}

data class RideSessionUiState(
    val state: RideSessionState = RideSessionState.IDLE,
    val elapsedTime: Double = 0.0,
    val distanceMeters: Double = 0.0,
    val events: List<ImpactEvent> = emptyList(),
    val estimatedSampleRate: Double = 0.0,
    val latestVerticalAcceleration: Double = 0.0,
    val locationAccuracy: Double? = null,
    val isCalibrating: Boolean = false,
    val locationStatusText: String = "Location not started",
    val errorMessage: String? = null,
) {
    val isPresentingRecorder: Boolean
        get() = state != RideSessionState.IDLE

    val protestTotal: Int
        get() = ProtestRateCard.total(events)
}

class RideSessionController(context: Context, private val store: RideStore) {
    private val applicationContext = context.applicationContext
    private val fileSystem = RideFileSystem(applicationContext.filesDir)
    private val processingExecutor: ExecutorService =
        Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "deargormint-ride-processing").apply { isDaemon = true }
        }
    private val mainHandler = Handler(Looper.getMainLooper())
    private val motionRecorder = MotionRecorder(applicationContext)
    private val locationRecorder = LocationRecorder(applicationContext)

    private val _uiState = MutableStateFlow(RideSessionUiState())
    val uiState: StateFlow<RideSessionUiState> = _uiState.asStateFlow()

    @Volatile
    private var processingContext: RideProcessingContext? = null

    fun startRide() {
        if (_uiState.value.state != RideSessionState.IDLE) return
        if (!motionRecorder.isAvailable) {
            _uiState.update {
                it.copy(errorMessage = "Device motion is unavailable on this Android phone.")
            }
            return
        }

        _uiState.value = RideSessionUiState(
            state = RideSessionState.PREPARING,
            isCalibrating = true,
            locationStatusText = "Waiting for location permission",
        )

        val rideId = UUID.randomUUID().toString()
        val startedAt = Instant.now()
        val startedAtUptimeNanos = SystemClock.elapsedRealtimeNanos()
        val context = try {
            RideProcessingContext(
                rideId = rideId,
                startedAt = startedAt,
                startedAtUptimeNanos = startedAtUptimeNanos,
                fileSystem = fileSystem,
            )
        } catch (error: Exception) {
            _uiState.update {
                it.copy(
                    state = RideSessionState.IDLE,
                    errorMessage = "Could not create the ride recording: ${error.message}",
                )
            }
            return
        }

        processingContext = context

        locationRecorder.start(
            onLocation = { location ->
                processingExecutor.execute {
                    val snapshot = context.ingestLocation(location)
                    if (snapshot != null) applySnapshot(snapshot)
                }
            },
            onStatus = ::applyLocationStatus,
        )

        try {
            motionRecorder.start(startedAtUptimeNanos) { sample ->
                processingExecutor.execute {
                    val snapshot = context.ingestMotion(sample)
                    if (snapshot != null) applySnapshot(snapshot)
                }
            }
            _uiState.update { it.copy(state = RideSessionState.RECORDING) }
        } catch (error: Exception) {
            locationRecorder.stop()
            context.cancel()
            processingContext = null
            _uiState.update {
                it.copy(
                    state = RideSessionState.IDLE,
                    errorMessage = error.message ?: "Could not start motion recording.",
                )
            }
        }
    }

    fun stopRide() {
        val currentState = _uiState.value.state
        val context = processingContext
        if (currentState != RideSessionState.RECORDING || context == null) return

        _uiState.update { it.copy(state = RideSessionState.STOPPING) }
        motionRecorder.stop()
        locationRecorder.stop()

        val endedAt = Instant.now()
        processingExecutor.execute {
            val result = context.finish(endedAt)
            mainHandler.post {
                processingContext = null
                store.add(result.ride)
                _uiState.update {
                    it.copy(
                        state = RideSessionState.IDLE,
                        errorMessage = result.warning,
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun release() {
        motionRecorder.stop()
        locationRecorder.stop()
        val context = processingContext
        processingContext = null
        if (context != null) {
            processingExecutor.execute { context.cancel() }
        }
        processingExecutor.shutdown()
    }

    private fun applySnapshot(snapshot: LiveRideSnapshot) {
        _uiState.update {
            it.copy(
                elapsedTime = snapshot.elapsedTime,
                distanceMeters = snapshot.distanceMeters,
                events = snapshot.events,
                estimatedSampleRate = snapshot.estimatedSampleRate,
                latestVerticalAcceleration = snapshot.latestVerticalAcceleration,
                locationAccuracy = snapshot.locationAccuracy,
                isCalibrating = snapshot.isCalibrating,
            )
        }
    }

    private fun applyLocationStatus(status: LocationRecorder.Status) {
        val text = when (status) {
            LocationRecorder.Status.WaitingForPermission -> "Waiting for location permission"
            LocationRecorder.Status.Recording -> "GPS recording"
            LocationRecorder.Status.Denied -> "GPS denied - motion only"
            is LocationRecorder.Status.Unavailable -> "GPS unavailable: ${status.message}"
        }
        _uiState.update { it.copy(locationStatusText = text) }
    }
}

private data class RideFinishResult(
    val ride: RideSummary,
    val warning: String?,
)

private class RideProcessingContext(
    private val rideId: String,
    private val startedAt: Instant,
    private val startedAtUptimeNanos: Long,
    fileSystem: RideFileSystem,
) {
    private val writer = RideDataWriter(rideId, fileSystem)
    private var detector = ImpactDetector()
    private var latestLocation: LocationSample? = null
    private var lastDistanceLocation: LocationSample? = null
    private var lastRouteLocation: LocationSample? = null
    private var lastMotionElapsedTime = 0.0
    private var lastSnapshotTime = Double.NEGATIVE_INFINITY
    private var distanceMeters = 0.0
    private var events: MutableList<ImpactEvent> = mutableListOf()
    private var route: MutableList<LocationSample> = mutableListOf()
    private var motionSampleCount = 0
    private var locationSampleCount = 0
    private var writeWarning: String? = null
    private var isFinished = false

    fun ingestMotion(sample: MotionSample): LiveRideSnapshot? {
        if (isFinished) return null
        motionSampleCount += 1
        lastMotionElapsedTime = sample.elapsedTime

        runCatching { writer.append(sample) }.onFailure(::captureWriteWarning)

        val event = detector.process(sample, latestLocation)
        if (event != null) events += event

        val shouldPublish =
            sample.elapsedTime - lastSnapshotTime >= 0.2 ||
                events.lastOrNull()?.elapsedTime == sample.elapsedTime
        if (!shouldPublish) return null
        lastSnapshotTime = sample.elapsedTime
        return snapshot(sample.verticalAcceleration)
    }

    fun ingestLocation(location: Location): LiveRideSnapshot? {
        if (isFinished) return null
        val elapsedTime = if (location.elapsedRealtimeNanos > 0) {
            max(0.0, (location.elapsedRealtimeNanos - startedAtUptimeNanos) / 1_000_000_000.0)
        } else {
            max(0.0, (location.time - startedAt.toEpochMilli()) / 1_000.0)
        }
        val sample = LocationSample(
            elapsedTime = elapsedTime,
            latitude = location.latitude,
            longitude = location.longitude,
            altitude = location.altitude,
            horizontalAccuracy = location.accuracy.toDouble(),
            speedMetersPerSecond = if (location.hasSpeed()) location.speed.toDouble() else null,
            course = if (location.hasBearing()) location.bearing.toDouble() else null,
        )
        latestLocation = sample
        locationSampleCount += 1

        runCatching { writer.append(sample) }.onFailure(::captureWriteWarning)

        if (sample.horizontalAccuracy <= 50) {
            val previous = lastDistanceLocation
            if (previous != null) {
                val increment = Geometry.distanceMeters(
                    previous.latitude,
                    previous.longitude,
                    sample.latitude,
                    sample.longitude,
                )
                if (increment in 1.0..200.0) {
                    distanceMeters += increment
                }
            }
            lastDistanceLocation = sample
        }

        if (shouldAppendRoutePoint(sample)) {
            route += sample
            lastRouteLocation = sample
        }

        return null
    }

    fun finish(endedAt: Instant): RideFinishResult {
        isFinished = true
        runCatching { writer.finish() }.onFailure(::captureWriteWarning)

        val wallClockDuration = Duration.between(startedAt, endedAt).toMillis() / 1_000.0
        val duration = max(lastMotionElapsedTime, wallClockDuration)
        val ride = RideSummary(
            id = rideId,
            startedAt = startedAt,
            endedAt = endedAt,
            duration = duration,
            distanceMeters = distanceMeters,
            events = events.toList(),
            route = route.toList(),
            motionSampleCount = motionSampleCount,
            locationSampleCount = locationSampleCount,
            motionCSVRelativePath = writer.motionCSVRelativePath,
            locationCSVRelativePath = writer.locationCSVRelativePath,
            detectorVersion = DetectionConfiguration.motorcyclePrototype.version,
        )
        return RideFinishResult(ride, writeWarning)
    }

    fun cancel() {
        if (isFinished) return
        isFinished = true
        runCatching { writer.finish() }
    }

    private fun snapshot(latestVerticalAcceleration: Double): LiveRideSnapshot {
        return LiveRideSnapshot(
            elapsedTime = lastMotionElapsedTime,
            distanceMeters = distanceMeters,
            events = events.toList(),
            motionSampleCount = motionSampleCount,
            estimatedSampleRate = if (lastMotionElapsedTime > 0) {
                motionSampleCount / lastMotionElapsedTime
            } else {
                0.0
            },
            latestVerticalAcceleration = latestVerticalAcceleration,
            locationAccuracy = latestLocation?.horizontalAccuracy,
            isCalibrating =
                lastMotionElapsedTime < DetectionConfiguration.motorcyclePrototype.calibrationDuration,
        )
    }

    private fun shouldAppendRoutePoint(sample: LocationSample): Boolean {
        val previous = lastRouteLocation ?: return true
        if (sample.elapsedTime - previous.elapsedTime >= 2) return true
        val distance = Geometry.distanceMeters(
            previous.latitude,
            previous.longitude,
            sample.latitude,
            sample.longitude,
        )
        return distance >= 10
    }

    private fun captureWriteWarning(error: Throwable) {
        if (writeWarning != null) return
        val description = error.message ?: error.javaClass.simpleName
        writeWarning = "The ride was saved, but raw CSV export may be incomplete: $description"
    }
}
