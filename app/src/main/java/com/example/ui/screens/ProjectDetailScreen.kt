package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.data.KanbanStatus
import com.example.data.PriorityLevel
import com.example.data.ProjectTaskEntity
import com.example.ui.MainUiState
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.BadgePill
import com.example.ui.components.LifeCard
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.SageContainer
import com.example.ui.theme.SageSuccess
import com.example.ui.theme.SlateInfo
import com.example.ui.theme.SlateInfoContainer
import kotlin.math.roundToInt

private enum class ProjectTab { OVERVIEW, KANBAN, SUBPROJECTS }

@Composable
fun ProjectDetailScreen(
    projectId: Long,
    state: MainUiState,
    onMoveTaskStatus: (ProjectTaskEntity, KanbanStatus) -> Unit,
    onSaveTask: (ProjectTaskEntity) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onAddSubproject: (Long, String, String) -> Unit,
    onDeleteProject: (Long) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    BackHandler { onBack() }
    val strings = LocalAppStrings.current
    val summary = state.projectSummaries.firstOrNull { it.project.id == projectId }
    var activeTab by remember { mutableStateOf(ProjectTab.KANBAN) }
    var showAddTask by remember { mutableStateOf(false) }
    var showAddSub by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (summary == null) {
        Column(modifier = Modifier.fillMaxSize().padding(contentPadding)) {
            SubScreenTopBar(title = strings.projectsTitle, onBack = onBack)
        }
        return
    }

    val project = summary.project
    val tasks = state.projectTasks.filter { it.projectId == projectId }
    val columnBounds = remember { mutableStateMapOf<KanbanStatus, Pair<Float, Float>>() }
    var dragHoverColumn by remember { mutableStateOf<KanbanStatus?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxSize()
        ) {
            SubScreenTopBar(
                title = project.title,
                onBack = onBack,
                trailing = {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = strings.delete,
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Summary Card
                LifeCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.completionLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = strings.tasksCountFormat(summary.doneTasks, summary.totalTasks),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "${summary.percent}%",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("project_detail_percent")
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    AnimatedProgressBar(progress = summary.percent / 100f)
                }

                // Tabs
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        ProjectTab.OVERVIEW to strings.tabOverview,
                        ProjectTab.KANBAN to strings.tabKanban,
                        ProjectTab.SUBPROJECTS to strings.tabSubprojects
                    ).forEachIndexed { idx, (tab, label) ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(idx, 3),
                            onClick = { activeTab = tab },
                            selected = activeTab == tab,
                            label = { Text(label) },
                            modifier = Modifier.testTag("project_tab_${tab.name.lowercase()}")
                        )
                    }
                }

                when (activeTab) {
                    ProjectTab.OVERVIEW -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            if (project.description.isNotBlank()) {
                                item {
                                    LifeCard {
                                        Text(
                                            text = strings.projectDescLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = project.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (project.dueDateIso.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            BadgePill(text = "${strings.dueDateLabel.substringBefore(" (")}: ${project.dueDateIso}")
                                        }
                                    }
                                }
                            }
                            item {
                                LifeCard {
                                    Text(
                                        text = strings.phasesAndMilestones,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    val phases = project.phasesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                                    phases.forEachIndexed { i, phase ->
                                        val isCompleted = ((i + 1) * 100 / phases.size.coerceAtLeast(1)) <= summary.percent
                                        Row(
                                            modifier = Modifier.padding(vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = if (isCompleted) SageSuccess else MaterialTheme.colorScheme.outline,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = phase,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isCompleted) FontWeight.SemiBold else FontWeight.Normal,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    KanbanCountTile(strings.statusTodo, tasks.count { it.status == KanbanStatus.TODO.name }, SlateInfo, Modifier.weight(1f))
                                    KanbanCountTile(strings.statusInProgress, tasks.count { it.status == KanbanStatus.IN_PROGRESS.name }, AmberAccent, Modifier.weight(1f))
                                    KanbanCountTile(strings.statusBlocked, tasks.count { it.status == KanbanStatus.BLOCKED.name }, CoralAlert, Modifier.weight(1f))
                                    KanbanCountTile(strings.statusDone, tasks.count { it.status == KanbanStatus.DONE.name }, SageSuccess, Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    ProjectTab.KANBAN -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.dragHint,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { showAddTask = true },
                                modifier = Modifier.testTag("kanban_add_task_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.addProjectTask)
                            }
                        }

                        val columns = listOf(
                            Triple(KanbanStatus.TODO, strings.statusTodo, SlateInfoContainer to SlateInfo),
                            Triple(KanbanStatus.IN_PROGRESS, strings.statusInProgress, AmberContainer to AmberAccent),
                            Triple(KanbanStatus.BLOCKED, strings.statusBlocked, CoralContainer to CoralAlert),
                            Triple(KanbanStatus.DONE, strings.statusDone, SageContainer to SageSuccess)
                        )

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState())
                                .padding(bottom = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            columns.forEach { (status, title, colors) ->
                                val colTasks = tasks.filter { it.status == status.name }
                                val isHover = dragHoverColumn == status
                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    color = if (isHover) colors.first.copy(alpha = 0.8f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    border = BorderStroke(
                                        if (isHover) 2.dp else 1.dp,
                                        if (isHover) colors.second else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .width(268.dp)
                                        .onGloballyPositioned { coords ->
                                            val x = coords.positionInRoot().x
                                            columnBounds[status] = x to (x + coords.size.width)
                                        }
                                        .testTag("kanban_col_${status.name.lowercase()}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            BadgePill(
                                                text = title,
                                                containerColor = colors.first,
                                                contentColor = colors.second
                                            )
                                            Text(
                                                text = "${colTasks.size}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        LazyColumn(
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            items(colTasks, key = { it.id }) { task ->
                                                KanbanTaskCard(
                                                    task = task,
                                                    allStatuses = columns.map { it.first to it.second },
                                                    onMoveStatus = { target -> onMoveTaskStatus(task, target) },
                                                    onDelete = { onDeleteTask(task.id) },
                                                    onDragHover = { rootX ->
                                                        dragHoverColumn = columnBounds.entries
                                                            .firstOrNull { rootX in it.value.first..it.value.second }?.key
                                                    },
                                                    onDragEnd = {
                                                        val target = dragHoverColumn
                                                        if (target != null && target.name != task.status) {
                                                            onMoveTaskStatus(task, target)
                                                        }
                                                        dragHoverColumn = null
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    ProjectTab.SUBPROJECTS -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = { showAddSub = true }) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.addSubproject)
                                    }
                                }
                            }
                            items(summary.subprojects, key = { it.id }) { sub ->
                                val subTasks = tasks.filter { it.subprojectId == sub.id }
                                val subDone = subTasks.count { it.status == KanbanStatus.DONE.name }
                                val subPct = if (subTasks.isEmpty()) 0 else (subDone * 100) / subTasks.size
                                LifeCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = sub.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "$subPct%",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    if (sub.milestoneNote.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = sub.milestoneNote,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    AnimatedProgressBar(progress = subPct / 100f)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    subTasks.forEach { st ->
                                        Row(
                                            modifier = Modifier.padding(vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (st.status == KanbanStatus.DONE.name) SageSuccess
                                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                                    )
                                            )
                                            Text(
                                                text = st.title,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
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
    }

    if (showAddTask) {
        var title by remember { mutableStateOf("") }
        var selectedSubId by remember { mutableStateOf<Long?>(summary.subprojects.firstOrNull()?.id) }
        var status by remember { mutableStateOf(KanbanStatus.TODO.name) }
        var error by remember { mutableStateOf(false) }

        @OptIn(ExperimentalLayoutApi::class)
        AlertDialog(
            onDismissRequest = { showAddTask = false },
            title = { Text(strings.addProjectTask) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            error = false
                        },
                        label = { Text(strings.titleLabel) },
                        isError = error,
                        supportingText = if (error) ({ Text(strings.requiredFieldError) }) else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            KanbanStatus.TODO.name to strings.statusTodo,
                            KanbanStatus.IN_PROGRESS.name to strings.statusInProgress,
                            KanbanStatus.BLOCKED.name to strings.statusBlocked,
                            KanbanStatus.DONE.name to strings.statusDone
                        ).forEach { (k, label) ->
                            FilterChip(selected = status == k, onClick = { status = k }, label = { Text(label) })
                        }
                    }
                    if (summary.subprojects.isNotEmpty()) {
                        Text(strings.tabSubprojects, style = MaterialTheme.typography.labelMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            summary.subprojects.forEach { sub ->
                                FilterChip(
                                    selected = selectedSubId == sub.id,
                                    onClick = { selectedSubId = sub.id },
                                    label = { Text(sub.title) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.trim().isEmpty()) {
                        error = true
                    } else {
                        onSaveTask(
                            ProjectTaskEntity(
                                projectId = projectId,
                                subprojectId = selectedSubId,
                                title = title.trim(),
                                status = status,
                                priority = PriorityLevel.MEDIUM.name
                            )
                        )
                        showAddTask = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showAddTask = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showAddSub) {
        var title by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var error by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showAddSub = false },
            title = { Text(strings.addSubproject) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            error = false
                        },
                        label = { Text(strings.subprojectTitleLabel) },
                        isError = error,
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
                    if (title.trim().isEmpty()) error = true
                    else {
                        onAddSubproject(projectId, title, note)
                        showAddSub = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showAddSub = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(strings.delete) },
            text = { Text(project.title) },
            confirmButton = {
                Button(onClick = {
                    showDeleteConfirm = false
                    onDeleteProject(projectId)
                }) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text(strings.cancel) }
            }
        )
    }
}

@Composable
private fun KanbanTaskCard(
    task: ProjectTaskEntity,
    allStatuses: List<Pair<KanbanStatus, String>>,
    onMoveStatus: (KanbanStatus) -> Unit,
    onDelete: () -> Unit,
    onDragHover: (Float) -> Unit,
    onDragEnd: () -> Unit
) {
    val strings = LocalAppStrings.current
    var menuOpen by remember { mutableStateOf(false) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var cardRootX by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isDragging) 1.5.dp else 1.dp,
            color = if (isDragging) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        ),
        shadowElevation = if (isDragging) 8.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(if (isDragging) 10f else 0f)
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .graphicsLayer {
                scaleX = if (isDragging) 1.03f else 1f
                scaleY = if (isDragging) 1.03f else 1f
            }
            .onGloballyPositioned { coords ->
                cardRootX = coords.positionInRoot().x + coords.size.width / 2f
            }
            .pointerInput(task.id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { isDragging = true },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        offsetX += dragAmount.x
                        offsetY += dragAmount.y
                        onDragHover(cardRootX)
                    },
                    onDragEnd = {
                        isDragging = false
                        offsetX = 0f
                        offsetY = 0f
                        onDragEnd()
                    },
                    onDragCancel = {
                        isDragging = false
                        offsetX = 0f
                        offsetY = 0f
                        onDragEnd()
                    }
                )
            }
            .testTag("kanban_task_${task.id}")
    ) {
        Row(
            modifier = Modifier.padding(start = 8.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.DragIndicator,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (task.dueDateIso.isNotBlank()) {
                    Text(
                        text = task.dueDateIso,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Box {
                IconButton(
                    onClick = { menuOpen = true },
                    modifier = Modifier.testTag("kanban_task_menu_${task.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = strings.moveStatus,
                        modifier = Modifier.size(18.dp)
                    )
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    allStatuses.forEach { (status, label) ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = label,
                                    fontWeight = if (status.name == task.status) FontWeight.Bold else FontWeight.Normal,
                                    color = if (status.name == task.status) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            },
                            onClick = {
                                menuOpen = false
                                onMoveStatus(status)
                            },
                            modifier = Modifier.testTag("move_task_${task.id}_to_${status.name.lowercase()}")
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(strings.delete, color = MaterialTheme.colorScheme.error) },
                        onClick = {
                            menuOpen = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun KanbanCountTile(label: String, count: Int, tint: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = tint.copy(alpha = 0.1f)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("$count", style = MaterialTheme.typography.titleMedium, color = tint, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}
