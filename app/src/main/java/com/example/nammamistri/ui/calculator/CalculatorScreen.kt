package com.example.nammamistri.ui.calculator

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nammamistri.data.db.entity.Calculation
import com.example.nammamistri.ui.components.*
import com.example.nammamistri.ui.theme.SuccessGreen
import com.example.nammamistri.util.MaterialCalculations

@Composable
fun CalculatorScreen(
    siteId: Long,
    viewModel: CalculatorViewModel = viewModel()
) {
    val result by viewModel.result.collectAsState()
    val savedCalcs by viewModel.savedCalculations.collectAsState()
    val lengthText by viewModel.lengthText.collectAsState()
    val heightText by viewModel.heightText.collectAsState()
    val thickness by viewModel.thicknessOption.collectAsState()

    LaunchedEffect(siteId) { viewModel.setSiteId(siteId) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Input Section
        item {
            SectionHeader(title = "Wall Dimensions", icon = Icons.Default.Straighten)
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    LargeInputField(
                        value = lengthText,
                        onValueChange = { viewModel.lengthText.value = it },
                        label = "Wall Length",
                        suffix = "ft"
                    )
                    LargeInputField(
                        value = heightText,
                        onValueChange = { viewModel.heightText.value = it },
                        label = "Wall Height",
                        suffix = "ft"
                    )

                    // Wall Thickness Selector
                    Text(
                        "Wall Thickness",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThicknessOption(
                            label = "4.5\"",
                            subtitle = "Half",
                            selected = thickness == 4.5,
                            onClick = { viewModel.thicknessOption.value = 4.5 },
                            modifier = Modifier.weight(1f)
                        )
                        ThicknessOption(
                            label = "9\"",
                            subtitle = "Full",
                            selected = thickness == 9.0,
                            onClick = { viewModel.thicknessOption.value = 9.0 },
                            modifier = Modifier.weight(1f)
                        )
                        ThicknessOption(
                            label = "13.5\"",
                            subtitle = "1.5x",
                            selected = thickness == 13.5,
                            onClick = { viewModel.thicknessOption.value = 13.5 },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    LargeActionButton(
                        text = "Calculate Materials",
                        onClick = { viewModel.calculate() },
                        icon = Icons.Default.Calculate,
                        enabled = lengthText.isNotBlank() && heightText.isNotBlank()
                    )
                }
            }
        }

        // Results Section
        result?.let { res ->
            item {
                SectionHeader(title = "Material Requirements", icon = Icons.Default.Inventory)
            }
            item {
                ResultsCard(result = res, onSave = { label -> viewModel.saveCalculation(label) })
            }
        }

        // Saved Calculations
        if (savedCalcs.isNotEmpty()) {
            item {
                SectionHeader(title = "Saved Calculations", icon = Icons.Default.History)
            }
            items(savedCalcs, key = { it.id }) { calc ->
                SavedCalculationItem(
                    calculation = calc,
                    onDelete = { viewModel.deleteCalculation(calc) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ThicknessOption(
    label: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (selected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surface
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            width = if (selected) 2.dp else 1.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ResultsCard(
    result: MaterialCalculations.CalculationResult,
    onSave: (String) -> Unit
) {
    var showSaveDialog by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Stats Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label = "Wall Area",
                    value = "${result.wallAreaSqFt} sqft",
                    icon = Icons.Default.AspectRatio,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Volume",
                    value = "${result.wallVolumeCft} cft",
                    icon = Icons.Default.ViewInAr,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            ResultRow(icon = Icons.Default.GridOn, label = "Bricks", value = "${result.brickCount}")
            ResultRow(icon = Icons.Default.Inventory2, label = "Cement", value = "${result.cementBags} bags")
            ResultRow(icon = Icons.Default.Landscape, label = "Sand", value = "${result.sandCft} cft")

            LargeActionButton(
                text = "Save Calculation",
                onClick = { showSaveDialog = true },
                icon = Icons.Default.Save,
                containerColor = SuccessGreen,
                contentColor = androidx.compose.ui.graphics.Color.White
            )
        }
    }

    if (showSaveDialog) {
        var label by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Calculation") },
            text = {
                LargeInputField(
                    value = label,
                    onValueChange = { label = it },
                    label = "Label (e.g., Front Wall)",
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Text
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onSave(label.ifBlank { "Unnamed" })
                    showSaveDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ResultRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(label, style = MaterialTheme.typography.bodyLarge)
        }
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun SavedCalculationItem(
    calculation: Calculation,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    calculation.label.ifEmpty { "Unnamed" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${calculation.lengthFt}ft × ${calculation.heightFt}ft × ${calculation.wallThicknessInches}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "🧱 ${calculation.bricks}  |  🏗️ ${calculation.cementBags} bags  |  ⛱ ${calculation.sandCft} cft",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                )
            }
        }
    }
}
