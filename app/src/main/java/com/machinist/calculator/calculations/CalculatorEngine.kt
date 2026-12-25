package com.machinist.calculator.calculations

import kotlin.math.*

/**
 * Standard and scientific calculator engine.
 * Supports basic arithmetic, trig (deg/rad), logarithms, exponents,
 * and memory operations. Uses a shunting-yard evaluator for expression parsing.
 */
class CalculatorEngine {

    enum class AngleMode { DEG, RAD }

    private val history = mutableListOf<String>()
    private var memory: Double = 0.0
    var angleMode: AngleMode = AngleMode.DEG

    fun getHistory(): List<String> = history.toList()
    fun clearHistory() = history.clear()
    fun memoryRecall(): Double = memory
    fun memoryStore(value: Double) { memory = value }
    fun memoryAdd(value: Double) { memory += value }
    fun memorySubtract(value: Double) { memory -= value }
    fun memoryClear() { memory = 0.0 }

    /**
     * Evaluates a mathematical expression string.
     * Supports: + - * / ^ % ( ) sin cos tan asin acos atan log ln sqrt π e
     * Returns the result or throws IllegalArgumentException on invalid input.
     */
    fun evaluate(expression: String): Double {
        val tokens = tokenize(expression)
        val rpn = toRpn(tokens)
        val result = evaluateRpn(rpn)
        history.add("$expression = $result")
        return result
    }

    private fun tokenize(expr: String): List<String> {
        val tokens = mutableListOf<String>()
        var i = 0
        val s = expr.replace(" ", "")
        while (i < s.length) {
            val c = s[i]
            when {
                c.isDigit() || c == '.' -> {
                    val start = i
                    while (i < s.length && (s[i].isDigit() || s[i] == '.')) i++
                    tokens.add(s.substring(start, i))
                    continue
                }
                c.isLetter() -> {
                    val start = i
                    while (i < s.length && s[i].isLetter()) i++
                    tokens.add(s.substring(start, i))
                    continue
                }
                c == 'π' -> { tokens.add("pi"); i++ }
                c in "+-*/^%()" -> { tokens.add(c.toString()); i++ }
                else -> throw IllegalArgumentException("Unexpected character: $c")
            }
        }
        return tokens
    }

    private fun toRpn(tokens: List<String>): List<String> {
        val output = mutableListOf<String>()
        val stack = mutableListOf<String>()
        val precedence = mapOf(
            "+" to 1, "-" to 1,
            "*" to 2, "/" to 2, "%" to 2,
            "^" to 3,
            "sin" to 4, "cos" to 4, "tan" to 4,
            "asin" to 4, "acos" to 4, "atan" to 4,
            "log" to 4, "ln" to 4, "sqrt" to 4,
            "neg" to 4
        )
        var prevToken: String? = null

        for (token in tokens) {
            when {
                token.toDoubleOrNull() != null || token == "pi" || token == "e" -> {
                    output.add(token)
                }
                token == "(" -> stack.add(token)
                token == ")" -> {
                    while (stack.isNotEmpty() && stack.last() != "(") {
                        output.add(stack.removeAt(stack.lastIndex))
                    }
                    if (stack.isEmpty()) throw IllegalArgumentException("Mismatched parentheses")
                    stack.removeAt(stack.lastIndex) // remove "("
                }
                token in precedence -> {
                    // Handle unary minus
                    val effectiveToken = if (token == "-" &&
                        (prevToken == null || prevToken == "(" || prevToken in precedence)
                    ) "neg" else token

                    while (stack.isNotEmpty() && stack.last() != "(" &&
                        (precedence[stack.last()] ?: 0) >= (precedence[effectiveToken] ?: 0)
                    ) {
                        output.add(stack.removeAt(stack.lastIndex))
                    }
                    stack.add(effectiveToken)
                }
                else -> throw IllegalArgumentException("Unknown token: $token")
            }
            prevToken = token
        }
        while (stack.isNotEmpty()) {
            val top = stack.removeAt(stack.lastIndex)
            if (top == "(") throw IllegalArgumentException("Mismatched parentheses")
            output.add(top)
        }
        return output
    }

    private fun evaluateRpn(rpn: List<String>): Double {
        val stack = mutableListOf<Double>()
        for (token in rpn) {
            when (token) {
                "+" -> { val b = stack.removeAt(stack.lastIndex); val a = stack.removeAt(stack.lastIndex); stack.add(a + b) }
                "-" -> { val b = stack.removeAt(stack.lastIndex); val a = stack.removeAt(stack.lastIndex); stack.add(a - b) }
                "*" -> { val b = stack.removeAt(stack.lastIndex); val a = stack.removeAt(stack.lastIndex); stack.add(a * b) }
                "/" -> { val b = stack.removeAt(stack.lastIndex); val a = stack.removeAt(stack.lastIndex); if (b == 0.0) throw IllegalArgumentException("Division by zero"); stack.add(a / b) }
                "%" -> { val b = stack.removeAt(stack.lastIndex); val a = stack.removeAt(stack.lastIndex); stack.add(a % b) }
                "^" -> { val b = stack.removeAt(stack.lastIndex); val a = stack.removeAt(stack.lastIndex); stack.add(a.pow(b)) }
                "neg" -> { val a = stack.removeAt(stack.lastIndex); stack.add(-a) }
                "sin" -> { val a = stack.removeAt(stack.lastIndex); stack.add(sin(toRad(a))) }
                "cos" -> { val a = stack.removeAt(stack.lastIndex); stack.add(cos(toRad(a))) }
                "tan" -> { val a = stack.removeAt(stack.lastIndex); stack.add(tan(toRad(a))) }
                "asin" -> { val a = stack.removeAt(stack.lastIndex); stack.add(fromRad(asin(a))) }
                "acos" -> { val a = stack.removeAt(stack.lastIndex); stack.add(fromRad(acos(a))) }
                "atan" -> { val a = stack.removeAt(stack.lastIndex); stack.add(fromRad(atan(a))) }
                "log" -> { val a = stack.removeAt(stack.lastIndex); stack.add(log10(a)) }
                "ln" -> { val a = stack.removeAt(stack.lastIndex); stack.add(ln(a)) }
                "sqrt" -> { val a = stack.removeAt(stack.lastIndex); if (a < 0) throw IllegalArgumentException("sqrt of negative"); stack.add(sqrt(a)) }
                "pi" -> stack.add(PI)
                "e" -> stack.add(E)
                else -> stack.add(token.toDouble())
            }
        }
        if (stack.size != 1) throw IllegalArgumentException("Invalid expression")
        return stack[0]
    }

    private fun toRad(value: Double): Double =
        if (angleMode == AngleMode.DEG) Math.toRadians(value) else value

    private fun fromRad(value: Double): Double =
        if (angleMode == AngleMode.DEG) Math.toDegrees(value) else value
}
