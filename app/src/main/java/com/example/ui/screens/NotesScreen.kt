package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.NoteEntity
import com.example.data.VaultStatus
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
import com.example.ui.theme.SlateInfo
import com.example.ui.theme.SlateInfoContainer

private enum class NotesTab { ALL, INBOX, VAULT }

@Composable
fun NotesScreen(
    state: MainUiState,
    initialGroup: String? = null,
    onSaveNote: (NoteEntity) -> Unit,
    onTogglePin: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    BackHandler { onBack() }
    val strings = LocalAppStrings.current
    var activeTab by remember { mutableStateOf(NotesTab.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf(initialGroup ?: "ALL") }
    var selectedSubgroup by remember { mutableStateOf("ALL") }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    val standardGroups = listOf("Inbox", "Business", "Personal", "Ideas")
    val availableGroups = (standardGroups + state.notes.map { it.groupName }).distinct()

    val baseFiltered = state.notes.filter { note ->
        val matchesTab = when (activeTab) {
            NotesTab.ALL -> true
            NotesTab.INBOX -> note.groupName.equals("Inbox", ignoreCase = true)
            NotesTab.VAULT -> true
        }
        val matchesGroup = selectedGroup == "ALL" || note.groupName.equals(selectedGroup, ignoreCase = true)
        val matchesSub = selectedSubgroup == "ALL" || note.subgroupName.equals(selectedSubgroup, ignoreCase = true)
        val q = searchQuery.trim().lowercase()
        val matchesSearch = q.isEmpty() ||
            note.title.lowercase().contains(q) ||
            note.body.lowercase().contains(q) ||
            note.tagsCsv.lowercase().contains(q) ||
            note.subgroupName.lowercase().contains(q)
        matchesTab && matchesGroup && matchesSub && matchesSearch
    }

    val subgroupsForGroup = remember(state.notes, selectedGroup) {
        if (selectedGroup == "ALL") emptyList()
        else state.notes
            .filter { it.groupName.equals(selectedGroup, ignoreCase = true) }
            .map { it.subgroupName }
            .filter { it.isNotBlank() }
            .distinct()
    }

    val pinned = baseFiltered.filter { it.isPinned }
    val unpinned = baseFiltered.filter { !it.isPinned }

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
            SubScreenTopBar(title = strings.notesTitle, onBack = onBack)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(strings.search) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("notes_search_input")
                    )
                }

                item {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        listOf(
                            NotesTab.ALL to strings.notesTabAll,
                            NotesTab.INBOX to strings.notesTabInbox,
                            NotesTab.VAULT to strings.notesTabVault
                        ).forEachIndexed { idx, (tab, label) ->
                            SegmentedButton(
                                shape = SegmentedButtonDefaults.itemShape(idx, 3),
                                onClick = { activeTab = tab },
                                selected = activeTab == tab,
                                label = { Text(label) },
                                modifier = Modifier.testTag("notes_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                // Group filter chips
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedGroup == "ALL",
                            onClick = {
                                selectedGroup = "ALL"
                                selectedSubgroup = "ALL"
                            },
                            label = { Text(strings.all) },
                            modifier = Modifier.testTag("notes_group_all")
                        )
                        availableGroups.forEach { group ->
                            val localizedGroup = when (group) {
                                "Inbox" -> strings.groupInbox
                                "Business" -> strings.groupBusiness
                                "Personal" -> strings.groupPersonal
                                "Ideas" -> strings.groupIdeas
                                else -> group
                            }
                            FilterChip(
                                selected = selectedGroup.equals(group, ignoreCase = true),
                                onClick = {
                                    selectedGroup = group
                                    selectedSubgroup = "ALL"
                                },
                                label = { Text(localizedGroup) },
                                modifier = Modifier.testTag("notes_group_${group.lowercase()}")
                            )
                        }
                    }
                }

                // Subgroups strip (especially helpful for Business group in demo flow!)
                if (subgroupsForGroup.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderOpen,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = strings.subgroupsTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = selectedSubgroup == "ALL",
                                    onClick = { selectedSubgroup = "ALL" },
                                    label = { Text(strings.all) }
                                )
                                subgroupsForGroup.forEach { sub ->
                                    FilterChip(
                                        selected = selectedSubgroup.equals(sub, ignoreCase = true),
                                        onClick = { selectedSubgroup = sub },
                                        label = { Text(sub) }
                                    )
                                }
                            }
                        }
                    }
                }

                if (baseFiltered.isEmpty()) {
                    item {
                        EmptyStateCard(
                            message = strings.emptyNotesMsg,
                            actionLabel = strings.newNote,
                            onAction = {
                                editingNote = null
                                showEditor = true
                            },
                            icon = Icons.Rounded.EditNote
                        )
                    }
                } else {
                    if (pinned.isNotEmpty()) {
                        item {
                            Text(
                                text = strings.pinnedSection,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        items(pinned, key = { "pin_${it.id}" }) { note ->
                            NoteCardItem(
                                note = note,
                                onOpen = {
                                    editingNote = note
                                    showEditor = true
                                },
                                onTogglePin = { onTogglePin(note) }
                            )
                        }
                    }

                    items(unpinned, key = { it.id }) { note ->
                        NoteCardItem(
                            note = note,
                            onOpen = {
                                editingNote = note
                                showEditor = true
                            },
                            onTogglePin = { onTogglePin(note) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingNote = null
                showEditor = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("notes_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = strings.newNote)
        }
    }

    if (showEditor) {
        NoteEditorDialog(
            initialNote = editingNote,
            defaultGroup = if (selectedGroup == "ALL") "Inbox" else selectedGroup,
            onDismiss = { showEditor = false },
            onSave = {
                onSaveNote(it)
                showEditor = false
            },
            onDelete = editingNote?.let { target ->
                {
                    onDeleteNote(target)
                    showEditor = false
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NoteCardItem(
    note: NoteEntity,
    onOpen: () -> Unit,
    onTogglePin: () -> Unit
) {
    val strings = LocalAppStrings.current
    val (vaultLabel, vaultBg, vaultFg) = when (note.vaultStatus) {
        VaultStatus.READY.name -> Triple(strings.vaultStatusReady, SageContainer, SageSuccess)
        VaultStatus.EXPLORING.name -> Triple(strings.vaultStatusExploring, AmberContainer, AmberAccent)
        else -> Triple(strings.vaultStatusCaptured, SlateInfoContainer, SlateInfo)
    }

    LifeCard(onClick = onOpen, modifier = Modifier.testTag("note_card_${note.id}")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${note.groupName} · ${note.subgroupName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onTogglePin) {
                Icon(
                    imageVector = if (note.isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                    contentDescription = if (note.isPinned) strings.unpinNote else strings.pinNote,
                    tint = if (note.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        if (note.body.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = note.body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BadgePill(text = vaultLabel, containerColor = vaultBg, contentColor = vaultFg)
            note.tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach { tag ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "#$tag",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NoteEditorDialog(
    initialNote: NoteEntity?,
    defaultGroup: String,
    onDismiss: () -> Unit,
    onSave: (NoteEntity) -> Unit,
    onDelete: (() -> Unit)?
) {
    val strings = LocalAppStrings.current
    var title by remember { mutableStateOf(initialNote?.title ?: "") }
    var body by remember { mutableStateOf(initialNote?.body ?: "") }
    var group by remember { mutableStateOf(initialNote?.groupName ?: defaultGroup) }
    var subgroup by remember { mutableStateOf(initialNote?.subgroupName ?: "General") }
    var tags by remember { mutableStateOf(initialNote?.tagsCsv ?: "") }
    var vaultStatus by remember { mutableStateOf(initialNote?.vaultStatus ?: VaultStatus.CAPTURED.name) }
    var titleError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialNote == null) strings.newNote else strings.editNote) },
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
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    placeholder = { Text(strings.noteBodyPlaceholder) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Inbox", "Business", "Personal", "Ideas").forEach { g ->
                        FilterChip(
                            selected = group == g,
                            onClick = { group = g },
                            label = { Text(g) }
                        )
                    }
                }
                OutlinedTextField(
                    value = subgroup,
                    onValueChange = { subgroup = it },
                    label = { Text(strings.subgroupLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text(strings.tagsLabel) },
                    placeholder = { Text(strings.tagsPlaceholder) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(strings.notesTabVault, style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        VaultStatus.CAPTURED.name to strings.vaultStatusCaptured,
                        VaultStatus.EXPLORING.name to strings.vaultStatusExploring,
                        VaultStatus.READY.name to strings.vaultStatusReady
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = vaultStatus == key,
                            onClick = { vaultStatus = key },
                            label = { Text(label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.trim().isEmpty()) {
                    titleError = true
                } else {
                    onSave(
                        (initialNote ?: NoteEntity(title = title.trim())).copy(
                            title = title.trim(),
                            body = body.trim(),
                            groupName = group.trim().ifEmpty { "Inbox" },
                            subgroupName = subgroup.trim().ifEmpty { "General" },
                            tagsCsv = tags.trim(),
                            vaultStatus = vaultStatus
                        )
                    )
                }
            }) {
                Text(strings.save)
            }
        },
        dismissButton = {
            Row {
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
