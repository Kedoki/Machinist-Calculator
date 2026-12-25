package com.machinist.calculator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.machinist.calculator.calculations.FeedsSpeeds
import com.machinist.calculator.data.MaterialData
import com.machinist.calculator.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedsSpeedsScreen() {
    var operation by remember { mutableStateOf(FeedsSpeeds.Operation.MILLING) }
    var unitSystem by remember { mutableStateOf(FeedsSpeeds.UnitSystem.IMPERIAL) }
    var cuttingSpeed by remember { mutableStateOf("") }
    var toolDiameter by remember { mutableStateOf("") }
    var numberOfTeeth by remember { mutableStateOf("2") }
    var chipLoad by remember { mutableStateOf("") }
    var feedPerRev by remember { mutableStateOf("") }
    var selectedMaterial by remember { mutableStateOf<MaterialData.MaterialSpeed?>(null) }
    var toolMaterial by remember { mutableStateOf(MaterialData.ToolMaterial.CARBIDE) }
    var result by remember { mutableStateOf<FeedsSpeeds.FeedsSpeedsResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var showMaterialPicker by remember { mutableStateOf(false) }

    fun calculate() {
        try {
            val cs = cuttingSpeed.toDouble()
            val dia = toolDiameter.toDouble()
            val teeth = numberOfTeeth.toIntOrNull() ?: 1
            val cl = chipLoad.toDoubleOrNull() ?: 0.0
            val fpr = feedPerRev.toDoubleOrNull() ?: 0.0

            val input = FeedsSpeeds.FeedsSpeedsInput(
                operation = operation,
                unitSystem = unitSystem,
                cuttingSpeed = cs,
                toolDiameter = dia,
                numberOfTeeth = teeth,
                chipLoad = cl,
                feedPerRev = fpr
            )
            result = FeedsSpeeds.calculate(input)
            error = null
        } catch (e: NumberFormatException) {
            error = "Please enter valid numbers"
        } catch (e: Exception) {
            error = e.message
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Feeds & Speeds Calculator")

        // Operation selector
        Text("Operation", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FeedsSpeeds.Operation.entries.forEach { op ->
                FilterChip(
                    selected = operation == op,
                    onClick = { operation = op },
                    label = { Text(op.name.lowercase().replaceFirstChar { it.uppercase() }) }
                )
            }
        }

        // Unit system
        Text("Units", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FeedsSpeeds.UnitSystem.entries.forEach { unit ->
                FilterChip(
                    selected = unitSystem == unit,
                    onClick = { unitSystem = unit },
                    label = { Text(if (unit == FeedsSpeeds.UnitSystem.IMPERIAL) "Imperial" else "Metric") }
                )
            }
        }

        HorizontalDivider()

        // Material picker
        OutlinedButton(
            onClick = { showMaterialPicker = !showMaterialPicker },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(selectedMaterial?.material ?: "Select material for SFM recommendation")
        }

        if (showMaterialPicker) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MaterialData.ToolMaterial.entries.forEach { tm ->
                            FilterChip(
                                selected = toolMaterial == tm,
                                onClick = { toolMaterial = tm },
                                label = { Text(tm.name) }
                            )
                        }
                    }
                    MaterialData.materials.take(10).forEach { mat ->
                        TextButton(
                            onClick = {
                                selectedMaterial = mat
                                val range = if (toolMaterial == MaterialData.ToolMaterial.HSS) mat.hssSfm else mat.carbideSfm
                                cuttingSpeed = range.average().toInt().toString()
                                showMaterialPicker = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(mat.material, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        HorizontalDivider()

        // Inputs
        NumberInputField(
            value = cuttingSpeed,
            onValueChange = { cuttingSpeed = it },
            label = "Cutting Speed",
            suffix = if (unitSystem == FeedsSpeeds.UnitSystem.IMPERIAL) "SFM" else "m/min"
        )

        NumberInputField(
            value = toolDiameter,
            onValueChange = { toolDiameter = it },
            label = "Tool Diameter",
            suffix = if (unitSystem == FeedsSpeeds.UnitSystem.IMPERIAL) "in" else "mm"
        )

        if (operation == FeedsSpeeds.Operation.MILLING) {
            NumberInputField(
                value = numberOfTeeth,
                onValueChange = { numberOfTeeth = it },
                label = "Number of Flutes/Teeth"
            )
            NumberInputField(
                value = chipLoad,
                onValueChange = { chipLoad = it },
                label = "Chip Load per Tooth",
                suffix = if (unitSystem == FeedsSpeeds.UnitSystem.IMPERIAL) "IPT" else "mm/tooth"
            )
        } else {
            NumberInputField(
                value = feedPerRev,
                onValueChange = { feedPerRev = it },
                label = "Feed per Revolution",
                suffix = if (unitSystem == FeedsSpeeds.UnitSystem.IMPERIAL) "IPR" else "mm/rev"
            )
        }

        Button(onClick = { calculate() }, modifier = Modifier.fillMaxWidth()) {
            Text("Calculate")
        }

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }

        result?.let { r ->
            val speedUnit = if (unitSystem == FeedsSpeeds.UnitSystem.IMPERIAL) "SFM" else "m/min"
            val feedUnit = if (unitSystem == FeedsSpeeds.UnitSystem.IMPERIAL) "IPM" else "mm/min"
            val chipUnit = if (unitSystem == FeedsSpeeds.UnitSystem.IMPERIAL) "IPT" else "mm/tooth"

            ResultCard(
                title = "Results",
                results = listOf(
                    "Spindle Speed" to "${formatDouble(r.rpm, 1)} RPM",
                    "Feed Rate" to "${formatDouble(r.feedRate, 3)} $feedUnit",
                    "Surface Speed" to "${formatDouble(r.surfaceSpeed, 1)} $speedUnit",
                    "Chip Load" to "${formatDouble(r.chipLoadPerTooth, 5)} $chipUnit",
                    "Est. MRR" to "${formatDouble(r.metalRemovalRate, 3)} ${if (unitSystem == FeedsSpeeds.UnitSystem.IMPERIAL) "in³/min" else "cm³/min"}"
                )
            )
        }
    }
}
