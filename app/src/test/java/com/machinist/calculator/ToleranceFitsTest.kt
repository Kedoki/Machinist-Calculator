package com.machinist.calculator

import com.machinist.calculator.calculations.ToleranceFits
import org.junit.Assert.*
import org.junit.Test

class ToleranceFitsTest {

    @Test
    fun clearanceFit() {
        // Hole: 1.000-1.005, Shaft: 0.995-0.998 → always clearance
        val result = ToleranceFits.calculateFit(1.000, 1.005, 0.995, 0.998)
        assertEquals(ToleranceFits.FitType.CLEARANCE, result.fitType)
        assertTrue(result.minClearance > 0)
        assertEquals(0.002, result.minClearance, 0.0001) // 1.000 - 0.998
        assertEquals(0.010, result.maxClearance, 0.0001) // 1.005 - 0.995
    }

    @Test
    fun interferenceFit() {
        // Hole: 0.998-1.000, Shaft: 1.002-1.005 → always interference
        val result = ToleranceFits.calculateFit(0.998, 1.000, 1.002, 1.005)
        assertEquals(ToleranceFits.FitType.INTERFERENCE, result.fitType)
        assertTrue(result.maxClearance < 0)
    }

    @Test
    fun transitionFit() {
        // Hole: 1.000-1.002, Shaft: 0.999-1.001 → could be either
        val result = ToleranceFits.calculateFit(1.000, 1.002, 0.999, 1.001)
        assertEquals(ToleranceFits.FitType.TRANSITION, result.fitType)
    }

    @Test
    fun isoToleranceGrade() {
        // IT7 for 25mm nominal should be approximately 21μm
        val it7 = ToleranceFits.isoToleranceMicrometers(25.0, 7)
        assertTrue(it7 > 15.0 && it7 < 25.0)

        // IT6 should be tighter than IT7
        val it6 = ToleranceFits.isoToleranceMicrometers(25.0, 6)
        assertTrue(it6 < it7)
    }

    @Test
    fun toleranceStackUp() {
        // Three dimensions: 1.000±0.005, 2.000±0.010, 0.500±0.002
        val dims = listOf(
            Triple(1.000, 0.005, 0.005),
            Triple(2.000, 0.010, 0.010),
            Triple(0.500, 0.002, 0.002)
        )
        val result = ToleranceFits.toleranceStackUp(dims)

        assertEquals(3.5, result.nominalDimension, 0.0001)
        assertEquals(3.483, result.worstCaseMin, 0.0001) // 3.5 - 0.017
        assertEquals(3.517, result.worstCaseMax, 0.0001) // 3.5 + 0.017
        assertEquals(0.034, result.totalTolerance, 0.0001)
    }

    @Test
    fun rssStackUp() {
        // RSS of 0.003, 0.004 = 0.005 (3-4-5 triangle)
        val rss = ToleranceFits.toleranceStackUpRSS(listOf(0.003, 0.004))
        assertEquals(0.005, rss, 0.0001)
    }

    @Test
    fun commonFitClassesExist() {
        val fits = ToleranceFits.commonFitClasses()
        assertTrue(fits.isNotEmpty())
        assertTrue(fits.any { it.designation == "H7/g6" })
        assertTrue(fits.any { it.designation == "H7/p6" })
    }

    @Test
    fun toleranceDeviationHole() {
        // H7: lower deviation = 0, upper = +IT7
        val (upper, lower) = ToleranceFits.toleranceDeviation(25.0, "H7")
        assertEquals(0.0, lower, 0.0001)
        assertTrue(upper > 0)
    }

    @Test
    fun toleranceDeviationShaft() {
        // h6: upper deviation = 0, lower = -IT6
        val (upper, lower) = ToleranceFits.toleranceDeviation(25.0, "h6")
        assertEquals(0.0, upper, 0.0001)
        assertTrue(lower < 0)
    }
}
