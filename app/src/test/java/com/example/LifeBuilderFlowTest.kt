package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.DateUtils
import com.example.data.DemoCatalog
import com.example.data.DemoDataSeeder
import com.example.data.ExpenseEntity
import com.example.data.KanbanStatus
import com.example.data.LifeBuilderRepository
import com.example.data.NoteEntity
import com.example.data.PreferencesRepository
import com.example.i18n.AppLanguage
import com.example.i18n.stringsFor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LifeBuilderFlowTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var repo: LifeBuilderRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = LifeBuilderRepository(db.dao(), PreferencesRepository(context))
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `demo seed matches primary flow expectations`() = runBlocking {
        DemoDataSeeder.seedIfEmpty(db.dao())

        val today = DateUtils.todayIso()
        val todayTasks = db.dao().observeAgendaItems().first().filter { it.dateIso == today }
        assertEquals(6, todayTasks.size)
        assertEquals(1, todayTasks.count { it.isDone })

        val businessNotes = db.dao().observeNotes().first().filter { it.groupName == "Business" }
        assertTrue("Expected Business notes", businessNotes.size >= 3)
        assertTrue("Expected Business subgroups", businessNotes.map { it.subgroupName }.distinct().size >= 2)

        val projects = db.dao().observeProjects().first()
        assertTrue("Expected Launch my brand project", projects.any { it.title == "Launch my brand" })
    }

    @Test
    fun `quick capture note is saved and searchable in notes`() = runBlocking {
        DemoDataSeeder.seedIfEmpty(db.dao())
        repo.saveNote(NoteEntity(title = "Podcast idea: morning routines", groupName = "Inbox", subgroupName = "Quick Notes"))
        val notes = repo.notes.first()
        assertTrue(notes.any { it.title == "Podcast idea: morning routines" })
    }

    @Test
    fun `moving kanban task to done updates completion percent`() = runBlocking {
        DemoDataSeeder.seedIfEmpty(db.dao())
        val brand = repo.projects.first().first { it.title == "Launch my brand" }
        val beforeTasks = repo.projectTasks.first().filter { it.projectId == brand.id }
        val doneBefore = beforeTasks.count { it.status == KanbanStatus.DONE.name }
        val pctBefore = (doneBefore * 100) / beforeTasks.size

        val openTask = beforeTasks.first { it.status != KanbanStatus.DONE.name }
        repo.saveProjectTask(openTask.copy(status = KanbanStatus.DONE.name))

        val afterTasks = repo.projectTasks.first().filter { it.projectId == brand.id }
        val doneAfter = afterTasks.count { it.status == KanbanStatus.DONE.name }
        val pctAfter = (doneAfter * 100) / afterTasks.size

        assertEquals(doneBefore + 1, doneAfter)
        assertTrue("Expected completion % to increase", pctAfter > pctBefore)
    }

    @Test
    fun `adding expense updates monthly total and export includes it`() = runBlocking {
        DemoDataSeeder.seedIfEmpty(db.dao())
        val beforeTotal = repo.expenses.first().sumOf { it.amount }
        repo.addExpense(
            ExpenseEntity(
                title = "Studio notebooks",
                amount = 19.50,
                dateIso = DateUtils.todayIso(),
                category = "Work"
            )
        )
        val afterTotal = repo.expenses.first().sumOf { it.amount }
        assertEquals(beforeTotal + 19.50, afterTotal, 0.001)

        val csv = repo.exportCsv()
        assertTrue(csv.contains("Studio notebooks"))
    }

    @Test
    fun `languages enforce correct rtl flags and valid quiz catalog`() {
        assertFalse(AppLanguage.EN.isRtl)
        assertFalse(AppLanguage.FR.isRtl)
        assertTrue(AppLanguage.AR.isRtl)
        assertTrue(AppLanguage.DAR.isRtl)

        AppLanguage.entries.forEach { lang ->
            val strings = stringsFor(lang)
            assertTrue(strings.navToday.isNotBlank())
            assertTrue(strings.noteSavedMessage.isNotBlank())
            val questions = DemoCatalog.quizQuestions(lang)
            assertEquals(6, questions.size)
            questions.forEach { q ->
                assertTrue(q.correctIndex in q.options.indices)
                assertTrue(q.explanation.isNotBlank())
            }
        }
    }
}
