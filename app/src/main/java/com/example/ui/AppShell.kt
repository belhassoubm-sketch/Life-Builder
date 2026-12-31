package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.LifeBuilderLogoMark
import com.example.ui.components.shareExportText
import com.example.ui.screens.AgendaScreen
import com.example.ui.screens.FinanceScreen
import com.example.ui.screens.HabitsScreen
import com.example.ui.screens.HealthScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.PlayScreen
import com.example.ui.screens.PrayerScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgrammesScreen
import com.example.ui.screens.ProjectDetailScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.LocalAppStrings

private data class NavTabSpec(
    val tab: PrimaryTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun LifeBuilderRoot(viewModel: AppViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val routeStack by viewModel.routeStack.collectAsStateWithLifecycle()
    val showWelcomeOverride by viewModel.showWelcomeOverride.collectAsStateWithLifecycle()
    val exportPayload by viewModel.exportPayload.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            val result = snackbarHostState.showSnackbar(
                message = event.message,
                actionLabel = if (event.undoAction != null) strings.undo else null,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                event.undoAction?.invoke()
            }
        }
    }

    LaunchedEffect(exportPayload) {
        exportPayload?.let { (filename, body) ->
            val mime = if (filename.endsWith(".json")) "application/json" else "text/csv"
            shareExportText(context, filename, body, mime)
            snackbarHostState.showSnackbar(strings.exportReadyMsg)
            viewModel.consumeExportPayload()
        }
    }

    val showWelcome = !state.prefs.hasEnteredApp || showWelcomeOverride
    if (showWelcome) {
        WelcomeScreen(
            currentName = state.prefs.userName,
            onTryDemo = { viewModel.enterApp() },
            onSaveProfileAndEnter = { name -> viewModel.enterApp(customName = name) },
            onSelectLanguage = { viewModel.setLanguage(it) }
        )
        return
    }

    val tabs = listOf(
        NavTabSpec(PrimaryTab.TODAY, strings.navToday, Icons.Rounded.Today, Icons.Outlined.Today),
        NavTabSpec(PrimaryTab.AGENDA, strings.navAgenda, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
        NavTabSpec(PrimaryTab.LEARN, strings.navLearn, Icons.Rounded.AutoStories, Icons.Outlined.AutoStories),
        NavTabSpec(PrimaryTab.PLAY, strings.navPlay, Icons.Rounded.Extension, Icons.Outlined.Extension),
        NavTabSpec(PrimaryTab.PROFILE, strings.navProfile, Icons.Rounded.Person, Icons.Outlined.Person)
    )

    val activeRoute = routeStack.lastOrNull() ?: WorkspaceRoute.HomeTab

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        val mainContent: @Composable (androidx.compose.foundation.layout.PaddingValues) -> Unit = { padding ->
            when (activeRoute) {
                is WorkspaceRoute.Notes -> NotesScreen(
                    state = state,
                    initialGroup = activeRoute.initialGroup,
                    onSaveNote = viewModel::saveNote,
                    onTogglePin = viewModel::togglePinNote,
                    onDeleteNote = { viewModel.deleteNote(it, strings.noteDeletedMsg) },
                    onBack = { viewModel.navigateBack() },
                    contentPadding = padding
                )

                WorkspaceRoute.Projects -> ProjectsScreen(
                    state = state,
                    onOpenProject = { id -> viewModel.navigateTo(WorkspaceRoute.ProjectDetail(id)) },
                    onCreateProject = viewModel::createProject,
                    onBack = { viewModel.navigateBack() },
                    contentPadding = padding
                )

                is WorkspaceRoute.ProjectDetail -> ProjectDetailScreen(
                    projectId = activeRoute.projectId,
                    state = state,
                    onMoveTaskStatus = viewModel::moveProjectTaskStatus,
                    onSaveTask = viewModel::saveProjectTask,
                    onDeleteTask = viewModel::deleteProjectTask,
                    onAddSubproject = viewModel::addSubproject,
                    onDeleteProject = viewModel::deleteProject,
                    onBack = { viewModel.navigateBack() },
                    contentPadding = padding
                )

                WorkspaceRoute.Finance -> FinanceScreen(
                    state = state,
                    onAddExpense = { viewModel.addExpense(it, strings.expenseAddedMsg) },
                    onDeleteExpense = viewModel::deleteExpense,
                    onUpdateBudget = { viewModel.setMonthlyBudget(it, strings.budgetSavedMsg) },
                    onBack = { viewModel.navigateBack() },
                    contentPadding = padding
                )

                WorkspaceRoute.Health -> HealthScreen(
                    state = state,
                    onSaveLog = viewModel::saveHealthLog,
                    onDeleteLog = viewModel::deleteHealthLog,
                    onBack = { viewModel.navigateBack() },
                    contentPadding = padding
                )

                WorkspaceRoute.Habits -> HabitsScreen(
                    state = state,
                    onToggleHabit = { viewModel.toggleHabitToday(it, strings.xpEarnedToast) },
                    onSaveHabit = viewModel::saveHabit,
                    onDeleteHabit = viewModel::deleteHabit,
                    onBack = { viewModel.navigateBack() },
                    contentPadding = padding
                )

                WorkspaceRoute.Programmes -> ProgrammesScreen(
                    state = state,
                    onToggleSession = { viewModel.toggleLearningSession(it, strings.xpEarnedToast) },
                    onBack = { viewModel.navigateBack() },
                    contentPadding = padding
                )

                WorkspaceRoute.Prayer -> PrayerScreen(
                    state = state,
                    onEnableModule = { viewModel.setModulePrayerEnabled(true) },
                    onUpdateCity = viewModel::setPrayerCity,
                    onUpdateEntry = viewModel::updatePrayerEntry,
                    onBack = { viewModel.navigateBack() },
                    contentPadding = padding
                )

                WorkspaceRoute.HomeTab -> when (selectedTab) {
                    PrimaryTab.TODAY -> TodayScreen(
                        state = state,
                        onQuickCapture = { text -> viewModel.captureQuickNote(text, strings.noteSavedMessage) },
                        onSelectCardMode = viewModel::setCardOfDayMode,
                        onToggleTask = { viewModel.toggleAgendaItem(it, strings.taskCompletedUndo, strings.xpEarnedToast) },
                        onAddTask = { viewModel.saveAgendaItem(it, strings.taskAddedMsg) },
                        onUpdateTask = { viewModel.saveAgendaItem(it) },
                        onDeleteTask = viewModel::deleteAgendaItem,
                        onOpenNotes = { grp -> viewModel.navigateTo(WorkspaceRoute.Notes(grp)) },
                        onOpenAgenda = { viewModel.selectTab(PrimaryTab.AGENDA) },
                        onOpenProjects = { viewModel.navigateTo(WorkspaceRoute.Projects) },
                        onOpenProjectDetail = { id -> viewModel.navigateTo(WorkspaceRoute.ProjectDetail(id)) },
                        onOpenFinance = { viewModel.navigateTo(WorkspaceRoute.Finance) },
                        onOpenHabits = { viewModel.navigateTo(WorkspaceRoute.Habits) },
                        onOpenHealth = { viewModel.navigateTo(WorkspaceRoute.Health) },
                        onOpenProgrammes = { viewModel.navigateTo(WorkspaceRoute.Programmes) },
                        onOpenPrayer = { viewModel.navigateTo(WorkspaceRoute.Prayer) },
                        onOpenProfile = { viewModel.selectTab(PrimaryTab.PROFILE) },
                        contentPadding = padding
                    )

                    PrimaryTab.AGENDA -> AgendaScreen(
                        state = state,
                        onToggleItem = { viewModel.toggleAgendaItem(it, strings.taskCompletedUndo, strings.xpEarnedToast) },
                        onSaveItem = { viewModel.saveAgendaItem(it) },
                        onDeleteItem = viewModel::deleteAgendaItem,
                        contentPadding = padding
                    )

                    PrimaryTab.LEARN -> LearnScreen(
                        state = state,
                        onAdvanceProgress = viewModel::advanceArticleProgress,
                        contentPadding = padding
                    )

                    PrimaryTab.PLAY -> PlayScreen(
                        state = state,
                        onAwardAnswerXp = viewModel::awardQuizAnswerXp,
                        onFinishQuiz = viewModel::finishQuiz,
                        contentPadding = padding
                    )

                    PrimaryTab.PROFILE -> ProfileScreen(
                        state = state,
                        onSelectLanguage = viewModel::setLanguage,
                        onSelectTheme = viewModel::setThemeMode,
                        onUpdateUserName = viewModel::setUserName,
                        onUpdateTimeZone = viewModel::setTimeZone,
                        onToggleNotifications = viewModel::setNotificationsEnabled,
                        onToggleFinance = viewModel::setModuleFinanceEnabled,
                        onToggleHealth = viewModel::setModuleHealthEnabled,
                        onTogglePrayer = viewModel::setModulePrayerEnabled,
                        onExportJson = viewModel::prepareJsonExport,
                        onExportCsv = viewModel::prepareCsvExport,
                        onResetDemo = { viewModel.resetDemoData(strings.dataResetDone) },
                        onDeleteAll = { viewModel.deleteAllData(strings.dataDeletedDone) },
                        onOpenWelcome = viewModel::openWelcomeShowcase,
                        onOpenPrayer = { viewModel.navigateTo(WorkspaceRoute.Prayer) },
                        contentPadding = padding
                    )
                }
            }
        }

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                    header = {
                        LifeBuilderLogoMark(modifier = Modifier.padding(top = 8.dp).height(36.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                ) {
                    tabs.forEach { spec ->
                        val isSelected = selectedTab == spec.tab && activeRoute == WorkspaceRoute.HomeTab
                        NavigationRailItem(
                            selected = isSelected,
                            onClick = { viewModel.selectTab(spec.tab) },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) spec.selectedIcon else spec.unselectedIcon,
                                    contentDescription = spec.label
                                )
                            },
                            label = { Text(spec.label) },
                            modifier = Modifier.testTag("nav_${spec.tab.name.lowercase()}")
                        )
                    }
                }
                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets.safeDrawing,
                    content = mainContent
                )
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        tabs.forEach { spec ->
                            val isSelected = selectedTab == spec.tab && activeRoute == WorkspaceRoute.HomeTab
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { viewModel.selectTab(spec.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) spec.selectedIcon else spec.unselectedIcon,
                                        contentDescription = spec.label
                                    )
                                },
                                label = { Text(spec.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${spec.tab.name.lowercase()}")
                            )
                        }
                    }
                },
                content = mainContent
            )
        }
    }
}
