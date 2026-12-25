package com.machinist.calculator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.machinist.calculator.calculations.CalculatorEngine
import com.machinist.calculator.ui.components.*

@Composable
fun CalculatorScreen() {
    val engine = remember { CalculatorEngine() }
    var expression by remember { mutableStateOf("") }
    var display by remember { mutableStateOf("0") }
    var error by remember { mutableStateOf<String?>(null) }
    var angleMode by remember { mutableStateOf(CalculatorEngine.AngleMode.DEG) }
    var history by remember { mutableStateOf<List<String>>(emptyList()) }
    var showHistory by remember { mutableStateOf(false) }

    engine.angleMode = angleMode

    fun evaluate() {
        try {
            val result = engine.evaluate(expression)
            display = formatDouble(result, 10).trimEnd('0').trimEnd('.')
            error = null
            history = engine.getHistory()
        } catch (e: IllegalArgumentException) {
            error = e.message ?: "Invalid expression"
        }
    }

    fun appendToExpression(token: String) {
        expression += token
        error = null
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Display
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.End) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = {
                        angleMode = if (angleMode == CalculatorEngine.AngleMode.DEG)
                            CalculatorEngine.AngleMode.RAD else CalculatorEngine.AngleMode.DEG
                    }) {
                        Text(if (angleMode == CalculatorEngine.AngleMode.DEG) "DEG" else "RAD")
                    }
                    TextButton(onClick = { showHistory = !showHistory }) {
                        Text(if (showHistory) "Hide" else "History")
                    }
                }
                Text(
                    text = expression.ifEmpty { "0" },
                    style = MaterialTheme.typography.bodyLarge,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = error ?: display,
                    style = MaterialTheme.typography.displayMedium,
                    fontFamily = FontFamily.Monospace,
                    color = if (error != null) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (showHistory) {
            Card(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                LazyColumn(modifier = Modifier.padding(8.dp)) {
                    items(history.reversed()) { entry ->
                        Text(
                            text = entry,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        // Button grid
        val buttons = listOf(
            listOf("C", "⌫", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("±", "0", ".", "=")
        )

        buttons.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { label ->
                    Button(
                        onClick = {
                            when (label) {
                                "C" -> { expression = ""; display = "0"; error = null }
                                "⌫" -> { if (expression.isNotEmpty()) expression = expression.dropLast(1) }
                                "=" -> evaluate()
                                "±" -> {
                                    expression = if (expression.startsWith("-")) expression.drop(1)
                                                else "-$expression"
                                }
                                "÷" -> appendToExpression("/")
                                "×" -> appendToExpression("*")
                                "−" -> appendToExpression("-")
                                "+" -> appendToExpression("+")
                                "%" -> appendToExpression("%")
                                else -> appendToExpression(label)
                            }
                        },
                        modifier = Modifier.weight(1f).height(56.dp)
                    ) {
                        Text(label, style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }

        // Scientific functions row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("sin(", "cos(", "tan(", "√(").forEach { fn ->
                OutlinedButton(
                    onClick = { appendToExpression(fn) },
                    modifier = Modifier.weight(1f)
                ) { Text(fn.dropLast(1), style = MaterialTheme.typography.labelMedium) }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("log(", "ln(", "^", "π").forEach { fn ->
                OutlinedButton(
                    onClick = { appendToExpression(if (fn == "π") "π" else fn) },
                    modifier = Modifier.weight(1f)
                ) { Text(fn.dropLast(1).ifEmpty { fn }, style = MaterialTheme.typography.labelMedium) }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { appendToExpression("(") }, modifier = Modifier.weight(1f)) { Text("(") }
            OutlinedButton(onClick = { appendToExpression(")") }, modifier = Modifier.weight(1f)) { Text(")") }
            OutlinedButton(onClick = {
                display = formatDouble(engine.memoryRecall(), 6)
                expression = display
            }, modifier = Modifier.weight(1f)) { Text("MR") }
            OutlinedButton(onClick = {
                try {
                    engine.memoryStore(engine.evaluate(expression))
                    history = engine.getHistory()
                } catch (_: Exception) {}
            }, modifier = Modifier.weight(1f)) { Text("M+") }
        }
    }
}
