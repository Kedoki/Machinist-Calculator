package com.machinist.calculator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.machinist.calculator.data.MaterialData
import com.machinist.calculator.ui.components.*

@Composable
fun ReferenceScreen() {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    val filteredMaterials = remember(searchQuery, selectedCategory) {
        var list = MaterialData.materials
        selectedCategory?.let { cat ->
            list = list.filter { it.category == cat }
        }
        if (searchQuery.isNotEmpty()) {
            list = list.filter { it.material.contains(searchQuery, ignoreCase = true) }
        }
        list
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        SectionHeader("Material Cutting Speeds")

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search materials") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Category filter chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { selectedCategory = null },
                label = { Text("All", style = MaterialTheme.typography.labelSmall) }
            )
            MaterialData.categories().take(4).forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                    label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filteredMaterials) { material ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(material.material, style = MaterialTheme.typography.titleMedium)
                        Text(
                            material.category,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("HSS", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    "${material.hssSfm.first}–${material.hssSfm.last} SFM",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Carbide", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    "${material.carbideSfm.first}–${material.carbideSfm.last} SFM",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                        if (material.notes.isNotEmpty()) {
                            Text(
                                material.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
