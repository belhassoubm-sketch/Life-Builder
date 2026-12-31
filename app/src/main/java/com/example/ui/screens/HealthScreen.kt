package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.HealthLogEntity
import com.example.data.HealthLogType
import com.example.ui.MainUiState
import com.example.ui.components.BadgePill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LifeCard
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.SageContainer
import com.example.ui.theme.SageSuccess

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HealthScreen(
    state: MainUiState,
    onSaveLog: (HealthLogEntity) -> Unit,
    onDeleteLog: (Long) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    BackHandler { onBack() }
    val strings = LocalAppStrings.current
    var showEditor by remember { mutableStateOf(false) }
    var editingLog by remember { mutableStateOf<HealthLogEntity?>(null) }
    var newType by remember { mutableStateOf(HealthLogType.MEAL) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
        ) {
            SubScreenTopBar(title = strings.healthTitle, onBack = onBack)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    LifeCard(containerColor = SageContainer.copy(alpha = 0.55f)) {
                        BadgePill(
                            text = strings.healthPrivateBadge,
                            containerColor = SageContainer,
                            contentColor = SageSuccess,
                            icon = Icons.Rounded.Lock
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.healthDisclaimer,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                item {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            HealthLogType.MEAL to strings.logMeal,
                            HealthLogType.WORKOUT to strings.logWorkout,
                            HealthLogType.SLEEP to strings.logSleep,
                            HealthLogType.WEIGHT to strings.logWeight
                        ).forEach { (type, label) ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    newType = type
                                    editingLog = null
                                    showEditor = true
                                },
                                label = { Text("+ $label") }
                            )
                        }
                    }
                }

                if (state.healthLogs.isEmpty()) {
                    item {
                        EmptyStateCard(
                            message = strings.emptyHealthMsg,
                            icon = Icons.Rounded.Favorite
                        )
                    }
                } else {
                    items(state.healthLogs, key = { it.id }) { log ->
                        val icon = when (log.type) {
                            HealthLogType.WORKOUT.name -> Icons.Rounded.FitnessCenter
                            HealthLogType.SLEEP.name -> Icons.Rounded.Bedtime
                            HealthLogType.WEIGHT.name -> Icons.Rounded.MonitorWeight
                            else -> Icons.Rounded.Restaurant
                        }
                        LifeCard(onClick = {
                            editingLog = log
                            newType = runCatching { HealthLogType.valueOf(log.type) }.getOrDefault(HealthLogType.MEAL)
                            showEditor = true
                        }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(log.title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${log.dateIso}" + if (log.note.isNotBlank()) " · ${log.note}" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (log.isApproximate) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        BadgePill(
                                            text = strings.approxNote,
                                            containerColor = AmberContainer,
                                            contentColor = AmberAccent
                                        )
                                    }
                                }
                                Text(
                                    text = "${if (log.numericValue % 1.0 == 0.0) log.numericValue.toInt() else log.numericValue} ${log.unit}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { onDeleteLog(log.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.delete)
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingLog = null
                newType = HealthLogType.MEAL
                showEditor = true
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = strings.add)
        }
    }

    if (showEditor) {
        val (valLabel, unit) = when (newType) {
            HealthLogType.MEAL -> strings.caloriesApproxLabel to "kcal"
            HealthLogType.WORKOUT -> strings.durationMinLabel to "min"
            HealthLogType.SLEEP -> strings.sleepHoursLabel to "h"
            HealthLogType.WEIGHT -> strings.weightKgLabel to "kg"
        }
        var title by remember { mutableStateOf(editingLog?.title ?: "") }
        var numStr by remember { mutableStateOf(editingLog?.numericValue?.toString() ?: "") }
        var note by remember { mutableStateOf(editingLog?.note ?: "") }
        var err by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text(if (editingLog == null) strings.add else strings.edit) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            err = false
                        },
                        label = { Text(strings.titleLabel) },
                        isError = err,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = numStr,
                        onValueChange = { numStr = it },
                        label = { Text(valLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(strings.notesLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val v = numStr.replace(',', '.').toDoubleOrNull() ?: 0.0
                    if (title.trim().isEmpty()) err = true
                    else {
                        onSaveLog(
                            (editingLog ?: HealthLogEntity(
                                type = newType.name,
                                title = title.trim(),
                                numericValue = v,
                                unit = unit,
                                dateIso = state.todayIso,
                                isApproximate = newType == HealthLogType.MEAL
                            )).copy(
                                title = title.trim(),
                                numericValue = v,
                                note = note.trim(),
                                unit = unit,
                                type = newType.name,
                                isApproximate = newType == HealthLogType.MEAL
                            )
                        )
                        showEditor = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showEditor = false }) { Text(strings.cancel) } }
        )
    }
}
