package com.machinist.calculator.calculations

import kotlin.math.*

/**
 * Feeds and speeds calculations for milling, turning, and drilling.
 * Supports both imperial (SFM, IPM, IPR) and metric (m/min, mm/min, mm/rev) units.
 */
object FeedsSpeeds {

    enum class Operation { MILLING, TURNING, DRILLING }
    enum class UnitSystem { IMPERIAL, METRIC }

    data class FeedsSpeedsInput(
        val operation: Operation,
        val unitSystem: UnitSystem,
        val cuttingSpeed: Double,       // SFM (imperial) or m/min (metric)
        val toolDiameter: Double,        // inches (imperial) or mm (metric)
        val numberOfTeeth: Int = 1,      // flutes/inserts (milling) or 1 (turning/drilling)
        val chipLoad: Double = 0.0,      // IPT (imperial) or mm/tooth (metric)
        val feedPerRev: Double = 0.0     // IPR (imperial) or mm/rev (metric) - for turning/drilling
    )

    data class FeedsSpeedsResult(
        val rpm: Double,
        val feedRate: Double,           // IPM (imperial) or mm/min (metric)
        val surfaceSpeed: Double,       // actual SFM or m/min at computed RPM
        val chipLoadPerTooth: Double,   // IPT or mm/tooth
        val metalRemovalRate: Double    // in³/min or cm³/min
    )

    /**
     * Calculate RPM from cutting speed and tool diameter.
     * Imperial: RPM = (SFM × 12) / (π × D)  where D is in inches
     * Metric:   RPM = (m/min × 1000) / (π × D)  where D is in mm
     */
    fun calculateRpm(cuttingSpeed: Double, diameter: Double, unitSystem: UnitSystem): Double {
        return when (unitSystem) {
            UnitSystem.IMPERIAL -> (cuttingSpeed * 12.0) / (PI * diameter)
            UnitSystem.METRIC   -> (cuttingSpeed * 1000.0) / (PI * diameter)
        }
    }

    /**
     * Calculate surface speed from RPM and diameter.
     * Imperial: SFM = (RPM × π × D) / 12
     * Metric:   m/min = (RPM × π × D) / 1000
     */
    fun calculateSurfaceSpeed(rpm: Double, diameter: Double, unitSystem: UnitSystem): Double {
        return when (unitSystem) {
            UnitSystem.IMPERIAL -> (rpm * PI * diameter) / 12.0
            UnitSystem.METRIC   -> (rpm * PI * diameter) / 1000.0
        }
    }

    /**
     * Calculate feed rate.
     * Milling:  IPM = RPM × flutes × chip load (IPT)
     * Turning:  IPM = RPM × IPR
     * Metric equivalents use mm/min, mm/tooth, mm/rev.
     */
    fun calculateFeedRate(
        rpm: Double,
        operation: Operation,
        numberOfTeeth: Int,
        chipLoad: Double,
        feedPerRev: Double
    ): Double {
        return when (operation) {
            Operation.MILLING -> rpm * numberOfTeeth * chipLoad
            Operation.TURNING, Operation.DRILLING -> rpm * feedPerRev
        }
    }

    /**
     * Calculate chip load per tooth from feed rate.
     * IPT = IPM / (RPM × flutes)
     */
    fun calculateChipLoad(feedRate: Double, rpm: Double, numberOfTeeth: Int): Double {
        if (rpm == 0.0 || numberOfTeeth == 0) return 0.0
        return feedRate / (rpm * numberOfTeeth)
    }

    /**
     * Full feeds and speeds calculation.
     * Given cutting speed + diameter → RPM, then feed rate from chip load or feed/rev.
     */
    fun calculate(input: FeedsSpeedsInput): FeedsSpeedsResult {
        val rpm = calculateRpm(input.cuttingSpeed, input.toolDiameter, input.unitSystem)
        val feedRate = calculateFeedRate(
            rpm, input.operation, input.numberOfTeeth,
            input.chipLoad, input.feedPerRev
        )
        val surfaceSpeed = calculateSurfaceSpeed(rpm, input.toolDiameter, input.unitSystem)
        val chipLoad = if (input.operation == Operation.MILLING) {
            calculateChipLoad(feedRate, rpm, input.numberOfTeeth)
        } else {
            input.feedPerRev
        }

        // MRR: approximated as feed rate × tool diameter × depth of cut (assumed 1x diameter for roughing)
        // This is a simplified estimate; real MRR depends on axial/radial DOC.
        val mrr = when (input.unitSystem) {
            UnitSystem.IMPERIAL -> feedRate * input.toolDiameter * (input.toolDiameter * 0.5)
            UnitSystem.METRIC   -> (feedRate * input.toolDiameter * (input.toolDiameter * 0.5)) / 1000.0
        }

        return FeedsSpeedsResult(rpm, feedRate, surfaceSpeed, chipLoad, mrr)
    }

    /**
     * Convert SFM to m/min and vice versa.
     */
    fun sfmToMetric(sfm: Double): Double = sfm * 0.3048
    fun metricToSfm(mMin: Double): Double = mMin / 0.3048

    /**
     * Convert inches to mm and vice versa.
     */
    fun inchesToMm(inches: Double): Double = inches * 25.4
    fun mmToInches(mm: Double): Double = mm / 25.4
}
