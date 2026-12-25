package com.machinist.calculator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.machinist.calculator.calculations.TriangleSolver
import com.machinist.calculator.ui.components.*

@Composable
fun TriangleScreen() {
    var solveMode by remember { mutableStateOf(0) } // 0 = two sides, 1 = side + angle
    var side1 by remember { mutableStateOf("") }
    var side2 by remember { mutableStateOf("") }
    var angle by remember { mutableStateOf("") }
    var side1IsHypotenuse by remember { mutableStateOf(false) }
    var sideOppositeAngle by remember { mutableStateOf(true) }
    var result by remember { mutableStateOf<TriangleSolver.TriangleResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    fun calculate() {
        try {
            result = if (solveMode == 0) {
                TriangleSolver.solveFromTwoSides(
                    side1.toDouble(), side2.toDouble(), side1IsHypotenuse
                )
            } else {
                TriangleSolver.solveFromSideAngle(
                    side1.toDouble(), angle.toDouble(), sideOppositeAngle
                )
            }
            error = null
        } catch (e: Exception) {
            error = e.message ?: "Invalid input"
            result = null
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Right Triangle Solver")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = solveMode == 0,
                onClick = { solveMode = 0 },
                label = { Text("Two Sides") }
            )
            FilterChip(
                selected = solveMode == 1,
                onClick = { solveMode = 1 },
                label = { Text("Side + Angle") }
            )
        }

        if (solveMode == 0) {
            NumberInputField(side1, { side1 = it }, "Side 1")
            NumberInputField(side2, { side2 = it }, "Side 2")
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Checkbox(checked = side1IsHypotenuse, onCheckedChange = { side1IsHypotenuse = it })
                Text("Side 1 is the hypotenuse", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            NumberInputField(side1, { side1 = it }, "Known Side")
            NumberInputField(angle, { angle = it }, "Known Angle", suffix = "degrees")
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Checkbox(checked = sideOppositeAngle, onCheckedChange = { sideOppositeAngle = it })
                Text("Side is opposite the known angle", style = MaterialTheme.typography.bodyMedium)
            }
        }

        Button(onClick = { calculate() }, modifier = Modifier.fillMaxWidth()) {
            Text("Solve")
        }

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        result?.let { r ->
            ResultCard(
                title = "Triangle Solution",
                results = listOf(
                    "Side A (opposite angle A)" to formatDouble(r.sideA, 4),
                    "Side B (opposite angle B)" to formatDouble(r.sideB, 4),
                    "Hypotenuse C" to formatDouble(r.sideC, 4),
                    "Angle A" to "${formatDouble(r.angleA, 2)}°",
                    "Angle B" to "${formatDouble(r.angleB, 2)}°",
                    "Angle C" to "90°",
                    "Area" to formatDouble(r.area, 4)
                )
            )
        }
    }
}
