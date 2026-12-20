package com.deargormint.android

import com.deargormint.android.detection.ImpactDetector
import com.deargormint.android.model.ImpactEvent
import com.deargormint.android.model.ImpactSeverity
import com.deargormint.android.model.LocationSample
import com.deargormint.android.model.MotionSample
import com.deargormint.android.model.ProtestRateCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class ImpactDetectorTest {
    @Test
    fun detectorIgnoresCalibrationAndDetectsSharpMovingImpact() {
        val detector = ImpactDetector()
        var detectedEvent: ImpactEvent? = null

        for (index in 0 until 400) {
            val elapsed = index / 100.0
            val baseline = motionSampleFixture(
                elapsedTime = elapsed,
                verticalAcceleration = if (index % 2 == 0) 0.18 else -0.18,
            )
            assertNull(detector.process(baseline, movingLocation(elapsed)))
        }

        val impactValues = listOf(0.2, 24.0, -20.0, 2.0)
        for ((index, value) in impactValues.withIndex()) {
            val elapsed = 4.0 + index / 100.0
            val event = detector.process(
                motionSampleFixture(elapsed, value),
                movingLocation(elapsed),
            )
            if (detectedEvent == null) detectedEvent = event
        }

        assertNotNull(detectedEvent)
        assertTrue((detectedEvent?.impactScore ?: 0) >= 1)
        assertEquals("motorcycle-rule-v0.1", detectedEvent?.detectorVersion)
    }

    @Test
    fun detectorSuppressesKnownStationaryImpact() {
        val detector = ImpactDetector()
        var detectedEvent: ImpactEvent? = null

        for (index in 0 until 400) {
            val elapsed = index / 100.0
            detector.process(
                motionSampleFixture(elapsed, 0.1),
                stationaryLocation(elapsed),
            )
        }

        for ((index, value) in listOf(0.0, 24.0, -20.0).withIndex()) {
            val elapsed = 4.0 + index / 100.0
            if (detectedEvent == null) {
                detectedEvent = detector.process(
                    motionSampleFixture(elapsed, value),
                    stationaryLocation(elapsed),
                )
            }
        }

        assertNull(detectedEvent)
    }

    @Test
    fun rateCardUsesOneDeterministicCalculation() {
        val events = listOf(
            impactEventFixture(ImpactSeverity.MINOR),
            impactEventFixture(ImpactSeverity.MAJOR),
            impactEventFixture(ImpactSeverity.CATASTROPHIC),
        )

        assertEquals(10 + 50 + 200 + 250, ProtestRateCard.total(events))
    }
}

private fun motionSampleFixture(
    elapsedTime: Double,
    verticalAcceleration: Double,
): MotionSample = MotionSample(
    elapsedTime = elapsedTime,
    userAccelerationX = 0.0,
    userAccelerationY = 0.0,
    userAccelerationZ = 0.0,
    gravityX = 0.0,
    gravityY = 0.0,
    gravityZ = -1.0,
    rotationX = 0.0,
    rotationY = 0.0,
    rotationZ = 0.0,
    pitch = 0.0,
    roll = 0.0,
    yaw = 0.0,
    verticalAcceleration = verticalAcceleration,
)

private fun movingLocation(elapsedTime: Double): LocationSample =
    locationFixture(elapsedTime, 8.0)

private fun stationaryLocation(elapsedTime: Double): LocationSample =
    locationFixture(elapsedTime, 0.0)

private fun locationFixture(
    elapsedTime: Double,
    speed: Double,
): LocationSample = LocationSample(
    elapsedTime = elapsedTime,
    latitude = 12.9716,
    longitude = 77.5946,
    altitude = 900.0,
    horizontalAccuracy = 5.0,
    speedMetersPerSecond = speed,
    course = 0.0,
)

private fun impactEventFixture(severity: ImpactSeverity): ImpactEvent = ImpactEvent(
    id = UUID.randomUUID().toString(),
    elapsedTime = 5.0,
    severity = severity,
    impactScore = 60,
    verticalAcceleration = 10.0,
    verticalJerk = 100.0,
    latitude = null,
    longitude = null,
    speedMetersPerSecond = null,
    detectorVersion = "test",
)
