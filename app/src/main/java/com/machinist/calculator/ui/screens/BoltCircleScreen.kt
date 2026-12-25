package com.machinist.calculator.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.machinist.calculator.calculations.BoltCircle
import com.machinist.calculator.ui.components.*
import kotlin.math.*

@Composable
fun BoltCircleScreen() {
    var boltCount by remember { mutableStateOf("6") }
    var radius by remember { mutableStateOf("") }
    var startAngle by remember { mutableStateOf("0") }
    var points by remember { mutableStateOf<List<BoltCircle.Point>>(emptyList()) }
    var chord by remember { mutableStateOf<Double?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    fun calculate() {
        try {
            val count = boltCount.toInt()
            val r = radius.toDouble()
            val angle = startAngle.toDoubleOrNull() ?: 0.0
            points = BoltCircle.calculateBoltCircle(count, r, angle)
            chord = BoltCircle.chordLength(count, r)
            error = null
        } catch (e: Exception) {
            error = e.message ?: "Invalid input"
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Bolt Circle Calculator")

        NumberInputField(boltCount, { boltCount = it }, "Number of Holes")
        NumberInputField(radius, { radius = it }, "Bolt Circle Radius")
        NumberInputField(startAngle, { startAngle = it }, "Start Angle", suffix = "degrees")

        Button(onClick = { calculate() }, modifier = Modifier.fillMaxWidth()) {
            Text("Calculate")
        }

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        if (points.isNotEmpty()) {
            // Visual preview
            Card(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    val maxCoord = points.maxOf { max(abs(it.x), abs(it.y)) }.toFloat()
                    val scale = (size.minDimension / 2 * 0.8f) / maxCoord
                    val centerX = size.width / 2
                    val centerY = size.height / 2

                    // Draw circle
                    drawCircle(
                        color = Color.Gray,
                        radius = maxCoord * scale,
                        center = Offset(centerX, centerY),
                        style = Stroke(width = 1f)
                    )

                    // Draw points
                    points.forEach { point ->
                        val px = centerX + point.x.toFloat() * scale
                        val py = centerY - point.y.toFloat() * scale // flip Y for screen coords
                        drawCircle(
                            color = Color(0xFFFF6B35),
                            radius = 8f,
                            center = Offset(px, py)
                        )
                    }

                    // Draw center crosshair
                    drawLine(Color.Gray, Offset(centerX - 10f, centerY), Offset(centerX + 10f, centerY))
                    drawLine(Color.Gray, Offset(centerX, centerY - 10f), Offset(centerX, centerY + 10f))
                }
            }

            chord?.let { c ->
                ResultCard(
                    title = "Bolt Circle Data",
                    results = listOf(
                        "Hole Count" to boltCount,
                        "Radius" to formatDouble(radius.toDouble(), 4),
                        "Angle Between Holes" to "${formatDouble(BoltCircle.angleStep(boltCount.toInt()), 2)}°",
                        "Chord Length (adjacent)" to formatDouble(c, 4)
                    )
                )
            }

            // Coordinates table
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Hole Coordinates", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("#", modifier = Modifier.weight(0.5f), style = MaterialTheme.typography.labelMedium)
                        Text("Angle", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
                        Text("X", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
                        Text("Y", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    points.forEachIndexed { index, point ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            Text("${index + 1}", modifier = Modifier.weight(0.5f), style = MaterialTheme.typography.bodySmall)
                            Text("${formatDouble(point.angleDegrees, 1)}°", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                            Text(formatDouble(point.x, 4), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                            Text(formatDouble(point.y, 4), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
