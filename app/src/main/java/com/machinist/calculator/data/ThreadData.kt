package com.machinist.calculator.data

import com.machinist.calculator.calculations.ThreadCalculations.ThreadStandard
import com.machinist.calculator.calculations.ThreadCalculations.ThreadSystem

/**
 * Standard thread data tables for UNC, UNF, and Metric thread series.
 * Tap drill sizes are for ~75% thread engagement in steel.
 */
object ThreadData {

    data class ThreadEntry(
        val designation: String,
        val standard: ThreadStandard,
        val system: ThreadSystem,
        val majorDiameter: Double,      // inches or mm
        val tpi: Double?,               // threads per inch (inch series)
        val pitchMm: Double?,           // pitch in mm (metric series)
        val tapDrillDecimal: Double,    // decimal inches or mm
        val tapDrillLabel: String       // e.g., "#7", "13/64\"", "8.5mm"
    )

    val unifiedThreads: List<ThreadEntry> = listOf(
        // UNC — Unified National Coarse
        ThreadEntry("#0-80 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 0.0600, 80.0, null, 0.0469, "3/64\""),
        ThreadEntry("#1-64 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 0.0730, 64.0, null, 0.0527, "#53"),
        ThreadEntry("#1-72 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 0.0730, 72.0, null, 0.0550, "#52"),
        ThreadEntry("#2-56 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 0.0860, 56.0, null, 0.0635, "#50"),
        ThreadEntry("#2-64 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 0.0860, 64.0, null, 0.0660, "#49"),
        ThreadEntry("#3-48 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 0.0990, 48.0, null, 0.0730, "#47"),
        ThreadEntry("#3-56 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 0.0990, 56.0, null, 0.0760, "#45"),
        ThreadEntry("#4-40 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 0.1120, 40.0, null, 0.0890, "#43"),
        ThreadEntry("#4-48 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 0.1120, 48.0, null, 0.0860, "#44"),
        ThreadEntry("#5-40 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 0.1250, 40.0, null, 0.1015, "#38"),
        ThreadEntry("#5-44 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 0.1250, 44.0, null, 0.1040, "#37"),
        ThreadEntry("#6-32 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 0.1380, 32.0, null, 0.1065, "#36"),
        ThreadEntry("#6-40 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 0.1380, 40.0, null, 0.1130, "#33"),
        ThreadEntry("#8-32 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 0.1640, 32.0, null, 0.1285, "#30"),
        ThreadEntry("#8-36 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 0.1640, 36.0, null, 0.1360, "#29"),
        ThreadEntry("#10-24 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 0.1900, 24.0, null, 0.1495, "#25"),
        ThreadEntry("#10-32 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 0.1900, 32.0, null, 0.1570, "#22"),
        ThreadEntry("1/4-20 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 0.2500, 20.0, null, 0.2010, "#7"),
        ThreadEntry("1/4-28 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 0.2500, 28.0, null, 0.2130, "#3"),
        ThreadEntry("5/16-18 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 0.3125, 18.0, null, 0.2570, "F"),
        ThreadEntry("5/16-24 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 0.3125, 24.0, null, 0.2720, "I"),
        ThreadEntry("3/8-16 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 0.3750, 16.0, null, 0.3125, "5/16\""),
        ThreadEntry("3/8-24 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 0.3750, 24.0, null, 0.3320, "Q"),
        ThreadEntry("7/16-14 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 0.4375, 14.0, null, 0.3680, "U"),
        ThreadEntry("7/16-20 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 0.4375, 20.0, null, 0.3970, "X"),
        ThreadEntry("1/2-13 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 0.5000, 13.0, null, 0.4219, "27/64\""),
        ThreadEntry("1/2-20 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 0.5000, 20.0, null, 0.4531, "29/64\""),
        ThreadEntry("9/16-12 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 0.5625, 12.0, null, 0.4844, "31/64\""),
        ThreadEntry("9/16-18 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 0.5625, 18.0, null, 0.5056, "33/64\""),
        ThreadEntry("5/8-11 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 0.6250, 11.0, null, 0.5312, "17/32\""),
        ThreadEntry("5/8-18 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 0.6250, 18.0, null, 0.5681, "37/64\""),
        ThreadEntry("3/4-10 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 0.7500, 10.0, null, 0.6562, "21/32\""),
        ThreadEntry("3/4-16 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 0.7500, 16.0, null, 0.6875, "11/16\""),
        ThreadEntry("7/8-9 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 0.8750, 9.0, null, 0.7656, "49/64\""),
        ThreadEntry("7/8-14 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 0.8750, 14.0, null, 0.7969, "51/64\""),
        ThreadEntry("1-8 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 1.0000, 8.0, null, 0.8750, "7/8\""),
        ThreadEntry("1-12 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 1.0000, 12.0, null, 0.9219, "59/64\""),
        ThreadEntry("1-1/8-7 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 1.1250, 7.0, null, 0.9844, "63/64\""),
        ThreadEntry("1-1/8-12 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 1.1250, 12.0, null, 1.0469, "1-3/64\""),
        ThreadEntry("1-1/4-7 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 1.2500, 7.0, null, 1.1094, "1-7/64\""),
        ThreadEntry("1-1/4-12 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 1.2500, 12.0, null, 1.1719, "1-11/64\""),
        ThreadEntry("1-1/2-6 UNC", ThreadStandard.UNC, ThreadSystem.INCH, 1.5000, 6.0, null, 1.3438, "1-11/32\""),
        ThreadEntry("1-1/2-12 UNF", ThreadStandard.UNF, ThreadSystem.INCH, 1.5000, 12.0, null, 1.4219, "1-27/64\"")
    )

    val metricThreads: List<ThreadEntry> = listOf(
        // Metric Coarse
        ThreadEntry("M1x0.25", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 1.0, null, 0.25, 0.75, "0.75mm"),
        ThreadEntry("M1.2x0.25", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 1.2, null, 0.25, 0.95, "0.95mm"),
        ThreadEntry("M1.6x0.35", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 1.6, null, 0.35, 1.25, "1.25mm"),
        ThreadEntry("M2x0.4", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 2.0, null, 0.4, 1.6, "1.6mm"),
        ThreadEntry("M2.5x0.45", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 2.5, null, 0.45, 2.05, "2.05mm"),
        ThreadEntry("M3x0.5", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 3.0, null, 0.5, 2.5, "2.5mm"),
        ThreadEntry("M4x0.7", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 4.0, null, 0.7, 3.3, "3.3mm"),
        ThreadEntry("M5x0.8", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 5.0, null, 0.8, 4.2, "4.2mm"),
        ThreadEntry("M6x1.0", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 6.0, null, 1.0, 5.0, "5.0mm"),
        ThreadEntry("M8x1.25", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 8.0, null, 1.25, 6.8, "6.8mm"),
        ThreadEntry("M10x1.5", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 10.0, null, 1.5, 8.5, "8.5mm"),
        ThreadEntry("M12x1.75", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 12.0, null, 1.75, 10.2, "10.2mm"),
        ThreadEntry("M14x2.0", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 14.0, null, 2.0, 12.0, "12.0mm"),
        ThreadEntry("M16x2.0", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 16.0, null, 2.0, 14.0, "14.0mm"),
        ThreadEntry("M18x2.5", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 18.0, null, 2.5, 15.5, "15.5mm"),
        ThreadEntry("M20x2.5", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 20.0, null, 2.5, 17.5, "17.5mm"),
        ThreadEntry("M22x2.5", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 22.0, null, 2.5, 19.5, "19.5mm"),
        ThreadEntry("M24x3.0", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 24.0, null, 3.0, 21.0, "21.0mm"),
        ThreadEntry("M27x3.0", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 27.0, null, 3.0, 24.0, "24.0mm"),
        ThreadEntry("M30x3.5", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 30.0, null, 3.5, 26.5, "26.5mm"),
        ThreadEntry("M36x4.0", ThreadStandard.METRIC_COARSE, ThreadSystem.METRIC, 36.0, null, 4.0, 32.0, "32.0mm"),

        // Metric Fine
        ThreadEntry("M8x1.0", ThreadStandard.METRIC_FINE, ThreadSystem.METRIC, 8.0, null, 1.0, 7.0, "7.0mm"),
        ThreadEntry("M10x1.25", ThreadStandard.METRIC_FINE, ThreadSystem.METRIC, 10.0, null, 1.25, 8.8, "8.8mm"),
        ThreadEntry("M10x1.0", ThreadStandard.METRIC_FINE, ThreadSystem.METRIC, 10.0, null, 1.0, 9.0, "9.0mm"),
        ThreadEntry("M12x1.5", ThreadStandard.METRIC_FINE, ThreadSystem.METRIC, 12.0, null, 1.5, 10.5, "10.5mm"),
        ThreadEntry("M12x1.25", ThreadStandard.METRIC_FINE, ThreadSystem.METRIC, 12.0, null, 1.25, 10.8, "10.8mm"),
        ThreadEntry("M14x1.5", ThreadStandard.METRIC_FINE, ThreadSystem.METRIC, 14.0, null, 1.5, 12.5, "12.5mm"),
        ThreadEntry("M16x1.5", ThreadStandard.METRIC_FINE, ThreadSystem.METRIC, 16.0, null, 1.5, 14.5, "14.5mm"),
        ThreadEntry("M18x1.5", ThreadStandard.METRIC_FINE, ThreadSystem.METRIC, 18.0, null, 1.5, 16.5, "16.5mm"),
        ThreadEntry("M20x1.5", ThreadStandard.METRIC_FINE, ThreadSystem.METRIC, 20.0, null, 1.5, 18.5, "18.5mm"),
        ThreadEntry("M22x1.5", ThreadStandard.METRIC_FINE, ThreadSystem.METRIC, 22.0, null, 1.5, 20.5, "20.5mm"),
        ThreadEntry("M24x2.0", ThreadStandard.METRIC_FINE, ThreadSystem.METRIC, 24.0, null, 2.0, 22.0, "22.0mm"),
        ThreadEntry("M30x2.0", ThreadStandard.METRIC_FINE, ThreadSystem.METRIC, 30.0, null, 2.0, 28.0, "28.0mm"),

        // Metric Extra Fine
        ThreadEntry("M12x1.0", ThreadStandard.METRIC_EXTRA_FINE, ThreadSystem.METRIC, 12.0, null, 1.0, 11.0, "11.0mm"),
        ThreadEntry("M16x1.0", ThreadStandard.METRIC_EXTRA_FINE, ThreadSystem.METRIC, 16.0, null, 1.0, 15.0, "15.0mm"),
        ThreadEntry("M20x1.0", ThreadStandard.METRIC_EXTRA_FINE, ThreadSystem.METRIC, 20.0, null, 1.0, 19.0, "19.0mm")
    )

    fun allThreads(): List<ThreadEntry> = unifiedThreads + metricThreads

    fun findByDesignation(designation: String): ThreadEntry? =
        allThreads().find { it.designation.equals(designation, ignoreCase = true) }

    fun byStandard(standard: ThreadStandard): List<ThreadEntry> =
        allThreads().filter { it.standard == standard }
}
