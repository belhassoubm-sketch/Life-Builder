package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LifeBuilderDao {
    // Agenda & Today
    @Query("SELECT * FROM agenda_items ORDER BY dateIso ASC, startTime ASC, id ASC")
    fun observeAgendaItems(): Flow<List<AgendaItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgendaItem(item: AgendaItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgendaItems(items: List<AgendaItemEntity>)

    @Update
    suspend fun updateAgendaItem(item: AgendaItemEntity)

    @Query("DELETE FROM agenda_items WHERE id = :id")
    suspend fun deleteAgendaItem(id: Long)

    @Query("DELETE FROM agenda_items")
    suspend fun clearAgendaItems()

    // Notes & Idea Vault
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, updatedAt DESC, id DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotes(notes: List<NoteEntity>)

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNote(id: Long)

    @Query("DELETE FROM notes")
    suspend fun clearNotes()

    // Projects, Subprojects & Kanban Tasks
    @Query("SELECT * FROM projects ORDER BY id ASC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteProject(id: Long)

    @Query("DELETE FROM projects")
    suspend fun clearProjects()

    @Query("SELECT * FROM subprojects ORDER BY id ASC")
    fun observeSubprojects(): Flow<List<SubprojectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubproject(subproject: SubprojectEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubprojects(items: List<SubprojectEntity>)

    @Query("DELETE FROM subprojects")
    suspend fun clearSubprojects()

    @Query("SELECT * FROM project_tasks ORDER BY sortOrder ASC, id ASC")
    fun observeProjectTasks(): Flow<List<ProjectTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjectTask(task: ProjectTaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjectTasks(items: List<ProjectTaskEntity>)

    @Update
    suspend fun updateProjectTask(task: ProjectTaskEntity)

    @Query("DELETE FROM project_tasks WHERE id = :id")
    suspend fun deleteProjectTask(id: Long)

    @Query("DELETE FROM project_tasks WHERE projectId = :projectId")
    suspend fun deleteTasksByProject(projectId: Long)

    @Query("DELETE FROM subprojects WHERE projectId = :projectId")
    suspend fun deleteSubprojectsByProject(projectId: Long)

    @Query("DELETE FROM project_tasks")
    suspend fun clearProjectTasks()

    // Finance
    @Query("SELECT * FROM expenses ORDER BY dateIso DESC, createdAt DESC")
    fun observeExpenses(): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(items: List<ExpenseEntity>)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpense(id: Long)

    @Query("DELETE FROM expenses")
    suspend fun clearExpenses()

    // Habits
    @Query("SELECT * FROM habits ORDER BY id ASC")
    fun observeHabits(): Flow<List<HabitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabits(items: List<HabitEntity>)

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabit(id: Long)

    @Query("DELETE FROM habits")
    suspend fun clearHabits()

    // Learning Sessions (Programmes)
    @Query("SELECT * FROM learning_sessions ORDER BY pathTitle ASC, sortOrder ASC")
    fun observeLearningSessions(): Flow<List<LearningSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLearningSessions(items: List<LearningSessionEntity>)

    @Update
    suspend fun updateLearningSession(item: LearningSessionEntity)

    @Query("DELETE FROM learning_sessions")
    suspend fun clearLearningSessions()

    // Health Logs (Private)
    @Query("SELECT * FROM health_logs ORDER BY dateIso DESC, createdAt DESC")
    fun observeHealthLogs(): Flow<List<HealthLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealthLog(item: HealthLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealthLogs(items: List<HealthLogEntity>)

    @Update
    suspend fun updateHealthLog(item: HealthLogEntity)

    @Query("DELETE FROM health_logs WHERE id = :id")
    suspend fun deleteHealthLog(id: Long)

    @Query("DELETE FROM health_logs")
    suspend fun clearHealthLogs()

    // Article Progress
    @Query("SELECT * FROM article_progress")
    fun observeArticleProgress(): Flow<List<ArticleProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertArticleProgress(item: ArticleProgressEntity)

    @Query("DELETE FROM article_progress")
    suspend fun clearArticleProgress()

    // Optional Prayer & Adhkar
    @Query("SELECT * FROM prayer_entries ORDER BY sortOrder ASC")
    fun observePrayerEntries(): Flow<List<PrayerEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrayerEntries(items: List<PrayerEntryEntity>)

    @Update
    suspend fun updatePrayerEntry(item: PrayerEntryEntity)

    @Query("DELETE FROM prayer_entries")
    suspend fun clearPrayerEntries()

    @Query("SELECT COUNT(*) FROM projects")
    suspend fun countProjects(): Int

    @Query("SELECT COUNT(*) FROM agenda_items")
    suspend fun countAgendaItems(): Int
}
