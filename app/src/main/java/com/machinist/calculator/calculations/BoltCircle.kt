package com.machinist.calculator.calculations

import kotlin.math.*

/**
 * Bolt circle coordinate calculations and right-triangle solvers
 * for layout work on the mill or drill press.
 */
object BoltCircle {

    data class Point(val x: Double, val y: Double, val angleDegrees: Double)

    /**
     * Calculate X/Y coordinates for holes on a bolt circle.
     *
     * @param boltCount number of holes on the circle
     * @param radius radius of the bolt circle (same units as desired output)
     * @param startAngleDegrees angle of the first hole (0 = 3 o'clock position, CCW positive)
     * @param centerX X coordinate of circle center (default 0)
     * @param centerY Y coordinate of circle center (default 0)
     * @return list of points with X, Y, and angle for each hole
     */
    fun calculateBoltCircle(
        boltCount: Int,
        radius: Double,
        startAngleDegrees: Double = 0.0,
        centerX: Double = 0.0,
        centerY: Double = 0.0
    ): List<Point> {
        require(boltCount > 0) { "Bolt count must be positive" }
        require(radius > 0) { "Radius must be positive" }

        val points = mutableListOf<Point>()
        val angleStep = 360.0 / boltCount

        for (i in 0 until boltCount) {
            val angle = startAngleDegrees + i * angleStep
            val angleRad = Math.toRadians(angle)
            val x = centerX + radius * cos(angleRad)
            val y = centerY + radius * sin(angleRad)
            points.add(Point(x, y, angle))
        }
        return points
    }

    /**
     * Calculate the chord length (center-to-center distance between adjacent holes).
     */
    fun chordLength(boltCount: Int, radius: Double): Double {
        val angleRad = Math.toRadians(360.0 / boltCount)
        return 2.0 * radius * sin(angleRad / 2.0)
    }

    /**
     * Calculate the radius needed for a given chord length and bolt count.
     */
    fun radiusFromChord(boltCount: Int, chordLength: Double): Double {
        val angleRad = Math.toRadians(360.0 / boltCount)
        return chordLength / (2.0 * sin(angleRad / 2.0))
    }

    /**
     * Calculate the angle between adjacent holes.
     */
    fun angleStep(boltCount: Int): Double = 360.0 / boltCount
}

/**
 * Right triangle solver for angled layout work.
 * Given any two sides or one side + one angle, solves for all remaining values.
 */
object TriangleSolver {

    data class TriangleResult(
        val sideA: Double,       // side opposite angle A
        val sideB: Double,       // side opposite angle B
        val sideC: Double,       // hypotenuse (opposite right angle C)
        val angleA: Double,      // degrees
        val angleB: Double,      // degrees
        val angleC: Double = 90.0,
        val area: Double
    )

    /**
     * Solve a right triangle given two sides.
     * @param side1 first known side
     * @param side2 second known side
     * @param side1IsHypotenuse true if side1 is the hypotenuse
     */
    fun solveFromTwoSides(side1: Double, side2: Double, side1IsHypotenuse: Boolean): TriangleResult {
        require(side1 > 0 && side2 > 0) { "Sides must be positive" }

        val (a, b, c) = if (side1IsHypotenuse) {
            require(side1 > side2) { "Hypotenuse must be the longest side" }
            val leg = sqrt(side1 * side1 - side2 * side2)
            Triple(side2, leg, side1)
        } else {
            val hyp = sqrt(side1 * side1 + side2 * side2)
            Triple(side1, side2, hyp)
        }

        val angleA = Math.toDegrees(atan2(a, b))
        val angleB = 90.0 - angleA
        val area = 0.5 * a * b

        return TriangleResult(a, b, c, angleA, angleB, 90.0, area)
    }

    /**
     * Solve a right triangle given one side and one acute angle.
     * @param side the known side length
     * @param angleDegrees the known acute angle in degrees
     * @param sideOppositeAngle true if the known side is opposite the known angle
     */
    fun solveFromSideAngle(side: Double, angleDegrees: Double, sideOppositeAngle: Boolean): TriangleResult {
        require(side > 0) { "Side must be positive" }
        require(angleDegrees > 0 && angleDegrees < 90) { "Angle must be between 0 and 90 degrees" }

        val angleRad = Math.toRadians(angleDegrees)
        val otherAngle = 90.0 - angleDegrees

        val (a, b, c) = if (sideOppositeAngle) {
            // side is opposite the known angle
            val hyp = side / sin(angleRad)
            val adjacent = side / tan(angleRad)
            Triple(side, adjacent, hyp)
        } else {
            // side is adjacent to the known angle
            val hyp = side / cos(angleRad)
            val opposite = side * tan(angleRad)
            Triple(opposite, side, hyp)
        }

        val area = 0.5 * a * b
        return TriangleResult(a, b, c, angleDegrees, otherAngle, 90.0, area)
    }

    /**
     * Solve for the hypotenuse given two legs.
     */
    fun hypotenuse(legA: Double, legB: Double): Double =
        sqrt(legA * legA + legB * legB)

    /**
     * Solve for a leg given the hypotenuse and other leg.
     */
    fun leg(hypotenuse: Double, otherLeg: Double): Double {
        require(hypotenuse > otherLeg) { "Hypotenuse must be longer than the leg" }
        return sqrt(hypotenuse * hypotenuse - otherLeg * otherLeg)
    }

    /**
     * Calculate an angle given two sides.
     * @param opposite side opposite the angle
     * @param adjacent side adjacent to the angle
     */
    fun angleFromSides(opposite: Double, adjacent: Double): Double =
        Math.toDegrees(atan2(opposite, adjacent))

    /**
     * Calculate the complementary angle.
     */
    fun complementaryAngle(angleDegrees: Double): Double = 90.0 - angleDegrees
}
