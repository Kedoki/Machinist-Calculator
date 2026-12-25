package com.machinist.calculator

import com.machinist.calculator.calculations.BoltCircle
import com.machinist.calculator.calculations.TriangleSolver
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.*

class BoltCircleTest {

    @Test
    fun fourHoleBoltCircle() {
        val points = BoltCircle.calculateBoltCircle(4, 1.0, 0.0)
        assertEquals(4, points.size)

        // At 0°, 90°, 180°, 270° on a unit circle
        assertEquals(1.0, points[0].x, 0.0001)
        assertEquals(0.0, points[0].y, 0.0001)

        assertEquals(0.0, points[1].x, 0.0001)
        assertEquals(1.0, points[1].y, 0.0001)

        assertEquals(-1.0, points[2].x, 0.0001)
        assertEquals(0.0, points[2].y, 0.0001)

        assertEquals(0.0, points[3].x, 0.0001)
        assertEquals(-1.0, points[3].y, 0.0001)
    }

    @Test
    fun sixHoleBoltCircle() {
        val points = BoltCircle.calculateBoltCircle(6, 2.0, 0.0)
        assertEquals(6, points.size)
        assertEquals(60.0, BoltCircle.angleStep(6), 0.001)

        // First point at 0°: (2, 0)
        assertEquals(2.0, points[0].x, 0.0001)
        assertEquals(0.0, points[0].y, 0.0001)

        // Second point at 60°: (2·cos60, 2·sin60) = (1, 1.732)
        assertEquals(1.0, points[1].x, 0.0001)
        assertEquals(1.732, points[1].y, 0.001)
    }

    @Test
    fun boltCircleWithOffset() {
        val points = BoltCircle.calculateBoltCircle(4, 1.0, 0.0, 5.0, 3.0)
        // First point should be at (5+1, 3+0) = (6, 3)
        assertEquals(6.0, points[0].x, 0.0001)
        assertEquals(3.0, points[0].y, 0.0001)
    }

    @Test
    fun boltCircleWithStartAngle() {
        val points = BoltCircle.calculateBoltCircle(4, 1.0, 45.0)
        // First point at 45°: (cos45, sin45) = (0.707, 0.707)
        assertEquals(0.7071, points[0].x, 0.001)
        assertEquals(0.7071, points[0].y, 0.001)
    }

    @Test
    fun chordLengthCalculation() {
        // 4 holes on radius 1: chord = 2 × 1 × sin(45°) = 1.414
        val chord = BoltCircle.chordLength(4, 1.0)
        assertEquals(1.4142, chord, 0.001)

        // 6 holes on radius 2: chord = 2 × 2 × sin(30°) = 2.0
        val chord6 = BoltCircle.chordLength(6, 2.0)
        assertEquals(2.0, chord6, 0.001)
    }

    @Test
    fun radiusFromChord() {
        val radius = BoltCircle.radiusFromChord(4, 1.4142)
        assertEquals(1.0, radius, 0.001)
    }

    @Test(expected = IllegalArgumentException::class)
    fun zeroBoltCountThrows() {
        BoltCircle.calculateBoltCircle(0, 1.0)
    }
}

class TriangleSolverTest {

    @Test
    fun solveFromTwoLegs() {
        // 3-4-5 right triangle
        val result = TriangleSolver.solveFromTwoSides(3.0, 4.0, side1IsHypotenuse = false)
        assertEquals(3.0, result.sideA, 0.0001)
        assertEquals(4.0, result.sideB, 0.0001)
        assertEquals(5.0, result.sideC, 0.0001)
        assertEquals(36.87, result.angleA, 0.01)
        assertEquals(53.13, result.angleB, 0.01)
        assertEquals(6.0, result.area, 0.0001)
    }

    @Test
    fun solveFromHypotenuseAndLeg() {
        // Hypotenuse 5, one leg 3 → other leg 4
        val result = TriangleSolver.solveFromTwoSides(5.0, 3.0, side1IsHypotenuse = true)
        assertEquals(5.0, result.sideC, 0.0001)
        assertEquals(3.0, result.sideA, 0.0001)
        assertEquals(4.0, result.sideB, 0.0001)
    }

    @Test
    fun solveFromSideAndAngle() {
        // Side opposite 30° = 1 → hypotenuse = 2, adjacent = √3
        val result = TriangleSolver.solveFromSideAngle(1.0, 30.0, sideOppositeAngle = true)
        assertEquals(1.0, result.sideA, 0.0001)
        assertEquals(2.0, result.sideC, 0.0001)
        assertEquals(1.732, result.sideB, 0.001)
        assertEquals(30.0, result.angleA, 0.001)
        assertEquals(60.0, result.angleB, 0.001)
    }

    @Test
    fun hypotenuseCalculation() {
        assertEquals(5.0, TriangleSolver.hypotenuse(3.0, 4.0), 0.0001)
        assertEquals(13.0, TriangleSolver.hypotenuse(5.0, 12.0), 0.0001)
    }

    @Test
    fun legCalculation() {
        assertEquals(4.0, TriangleSolver.leg(5.0, 3.0), 0.0001)
        assertEquals(12.0, TriangleSolver.leg(13.0, 5.0), 0.0001)
    }

    @Test
    fun angleFromSides() {
        assertEquals(45.0, TriangleSolver.angleFromSides(1.0, 1.0), 0.001)
        assertEquals(30.0, TriangleSolver.angleFromSides(1.0, 1.732), 0.01)
    }

    @Test
    fun complementaryAngle() {
        assertEquals(60.0, TriangleSolver.complementaryAngle(30.0), 0.001)
        assertEquals(45.0, TriangleSolver.complementaryAngle(45.0), 0.001)
    }
}
