package com.machinist.calculator.calculations

import kotlin.math.*

/**
 * Tolerance and fit calculations for press/slip fits,
 * tolerance stack-up analysis, and fit class reference.
 */
object ToleranceFits {

    enum class FitType {
        CLEARANCE,      // slip fit - always a gap
        TRANSITION,     // could be clearance or interference
        INTERFERENCE    // press fit - always interference
    }

    data class FitResult(
        val fitType: FitType,
        val minClearance: Double,      // positive = clearance, negative = interference
        val maxClearance: Double,
        val description: String
    )

    data class ToleranceStackResult(
        val nominalDimension: Double,
        val minDimension: Double,
        val maxDimension: Double,
        val totalTolerance: Double,
        val worstCaseMin: Double,
        val worstCaseMax: Double
    )

    data class FitClassInfo(
        val designation: String,       // e.g., "H7/g6"
        val description: String,
        val fitType: FitType,
        val typicalUse: String
    )

    /**
     * Calculate the fit between a hole and shaft given their tolerance ranges.
     *
     * @param holeMin minimum hole diameter
     * @param holeMax maximum hole diameter
     * @param shaftMin minimum shaft diameter
     * @param shaftMax maximum shaft diameter
     */
    fun calculateFit(
        holeMin: Double,
        holeMax: Double,
        shaftMin: Double,
        shaftMax: Double
    ): FitResult {
        require(holeMin <= holeMax) { "holeMin must be <= holeMax" }
        require(shaftMin <= shaftMax) { "shaftMin must be <= shaftMax" }

        // Clearance = hole - shaft
        // Min clearance occurs at min hole / max shaft
        // Max clearance occurs at max hole / min shaft
        val minClearance = holeMin - shaftMax
        val maxClearance = holeMax - shaftMin

        val fitType = when {
            minClearance > 0 -> FitType.CLEARANCE
            maxClearance < 0 -> FitType.INTERFERENCE
            else -> FitType.TRANSITION
        }

        val description = when (fitType) {
            FitType.CLEARANCE -> "Slip fit — always clearance (${formatRange(minClearance, maxClearance)})"
            FitType.INTERFERENCE -> "Press fit — always interference (${formatRange(minClearance, maxClearance)})"
            FitType.TRANSITION -> "Transition fit — may be clearance or interference (${formatRange(minClearance, maxClearance)})"
        }

        return FitResult(fitType, minClearance, maxClearance, description)
    }

    /**
     * Calculate ISO tolerance grade value (IT grade).
     * IT = 10^(0.2 × (ITG - 1)) × i  where i is the tolerance unit
     * Simplified: returns the tolerance in micrometers for a given nominal size and IT grade.
     *
     * @param nominalMm nominal diameter in mm
     * @param itGrade IT grade number (e.g., 6, 7, 8)
     */
    fun isoToleranceMicrometers(nominalMm: Double, itGrade: Int): Double {
        // Tolerance unit i = 0.45 × ∛D + 0.001 × D  (D in mm, i in μm)
        val i = 0.45 * cbrt(nominalMm) + 0.001 * nominalMm
        val magnitude = 10.0.pow(0.2 * (itGrade - 1))
        return magnitude * i
    }

    /**
     * Tolerance stack-up analysis (worst-case / arithmetic method).
     * Given a list of dimensions and their ± tolerances, computes the
     * worst-case minimum and maximum of the assembly.
     *
     * @param dimensions list of (nominal, plusTolerance, minusTolerance) triples
     */
    fun toleranceStackUp(dimensions: List<Triple<Double, Double, Double>>): ToleranceStackResult {
        require(dimensions.isNotEmpty()) { "At least one dimension required" }

        var nominalSum = 0.0
        var worstCaseMin = 0.0
        var worstCaseMax = 0.0
        var totalTolerance = 0.0

        for ((nominal, plus, minus) in dimensions) {
            nominalSum += nominal
            worstCaseMin += nominal - minus
            worstCaseMax += nominal + plus
            totalTolerance += plus + minus
        }

        return ToleranceStackResult(
            nominalDimension = nominalSum,
            minDimension = worstCaseMin,
            maxDimension = worstCaseMax,
            totalTolerance = totalTolerance,
            worstCaseMin = worstCaseMin,
            worstCaseMax = worstCaseMax
        )
    }

