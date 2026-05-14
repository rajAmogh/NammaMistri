package com.example.nammamistri.ui.rates

import androidx.compose.animation.animateContentSize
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nammamistri.data.db.entity.MaterialRate
import com.example.nammamistri.ui.components.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun StandardRatesScreen(
    viewModel: StandardRatesViewModel = viewModel()
) {
    val rates by viewModel.rates.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingRate by remember { mutableStateOf<MaterialRate?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(title = "Standard Rates", icon = Icons.Default.AttachMoney)
                FilledTonalButton(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Rate")
                }
            }
        }

        if (rates.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 60.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.PriceChange,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "No rates added yet",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Add local material prices for cost estimates",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        } else {
            items(rates, key = { it.id }) { rate ->
                RateItem(
                    rate = rate,
                    onEdit = { editingRate = rate },
                    onDelete = { viewModel.deleteRate(rate) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showAddDialog) {
        AddEditRateDialog(
            title = "Add Material Rate",
            onDismiss = { showAddDialog = false },
            onConfirm = { name, unit, price ->
                viewModel.addRate(name, unit, price)
                showAddDialog = false
            }
        )
    }

    editingRate?.let { rate ->
        AddEditRateDialog(
            title = "Edit Rate",
            initialName = rate.materialName,
            initialUnit = rate.unit,
            initialRate = rate.ratePerUnit.toString(),
            onDismiss = { editingRate = null },
            onConfirm = { name, unit, price ->
                viewModel.updateRate(
                    rate.copy(materialName = name, unit = unit, ratePerUnit = price)
                )
                editingRate = null
            }
        )
    }
}

@Composable
private fun RateItem(
    rate: MaterialRate,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.animateContentSize()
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
                    rate.materialName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "₹${rate.ratePerUnit} ${rate.unit}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Updated: ${dateFormat.format(Date(rate.updatedAt))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = { showDeleteConfirm = true }) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Rate?") },
            text = { Text("Remove rate for \"${rate.materialName}\"?") },
            confirmButton = {
                TextButton(
                    onClick = { onDelete(); showDeleteConfirm = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AddEditRateDialog(
    title: String,
    initialName: String = "",
    initialUnit: String = "per unit",
    initialRate: String = "",
    onDismiss: () -> Unit,
    onConfirm: (String, String, Double) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var unit by remember { mutableStateOf(initialUnit) }
    var rate by remember { mutableStateOf(initialRate) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LargeInputField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Material Name",
                    keyboardType = KeyboardType.Text
                )
                LargeInputField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = "Unit (e.g., per bag, per brick)",
                    keyboardType = KeyboardType.Text
                )
                LargeInputField(
                    value = rate,
                    onValueChange = { rate = it },
                    label = "Rate",
                    suffix = "₹"
                )
            }
        },
        confirmButton = {
            LargeActionButton(
                text = "Save",
                onClick = {
                    val r = rate.toDoubleOrNull() ?: return@LargeActionButton
                    onConfirm(name.trim(), unit.trim(), r)
                },
                enabled = name.isNotBlank() && rate.toDoubleOrNull() != null,
                modifier = Modifier.width(120.dp)
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
