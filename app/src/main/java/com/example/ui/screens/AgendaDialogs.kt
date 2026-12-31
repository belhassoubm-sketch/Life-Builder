package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.AgendaItemEntity
import com.example.data.AgendaType
import com.example.data.PriorityLevel
import com.example.data.ProjectEntity
import com.example.data.RecurrenceType
import com.example.data.TimeBlock
import com.example.ui.theme.LocalAppStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AgendaItemEditorDialog(
    initialItem: AgendaItemEntity?,
    defaultDateIso: String,
    defaultTimeBlock: TimeBlock,
    projects: List<ProjectEntity>,
    onDismiss: () -> Unit,
    onSave: (AgendaItemEntity) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val strings = LocalAppStrings.current
    var title by remember { mutableStateOf(initialItem?.title ?: "") }
    var notes by remember { mutableStateOf(initialItem?.notes ?: "") }
    var dateIso by remember { mutableStateOf(initialItem?.dateIso ?: defaultDateIso) }
    var startTime by remember { mutableStateOf(initialItem?.startTime ?: "09:00") }
    var category by remember { mutableStateOf(initialItem?.category ?: "Focus") }
    var type by remember { mutableStateOf(initialItem?.type ?: AgendaType.TASK.name) }
    var timeBlock by remember { mutableStateOf(initialItem?.timeBlock ?: defaultTimeBlock.name) }
    var priority by remember { mutableStateOf(initialItem?.priority ?: PriorityLevel.MEDIUM.name) }
    var recurrence by remember { mutableStateOf(initialItem?.recurrence ?: RecurrenceType.NONE.name) }
    var projectId by remember { mutableStateOf(initialItem?.projectId) }
    var titleError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialItem == null) strings.createAgendaItem else strings.editAgendaItem) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        titleError = false
                    },
                    label = { Text(strings.titleLabel) },
                    isError = titleError,
                    supportingText = if (titleError) ({ Text(strings.requiredFieldError) }) else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        AgendaType.TASK.name to strings.typeTask,
                        AgendaType.APPOINTMENT.name to strings.typeAppointment,
                        AgendaType.REMINDER.name to strings.typeReminder
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = type == key,
                            onClick = { type = key },
                            label = { Text(label) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dateIso,
                        onValueChange = { dateIso = it },
                        label = { Text(strings.dateLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text(strings.timeLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(strings.timeBlockLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        TimeBlock.MORNING.name to strings.morningBlock,
                        TimeBlock.AFTERNOON.name to strings.afternoonBlock,
                        TimeBlock.EVENING.name to strings.eveningBlock
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = timeBlock == key,
                            onClick = { timeBlock = key },
                            label = { Text(label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text(strings.categoryLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(strings.priorityLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        PriorityLevel.HIGH.name to strings.priorityHigh,
                        PriorityLevel.MEDIUM.name to strings.priorityMedium,
                        PriorityLevel.LOW.name to strings.priorityLow
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = priority == key,
                            onClick = { priority = key },
                            label = { Text(label) }
                        )
                    }
                }
                Text(strings.recurrenceLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        RecurrenceType.NONE.name to strings.recurrenceNone,
                        RecurrenceType.DAILY.name to strings.recurrenceDaily,
                        RecurrenceType.WEEKLY.name to strings.recurrenceWeekly
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = recurrence == key,
                            onClick = { recurrence = key },
                            label = { Text(label) }
                        )
                    }
                }
                if (projects.isNotEmpty()) {
                    Text(strings.projectsTitle, style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = projectId == null,
                            onClick = { projectId = null },
                            label = { Text(strings.recurrenceNone) }
                        )
                        projects.forEach { proj ->
                            FilterChip(
                                selected = projectId == proj.id,
                                onClick = { projectId = proj.id },
                                label = { Text(proj.title) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.notesLabel) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.trim().isEmpty()) {
                    titleError = true
                } else {
                    onSave(
                        (initialItem ?: AgendaItemEntity(title = title.trim(), dateIso = defaultDateIso)).copy(
                            title = title.trim(),
                            notes = notes.trim(),
                            type = type,
                            dateIso = dateIso.trim().ifEmpty { defaultDateIso },
                            timeBlock = timeBlock,
                            startTime = startTime.trim(),
                            category = category.trim().ifEmpty { "Focus" },
                            priority = priority,
                            recurrence = recurrence,
                            projectId = projectId
                        )
                    )
                }
            }) {
                Text(strings.save)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(strings.delete)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(strings.cancel)
                }
            }
        }
    )
}