    /**
     * Statistical (RSS) tolerance stack-up.
     * Root-sum-square method for when dimensions are independent.
     */
    fun toleranceStackUpRSS(tolerances: List<Double>): Double {
        return sqrt(tolerances.sumOf { it * it })
    }

    /**
     * Common fit class quick reference.
     */
    fun commonFitClasses(): List<FitClassInfo> = listOf(
        FitClassInfo("H7/g6", "Slip fit", FitType.CLEARANCE,
            "Precision sliding fit for spindles, slides, and gauge work"),
        FitClassInfo("H7/h6", "Locational clearance", FitType.CLEARANCE,
            "Accurate location with easy assembly — gears, pulleys"),
        FitClassInfo("H7/k6", "Locational transition", FitType.TRANSITION,
            "Accurate location with slight interference — rigid couplings"),
        FitClassInfo("H7/n6", "Locational transition", FitType.TRANSITION,
            "More interference than k6 — precise location with rigidity"),
        FitClassInfo("H7/p6", "Locational interference", FitType.INTERFERENCE,
            "Press fit for hubs, gears on shafts — light press"),
        FitClassInfo("H7/s6", "Medium press fit", FitType.INTERFERENCE,
            "Heavy press fit — permanent assembly of gears, sleeves"),
        FitClassInfo("H7/u6", "Heavy press fit", FitType.INTERFERENCE,
            "Heavy press/shrink fit — maximum torque transmission"),
        FitClassInfo("H8/f7", "Running fit", FitType.CLEARANCE,
            "Normal running fit for bearings and bushings"),
        FitClassInfo("H8/e8", "Easy running fit", FitType.CLEARANCE,
            "Loose running fit for high temperature or rough conditions"),
        FitClassInfo("H11/c11", "Loose running fit", FitType.CLEARANCE,
            "Very loose fit for exposed assemblies with large tolerances")
    )

    /**
     * Convert a tolerance designation (e.g., "H7", "g6") to its deviation values.
     * Returns (upperDeviation, lowerDeviation) in mm for a given nominal size.
     * This is a simplified implementation covering common grades.
     */
    fun toleranceDeviation(nominalMm: Double, designation: String): Pair<Double, Double> {
        if (designation.length < 2) throw IllegalArgumentException("Invalid designation: $designation")
        val letter = designation[0]
        val grade = designation.substring(1).toIntOrNull()
            ?: throw IllegalArgumentException("Invalid IT grade in: $designation")

        val itValue = isoToleranceMicrometers(nominalMm, grade) / 1000.0 // convert μm to mm

        return when (letter) {
            // Holes (uppercase)
            'H' -> Pair(itValue, 0.0)           // H: lower deviation = 0
            'G' -> Pair(itValue, 0.005)         // simplified
            'F' -> Pair(itValue, 0.010)
            'E' -> Pair(itValue, 0.020)
            // Shafts (lowercase)
            'g' -> Pair(-0.005, -0.005 - itValue)
            'f' -> Pair(-0.010, -0.010 - itValue)
            'e' -> Pair(-0.020, -0.020 - itValue)
            'h' -> Pair(0.0, -itValue)          // h: upper deviation = 0
            'k' -> Pair(itValue, 0.0)
            'n' -> Pair(itValue + 0.005, 0.005)
            'p' -> Pair(itValue + 0.010, 0.010)
            's' -> Pair(itValue + 0.020, 0.020)
            'u' -> Pair(itValue + 0.040, 0.040)
            else -> throw IllegalArgumentException("Unknown tolerance letter: $letter")
        }
    }

    private fun formatRange(min: Double, max: Double): String {
        return if (min >= 0) {
            "+${"%.4f".format(min)} to +${"%.4f".format(max)}"
        } else if (max <= 0) {
            "${"%.4f".format(min)} to ${"%.4f".format(max)}"
        } else {
            "${"%.4f".format(min)} to +${"%.4f".format(max)}"
        }
    }
}
