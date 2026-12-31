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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import com.example.data.PrayerEntryEntity
import com.example.ui.MainUiState
import com.example.ui.components.BadgePill
import com.example.ui.components.LifeCard
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.SageContainer
import com.example.ui.theme.SageSuccess

@Composable
fun PrayerScreen(
    state: MainUiState,
    onEnableModule: () -> Unit,
    onUpdateCity: (String) -> Unit,
    onUpdateEntry: (PrayerEntryEntity) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    BackHandler { onBack() }
    val strings = LocalAppStrings.current
    var editingEntry by remember { mutableStateOf<PrayerEntryEntity?>(null) }
    var cityDraft by remember(state.prefs.prayerCity) { mutableStateOf(state.prefs.prayerCity) }

    Box(
        modifier = Modifier.fillMaxSize().padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
            SubScreenTopBar(title = strings.prayerTitle, onBack = onBack)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!state.prefs.modulePrayerEnabled) {
                    item {
                        LifeCard {
                            Icon(Icons.Rounded.SelfImprovement, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(strings.prayerDisabledTitle, style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = strings.prayerDisabledDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(onClick = onEnableModule, modifier = Modifier.fillMaxWidth()) {
                                Text(strings.enablePrayerModule)
                            }
                        }
                    }
                } else {
                    item {
                        LifeCard(containerColor = AmberContainer.copy(alpha = 0.55f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                BadgePill(
                                    text = strings.prayerDemoBadge,
                                    containerColor = AmberContainer,
                                    contentColor = AmberAccent
                                )
                                BadgePill(
                                    text = strings.healthPrivateBadge,
                                    containerColor = SageContainer,
                                    contentColor = SageSuccess,
                                    icon = Icons.Rounded.Lock
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(strings.prayerDemoDisclaimer, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    item {
                        LifeCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = cityDraft,
                                    onValueChange = { cityDraft = it },
                                    label = { Text(strings.cityLabel) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(onClick = { onUpdateCity(cityDraft) }) {
                                    Text(strings.save)
                                }
                            }
                        }
                    }

                    val prayers = state.prayerEntries.filter { !it.isAdhkar }
                    val adhkar = state.prayerEntries.filter { it.isAdhkar }

                    items(prayers, key = { it.id }) { entry ->
                        LifeCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.label, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${entry.demoTime} · ${strings.prayerDemoBadge}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = entry.demoTime,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { editingEntry = entry }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = strings.editSchedule)
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = strings.adhkarSectionTitle,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }

                    items(adhkar, key = { it.id }) { entry ->
                        LifeCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { onUpdateEntry(entry.copy(isCompleted = !entry.isCompleted)) }) {
                                    Icon(
                                        imageVector = if (entry.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = strings.done,
                                        tint = if (entry.isCompleted) SageSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.label, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = entry.demoTime,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { editingEntry = entry }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = strings.editSchedule)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingEntry?.let { target ->
        var time by remember(target.id) { mutableStateOf(target.demoTime) }
        AlertDialog(
            onDismissRequest = { editingEntry = null },
            title = { Text("${strings.editSchedule} — ${target.label}") },
            text = {
                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text(strings.timeLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateEntry(target.copy(demoTime = time.trim().ifEmpty { target.demoTime }))
                    editingEntry = null
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { editingEntry = null }) { Text(strings.cancel) } }
        )
    }
}
