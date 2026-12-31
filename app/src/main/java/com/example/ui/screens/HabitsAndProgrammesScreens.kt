package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.unit.dp
import com.example.data.HabitEntity
import com.example.data.LearningSessionEntity
import com.example.ui.MainUiState
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.BadgePill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LifeCard
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.SageSuccess

@Composable
fun HabitsScreen(
    state: MainUiState,
    onToggleHabit: (HabitEntity) -> Unit,
    onSaveHabit: (HabitEntity) -> Unit,
    onDeleteHabit: (Long) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    BackHandler { onBack() }
    val strings = LocalAppStrings.current
    var showAdd by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize().padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
            SubScreenTopBar(title = strings.habitsTitle, onBack = onBack)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // XP Rules Card (zero-guilt!)
                item {
                    LifeCard(containerColor = AmberContainer.copy(alpha = 0.55f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.xpRulesTitle, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${state.prefs.xpTotal} XP · ${strings.levelLabel(state.userLevel)}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = AmberAccent
                                )
                            }
                            Icon(Icons.Rounded.Stars, contentDescription = null, tint = AmberAccent)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(strings.xpRulesDesc, style = MaterialTheme.typography.bodySmall)
                    }
                }

                // Neutral Daily & Weekly Reviews
                item {
                    LifeCard {
                        Text(strings.dailyReviewTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.tasksProgressFormat(state.todayDoneCount, state.todayTotalCount) + " · " + strings.reviewNeutralMsg,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(strings.weeklyReviewTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        val completedSessions = state.learningSessions.count { it.isCompleted }
                        Text(
                            text = "${strings.sessionsCompletedFormat(completedSessions, state.learningSessions.size)} · ${state.notes.size} ${strings.shortcutNotes.lowercase()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (state.habits.isEmpty()) {
                    item {
                        EmptyStateCard(
                            message = strings.emptyHabitsMsg,
                            actionLabel = strings.addHabit,
                            onAction = { showAdd = true },
                            icon = Icons.Rounded.Loop
                        )
                    }
                } else {
                    items(state.habits, key = { it.id }) { habit ->
                        val doneToday = habit.lastCompletedDate == state.todayIso
                        LifeCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { onToggleHabit(habit) }) {
                                    Icon(
                                        imageVector = if (doneToday) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = strings.done,
                                        tint = if (doneToday) SageSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(habit.title, style = MaterialTheme.typography.titleSmall)
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = habit.frequency + if (habit.reminderTime.isNotBlank()) " · ${habit.reminderTime}" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        BadgePill(
                                            text = strings.streakFormat(habit.streakDays),
                                            containerColor = AmberContainer,
                                            contentColor = AmberAccent,
                                            icon = Icons.Rounded.LocalFireDepartment
                                        )
                                    }
                                }
                                IconButton(onClick = { onDeleteHabit(habit.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.delete)
                                }
                            }
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { showAdd = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = strings.addHabit)
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var freq by remember { mutableStateOf("Daily") }
        var reminder by remember { mutableStateOf("08:30") }
        var err by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text(strings.addHabit) },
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
                        value = freq,
                        onValueChange = { freq = it },
                        label = { Text(strings.frequencyLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reminder,
                        onValueChange = { reminder = it },
                        label = { Text(strings.reminderLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.trim().isEmpty()) err = true
                    else {
                        onSaveHabit(HabitEntity(title = title.trim(), frequency = freq.trim().ifEmpty { "Daily" }, reminderTime = reminder.trim()))
                        showAdd = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(strings.cancel) } }
        )
    }
}

@Composable
fun ProgrammesScreen(
    state: MainUiState,
    onToggleSession: (LearningSessionEntity) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    BackHandler { onBack() }
    val strings = LocalAppStrings.current
    val grouped = state.learningSessions.groupBy { it.pathTitle }

    Box(
        modifier = Modifier.fillMaxSize().padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
            SubScreenTopBar(title = strings.programmesTitle, onBack = onBack)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(grouped.entries.toList(), key = { it.key }) { (pathTitle, sessions) ->
                    val done = sessions.count { it.isCompleted }
                    val pct = if (sessions.isEmpty()) 0f else done.toFloat() / sessions.size
                    LifeCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(pathTitle, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Text("${(pct * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        AnimatedProgressBar(progress = pct)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.sessionsCompletedFormat(done, sessions.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        sessions.forEach { session ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { onToggleSession(session) }) {
                                    Icon(
                                        imageVector = if (session.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = strings.done,
                                        tint = if (session.isCompleted) SageSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = session.sessionTitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (session.isCompleted) FontWeight.Normal else FontWeight.Medium
                                    )
                                    Text(
                                        text = "${session.durationMinutes} min",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
