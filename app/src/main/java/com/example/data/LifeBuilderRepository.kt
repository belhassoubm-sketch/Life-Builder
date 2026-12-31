package com.example.data

import com.example.i18n.AppLanguage
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

class LifeBuilderRepository(
    private val dao: LifeBuilderDao,
    val prefs: PreferencesRepository
) {
    val agendaItems: Flow<List<AgendaItemEntity>> = dao.observeAgendaItems()
    val notes: Flow<List<NoteEntity>> = dao.observeNotes()
    val projects: Flow<List<ProjectEntity>> = dao.observeProjects()
    val subprojects: Flow<List<SubprojectEntity>> = dao.observeSubprojects()
    val projectTasks: Flow<List<ProjectTaskEntity>> = dao.observeProjectTasks()
    val expenses: Flow<List<ExpenseEntity>> = dao.observeExpenses()
    val habits: Flow<List<HabitEntity>> = dao.observeHabits()
    val learningSessions: Flow<List<LearningSessionEntity>> = dao.observeLearningSessions()
    val healthLogs: Flow<List<HealthLogEntity>> = dao.observeHealthLogs()
    val articleProgress: Flow<List<ArticleProgressEntity>> = dao.observeArticleProgress()
    val prayerEntries: Flow<List<PrayerEntryEntity>> = dao.observePrayerEntries()
    val userPrefs: Flow<UserPrefs> = prefs.prefsFlow

    suspend fun ensureSeeded() {
        DemoDataSeeder.seedIfEmpty(dao)
    }

    suspend fun resetDemoData() {
        DemoDataSeeder.seedFresh(dao)
        prefs.resetDemoPrefs()
    }

    suspend fun deleteAllData() {
        DemoDataSeeder.clearAll(dao)
        prefs.setXpTotal(0)
    }

    // Agenda
    suspend fun saveAgendaItem(item: AgendaItemEntity): Long =
        if (item.id == 0L) dao.insertAgendaItem(item) else {
            dao.updateAgendaItem(item)
            item.id
        }

    suspend fun deleteAgendaItem(id: Long) = dao.deleteAgendaItem(id)

    // Notes
    suspend fun saveNote(note: NoteEntity): Long {
        val stamped = note.copy(updatedAt = System.currentTimeMillis())
        return if (note.id == 0L) dao.insertNote(stamped) else {
            dao.updateNote(stamped)
            note.id
        }
    }

    suspend fun deleteNote(id: Long) = dao.deleteNote(id)

    // Projects
    suspend fun createProject(project: ProjectEntity): Long = dao.insertProject(project)
    suspend fun updateProject(project: ProjectEntity) = dao.updateProject(project)
    suspend fun deleteProject(projectId: Long) {
        dao.deleteTasksByProject(projectId)
        dao.deleteSubprojectsByProject(projectId)
        dao.deleteProject(projectId)
    }
    suspend fun createSubproject(subproject: SubprojectEntity): Long = dao.insertSubproject(subproject)
    suspend fun saveProjectTask(task: ProjectTaskEntity): Long =
        if (task.id == 0L) dao.insertProjectTask(task) else {
            dao.updateProjectTask(task)
            task.id
        }
    suspend fun deleteProjectTask(id: Long) = dao.deleteProjectTask(id)

    // Finance
    suspend fun addExpense(expense: ExpenseEntity): Long = dao.insertExpense(expense)
    suspend fun deleteExpense(id: Long) = dao.deleteExpense(id)

    // Habits
    suspend fun saveHabit(habit: HabitEntity): Long =
        if (habit.id == 0L) dao.insertHabit(habit) else {
            dao.updateHabit(habit)
            habit.id
        }
    suspend fun deleteHabit(id: Long) = dao.deleteHabit(id)

    // Learning Paths
    suspend fun updateLearningSession(session: LearningSessionEntity) = dao.updateLearningSession(session)

    // Health
    suspend fun saveHealthLog(log: HealthLogEntity): Long =
        if (log.id == 0L) dao.insertHealthLog(log) else {
            dao.updateHealthLog(log)
            log.id
        }
    suspend fun deleteHealthLog(id: Long) = dao.deleteHealthLog(id)

    // Articles
    suspend fun updateArticleProgress(articleId: String, percent: Int) {
        dao.upsertArticleProgress(ArticleProgressEntity(articleId, percent.coerceIn(0, 100)))
    }

    // Prayer
    suspend fun updatePrayerEntry(entry: PrayerEntryEntity) = dao.updatePrayerEntry(entry)

    // Prefs shortcuts
    suspend fun setLanguage(language: AppLanguage) = prefs.setLanguage(language)
    suspend fun setThemeMode(mode: ThemeMode) = prefs.setThemeMode(mode)
    suspend fun setCardOfDayMode(mode: CardOfDayMode) = prefs.setCardOfDayMode(mode)
    suspend fun setHasEnteredApp(entered: Boolean) = prefs.setHasEnteredApp(entered)
    suspend fun setUserName(name: String) = prefs.setUserName(name)
    suspend fun setTimeZone(tz: String) = prefs.setTimeZone(tz)
    suspend fun setNotificationsEnabled(enabled: Boolean) = prefs.setNotificationsEnabled(enabled)
    suspend fun setModuleHealthEnabled(enabled: Boolean) = prefs.setModuleHealthEnabled(enabled)
    suspend fun setModulePrayerEnabled(enabled: Boolean) = prefs.setModulePrayerEnabled(enabled)
    suspend fun setModuleFinanceEnabled(enabled: Boolean) = prefs.setModuleFinanceEnabled(enabled)
    suspend fun setPrayerCity(city: String) = prefs.setPrayerCity(city)
    suspend fun setMonthlyBudget(amount: Double) = prefs.setMonthlyBudget(amount)
    suspend fun addXp(delta: Int) = prefs.addXp(delta)
    suspend fun updateQuizBestScore(score: Int) = prefs.updateQuizBestScore(score)

    suspend fun exportJson(): String {
        val root = JSONObject()
        val p = userPrefs.first()
        root.put("app", "Life Builder")
        root.put("exportedAt", DateUtils.todayIso())
        root.put("userName", p.userName)
        root.put("language", p.language.code)
        root.put("xpTotal", p.xpTotal)
        root.put("monthlyBudget", p.monthlyBudget)

        val agendaArr = JSONArray()
        agendaItems.first().forEach {
            agendaArr.put(JSONObject().apply {
                put("title", it.title)
                put("type", it.type)
                put("date", it.dateIso)
                put("timeBlock", it.timeBlock)
                put("done", it.isDone)
            })
        }
        root.put("agendaItems", agendaArr)

        val notesArr = JSONArray()
        notes.first().forEach {
            notesArr.put(JSONObject().apply {
                put("title", it.title)
                put("body", it.body)
                put("group", it.groupName)
                put("subgroup", it.subgroupName)
                put("tags", it.tagsCsv)
                put("vaultStatus", it.vaultStatus)
                put("pinned", it.isPinned)
            })
        }
        root.put("notes", notesArr)

        val expArr = JSONArray()
        expenses.first().forEach {
            expArr.put(JSONObject().apply {
                put("title", it.title)
                put("amount", it.amount)
                put("date", it.dateIso)
                put("category", it.category)
                put("paymentMethod", it.paymentMethod)
            })
        }
        root.put("expenses", expArr)

        val projArr = JSONArray()
        val allTasks = projectTasks.first()
        projects.first().forEach { proj ->
            val tasks = allTasks.filter { it.projectId == proj.id }
            val done = tasks.count { it.status == KanbanStatus.DONE.name }
            val pct = if (tasks.isEmpty()) 0 else (done * 100) / tasks.size
            projArr.put(JSONObject().apply {
                put("title", proj.title)
                put("dueDate", proj.dueDateIso)
                put("completionPercent", pct)
                put("taskCount", tasks.size)
            })
        }
        root.put("projects", projArr)
        return root.toString(2)
    }

    suspend fun exportCsv(): String {
        val sb = StringBuilder()
        sb.appendLine("type,title,date,category_or_group,status_or_amount")
        agendaItems.first().forEach {
            sb.appendLine("agenda,\"${it.title.replace("\"", "'")}\",${it.dateIso},${it.category},${if (it.isDone) "done" else "open"}")
        }
        notes.first().forEach {
            sb.appendLine("note,\"${it.title.replace("\"", "'")}\",${DateUtils.todayIso()},${it.groupName},${it.vaultStatus}")
        }
        expenses.first().forEach {
            sb.appendLine("expense,\"${it.title.replace("\"", "'")}\",${it.dateIso},${it.category},${it.amount}")
        }
        return sb.toString()
    }
}
