package com.machinist.calculator

import com.machinist.calculator.calculations.CalculatorEngine
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class CalculatorEngineTest {

    private lateinit var engine: CalculatorEngine

    @Before
    fun setUp() {
        engine = CalculatorEngine()
    }

    @Test
    fun basicArithmetic() {
        assertEquals(7.0, engine.evaluate("3+4"), 0.0001)
        assertEquals(2.0, engine.evaluate("10-8"), 0.0001)
        assertEquals(15.0, engine.evaluate("3*5"), 0.0001)
        assertEquals(4.0, engine.evaluate("20/5"), 0.0001)
    }

    @Test
    fun operatorPrecedence() {
        assertEquals(14.0, engine.evaluate("2+3*4"), 0.0001)
        assertEquals(20.0, engine.evaluate("(2+3)*4"), 0.0001)
        assertEquals(2.0, engine.evaluate("2^3-6"), 0.0001)
    }

    @Test
    fun exponents() {
        assertEquals(8.0, engine.evaluate("2^3"), 0.0001)
        assertEquals(16.0, engine.evaluate("2^4"), 0.0001)
    }

    @Test
    fun squareRoot() {
        assertEquals(5.0, engine.evaluate("sqrt(25)"), 0.0001)
        assertEquals(1.41421356, engine.evaluate("sqrt(2)"), 0.0001)
    }

    @Test
    fun trigInDegrees() {
        engine.angleMode = CalculatorEngine.AngleMode.DEG
        assertEquals(0.5, engine.evaluate("sin(30)"), 0.0001)
        assertEquals(0.8660254, engine.evaluate("cos(30)"), 0.0001)
        assertEquals(1.0, engine.evaluate("tan(45)"), 0.0001)
    }

    @Test
    fun trigInRadians() {
        engine.angleMode = CalculatorEngine.AngleMode.RAD
        assertEquals(0.0, engine.evaluate("sin(0)"), 0.0001)
        assertEquals(1.0, engine.evaluate("cos(0)"), 0.0001)
    }

    @Test
    fun logarithms() {
        assertEquals(2.0, engine.evaluate("log(100)"), 0.0001)
        assertEquals(1.0, engine.evaluate("ln(2.718281828)"), 0.001)
    }

    @Test
    fun unaryMinus() {
        assertEquals(-5.0, engine.evaluate("-5"), 0.0001)
        assertEquals(-2.0, engine.evaluate("3-5"), 0.0001)
        assertEquals(8.0, engine.evaluate("-3*-2+2"), 0.0001)
    }

    @Test
    fun piConstant() {
        assertEquals(Math.PI, engine.evaluate("π"), 0.0001)
    }

    @Test
    fun historyTracking() {
        engine.evaluate("2+2")
        engine.evaluate("3*3")
        val history = engine.getHistory()
        assertEquals(2, history.size)
        assertTrue(history[0].contains("2+2"))
    }

    @Test
    fun memoryOperations() {
        engine.memoryStore(42.0)
        assertEquals(42.0, engine.memoryRecall(), 0.0001)
        engine.memoryAdd(8.0)
        assertEquals(50.0, engine.memoryRecall(), 0.0001)
        engine.memorySubtract(10.0)
        assertEquals(40.0, engine.memoryRecall(), 0.0001)
        engine.memoryClear()
        assertEquals(0.0, engine.memoryRecall(), 0.0001)
    }

    @Test(expected = IllegalArgumentException::class)
    fun divisionByZeroThrows() {
        engine.evaluate("5/0")
    }

    @Test(expected = IllegalArgumentException::class)
    fun mismatchedParensThrows() {
        engine.evaluate("(3+5")
    }
}
