package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AgendaItemEntity
import com.example.data.AppDatabase
import com.example.data.ArticleProgressEntity
import com.example.data.CardOfDayMode
import com.example.data.DateUtils
import com.example.data.ExpenseEntity
import com.example.data.HabitEntity
import com.example.data.HealthLogEntity
import com.example.data.KanbanStatus
import com.example.data.LearningSessionEntity
import com.example.data.LifeBuilderRepository
import com.example.data.NoteEntity
import com.example.data.PrayerEntryEntity
import com.example.data.PreferencesRepository
import com.example.data.ProjectEntity
import com.example.data.ProjectTaskEntity
import com.example.data.SubprojectEntity
import com.example.data.UserPrefs
import com.example.data.VaultStatus
import com.example.i18n.AppLanguage
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class PrimaryTab { TODAY, AGENDA, LEARN, PLAY, PROFILE }

sealed interface AppDestination {
    data object Welcome : AppDestination
    data object Main : AppDestination
}

sealed interface WorkspaceRoute {
    data object HomeTab : WorkspaceRoute
    data class Notes(val initialGroup: String? = null) : WorkspaceRoute
    data object Projects : WorkspaceRoute
    data class ProjectDetail(val projectId: Long) : WorkspaceRoute
    data object Finance : WorkspaceRoute
    data object Health : WorkspaceRoute
    data object Habits : WorkspaceRoute
    data object Programmes : WorkspaceRoute
    data object Prayer : WorkspaceRoute
}

data class ProjectProgress(
    val project: ProjectEntity,
    val totalTasks: Int,
    val doneTasks: Int,
    val percent: Int,
    val subprojects: List<SubprojectEntity>
)

data class UiBannerEvent(
    val message: String,
    val undoAction: (() -> Unit)? = null
)

data class MainUiState(
    val isLoading: Boolean = true,
    val prefs: UserPrefs = UserPrefs(),
    val agendaItems: List<AgendaItemEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val projects: List<ProjectEntity> = emptyList(),
    val subprojects: List<SubprojectEntity> = emptyList(),
    val projectTasks: List<ProjectTaskEntity> = emptyList(),
    val expenses: List<ExpenseEntity> = emptyList(),
    val habits: List<HabitEntity> = emptyList(),
    val learningSessions: List<LearningSessionEntity> = emptyList(),
    val healthLogs: List<HealthLogEntity> = emptyList(),
    val articleProgress: Map<String, Int> = emptyMap(),
    val prayerEntries: List<PrayerEntryEntity> = emptyList()
) {
    val todayIso: String get() = DateUtils.todayIso()

    val todayAgendaItems: List<AgendaItemEntity>
        get() = agendaItems.filter { it.dateIso == todayIso }

    val todayDoneCount: Int
        get() = todayAgendaItems.count { it.isDone }

    val todayTotalCount: Int
        get() = todayAgendaItems.size

    val todayExpensesTotal: Double
        get() = expenses.filter { it.dateIso == todayIso }.sumOf { it.amount }

    val monthExpensesTotal: Double
        get() = expenses.filter { it.dateIso.startsWith(DateUtils.currentMonthPrefix()) }.sumOf { it.amount }

    val projectSummaries: List<ProjectProgress>
        get() = projects.map { proj ->
            val tasks = projectTasks.filter { it.projectId == proj.id }
            val done = tasks.count { it.status == KanbanStatus.DONE.name }
            val pct = if (tasks.isEmpty()) 0 else ((done.toFloat() / tasks.size) * 100f).toInt()
            ProjectProgress(
                project = proj,
                totalTasks = tasks.size,
                doneTasks = done,
                percent = pct,
                subprojects = subprojects.filter { it.projectId == proj.id }
            )
        }

    val userLevel: Int
        get() = (prefs.xpTotal / 100) + 1
}

