package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AgendaItemEntity
import com.example.data.CardOfDayMode
import com.example.data.DateUtils
import com.example.data.PriorityLevel
import com.example.data.TimeBlock
import com.example.ui.MainUiState
import com.example.ui.ProjectProgress
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.BadgePill
import com.example.ui.components.LifeCard
import com.example.ui.components.OfflineStatusPill
import com.example.ui.components.formatCurrency
import com.example.ui.components.userInitials
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.SageContainer
import com.example.ui.theme.SageSuccess
import com.example.ui.theme.SlateInfo

@Composable
fun TodayScreen(
    state: MainUiState,
    onQuickCapture: (String) -> Unit,
    onSelectCardMode: (CardOfDayMode) -> Unit,
    onToggleTask: (AgendaItemEntity) -> Unit,
    onAddTask: (AgendaItemEntity) -> Unit,
    onUpdateTask: (AgendaItemEntity) -> Unit,
    onDeleteTask: (AgendaItemEntity) -> Unit,
    onOpenNotes: (String?) -> Unit,
    onOpenAgenda: () -> Unit,
    onOpenProjects: () -> Unit,
    onOpenProjectDetail: (Long) -> Unit,
    onOpenFinance: () -> Unit,
    onOpenHabits: () -> Unit,
    onOpenHealth: () -> Unit,
    onOpenProgrammes: () -> Unit,
    onOpenPrayer: () -> Unit,
    onOpenProfile: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    var captureText by remember { mutableStateOf("") }
    var captureError by remember { mutableStateOf(false) }
    var showTaskDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<AgendaItemEntity?>(null) }
    var defaultBlockForNew by remember { mutableStateOf(TimeBlock.MORNING) }

    val greeting = when (DateUtils.greetingHourBucket()) {
        0 -> strings.greetingMorning
        1 -> strings.greetingAfternoon
        else -> strings.greetingEvening
    }
    val todayItems = state.todayAgendaItems
    val doneCount = state.todayDoneCount
    val totalCount = state.todayTotalCount
    val progressFloat = if (totalCount == 0) 0f else doneCount.toFloat() / totalCount.toFloat()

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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: Date, Greeting, Avatar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = DateUtils.formatReadableDate(state.todayIso, language.code),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$greeting, ${state.prefs.userName}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Surface(
                        onClick = onOpenProfile,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("today_avatar_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = userInitials(state.prefs.userName),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Quiet Offline Pill + XP Badge
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OfflineStatusPill()
                    BadgePill(
                        text = "${state.prefs.xpTotal} XP · ${strings.levelLabel(state.userLevel)}",
                        containerColor = AmberContainer,
                        contentColor = AmberAccent
                    )
                }
            }

            // Progress Indicator Card ("1 of 6")
            item {
                LifeCard(modifier = Modifier.testTag("today_progress_card")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = strings.navToday,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = strings.tasksProgressFormat(doneCount, totalCount),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.testTag("today_progress_text")
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${(progressFloat * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    AnimatedProgressBar(progress = progressFloat)
                }
            }

            // Quick Capture Field
            item {
                LifeCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = captureText,
                            onValueChange = {
                                captureText = it
                                if (captureError) captureError = false
                            },
                            placeholder = {
                                Text(
                                    text = strings.quickCapturePlaceholder,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            singleLine = true,
                            isError = captureError,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (captureText.trim().isEmpty()) {
                                        captureError = true
                                    } else {
                                        onQuickCapture(captureText.trim())
                                        captureText = ""
                                    }
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_capture_input")
                        )
                        Button(
                            onClick = {
                                if (captureText.trim().isEmpty()) {
                                    captureError = true
                                } else {
                                    onQuickCapture(captureText.trim())
                                    captureText = ""
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("quick_capture_button")
                        ) {
                            Text(strings.captureButton, maxLines = 1)
                        }
                    }
                    if (captureError) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.quickCaptureEmptyError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // Configurable Card of the Day
            item {
                CardOfTheDaySection(
                    mode = state.prefs.cardOfDayMode,
                    projectSummaries = state.projectSummaries,
                    onSelectMode = onSelectCardMode,
                    onOpenProject = onOpenProjectDetail,
                    onOpenAllProjects = onOpenProjects
                )
            }

            // Workspace Shortcuts Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.shortcutsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    val shortcuts = buildList {
                        add(ShortcutSpec(strings.shortcutNotes, "${state.notes.size}", Icons.Rounded.EditNote, SlateInfo) { onOpenNotes(null) })
                        add(ShortcutSpec(strings.shortcutProjects, "${state.projects.size}", Icons.Rounded.FolderCopy, MaterialTheme.colorScheme.primary, onOpenProjects))
                        add(ShortcutSpec(strings.shortcutAgenda, "$totalCount", Icons.Rounded.CalendarMonth, SageSuccess, onOpenAgenda))
                        if (state.prefs.moduleFinanceEnabled) {
                            add(ShortcutSpec(strings.shortcutExpenses, formatCurrency(state.todayExpensesTotal), Icons.Rounded.AccountBalanceWallet, AmberAccent, onOpenFinance))
                        }
                        add(ShortcutSpec(strings.shortcutHabits, "${state.habits.size}", Icons.Rounded.Loop, MaterialTheme.colorScheme.primary, onOpenHabits))
                        add(ShortcutSpec(strings.shortcutProgrammes, "${state.learningSessions.count { it.isCompleted }}/${state.learningSessions.size}", Icons.Rounded.Route, SlateInfo, onOpenProgrammes))
                        if (state.prefs.moduleHealthEnabled) {
                            add(ShortcutSpec(strings.shortcutHealth, "${state.healthLogs.size}", Icons.Rounded.Favorite, CoralAlert, onOpenHealth))
                        }
                        if (state.prefs.modulePrayerEnabled) {
                            add(ShortcutSpec(strings.shortcutPrayer, strings.prayerDemoBadge, Icons.Rounded.SelfImprovement, SageSuccess, onOpenPrayer))
                        }
                    }

                    val rows = shortcuts.chunked(2)
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { sc ->
                                Surface(
                                    onClick = sc.onClick,
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("shortcut_${sc.title.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(sc.tint.copy(alpha = 0.12f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = sc.icon,
                                                contentDescription = sc.title,
                                                tint = sc.tint,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = sc.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = sc.subtitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Task Groups: Morning, Afternoon, Evening
            listOf(
                Triple(TimeBlock.MORNING, strings.morningBlock, Icons.Rounded.WbTwilight),
                Triple(TimeBlock.AFTERNOON, strings.afternoonBlock, Icons.Rounded.WbSunny),
                Triple(TimeBlock.EVENING, strings.eveningBlock, Icons.Rounded.NightsStay)
            ).forEach { (block, label, icon) ->
                val blockItems = todayItems.filter { it.timeBlock == block.name }
                item(key = "block_${block.name}") {
                    LifeCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${blockItems.count { it.isDone }}/${blockItems.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(
                                onClick = {
                                    defaultBlockForNew = block
                                    editingTask = null
                                    showTaskDialog = true
                                },
                                modifier = Modifier.testTag("add_task_${block.name.lowercase()}")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.addTask)
                            }
                        }

                        if (blockItems.isEmpty()) {
                            Text(
                                text = strings.emptyTasksMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            blockItems.forEachIndexed { idx, task ->
                                if (idx > 0) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                                TodayTaskRow(
                                    item = task,
                                    onToggle = { onToggleTask(task) },
                                    onOpen = {
                                        editingTask = task
                                        showTaskDialog = true
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showTaskDialog) {
        AgendaItemEditorDialog(
            initialItem = editingTask,
            defaultDateIso = state.todayIso,
            defaultTimeBlock = defaultBlockForNew,
            projects = state.projects,
            onDismiss = { showTaskDialog = false },
            onSave = { item ->
                if (editingTask == null) onAddTask(item) else onUpdateTask(item)
                showTaskDialog = false
            },
            onDelete = editingTask?.let { toDelete ->
                {
                    onDeleteTask(toDelete)
                    showTaskDialog = false
                }
            }
        )
    }
}

private data class ShortcutSpec(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color,
    val onClick: () -> Unit
)

@Composable
private fun CardOfTheDaySection(
    mode: CardOfDayMode,
    projectSummaries: List<ProjectProgress>,
    onSelectMode: (CardOfDayMode) -> Unit,
    onOpenProject: (Long) -> Unit,
    onOpenAllProjects: () -> Unit
) {
    val strings = LocalAppStrings.current
    var menuExpanded by remember { mutableStateOf(false) }

    val modeTitle = when (mode) {
        CardOfDayMode.DAILY_OVERVIEW -> strings.marketsSampleTitle
        CardOfDayMode.MY_PROJECTS -> strings.cardModeMyProjects
        CardOfDayMode.AFFIRMATION -> strings.cardModeAffirmation
        CardOfDayMode.BRIEFING -> strings.cardModeBriefing
    }

    LifeCard(
        modifier = Modifier.testTag("card_of_day_container"),
        containerColor = if (mode == CardOfDayMode.AFFIRMATION) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.cardOfTheDay,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = modeTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.testTag("card_of_day_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = strings.cardMenuDesc,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    listOf(
                        CardOfDayMode.DAILY_OVERVIEW to strings.cardModeDailyOverview,
                        CardOfDayMode.MY_PROJECTS to strings.cardModeMyProjects,
                        CardOfDayMode.AFFIRMATION to strings.cardModeAffirmation,
                        CardOfDayMode.BRIEFING to strings.cardModeBriefing
                    ).forEach { (option, label) ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = label,
                                    fontWeight = if (option == mode) FontWeight.Bold else FontWeight.Normal,
                                    color = if (option == mode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            },
                            onClick = {
                                onSelectMode(option)
                                menuExpanded = false
                            },
                            modifier = Modifier.testTag("card_option_${option.name.lowercase()}")
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        AnimatedContent(targetState = mode, label = "card_of_day_content") { active ->
            when (active) {
                CardOfDayMode.DAILY_OVERVIEW -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BadgePill(
                            text = strings.sampleDataBadge,
                            containerColor = AmberContainer,
                            contentColor = AmberAccent,
                            icon = Icons.AutoMirrored.Rounded.TrendingUp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SampleMetricTile("IDX-A", "4,218", "+0.6%", Modifier.weight(1f))
                            SampleMetricTile("EUR/MAD", "10.82", "+0.1%", Modifier.weight(1f))
                            SampleMetricTile("FOCUS", "88%", "+4%", Modifier.weight(1f))
                        }
                        Text(
                            text = strings.marketsSampleNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                CardOfDayMode.MY_PROJECTS -> {
                    val shown = projectSummaries.take(2)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (shown.isEmpty()) {
                            Text(
                                text = strings.emptyProjectsMsg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            shown.forEach { summary ->
                                Surface(
                                    onClick = { onOpenProject(summary.project.id) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("dashboard_project_${summary.project.id}")
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = summary.project.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "${summary.percent}%",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        AnimatedProgressBar(progress = summary.percent / 100f)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = strings.tasksCountFormat(summary.doneTasks, summary.totalTasks),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = strings.open,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        TextButton(
                            onClick = onOpenAllProjects,
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(strings.viewAll)
                        }
                    }
                }

                CardOfDayMode.AFFIRMATION -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "“${strings.affirmationText}”",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = strings.affirmationSubtext,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                CardOfDayMode.BRIEFING -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(strings.briefingBullet1, strings.briefingBullet2, strings.briefingBullet3).forEach { bullet ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 7.dp)
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                                Text(
                                    text = bullet,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SampleMetricTile(label: String, value: String, delta: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(delta, style = MaterialTheme.typography.labelSmall, color = SageSuccess)
        }
    }
}

@Composable
fun TodayTaskRow(
    item: AgendaItemEntity,
    onToggle: () -> Unit,
    onOpen: () -> Unit
) {
    val priorityTint = when (item.priority) {
        PriorityLevel.HIGH.name -> CoralAlert
        PriorityLevel.LOW.name -> SageSuccess
        else -> AmberAccent
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onToggle,
            modifier = Modifier.testTag("toggle_task_${item.id}")
        ) {
            Icon(
                imageVector = if (item.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (item.isDone) "Completed" else "Mark complete",
                tint = if (item.isDone) SageSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium,
                color = if (item.isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None,
                fontWeight = if (item.isDone) FontWeight.Normal else FontWeight.Medium
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.startTime.isNotBlank()) {
                    Text(
                        text = item.startTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = item.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = priorityTint
                )
            }
        }
    }
}
