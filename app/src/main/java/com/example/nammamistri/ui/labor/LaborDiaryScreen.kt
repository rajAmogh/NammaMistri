package com.example.nammamistri.ui.labor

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nammamistri.data.db.entity.Worker
import com.example.nammamistri.data.db.entity.WorkerSummary
import com.example.nammamistri.ui.components.*
import com.example.nammamistri.ui.theme.ErrorRed
import com.example.nammamistri.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun LaborDiaryScreen(
    siteId: Long,
    viewModel: LaborDiaryViewModel = viewModel()
) {
    val workers by viewModel.workers.collectAsState()
    val summaries by viewModel.summaries.collectAsState()
    val todayAttendance by viewModel.todayAttendance.collectAsState()
    var showAddWorker by remember { mutableStateOf(false) }

    LaunchedEffect(siteId) { viewModel.setSiteId(siteId) }

    val today = remember {
        SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault()).format(Date())
    }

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
                Column {
                    SectionHeader(title = "Labor Diary", icon = Icons.Default.People)
                    Text(
                        today,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(
                    onClick = { showAddWorker = true },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Worker")
                }
            }
        }

        if (workers.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 60.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.GroupAdd,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "No workers added yet",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            // Summary row
            item {
                val totalWorkers = workers.size
                val presentToday = todayAttendance.count { it.value }
                val totalBalance = summaries.values.sumOf { it.balanceDue }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCard(
                        label = "Workers",
                        value = "$totalWorkers",
                        icon = Icons.Default.People,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = "Present",
                        value = "$presentToday",
                        icon = Icons.Default.CheckCircle,
                        valueColor = SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = "Balance",
                        value = "₹${totalBalance.toLong()}",
                        icon = Icons.Default.AccountBalance,
                        valueColor = if (totalBalance >= 0) SuccessGreen else ErrorRed,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            items(workers, key = { it.id }) { worker ->
                WorkerCard(
                    worker = worker,
                    summary = summaries[worker.id],
                    isPresent = todayAttendance[worker.id] == true,
                    onToggleAttendance = { viewModel.toggleAttendance(worker.id) },
                    onAddAdvance = { amount, note ->
                        viewModel.addAdvance(worker.id, amount, note)
                    },
                    onDelete = { viewModel.deleteWorker(worker) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showAddWorker) {
        AddWorkerDialog(
            onDismiss = { showAddWorker = false },
            onConfirm = { name, rate ->
                viewModel.addWorker(name, rate)
                showAddWorker = false
            }
        )
    }
}

@Composable
private fun WorkerCard(
    worker: Worker,
    summary: WorkerSummary?,
    isPresent: Boolean,
    onToggleAttendance: () -> Unit,
    onAddAdvance: (Double, String) -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var showAdvanceDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.animateContentSize()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        worker.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "₹${worker.dailyRate.toLong()}/day",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Attendance Toggle
                FilledIconToggleButton(
                    checked = isPresent,
                    onCheckedChange = { onToggleAttendance() },
                    modifier = Modifier.size(56.dp),
                    colors = IconButtonDefaults.filledIconToggleButtonColors(
                        checkedContainerColor = SuccessGreen,
                        checkedContentColor = Color.White,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Icon(
                        if (isPresent) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = if (isPresent) "Present" else "Absent",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Summary
            summary?.let { s ->
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SummaryChip("${s.daysPresent} days", Icons.Default.CalendarMonth)
                    SummaryChip("₹${s.totalAdvances.toLong()} adv", Icons.Default.Payment)
                    SummaryChip(
                        "₹${s.balanceDue.toLong()} due",
                        Icons.Default.AccountBalanceWallet,
                        color = if (s.balanceDue >= 0) SuccessGreen else ErrorRed
                    )
                }
            }

            // Action buttons
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { showAdvanceDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Advance")
                }
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier.heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(20.dp))
                }
            }
        }
    }

    if (showAdvanceDialog) {
        AdvancePaymentDialog(
            workerName = worker.name,
            onDismiss = { showAdvanceDialog = false },
            onConfirm = { amount, note ->
                onAddAdvance(amount, note)
                showAdvanceDialog = false
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Remove Worker?") },
            text = { Text("Remove \"${worker.name}\" and all their attendance/advance records?") },
            confirmButton = {
                TextButton(
                    onClick = { onDelete(); showDeleteConfirm = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = ErrorRed)
                ) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SummaryChip(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color = MaterialTheme.colorScheme.primary
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = color)
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun AddWorkerDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var rate by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Worker", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LargeInputField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Worker Name",
                    keyboardType = KeyboardType.Text
                )
                LargeInputField(
                    value = rate,
                    onValueChange = { rate = it },
                    label = "Daily Rate",
                    suffix = "₹/day"
                )
            }
        },
        confirmButton = {
            LargeActionButton(
                text = "Add",
                onClick = {
                    val r = rate.toDoubleOrNull() ?: return@LargeActionButton
                    onConfirm(name.trim(), r)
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

@Composable
private fun AdvancePaymentDialog(
    workerName: String,
    onDismiss: () -> Unit,
    onConfirm: (Double, String) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Advance Payment", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Advance for $workerName",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LargeInputField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = "Amount",
                    suffix = "₹"
                )
                LargeInputField(
                    value = note,
                    onValueChange = { note = it },
                    label = "Note (optional)",
                    keyboardType = KeyboardType.Text
                )
            }
        },
        confirmButton = {
            LargeActionButton(
                text = "Record",
                onClick = {
                    val a = amount.toDoubleOrNull() ?: return@LargeActionButton
                    onConfirm(a, note.trim())
                },
                enabled = amount.toDoubleOrNull() != null && (amount.toDoubleOrNull() ?: 0.0) > 0,
                modifier = Modifier.width(120.dp)
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
