package com.deargormint.android

import com.deargormint.android.data.RideJson
import com.deargormint.android.model.ImpactEvent
import com.deargormint.android.model.ImpactSeverity
import com.deargormint.android.model.LocationSample
import com.deargormint.android.model.RideSummary
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.util.UUID

class RideSerializationTest {
    @Test
    fun rideSummaryRoundTripsThroughJson() {
        val ride = RideSummary(
            id = UUID.randomUUID().toString(),
            startedAt = Instant.parse("2026-12-20T11:15:00Z"),
            endedAt = Instant.parse("2026-12-20T11:42:30Z"),
            duration = 1_650.0,
            distanceMeters = 12_400.0,
            events = listOf(
                ImpactEvent(
                    id = UUID.randomUUID().toString(),
                    elapsedTime = 120.5,
                    severity = ImpactSeverity.MAJOR,
                    impactScore = 66,
                    verticalAcceleration = 18.2,
                    verticalJerk = 220.4,
                    latitude = 12.9716,
                    longitude = 77.5946,
                    speedMetersPerSecond = 8.4,
                    detectorVersion = "motorcycle-rule-v0.1",
                )
            ),
            route = listOf(
                LocationSample(
                    elapsedTime = 0.0,
                    latitude = 12.9716,
                    longitude = 77.5946,
                    altitude = 900.0,
                    horizontalAccuracy = 5.0,
                    speedMetersPerSecond = 8.4,
                    course = 180.0,
                ),
                LocationSample(
                    elapsedTime = 2.0,
                    latitude = 12.9720,
                    longitude = 77.5950,
                    altitude = 901.0,
                    horizontalAccuracy = 4.0,
                    speedMetersPerSecond = null,
                    course = null,
                ),
            ),
            motionSampleCount = 1_200,
            locationSampleCount = 40,
            motionCSVRelativePath = "Rides/example/motion.csv",
            locationCSVRelativePath = "Rides/example/location.csv",
            detectorVersion = "motorcycle-rule-v0.1",
        )

        val encoded = RideJson.encodeToString(ride)
        val decoded = RideJson.decodeFromString<RideSummary>(encoded)

        assertEquals(ride, decoded)
    }
}
