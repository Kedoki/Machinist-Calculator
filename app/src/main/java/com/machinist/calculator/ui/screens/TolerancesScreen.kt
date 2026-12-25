package com.machinist.calculator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.machinist.calculator.calculations.ToleranceFits
import com.machinist.calculator.ui.components.*

@Composable
fun TolerancesScreen() {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Fit Calculator", "Stack-Up", "Fit Classes")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(selected = selectedTab == index, onClick = { selectedTab = index }) {
                    Text(title, modifier = Modifier.padding(12.dp))
                }
            }
        }

        when (selectedTab) {
            0 -> FitCalculatorTab()
            1 -> StackUpTab()
            2 -> FitClassesTab()
        }
    }
}

@Composable
fun FitCalculatorTab() {
    var holeMin by remember { mutableStateOf("") }
    var holeMax by remember { mutableStateOf("") }
    var shaftMin by remember { mutableStateOf("") }
    var shaftMax by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<ToleranceFits.FitResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Hole/Shaft Fit Calculator")
        Text(
            "Enter the tolerance ranges for the hole and shaft. All values in the same units (in or mm).",
            style = MaterialTheme.typography.bodySmall
        )

        Text("Hole", style = MaterialTheme.typography.titleMedium)
        NumberInputField(holeMin, { holeMin = it }, "Hole Min Diameter")
        NumberInputField(holeMax, { holeMax = it }, "Hole Max Diameter")

        Text("Shaft", style = MaterialTheme.typography.titleMedium)
        NumberInputField(shaftMin, { shaftMin = it }, "Shaft Min Diameter")
        NumberInputField(shaftMax, { shaftMax = it }, "Shaft Max Diameter")

        Button(
            onClick = {
                try {
                    result = ToleranceFits.calculateFit(
                        holeMin.toDouble(), holeMax.toDouble(),
                        shaftMin.toDouble(), shaftMax.toDouble()
                    )
                    error = null
                } catch (e: Exception) {
                    error = e.message
                    result = null
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Calculate Fit") }

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        result?.let { r ->
            ResultCard(
                title = "Fit Result: ${r.fitType.name}",
                results = listOf(
                    "Type" to r.fitType.name,
                    "Min Clearance" to formatDouble(r.minClearance, 5),
                    "Max Clearance" to formatDouble(r.maxClearance, 5),
                    "Description" to r.description
                )
            )
        }
    }
}

@Composable
fun StackUpTab() {
    var dimensions by remember {
        mutableStateOf(listOf(Triple("", "", "") as Triple<String, String, String>))
    }
    var result by remember { mutableStateOf<ToleranceFits.ToleranceStackResult?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Tolerance Stack-Up (Worst Case)")
        Text(
            "Add each dimension in the stack with its + and − tolerances.",
            style = MaterialTheme.typography.bodySmall
        )

        dimensions.forEachIndexed { index, dim ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Dimension ${index + 1}", style = MaterialTheme.typography.titleSmall)
                        if (dimensions.size > 1) {
                            TextButton(onClick = {
                                dimensions = dimensions.toMutableList().apply { removeAt(index) }
                            }) { Text("Remove") }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(
                            dim.first,
                            { v -> dimensions = dimensions.toMutableList().apply { this[index] = Triple(v, dim.second, dim.third) } },
                            "Nominal",
                            modifier = Modifier.weight(1f)
                        )
                        NumberInputField(
                            dim.second,
                            { v -> dimensions = dimensions.toMutableList().apply { this[index] = Triple(dim.first, v, dim.third) } },
                            "+ Tol",
                            modifier = Modifier.weight(1f)
                        )
                        NumberInputField(
                            dim.third,
                            { v -> dimensions = dimensions.toMutableList().apply { this[index] = Triple(dim.first, dim.second, v) } },
                            "− Tol",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = { dimensions = dimensions + Triple("", "", "") },
            modifier = Modifier.fillMaxWidth()
        ) { Text("+ Add Dimension") }

        Button(
            onClick = {
                try {
                    val dims = dimensions.map {
                        Triple(it.first.toDouble(), it.second.toDouble(), it.third.toDouble())
                    }
                    result = ToleranceFits.toleranceStackUp(dims)
                } catch (_: Exception) { result = null }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Calculate Stack-Up") }

        result?.let { r ->
            ResultCard(
                title = "Stack-Up Result",
                results = listOf(
                    "Nominal Total" to formatDouble(r.nominalDimension, 4),
                    "Worst Case Min" to formatDouble(r.worstCaseMin, 4),
                    "Worst Case Max" to formatDouble(r.worstCaseMax, 4),
                    "Total Tolerance" to formatDouble(r.totalTolerance, 4)
                )
            )
        }
    }
}

@Composable
fun FitClassesTab() {
    val fitClasses = remember { ToleranceFits.commonFitClasses() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            SectionHeader("Common Fit Classes (ISO)")
        }
        items(fitClasses) { fit ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(fit.designation, style = MaterialTheme.typography.titleMedium)
                        Surface(
                            color = when (fit.fitType) {
                                ToleranceFits.FitType.CLEARANCE -> MaterialTheme.colorScheme.primaryContainer
                                ToleranceFits.FitType.INTERFERENCE -> MaterialTheme.colorScheme.errorContainer
                                ToleranceFits.FitType.TRANSITION -> MaterialTheme.colorScheme.tertiaryContainer
                            },
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                fit.fitType.name,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    Text(fit.description, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        fit.typicalUse,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
