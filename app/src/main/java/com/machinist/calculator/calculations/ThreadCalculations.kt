package com.machinist.calculator.calculations

import kotlin.math.*

/**
 * Thread calculations: pitch, tap drill size, thread depth,
 * and metric/inch conversions for UNC, UNF, and Metric thread standards.
 */
object ThreadCalculations {

    enum class ThreadStandard { UNC, UNF, UNEF, METRIC_COARSE, METRIC_FINE, METRIC_EXTRA_FINE }
    enum class ThreadSystem { INCH, METRIC }

    data class ThreadSpec(
        val designation: String,       // e.g., "1/4-20", "M10x1.5"
        val standard: ThreadStandard,
        val system: ThreadSystem,
        val majorDiameter: Double,     // inches or mm
        val threadsPerInch: Double?,   // for inch threads
        val pitch: Double?,            // for metric threads (mm)
        val tapDrillSize: Double,      // inches or mm
        val tapDrillDesignation: String // e.g., "#7", "7.8mm", "13/64\""
    )

    data class ThreadCalculationResult(
        val pitchDiameter: Double,
        val minorDiameter: Double,
        val threadDepth: Double,
        val tapDrillSize: Double,
        val threadEngagementPercent: Double
    )

    /**
     * Calculate thread pitch from TPI (threads per inch).
     * Pitch (inches) = 1 / TPI
     */
    fun pitchFromTpi(tpi: Double): Double = 1.0 / tpi

    /**
     * Calculate TPI from metric pitch (mm).
     * TPI = 25.4 / pitch_mm
     */
    fun tpiFromMetricPitch(pitchMm: Double): Double = 25.4 / pitchMm

    /**
     * Convert metric pitch (mm) to inch pitch (inches).
     */
    fun metricPitchToInch(pitchMm: Double): Double = pitchMm / 25.4

    /**
     * Convert inch pitch to metric pitch (mm).
     */
    fun inchPitchToMetric(pitchInches: Double): Double = pitchInches * 25.4

    /**
     * Calculate external thread minor diameter (UN/UNF/UNC 60° V-thread).
     * Formula: minor_dia = major_dia - 1.08253 × pitch
     * (This is the basic minor diameter for external threads, class 2A fit.)
     */
    fun externalMinorDiameter(majorDiameter: Double, pitch: Double): Double {
        return majorDiameter - 1.08253 * pitch
    }

    /**
     * Calculate internal thread minor diameter (UN 60° V-thread).
     * Formula: minor_dia = major_dia - 1.08253 × pitch (basic)
     * For internal threads, the basic minor diameter uses the same formula.
     */
    fun internalMinorDiameter(majorDiameter: Double, pitch: Double): Double {
        return majorDiameter - 1.08253 * pitch
    }

    /**
     * Calculate pitch diameter for 60° V-thread (UN/Metric).
     * Formula: pitch_dia = major_dia - 0.64952 × pitch
     */
    fun pitchDiameter(majorDiameter: Double, pitch: Double): Double {
        return majorDiameter - 0.64952 * pitch
    }

    /**
     * Calculate thread depth (height of fundamental triangle).
     * For 60° V-thread: H = 0.866025 × pitch
     * External thread actual depth: 0.61343 × pitch
     * Internal thread actual depth: 0.54127 × pitch
     */
    fun threadDepth(pitch: Double, external: Boolean = true): Double {
        return if (external) 0.61343 * pitch else 0.54127 * pitch
    }

    /**
     * Calculate tap drill size for a given thread and desired thread engagement percentage.
     * Formula (inch): tap_drill = major_dia - (engagement% × 1.08253 × pitch) / 100
     * Common engagement: 75% for most materials, 50% for hard materials.
     *
     * @param majorDiameter in inches or mm (consistent with pitch)
     * @param pitch in inches or mm (consistent with majorDiameter)
     * @param engagementPercent thread engagement percentage (0-100)
     */
    fun tapDrillSize(majorDiameter: Double, pitch: Double, engagementPercent: Double = 75.0): Double {
        val threadDepth = 0.54127 * pitch  // internal thread depth per side
        val engagement = engagementPercent / 100.0
        return majorDiameter - (2.0 * threadDepth * engagement)
    }

