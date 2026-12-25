package com.machinist.calculator

import com.machinist.calculator.calculations.ThreadCalculations
import org.junit.Assert.*
import org.junit.Test

class ThreadCalculationsTest {

    @Test
    fun pitchFromTpi() {
        // 20 TPI → 0.05" pitch
        assertEquals(0.05, ThreadCalculations.pitchFromTpi(20.0), 0.0001)
        // 13 TPI → 0.076923" pitch
        assertEquals(0.076923, ThreadCalculations.pitchFromTpi(13.0), 0.0001)
    }

    @Test
    fun tpiFromMetricPitch() {
        // 1.5mm pitch → 16.93 TPI
        assertEquals(16.933, ThreadCalculations.tpiFromMetricPitch(1.5), 0.01)
        // 1.0mm pitch → 25.4 TPI
        assertEquals(25.4, ThreadCalculations.tpiFromMetricPitch(1.0), 0.01)
    }

    @Test
    fun pitchConversions() {
        assertEquals(0.05, ThreadCalculations.metricPitchToInch(1.27), 0.001)
        assertEquals(1.27, ThreadCalculations.inchPitchToMetric(0.05), 0.001)
    }

    @Test
    fun pitchDiameterCalculation() {
        // 1/4-20: major = 0.25", pitch = 0.05"
        // PD = 0.25 - 0.64952 × 0.05 = 0.21752"
        val pd = ThreadCalculations.pitchDiameter(0.25, 0.05)
        assertEquals(0.21752, pd, 0.0001)
    }

    @Test
    fun minorDiameterCalculation() {
        // 1/4-20: minor = 0.25 - 1.08253 × 0.05 = 0.19587"
        val minor = ThreadCalculations.internalMinorDiameter(0.25, 0.05)
        assertEquals(0.19587, minor, 0.0001)
    }

    @Test
    fun threadDepthCalculation() {
        // External: 0.61343 × pitch
        assertEquals(0.03067, ThreadCalculations.threadDepth(0.05, external = true), 0.0001)
        // Internal: 0.54127 × pitch
        assertEquals(0.02706, ThreadCalculations.threadDepth(0.05, external = false), 0.0001)
    }

    @Test
    fun metricTapDrill() {
        // M10x1.5 → 8.5mm tap drill
        assertEquals(8.5, ThreadCalculations.metricTapDrillSize(10.0, 1.5), 0.001)
        // M6x1.0 → 5.0mm tap drill
        assertEquals(5.0, ThreadCalculations.metricTapDrillSize(6.0, 1.0), 0.001)
        // M8x1.25 → 6.75mm tap drill
        assertEquals(6.75, ThreadCalculations.metricTapDrillSize(8.0, 1.25), 0.001)
    }

    @Test
    fun imperialTapDrill() {
        // 1/4-20 at 75% engagement
        // Formula: D - 2 × 0.54127 × P × 0.75 = 0.25 - 1.08254 × 0.05 × 0.75 = 0.2094"
        val tapDrill = ThreadCalculations.tapDrillSize(0.25, 0.05, 75.0)
        assertEquals(0.2094, tapDrill, 0.001)

        // At 100% engagement, should equal basic minor diameter
        val fullThread = ThreadCalculations.tapDrillSize(0.25, 0.05, 100.0)
        assertEquals(0.1959, fullThread, 0.001)
    }

    @Test
    fun fractionalToDecimal() {
        assertEquals(0.203125, ThreadCalculations.fractionalToDecimal("13/64"), 0.0001)
        assertEquals(0.25, ThreadCalculations.fractionalToDecimal("1/4"), 0.0001)
        assertEquals(0.5, ThreadCalculations.fractionalToDecimal("1/2"), 0.0001)
    }

    @Test
    fun wireGaugeToDecimal() {
        assertEquals(0.2010, ThreadCalculations.wireGaugeToDecimal(7), 0.0001)
        assertEquals(0.1285, ThreadCalculations.wireGaugeToDecimal(30), 0.0001)
    }

    @Test
    fun letterGaugeToDecimal() {
        assertEquals(0.2570, ThreadCalculations.letterGaugeToDecimal('F'), 0.0001)
        assertEquals(0.3320, ThreadCalculations.letterGaugeToDecimal('Q'), 0.0001)
    }

    @Test
    fun fullThreadCalculation() {
        val result = ThreadCalculations.calculateThread(
            0.25, 0.05,
            ThreadCalculations.ThreadSystem.INCH,
            75.0
        )
        assertEquals(0.21752, result.pitchDiameter, 0.0001)
        assertEquals(0.19587, result.minorDiameter, 0.0001)
        assertTrue(result.tapDrillSize > 0.19 && result.tapDrillSize < 0.21)
    }
}
