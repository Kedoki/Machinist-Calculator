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
import com.machinist.calculator.calculations.ThreadCalculations
import com.machinist.calculator.data.ThreadData
import com.machinist.calculator.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreadsScreen() {
    var selectedTab by remember { mutableStateOf(0) }
    var selectedThread by remember { mutableStateOf<ThreadData.ThreadEntry?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var majorDiameter by remember { mutableStateOf("") }
    var pitch by remember { mutableStateOf("") }
    var engagement by remember { mutableStateOf("75") }
    var calcResult by remember { mutableStateOf<ThreadCalculations.ThreadCalculationResult?>(null) }

    val tabs = listOf("Thread Chart", "Calculator", "Converter")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(selected = selectedTab == index, onClick = { selectedTab = index }) {
                    Text(title, modifier = Modifier.padding(12.dp))
                }
            }
        }

        when (selectedTab) {
            0 -> ThreadChartTab(
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
                selectedThread = selectedThread,
                onSelectThread = { selectedThread = it }
            )
            1 -> ThreadCalculatorTab(
                majorDiameter = majorDiameter,
                onMajorDiameterChange = { majorDiameter = it },
                pitch = pitch,
                onPitchChange = { pitch = it },
                engagement = engagement,
                onEngagementChange = { engagement = it },
                result = calcResult,
                onCalculate = {
                    try {
                        val dia = majorDiameter.toDouble()
                        val p = pitch.toDouble()
                        val eng = engagement.toDoubleOrNull() ?: 75.0
                        val isMetric = dia > 2.0 // heuristic: >2 is likely mm
                        calcResult = ThreadCalculations.calculateThread(
                            dia, p,
                            if (isMetric) ThreadCalculations.ThreadSystem.METRIC
                            else ThreadCalculations.ThreadSystem.INCH,
                            eng
                        )
                    } catch (_: Exception) { calcResult = null }
                }
            )
            2 -> ThreadConverterTab()
        }
    }
}

@Composable
fun ThreadChartTab(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedThread: ThreadData.ThreadEntry?,
    onSelectThread: (ThreadData.ThreadEntry) -> Unit
) {
    val filtered = remember(searchQuery) {
        if (searchQuery.isEmpty()) ThreadData.allThreads()
        else ThreadData.allThreads().filter {
            it.designation.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            label = { Text("Search threads (e.g., 1/4-20, M10)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(filtered) { thread ->
                Card(
                    onClick = { onSelectThread(thread) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedThread == thread)
                            MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(thread.designation, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Tap drill: ${thread.tapDrillLabel} (${formatDouble(thread.tapDrillDecimal, 4)} ${if (thread.system == ThreadCalculations.ThreadSystem.METRIC) "mm" else "in"})",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        selectedThread?.let { thread ->
            Spacer(modifier = Modifier.height(8.dp))
            val pitch = thread.pitchMm ?: (thread.tpi?.let { 1.0 / it }) ?: 0.0
            val result = ThreadCalculations.calculateThread(
                thread.majorDiameter,
                pitch,
                thread.system
            )
            ResultCard(
                title = thread.designation,
                results = listOf(
                    "Major Diameter" to "${formatDouble(thread.majorDiameter, 4)} ${if (thread.system == ThreadCalculations.ThreadSystem.METRIC) "mm" else "in"}",
                    "Pitch" to if (thread.pitchMm != null) "${thread.pitchMm} mm" else "${thread.tpi} TPI",
                    "Pitch Diameter" to formatDouble(result.pitchDiameter, 4),
                    "Minor Diameter" to formatDouble(result.minorDiameter, 4),
                    "Thread Depth" to formatDouble(result.threadDepth, 4),
                    "Tap Drill" to "${thread.tapDrillLabel} (${formatDouble(thread.tapDrillDecimal, 4)})"
                )
            )
        }
    }
}

@Composable
fun ThreadCalculatorTab(
    majorDiameter: String,
    onMajorDiameterChange: (String) -> Unit,
    pitch: String,
    onPitchChange: (String) -> Unit,
    engagement: String,
    onEngagementChange: (String) -> Unit,
    result: ThreadCalculations.ThreadCalculationResult?,
    onCalculate: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Thread Calculator")
        Text(
            "Enter major diameter and pitch. For inch threads, enter pitch as decimal inches (e.g., 0.05 for 20 TPI). For metric, enter pitch in mm.",
            style = MaterialTheme.typography.bodySmall
        )
        NumberInputField(majorDiameter, onMajorDiameterChange, "Major Diameter")
        NumberInputField(pitch, onPitchChange, "Pitch (in or mm)")
        NumberInputField(engagement, onEngagementChange, "Thread Engagement %", suffix = "%")
        Button(onClick = onCalculate, modifier = Modifier.fillMaxWidth()) { Text("Calculate") }

        result?.let { r ->
            ResultCard(
                title = "Thread Dimensions",
                results = listOf(
                    "Pitch Diameter" to formatDouble(r.pitchDiameter, 4),
                    "Minor Diameter" to formatDouble(r.minorDiameter, 4),
                    "Thread Depth" to formatDouble(r.threadDepth, 4),
                    "Tap Drill Size" to formatDouble(r.tapDrillSize, 4),
                    "Engagement" to "${formatDouble(r.threadEngagementPercent, 0)}%"
                )
            )
        }
    }
}

@Composable
fun ThreadConverterTab() {
    var tpi by remember { mutableStateOf("") }
    var metricPitch by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("TPI ↔ Metric Pitch Converter")

        NumberInputField(tpi, { tpi = it }, "Threads Per Inch (TPI)")
        val pitchMm = tpi.toDoubleOrNull()?.let {
            ThreadCalculations.inchPitchToMetric(ThreadCalculations.pitchFromTpi(it))
        }
        pitchMm?.let {
            Text("= ${formatDouble(it, 4)} mm pitch", style = MaterialTheme.typography.bodyLarge)
        }

        HorizontalDivider()

        NumberInputField(metricPitch, { metricPitch = it }, "Metric Pitch (mm)")
        val tpiResult = metricPitch.toDoubleOrNull()?.let { ThreadCalculations.tpiFromMetricPitch(it) }
        tpiResult?.let {
            Text("= ${formatDouble(it, 2)} TPI", style = MaterialTheme.typography.bodyLarge)
        }
    }
}