class AppViewModel(
    private val repository: LifeBuilderRepository
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(PrimaryTab.TODAY)
    val selectedTab: StateFlow<PrimaryTab> = _selectedTab.asStateFlow()

    private val _routeStack = MutableStateFlow<List<WorkspaceRoute>>(listOf(WorkspaceRoute.HomeTab))
    val routeStack: StateFlow<List<WorkspaceRoute>> = _routeStack.asStateFlow()

    private val _showWelcomeOverride = MutableStateFlow(false)
    val showWelcomeOverride: StateFlow<Boolean> = _showWelcomeOverride.asStateFlow()

    private val _events = MutableSharedFlow<UiBannerEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UiBannerEvent> = _events.asSharedFlow()

    private val _exportPayload = MutableStateFlow<Pair<String, String>?>(null)
    val exportPayload: StateFlow<Pair<String, String>?> = _exportPayload.asStateFlow()

    private val _isReady = MutableStateFlow(false)

    private val coreFlow = combine(
        repository.userPrefs,
        repository.agendaItems,
        repository.notes,
        repository.projects,
        repository.subprojects
    ) { prefs, agenda, notes, projects, subs ->
        CoreBundle(prefs, agenda, notes, projects, subs)
    }

    private val extraFlow = combine(
        repository.projectTasks,
        repository.expenses,
        repository.habits,
        repository.learningSessions,
        repository.healthLogs
    ) { pTasks, expenses, habits, sessions, health ->
        ExtraBundle(pTasks, expenses, habits, sessions, health)
    }

    val uiState: StateFlow<MainUiState> = combine(
        coreFlow,
        extraFlow,
        repository.articleProgress,
        repository.prayerEntries,
        _isReady
    ) { core, extra, articles, prayers, ready ->
        MainUiState(
            isLoading = !ready,
            prefs = core.prefs,
            agendaItems = core.agenda,
            notes = core.notes,
            projects = core.projects,
            subprojects = core.subs,
            projectTasks = extra.projectTasks,
            expenses = extra.expenses,
            habits = extra.habits,
            learningSessions = extra.sessions,
            healthLogs = extra.health,
            articleProgress = articles.associate { it.articleId to it.progressPercent },
            prayerEntries = prayers
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState(isLoading = true)
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isReady.value = true
        }
    }

    // Navigation helpers
    fun enterApp(customName: String? = null) {
        viewModelScope.launch {
            if (!customName.isNullOrBlank()) {
                repository.setUserName(customName)
            }
            repository.setHasEnteredApp(true)
            _showWelcomeOverride.value = false
            _selectedTab.value = PrimaryTab.TODAY
            _routeStack.value = listOf(WorkspaceRoute.HomeTab)
        }
    }

    fun openWelcomeShowcase() {
        _showWelcomeOverride.value = true
    }

    fun selectTab(tab: PrimaryTab) {
        _selectedTab.value = tab
        _routeStack.value = listOf(WorkspaceRoute.HomeTab)
    }

    fun navigateTo(route: WorkspaceRoute) {
        val current = _routeStack.value
        if (current.lastOrNull() != route) {
            _routeStack.value = current + route
        }
    }

    fun navigateBack(): Boolean {
        val current = _routeStack.value
        return if (current.size > 1) {
            _routeStack.value = current.dropLast(1)
            true
        } else {
            false
        }
    }

    fun popToHome() {
        _selectedTab.value = PrimaryTab.TODAY
        _routeStack.value = listOf(WorkspaceRoute.HomeTab)
    }

    // Quick Capture & Notes
    fun captureQuickNote(text: String, savedMsg: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val id = repository.saveNote(
                NoteEntity(
                    title = clean,
                    body = "",
                    groupName = "Inbox",
                    subgroupName = "Quick Notes",
                    tagsCsv = "captured",
                    vaultStatus = VaultStatus.CAPTURED.name
                )
            )
            _events.tryEmit(
                UiBannerEvent(
                    message = savedMsg,
                    undoAction = {
                        viewModelScope.launch { repository.deleteNote(id) }
                    }
                )
            )
        }
    }

    fun saveNote(note: NoteEntity) {
        viewModelScope.launch { repository.saveNote(note) }
    }

    fun togglePinNote(note: NoteEntity) {
        viewModelScope.launch { repository.saveNote(note.copy(isPinned = !note.isPinned)) }
    }

    fun deleteNote(note: NoteEntity, deletedMsg: String) {
        viewModelScope.launch {
            repository.deleteNote(note.id)
            _events.tryEmit(
                UiBannerEvent(
                    message = deletedMsg,
                    undoAction = {
                        viewModelScope.launch { repository.saveNote(note.copy(id = 0)) }
                    }
                )
            )
        }
    }

    // Card of the Day
    fun setCardOfDayMode(mode: CardOfDayMode) {
        viewModelScope.launch { repository.setCardOfDayMode(mode) }
    }

    // Agenda & Today Tasks
    fun toggleAgendaItem(item: AgendaItemEntity, undoMsg: String, xpMsg: ((Int) -> String)? = null) {
        viewModelScope.launch {
            val newDone = !item.isDone
            repository.saveAgendaItem(item.copy(isDone = newDone))
            repository.addXp(if (newDone) 15 else -15)
            val label = if (newDone && xpMsg != null) "$undoMsg · ${xpMsg(15)}" else undoMsg
            _events.tryEmit(
                UiBannerEvent(
                    message = label,
                    undoAction = {
                        viewModelScope.launch {
                            repository.saveAgendaItem(item)
                            repository.addXp(if (newDone) -15 else 15)
                        }
                    }
                )
            )
        }
    }

    fun saveAgendaItem(item: AgendaItemEntity, msg: String? = null) {
        viewModelScope.launch {
            repository.saveAgendaItem(item)
            if (msg != null) _events.tryEmit(UiBannerEvent(msg))
        }
    }

    fun deleteAgendaItem(item: AgendaItemEntity) {
        viewModelScope.launch { repository.deleteAgendaItem(item.id) }
    }

    // Projects & Kanban
    fun createProject(title: String, description: String, dueDateIso: String, phasesCsv: String) {
        viewModelScope.launch {
            repository.createProject(
                ProjectEntity(
                    title = title.trim(),
                    description = description.trim(),
                    dueDateIso = dueDateIso.trim(),
                    phasesCsv = phasesCsv.trim().ifEmpty { "Planning,Build,Launch" }
                )
            )
        }
    }

    fun deleteProject(projectId: Long) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
            navigateBack()
        }
    }

    fun addSubproject(projectId: Long, title: String, note: String) {
        viewModelScope.launch {
            repository.createSubproject(
                SubprojectEntity(projectId = projectId, title = title.trim(), milestoneNote = note.trim())
            )
        }
    }

    fun saveProjectTask(task: ProjectTaskEntity) {
        viewModelScope.launch { repository.saveProjectTask(task) }
    }

    fun moveProjectTaskStatus(task: ProjectTaskEntity, newStatus: KanbanStatus) {
        if (task.status == newStatus.name) return
        viewModelScope.launch {
            val wasDone = task.status == KanbanStatus.DONE.name
            val nowDone = newStatus == KanbanStatus.DONE
            repository.saveProjectTask(task.copy(status = newStatus.name))
            if (!wasDone && nowDone) repository.addXp(15)
            else if (wasDone && !nowDone) repository.addXp(-15)
        }
    }

    fun deleteProjectTask(taskId: Long) {
        viewModelScope.launch { repository.deleteProjectTask(taskId) }
    }

    // Finance
    fun addExpense(expense: ExpenseEntity, savedMsg: String) {
        viewModelScope.launch {
            repository.addExpense(expense)
            _events.tryEmit(UiBannerEvent(savedMsg))
        }
    }

    fun deleteExpense(id: Long) {
        viewModelScope.launch { repository.deleteExpense(id) }
    }

    fun setMonthlyBudget(amount: Double, savedMsg: String) {
        viewModelScope.launch {
            repository.setMonthlyBudget(amount)
            _events.tryEmit(UiBannerEvent(savedMsg))
        }
    }

    // Habits & Learning Paths
    fun saveHabit(habit: HabitEntity) {
        viewModelScope.launch { repository.saveHabit(habit) }
    }

    fun toggleHabitToday(habit: HabitEntity, xpMsg: (Int) -> String) {
        viewModelScope.launch {
            val today = DateUtils.todayIso()
            val alreadyDone = habit.lastCompletedDate == today
            if (alreadyDone) {
                repository.saveHabit(
                    habit.copy(
                        streakDays = (habit.streakDays - 1).coerceAtLeast(0),
                        lastCompletedDate = ""
                    )
                )
                repository.addXp(-20)
            } else {
                repository.saveHabit(
                    habit.copy(
                        streakDays = habit.streakDays + 1,
                        lastCompletedDate = today
                    )
                )
                repository.addXp(20)
                _events.tryEmit(UiBannerEvent(xpMsg(20)))
            }
        }
    }

    fun deleteHabit(id: Long) {
        viewModelScope.launch { repository.deleteHabit(id) }
    }

    fun toggleLearningSession(session: LearningSessionEntity, xpMsg: (Int) -> String) {
        viewModelScope.launch {
            val nowDone = !session.isCompleted
            repository.updateLearningSession(session.copy(isCompleted = nowDone))
            repository.addXp(if (nowDone) 25 else -25)
            if (nowDone) _events.tryEmit(UiBannerEvent(xpMsg(25)))
        }
    }

    // Health (Private)
    fun saveHealthLog(log: HealthLogEntity) {
        viewModelScope.launch { repository.saveHealthLog(log) }
    }

    fun deleteHealthLog(id: Long) {
        viewModelScope.launch { repository.deleteHealthLog(id) }
    }

    // Learn Articles
    fun advanceArticleProgress(articleId: String, currentPercent: Int) {
        val next = when {
            currentPercent < 50 -> 50
            currentPercent < 100 -> 100
            else -> 100
        }
        viewModelScope.launch {
            repository.updateArticleProgress(articleId, next)
            if (currentPercent < 100 && next == 100) repository.addXp(25)
        }
    }

    // Quiz
    fun awardQuizAnswerXp() {
        viewModelScope.launch { repository.addXp(10) }
    }

    fun finishQuiz(score: Int) {
        viewModelScope.launch { repository.updateQuizBestScore(score) }
    }

    // Prayer (Optional)
    fun updatePrayerEntry(entry: PrayerEntryEntity) {
        viewModelScope.launch { repository.updatePrayerEntry(entry) }
    }

    // Preferences
    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setUserName(name: String) {
        viewModelScope.launch { repository.setUserName(name) }
    }

    fun setTimeZone(tz: String) {
        viewModelScope.launch { repository.setTimeZone(tz) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setNotificationsEnabled(enabled) }
    }

    fun setModuleHealthEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setModuleHealthEnabled(enabled) }
    }

    fun setModulePrayerEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setModulePrayerEnabled(enabled) }
    }

    fun setModuleFinanceEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setModuleFinanceEnabled(enabled) }
    }

    fun setPrayerCity(city: String) {
        viewModelScope.launch { repository.setPrayerCity(city) }
    }

    // Data Export / Reset / Delete
    fun prepareJsonExport() {
        viewModelScope.launch {
            val payload = repository.exportJson()
            _exportPayload.value = "life_builder_export.json" to payload
        }
    }

    fun prepareCsvExport() {
        viewModelScope.launch {
            val payload = repository.exportCsv()
            _exportPayload.value = "life_builder_export.csv" to payload
        }
    }

    fun consumeExportPayload() {
        _exportPayload.value = null
    }

    fun resetDemoData(msg: String) {
        viewModelScope.launch {
            repository.resetDemoData()
            _events.tryEmit(UiBannerEvent(msg))
        }
    }

    fun deleteAllData(msg: String) {
        viewModelScope.launch {
            repository.deleteAllData()
            _events.tryEmit(UiBannerEvent(msg))
        }
    }

    private data class CoreBundle(
        val prefs: UserPrefs,
        val agenda: List<AgendaItemEntity>,
        val notes: List<NoteEntity>,
        val projects: List<ProjectEntity>,
        val subs: List<SubprojectEntity>
    )

    private data class ExtraBundle(
        val projectTasks: List<ProjectTaskEntity>,
        val expenses: List<ExpenseEntity>,
        val habits: List<HabitEntity>,
        val sessions: List<LearningSessionEntity>,
        val health: List<HealthLogEntity>
    )

    class Factory(private val app: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val db = AppDatabase.getInstance(app)
            val repo = LifeBuilderRepository(db.dao(), PreferencesRepository(app))
            return AppViewModel(repo) as T
        }
    }
}
