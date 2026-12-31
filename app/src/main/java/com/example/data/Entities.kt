package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AgendaType { TASK, APPOINTMENT, REMINDER }
enum class TimeBlock { MORNING, AFTERNOON, EVENING }
enum class PriorityLevel { HIGH, MEDIUM, LOW }
enum class RecurrenceType { NONE, DAILY, WEEKLY }
enum class VaultStatus { CAPTURED, EXPLORING, READY }
enum class KanbanStatus { TODO, IN_PROGRESS, BLOCKED, DONE }
enum class HealthLogType { MEAL, WORKOUT, SLEEP, WEIGHT }
enum class CardOfDayMode { DAILY_OVERVIEW, MY_PROJECTS, AFFIRMATION, BRIEFING }

@Entity(tableName = "agenda_items")
data class AgendaItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: String = "",
    val type: String = AgendaType.TASK.name,
    val dateIso: String,
    val timeBlock: String = TimeBlock.MORNING.name,
    val startTime: String = "",
    val category: String = "Focus",
    val priority: String = PriorityLevel.MEDIUM.name,
    val recurrence: String = RecurrenceType.NONE.name,
    val isDone: Boolean = false,
    val projectId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String = "",
    val groupName: String = "Inbox",
    val subgroupName: String = "General",
    val tagsCsv: String = "",
    val isPinned: Boolean = false,
    val vaultStatus: String = VaultStatus.CAPTURED.name,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val dueDateIso: String = "",
    val phasesCsv: String = "",
    val accentHex: String = "#0E6B7E",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "subprojects")
data class SubprojectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val title: String,
    val milestoneNote: String = ""
)

@Entity(tableName = "project_tasks")
data class ProjectTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val subprojectId: Long? = null,
    val title: String,
    val status: String = KanbanStatus.TODO.name,
    val priority: String = PriorityLevel.MEDIUM.name,
    val dueDateIso: String = "",
    val sortOrder: Int = 0
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val dateIso: String,
    val category: String = "Food",
    val note: String = "",
    val paymentMethod: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val frequency: String = "Daily",
    val reminderTime: String = "",
    val streakDays: Int = 0,
    val lastCompletedDate: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "learning_sessions")
data class LearningSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pathTitle: String,
    val sessionTitle: String,
    val durationMinutes: Int = 10,
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "health_logs")
data class HealthLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String = HealthLogType.MEAL.name,
    val title: String,
    val numericValue: Double,
    val unit: String,
    val dateIso: String,
    val note: String = "",
    val isApproximate: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "article_progress")
data class ArticleProgressEntity(
    @PrimaryKey val articleId: String,
    val progressPercent: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "prayer_entries")
data class PrayerEntryEntity(
    @PrimaryKey val id: String,
    val label: String,
    val demoTime: String,
    val isAdhkar: Boolean = false,
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0
)
