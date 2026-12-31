package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.AgendaItemEntity
import com.example.data.AgendaType
import com.example.data.DateUtils
import com.example.data.TimeBlock
import com.example.ui.MainUiState
import com.example.ui.components.BadgePill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LifeCard
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.SageSuccess
import com.example.ui.theme.SlateInfo
import com.example.ui.theme.SlateInfoContainer

private enum class AgendaViewMode { DAY, WEEK, MONTH }

@Composable
fun AgendaScreen(
    state: MainUiState,
    onToggleItem: (AgendaItemEntity) -> Unit,
    onSaveItem: (AgendaItemEntity) -> Unit,
    onDeleteItem: (AgendaItemEntity) -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    var viewMode by remember { mutableStateOf(AgendaViewMode.DAY) }
    var selectedDate by remember { mutableStateOf(state.todayIso) }
    var showEditor by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<AgendaItemEntity?>(null) }

    val weekDates = remember(selectedDate) { DateUtils.weekDatesIso(selectedDate) }
    val monthDates = remember { DateUtils.currentMonthGridIso() }

    val displayedItems = when (viewMode) {
        AgendaViewMode.DAY -> state.agendaItems.filter { it.dateIso == selectedDate }
        AgendaViewMode.WEEK -> state.agendaItems.filter { it.dateIso in weekDates }
        AgendaViewMode.MONTH -> state.agendaItems.filter { it.dateIso == selectedDate }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = strings.agendaTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = DateUtils.monthYearLabel(language.code),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        AgendaViewMode.DAY to strings.viewDay,
                        AgendaViewMode.WEEK to strings.viewWeek,
                        AgendaViewMode.MONTH to strings.viewMonth
                    ).forEachIndexed { idx, (mode, label) ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(idx, 3),
                            onClick = { viewMode = mode },
                            selected = viewMode == mode,
                            label = { Text(label) },
                            modifier = Modifier.testTag("agenda_mode_${mode.name.lowercase()}")
                        )
                    }
                }
            }

            if (viewMode == AgendaViewMode.WEEK || viewMode == AgendaViewMode.DAY) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        weekDates.forEach { dateIso ->
                            val isSelected = dateIso == selectedDate
                            val hasEvents = state.agendaItems.any { it.dateIso == dateIso }
                            Surface(
                                onClick = { selectedDate = dateIso },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = DateUtils.formatShortDay(dateIso, language.code),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = DateUtils.dayNumber(dateIso),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    !hasEvents -> MaterialTheme.colorScheme.surface.copy(alpha = 0f)
                                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                                    else -> MaterialTheme.colorScheme.primary
                                                }
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (viewMode == AgendaViewMode.MONTH) {
                item {
                    LifeCard {
                        val weeks = monthDates.chunked(7)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            weeks.forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    row.forEach { dateIso ->
                                        val isSelected = dateIso == selectedDate
                                        val hasEvents = state.agendaItems.any { it.dateIso == dateIso }
                                        Surface(
                                            onClick = { selectedDate = dateIso },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = DateUtils.dayNumber(dateIso),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                    else MaterialTheme.colorScheme.onSurface,
                                                    fontWeight = if (dateIso == state.todayIso) FontWeight.Bold else FontWeight.Normal
                                                )
                                                if (hasEvents) {
                                                    Box(
                                                        modifier = Modifier
                                                            .padding(top = 2.dp)
                                                            .size(4.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                                else MaterialTheme.colorScheme.primary
                                                            )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    repeat(7 - row.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (displayedItems.isEmpty()) {
                item {
                    EmptyStateCard(
                        message = strings.emptyAgendaMsg,
                        actionLabel = strings.createAgendaItem,
                        onAction = {
                            editingItem = null
                            showEditor = true
                        },
                        icon = Icons.Rounded.CalendarMonth
                    )
                }
            } else {
                items(displayedItems, key = { it.id }) { item ->
                    val typeColor = when (item.type) {
                        AgendaType.APPOINTMENT.name -> SlateInfo
                        AgendaType.REMINDER.name -> AmberAccent
                        else -> MaterialTheme.colorScheme.primary
                    }
                    val typeBg = when (item.type) {
                        AgendaType.APPOINTMENT.name -> SlateInfoContainer
                        AgendaType.REMINDER.name -> AmberContainer
                        else -> MaterialTheme.colorScheme.primaryContainer
                    }
                    val typeLabel = when (item.type) {
                        AgendaType.APPOINTMENT.name -> strings.typeAppointment
                        AgendaType.REMINDER.name -> strings.typeReminder
                        else -> strings.typeTask
                    }
                    val typeIcon = when (item.type) {
                        AgendaType.APPOINTMENT.name -> Icons.Rounded.Event
                        AgendaType.REMINDER.name -> Icons.Rounded.NotificationsActive
                        else -> null
                    }
                    LifeCard(onClick = {
                        editingItem = item
                        showEditor = true
                    }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onToggleItem(item) }) {
                                Icon(
                                    imageVector = if (item.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = strings.done,
                                    tint = if (item.isDone) SageSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    BadgePill(text = typeLabel, containerColor = typeBg, contentColor = typeColor, icon = typeIcon)
                                    Text(
                                        text = "${DateUtils.formatShortDay(item.dateIso, language.code)} ${DateUtils.dayNumber(item.dateIso)}" +
                                            if (item.startTime.isNotBlank()) " · ${item.startTime}" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (item.notes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.notes,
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

        FloatingActionButton(
            onClick = {
                editingItem = null
                showEditor = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("agenda_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = strings.createAgendaItem)
        }
    }

    if (showEditor) {
        AgendaItemEditorDialog(
            initialItem = editingItem,
            defaultDateIso = selectedDate,
            defaultTimeBlock = TimeBlock.MORNING,
            projects = state.projects,
            onDismiss = { showEditor = false },
            onSave = {
                onSaveItem(it)
                showEditor = false
            },
            onDelete = editingItem?.let { target ->
                {
                    onDeleteItem(target)
                    showEditor = false
                }
            }
        )
    }
}
