package com.deargormint.android.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import java.time.Instant
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.sqrt

object InstantIso8601Serializer : KSerializer<Instant> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("java.time.Instant", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Instant) {
        encoder.encodeString(DateTimeFormatter.ISO_INSTANT.format(value))
    }

    override fun deserialize(decoder: Decoder): Instant = Instant.parse(decoder.decodeString())
}

@Serializable
enum class ImpactSeverity {
    @SerialName("minor")
    MINOR,

    @SerialName("major")
    MAJOR,

    @SerialName("catastrophic")
    CATASTROPHIC;

    val title: String
        get() = when (this) {
            MINOR -> "Minor"
            MAJOR -> "Major"
            CATASTROPHIC -> "Severe"
        }

    val glyph: String
        get() = when (this) {
            MINOR -> "~"
            MAJOR -> "!"
            CATASTROPHIC -> "!!"
        }
}

@Serializable
data class MotionSample(
    val elapsedTime: Double,
    val userAccelerationX: Double,
    val userAccelerationY: Double,
    val userAccelerationZ: Double,
    val gravityX: Double,
    val gravityY: Double,
    val gravityZ: Double,
    val rotationX: Double,
    val rotationY: Double,
    val rotationZ: Double,
    val pitch: Double,
    val roll: Double,
    val yaw: Double,
    val verticalAcceleration: Double,
)

@Serializable
data class LocationSample(
    val elapsedTime: Double,
    val latitude: Double,
    val longitude: Double,
    val altitude: Double,
    val horizontalAccuracy: Double,
    val speedMetersPerSecond: Double? = null,
    val course: Double? = null,
)

@Serializable
data class ImpactEvent(
    val id: String,
    val elapsedTime: Double,
    val severity: ImpactSeverity,
    val impactScore: Int,
    val verticalAcceleration: Double,
    val verticalJerk: Double,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val speedMetersPerSecond: Double? = null,
    val detectorVersion: String,
) {
    val hasCoordinate: Boolean
        get() = latitude != null && longitude != null
}

@Serializable
data class RideSummary(
    val id: String,
    @Serializable(with = InstantIso8601Serializer::class)
    val startedAt: Instant,
    @Serializable(with = InstantIso8601Serializer::class)
    val endedAt: Instant,
    val duration: Double,
    val distanceMeters: Double,
    val events: List<ImpactEvent>,
    val route: List<LocationSample>,
    val motionSampleCount: Int,
    val locationSampleCount: Int,
    val motionCSVRelativePath: String,
    val locationCSVRelativePath: String,
    val detectorVersion: String,
) {
    val protestTotal: Int
        get() = ProtestRateCard.total(events)

    val minorCount: Int
        get() = events.count { it.severity == ImpactSeverity.MINOR }

    val majorCount: Int
        get() = events.count { it.severity == ImpactSeverity.MAJOR }

    val catastrophicCount: Int
        get() = events.count { it.severity == ImpactSeverity.CATASTROPHIC }
}

data class LiveRideSnapshot(
    val elapsedTime: Double,
    val distanceMeters: Double,
    val events: List<ImpactEvent>,
    val motionSampleCount: Int,
    val estimatedSampleRate: Double,
    val latestVerticalAcceleration: Double,
    val locationAccuracy: Double?,
    val isCalibrating: Boolean,
)

object ProtestRateCard {
    const val MINOR_AMOUNT = 10
    const val MAJOR_AMOUNT = 50
    const val CATASTROPHIC_AMOUNT = 200
    const val RIDER_DISCOMFORT_SURCHARGE = 250

    fun amountFor(severity: ImpactSeverity): Int = when (severity) {
        ImpactSeverity.MINOR -> MINOR_AMOUNT
        ImpactSeverity.MAJOR -> MAJOR_AMOUNT
        ImpactSeverity.CATASTROPHIC -> CATASTROPHIC_AMOUNT
    }

    fun total(events: List<ImpactEvent>): Int {
        val impactTotal = events.sumOf { amountFor(it.severity) }
        val hasSeriousImpact = events.any {
            it.severity == ImpactSeverity.MAJOR || it.severity == ImpactSeverity.CATASTROPHIC
        }
        return impactTotal + if (hasSeriousImpact) RIDER_DISCOMFORT_SURCHARGE else 0
    }
}

internal object Geometry {
    fun distanceMeters(
        latitude1: Double,
        longitude1: Double,
        latitude2: Double,
        longitude2: Double,
    ): Double {
        val earthRadius = 6_371_000.0
        val lat1 = Math.toRadians(latitude1)
        val lat2 = Math.toRadians(latitude2)
        val deltaLat = lat2 - lat1
        val deltaLon = Math.toRadians(longitude2 - longitude1)
        val a = kotlin.math.sin(deltaLat / 2) * kotlin.math.sin(deltaLat / 2) +
            kotlin.math.cos(lat1) * kotlin.math.cos(lat2) *
            kotlin.math.sin(deltaLon / 2) * kotlin.math.sin(deltaLon / 2)
        return earthRadius * 2 * kotlin.math.atan2(sqrt(a), sqrt(max(0.0, 1 - a)))
    }
}