    /**
     * Metric tap drill size (simplified formula commonly used in shops).
     * tap_drill = major_diameter - pitch
     * This gives approximately 75% thread engagement for standard metric threads.
     */
    fun metricTapDrillSize(majorDiameterMm: Double, pitchMm: Double): Double {
        return majorDiameterMm - pitchMm
    }

    /**
     * Full thread calculation for a given spec.
     */
    fun calculateThread(
        majorDiameter: Double,
        pitch: Double,
        system: ThreadSystem,
        engagementPercent: Double = 75.0
    ): ThreadCalculationResult {
        val pd = pitchDiameter(majorDiameter, pitch)
        val minorDia = internalMinorDiameter(majorDiameter, pitch)
        val depth = threadDepth(pitch, external = false)
        val tapDrill = if (system == ThreadSystem.METRIC) {
            metricTapDrillSize(majorDiameter, pitch)
        } else {
            tapDrillSize(majorDiameter, pitch, engagementPercent)
        }
        return ThreadCalculationResult(pd, minorDia, depth, tapDrill, engagementPercent)
    }

    /**
     * Convert a fractional inch drill size to decimal inches.
     * e.g., "13/64" -> 0.203125
     */
    fun fractionalToDecimal(fraction: String): Double {
        val parts = fraction.split("/")
        if (parts.size != 2) throw IllegalArgumentException("Invalid fraction: $fraction")
        val numerator = parts[0].toDouble()
        val denominator = parts[1].toDouble()
        return numerator / denominator
    }

    /**
     * Convert a wire gauge drill size to decimal inches.
     */
    fun wireGaugeToDecimal(gauge: Int): Double {
        // Wire gauge drill sizes (partial table, common sizes)
        val table = mapOf(
            1 to 0.2280, 2 to 0.2210, 3 to 0.2130, 4 to 0.2090, 5 to 0.2055,
            6 to 0.2040, 7 to 0.2010, 8 to 0.1990, 9 to 0.1960, 10 to 0.1935,
            11 to 0.1910, 12 to 0.1890, 13 to 0.1850, 14 to 0.1820, 15 to 0.1800,
            16 to 0.1770, 17 to 0.1730, 18 to 0.1695, 19 to 0.1660, 20 to 0.1610,
            21 to 0.1590, 22 to 0.1570, 23 to 0.1540, 24 to 0.1520, 25 to 0.1495,
            26 to 0.1470, 27 to 0.1440, 28 to 0.1405, 29 to 0.1360, 30 to 0.1285,
            31 to 0.1200, 32 to 0.1160, 33 to 0.1130, 34 to 0.1110, 35 to 0.1100,
            36 to 0.1065, 37 to 0.1040, 38 to 0.1015, 39 to 0.0995, 40 to 0.0980,
            41 to 0.0960, 42 to 0.0935, 43 to 0.0890, 44 to 0.0860, 45 to 0.0820,
            46 to 0.0810, 47 to 0.0785, 48 to 0.0760, 49 to 0.0730, 50 to 0.0700,
            51 to 0.0670, 52 to 0.0635, 53 to 0.0595, 54 to 0.0550, 55 to 0.0520,
            56 to 0.0465, 57 to 0.0430, 58 to 0.0420, 59 to 0.0410, 60 to 0.0400
        )
        return table[gauge] ?: throw IllegalArgumentException("Unknown wire gauge: $gauge")
    }

    /**
     * Convert a letter gauge drill size to decimal inches.
     */
    fun letterGaugeToDecimal(letter: Char): Double {
        val table = mapOf(
            'A' to 0.2340, 'B' to 0.2380, 'C' to 0.2420, 'D' to 0.2460, 'E' to 0.2500,
            'F' to 0.2570, 'G' to 0.2610, 'H' to 0.2660, 'I' to 0.2720, 'J' to 0.2770,
            'K' to 0.2810, 'L' to 0.2900, 'M' to 0.2950, 'N' to 0.3020, 'O' to 0.3160,
            'P' to 0.3230, 'Q' to 0.3320, 'R' to 0.3390, 'S' to 0.3480, 'T' to 0.3580,
            'U' to 0.3680, 'V' to 0.3770, 'W' to 0.3860, 'X' to 0.3970, 'Y' to 0.4040,
            'Z' to 0.4130
        )
        return table[letter.uppercaseChar()] ?: throw IllegalArgumentException("Unknown letter gauge: $letter")
    }
}
