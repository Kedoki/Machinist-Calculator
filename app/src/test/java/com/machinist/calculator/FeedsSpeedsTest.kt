package com.machinist.calculator

import com.machinist.calculator.calculations.FeedsSpeeds
import org.junit.Assert.*
import org.junit.Test

class FeedsSpeedsTest {

    @Test
    fun rpmCalculationImperial() {
        // RPM = (SFM × 12) / (π × D)
        // 100 SFM, 0.5" diameter → (100 × 12) / (π × 0.5) = 1200 / 1.5708 = 763.94 RPM
        val rpm = FeedsSpeeds.calculateRpm(100.0, 0.5, FeedsSpeeds.UnitSystem.IMPERIAL)
        assertEquals(763.94, rpm, 0.1)
    }

    @Test
    fun rpmCalculationMetric() {
        // RPM = (m/min × 1000) / (π × D)
        // 30 m/min, 10mm diameter → (30 × 1000) / (π × 10) = 30000 / 31.416 = 954.93 RPM
        val rpm = FeedsSpeeds.calculateRpm(30.0, 10.0, FeedsSpeeds.UnitSystem.METRIC)
        assertEquals(954.93, rpm, 0.1)
    }

    @Test
    fun surfaceSpeedFromRpm() {
        // SFM = (RPM × π × D) / 12
        val sfm = FeedsSpeeds.calculateSurfaceSpeed(763.94, 0.5, FeedsSpeeds.UnitSystem.IMPERIAL)
        assertEquals(100.0, sfm, 0.1)
    }

    @Test
    fun feedRateMilling() {
        // IPM = RPM × flutes × chip load
        val feed = FeedsSpeeds.calculateFeedRate(
            1000.0, FeedsSpeeds.Operation.MILLING, 4, 0.005, 0.0
        )
        assertEquals(20.0, feed, 0.001) // 1000 × 4 × 0.005 = 20 IPM
    }

    @Test
    fun feedRateTurning() {
        // IPM = RPM × IPR
        val feed = FeedsSpeeds.calculateFeedRate(
            500.0, FeedsSpeeds.Operation.TURNING, 1, 0.0, 0.010
        )
        assertEquals(5.0, feed, 0.001) // 500 × 0.010 = 5 IPM
    }

    @Test
    fun chipLoadCalculation() {
        // IPT = IPM / (RPM × flutes)
        val chipLoad = FeedsSpeeds.calculateChipLoad(20.0, 1000.0, 4)
        assertEquals(0.005, chipLoad, 0.0001)
    }

    @Test
    fun fullCalculationMilling() {
        val input = FeedsSpeeds.FeedsSpeedsInput(
            operation = FeedsSpeeds.Operation.MILLING,
            unitSystem = FeedsSpeeds.UnitSystem.IMPERIAL,
            cuttingSpeed = 400.0,
            toolDiameter = 0.5,
            numberOfTeeth = 4,
            chipLoad = 0.003
        )
        val result = FeedsSpeeds.calculate(input)

        // RPM = (400 × 12) / (π × 0.5) = 3055.77
        assertEquals(3055.77, result.rpm, 0.1)
        // Feed = 3055.77 × 4 × 0.003 = 36.67 IPM
        assertEquals(36.67, result.feedRate, 0.1)
    }

    @Test
    fun unitConversions() {
        assertEquals(30.48, FeedsSpeeds.sfmToMetric(100.0), 0.01)
        assertEquals(100.0, FeedsSpeeds.metricToSfm(30.48), 0.01)
        assertEquals(25.4, FeedsSpeeds.inchesToMm(1.0), 0.001)
        assertEquals(1.0, FeedsSpeeds.mmToInches(25.4), 0.001)
    }
}
