package com.example.data

object DemoDataSeeder {
    suspend fun seedIfEmpty(dao: LifeBuilderDao) {
        if (dao.countProjects() == 0 && dao.countAgendaItems() == 0) {
            seedFresh(dao)
        }
    }

    suspend fun seedFresh(dao: LifeBuilderDao) {
        clearAll(dao)

        val today = DateUtils.todayIso()
        val tomorrow = DateUtils.offsetDaysIso(1)
        val inTwoDays = DateUtils.offsetDaysIso(2)
        val yesterday = DateUtils.offsetDaysIso(-1)

        // Two coherent demo projects
        val brandId = dao.insertProject(
            ProjectEntity(
                title = "Launch my brand",
                description = "Define visual direction, ship a clean landing page, and announce the first batch of studio offerings.",
                dueDateIso = DateUtils.offsetDaysIso(24),
                phasesCsv = "Discovery,Visual System,Website Launch,First 20 Customers",
                accentHex = "#0E6B7E"
            )
        )
        val wellnessId = dao.insertProject(
            ProjectEntity(
                title = "Personal Wellness Reset",
                description = "Establish steady sleep, three short movement sessions per week, and calm meal prep habits.",
                dueDateIso = DateUtils.offsetDaysIso(30),
                phasesCsv = "Baseline,Weekly Rhythm,Energy Check-in",
                accentHex = "#237A57"
            )
        )

        // Subprojects
        val subIdentity = dao.insertSubproject(
            SubprojectEntity(
                projectId = brandId,
                title = "Brand Identity & Messaging",
                milestoneNote = "Color tokens, voice sheet, and core promise"
            )
        )
        val subSite = dao.insertSubproject(
            SubprojectEntity(
                projectId = brandId,
                title = "Launch Page & Waitlist",
                milestoneNote = "Mobile-first page, FAQ, and sample inquiry flow"
            )
        )
        val subMove = dao.insertSubproject(
            SubprojectEntity(
                projectId = wellnessId,
                title = "Morning Mobility Routine",
                milestoneNote = "15-minute stretch & walk baseline"
            )
        )

        // Project Kanban Tasks (Launch my brand: 3/7 done = 43%, Wellness: 2/4 done = 50%)
        dao.insertProjectTasks(
            listOf(
                ProjectTaskEntity(projectId = brandId, subprojectId = subIdentity, title = "Finalize color palette & typography", status = KanbanStatus.DONE.name, priority = PriorityLevel.HIGH.name, dueDateIso = yesterday, sortOrder = 0),
                ProjectTaskEntity(projectId = brandId, subprojectId = subIdentity, title = "Write 1-sentence brand promise", status = KanbanStatus.DONE.name, priority = PriorityLevel.HIGH.name, dueDateIso = yesterday, sortOrder = 1),
                ProjectTaskEntity(projectId = brandId, subprojectId = subIdentity, title = "Select product photography direction", status = KanbanStatus.DONE.name, priority = PriorityLevel.MEDIUM.name, dueDateIso = today, sortOrder = 2),
                ProjectTaskEntity(projectId = brandId, subprojectId = subSite, title = "Draft launch page hero copy", status = KanbanStatus.IN_PROGRESS.name, priority = PriorityLevel.HIGH.name, dueDateIso = today, sortOrder = 3),
                ProjectTaskEntity(projectId = brandId, subprojectId = subSite, title = "Prepare launch checklist email", status = KanbanStatus.TODO.name, priority = PriorityLevel.MEDIUM.name, dueDateIso = tomorrow, sortOrder = 4),
                ProjectTaskEntity(projectId = brandId, subprojectId = subSite, title = "Await print quote from local vendor", status = KanbanStatus.BLOCKED.name, priority = PriorityLevel.LOW.name, dueDateIso = inTwoDays, sortOrder = 5),
                ProjectTaskEntity(projectId = brandId, subprojectId = subSite, title = "Test mobile waitlist flow", status = KanbanStatus.TODO.name, priority = PriorityLevel.MEDIUM.name, dueDateIso = DateUtils.offsetDaysIso(4), sortOrder = 6),

                ProjectTaskEntity(projectId = wellnessId, subprojectId = subMove, title = "Walk 20 min after breakfast", status = KanbanStatus.DONE.name, priority = PriorityLevel.MEDIUM.name, dueDateIso = today, sortOrder = 0),
                ProjectTaskEntity(projectId = wellnessId, subprojectId = subMove, title = "Set consistent 23:00 wind-down cue", status = KanbanStatus.DONE.name, priority = PriorityLevel.HIGH.name, dueDateIso = yesterday, sortOrder = 1),
                ProjectTaskEntity(projectId = wellnessId, subprojectId = subMove, title = "Prep 3 simple lunch bowls", status = KanbanStatus.IN_PROGRESS.name, priority = PriorityLevel.MEDIUM.name, dueDateIso = tomorrow, sortOrder = 2),
                ProjectTaskEntity(projectId = wellnessId, subprojectId = null, title = "Book annual check-in visit", status = KanbanStatus.TODO.name, priority = PriorityLevel.LOW.name, dueDateIso = DateUtils.offsetDaysIso(5), sortOrder = 3)
            )
        )

        // Today & Agenda Items (6 items today: 1 of 6 initially completed!)
        dao.insertAgendaItems(
            listOf(
                AgendaItemEntity(title = "Review daily priorities & hydration", notes = "Calm start before opening email.", type = AgendaType.TASK.name, dateIso = today, timeBlock = TimeBlock.MORNING.name, startTime = "08:00", category = "Personal", priority = PriorityLevel.HIGH.name, recurrence = RecurrenceType.DAILY.name, isDone = true),
                AgendaItemEntity(title = "Draft launch page hero copy", notes = "Linked to Launch my brand milestone.", type = AgendaType.TASK.name, dateIso = today, timeBlock = TimeBlock.MORNING.name, startTime = "09:30", category = "Business", priority = PriorityLevel.HIGH.name, isDone = false, projectId = brandId),
                AgendaItemEntity(title = "Studio brand check-in call", notes = "Confirm visual mockups and print timeline.", type = AgendaType.APPOINTMENT.name, dateIso = today, timeBlock = TimeBlock.AFTERNOON.name, startTime = "14:00", category = "Business", priority = PriorityLevel.MEDIUM.name, isDone = false, projectId = brandId),
                AgendaItemEntity(title = "Organize receipts for monthly budget", notes = "Enter today's coffee and coworking pass.", type = AgendaType.TASK.name, dateIso = today, timeBlock = TimeBlock.AFTERNOON.name, startTime = "16:00", category = "Finance", priority = PriorityLevel.LOW.name, isDone = false),
                AgendaItemEntity(title = "20-minute evening walk", notes = "Screen-free unwind outside.", type = AgendaType.REMINDER.name, dateIso = today, timeBlock = TimeBlock.EVENING.name, startTime = "19:00", category = "Health", priority = PriorityLevel.MEDIUM.name, recurrence = RecurrenceType.DAILY.name, isDone = false, projectId = wellnessId),
                AgendaItemEntity(title = "Read 15 pages & plan tomorrow", notes = "Pick top 3 blocks for tomorrow morning.", type = AgendaType.TASK.name, dateIso = today, timeBlock = TimeBlock.EVENING.name, startTime = "21:15", category = "Personal", priority = PriorityLevel.MEDIUM.name, isDone = false),

                // Upcoming days so Week/Month views feel rich
                AgendaItemEntity(title = "Record pilot podcast outline", notes = "Morning routines episode.", type = AgendaType.TASK.name, dateIso = tomorrow, timeBlock = TimeBlock.MORNING.name, startTime = "10:00", category = "Business", priority = PriorityLevel.MEDIUM.name, projectId = brandId),
                AgendaItemEntity(title = "Dentist check-up", notes = "Bring insurance card.", type = AgendaType.APPOINTMENT.name, dateIso = tomorrow, timeBlock = TimeBlock.AFTERNOON.name, startTime = "15:30", category = "Health", priority = PriorityLevel.HIGH.name),
                AgendaItemEntity(title = "Weekly reflection & budget check", notes = "Review spending totals gently.", type = AgendaType.REMINDER.name, dateIso = inTwoDays, timeBlock = TimeBlock.EVENING.name, startTime = "20:00", category = "Personal", priority = PriorityLevel.MEDIUM.name, recurrence = RecurrenceType.WEEKLY.name)
            )
        )

        // Notes & Idea Vault (with Business group & subgroups ready for the demo flow!)
        val now = System.currentTimeMillis()
        dao.insertNotes(
            listOf(
                NoteEntity(
                    title = "Positioning statement v2",
                    body = "Help independent creators turn daily noise into one calm, actionable plan — without cluttered dashboards or guilt streaks.",
                    groupName = "Business",
                    subgroupName = "Strategy",
                    tagsCsv = "brand,messaging,launch",
                    isPinned = true,
                    vaultStatus = VaultStatus.READY.name,
                    createdAt = now - 86_400_000L * 2,
                    updatedAt = now - 3_600_000L * 5
                ),
                NoteEntity(
                    title = "Partner outreach list",
                    body = "Shortlist 12 local studios and newsletters aligned with mindful productivity. Send short personal notes next Tuesday.",
                    groupName = "Business",
                    subgroupName = "Growth",
                    tagsCsv = "outreach,partners",
                    isPinned = false,
                    vaultStatus = VaultStatus.EXPLORING.name,
                    createdAt = now - 86_400_000L,
                    updatedAt = now - 3_600_000L * 2
                ),
                NoteEntity(
                    title = "Packaging texture notes",
                    body = "Recycled matte ivory paper stock with deep teal blind-debossed emblem. Ask vendor for 2 sample weights.",
                    groupName = "Business",
                    subgroupName = "Design",
                    tagsCsv = "print,packaging",
                    isPinned = false,
                    vaultStatus = VaultStatus.CAPTURED.name,
                    createdAt = now - 7_200_000L,
                    updatedAt = now - 7_200_000L
                ),
                NoteEntity(
                    title = "Sunday reset checklist",
                    body = "Tidy desk, prep simple breakfast oats, review week calendar, pick 1 fun activity.",
                    groupName = "Personal",
                    subgroupName = "Routines",
                    tagsCsv = "calm,weekly",
                    isPinned = true,
                    vaultStatus = VaultStatus.READY.name,
                    createdAt = now - 86_400_000L * 3,
                    updatedAt = now - 86_400_000L * 1
                ),
                NoteEntity(
                    title = "Voice memo: micro-workshop",
                    body = "45-minute weekend workshop on designing a distraction-light phone setup.",
                    groupName = "Inbox",
                    subgroupName = "Quick Notes",
                    tagsCsv = "workshop,idea",
                    isPinned = false,
                    vaultStatus = VaultStatus.EXPLORING.name,
                    createdAt = now - 10_800_000L,
                    updatedAt = now - 10_800_000L
                ),
                NoteEntity(
                    title = "Interactive journal card deck",
                    body = "Physical pocket cards matching the daily reflection prompts.",
                    groupName = "Ideas",
                    subgroupName = "Products",
                    tagsCsv = "product,cards",
                    isPinned = false,
                    vaultStatus = VaultStatus.CAPTURED.name,
                    createdAt = now - 14_400_000L,
                    updatedAt = now - 14_400_000L
                )
            )
        )

        // Personal Finance Expenses (sample data for current month)
        dao.insertExpenses(
            listOf(
                ExpenseEntity(title = "Morning espresso & pastry", amount = 6.50, dateIso = today, category = "Food", note = "Corner café", paymentMethod = "Card"),
                ExpenseEntity(title = "Coworking day pass", amount = 22.00, dateIso = today, category = "Work", note = "Deep focus block", paymentMethod = "Card"),
                ExpenseEntity(title = "Fresh market groceries", amount = 54.80, dateIso = yesterday, category = "Food", note = "Weekly produce", paymentMethod = "Cash"),
                ExpenseEntity(title = "Metro & tram pass", amount = 38.00, dateIso = DateUtils.offsetDaysIso(-3), category = "Transport", note = "Monthly top-up", paymentMethod = "Card"),
                ExpenseEntity(title = "Cloud design tool", amount = 18.00, dateIso = DateUtils.offsetDaysIso(-4), category = "Work", note = "Demo subscription", paymentMethod = "Card"),
                ExpenseEntity(title = "Studio rent share", amount = 580.00, dateIso = DateUtils.offsetDaysIso(-5), category = "Housing", note = "Monthly rent", paymentMethod = "Transfer"),
                ExpenseEntity(title = "Yoga studio drop-in", amount = 16.00, dateIso = DateUtils.offsetDaysIso(-6), category = "Health", note = "Evening class", paymentMethod = "Card"),
                ExpenseEntity(title = "Paperback book", amount = 14.50, dateIso = DateUtils.offsetDaysIso(-8), category = "Leisure", note = "Design reading", paymentMethod = "Cash")
            )
        )

        // Habits
        dao.insertHabits(
            listOf(
                HabitEntity(title = "Plan top 3 priorities", frequency = "Daily", reminderTime = "08:00", streakDays = 6, lastCompletedDate = yesterday),
                HabitEntity(title = "20-minute walk outdoors", frequency = "Daily", reminderTime = "18:30", streakDays = 4, lastCompletedDate = yesterday),
                HabitEntity(title = "Read 15 focused pages", frequency = "5x / week", reminderTime = "21:30", streakDays = 9, lastCompletedDate = yesterday),
                HabitEntity(title = "Inbox zero sweep", frequency = "Weekly", reminderTime = "17:00", streakDays = 3, lastCompletedDate = DateUtils.offsetDaysIso(-4))
            )
        )

        // Learning Paths / Programmes
        dao.insertLearningSessions(
            listOf(
                LearningSessionEntity(pathTitle = "Calm Execution Foundations", sessionTitle = "1. Define your single daily anchor", durationMinutes = 8, isCompleted = true, sortOrder = 0),
                LearningSessionEntity(pathTitle = "Calm Execution Foundations", sessionTitle = "2. Time-blocking Morning, Afternoon & Evening", durationMinutes = 10, isCompleted = true, sortOrder = 1),
                LearningSessionEntity(pathTitle = "Calm Execution Foundations", sessionTitle = "3. Weekly review without burnout", durationMinutes = 12, isCompleted = false, sortOrder = 2),
                LearningSessionEntity(pathTitle = "Launch Your Independent Brand", sessionTitle = "1. Clarify audience & promise", durationMinutes = 10, isCompleted = true, sortOrder = 0),
                LearningSessionEntity(pathTitle = "Launch Your Independent Brand", sessionTitle = "2. Build a crisp one-page offer", durationMinutes = 15, isCompleted = false, sortOrder = 1),
                LearningSessionEntity(pathTitle = "Launch Your Independent Brand", sessionTitle = "3. Gather first 10 honest reviews", durationMinutes = 12, isCompleted = false, sortOrder = 2)
            )
        )

        // Private Health & Well-being Logs
        dao.insertHealthLogs(
            listOf(
                HealthLogEntity(type = HealthLogType.MEAL.name, title = "Oats, berries & almonds", numericValue = 420.0, unit = "kcal", dateIso = today, note = "Approximate home breakfast", isApproximate = true),
                HealthLogEntity(type = HealthLogType.WORKOUT.name, title = "Morning mobility & brisk walk", numericValue = 25.0, unit = "min", dateIso = today, note = "Easy pace outdoors", isApproximate = false),
                HealthLogEntity(type = HealthLogType.SLEEP.name, title = "Last night's rest", numericValue = 7.5, unit = "h", dateIso = today, note = "Woke up refreshed", isApproximate = false),
                HealthLogEntity(type = HealthLogType.WEIGHT.name, title = "Weekly check-in", numericValue = 68.2, unit = "kg", dateIso = yesterday, note = "Morning check", isApproximate = false)
            )
        )

        // Reading Progress
        dao.upsertArticleProgress(ArticleProgressEntity("focus_rituals", 50))
        dao.upsertArticleProgress(ArticleProgressEntity("systems_goals", 25))
        dao.upsertArticleProgress(ArticleProgressEntity("gentle_habits", 0))

        // Optional Prayer Demo Schedule (editable manual values)
        dao.insertPrayerEntries(
            listOf(
                PrayerEntryEntity("fajr", "Fajr", "05:45", isAdhkar = false, sortOrder = 0),
                PrayerEntryEntity("dhuhr", "Dhuhr", "13:15", isAdhkar = false, sortOrder = 1),
                PrayerEntryEntity("asr", "Asr", "16:20", isAdhkar = false, sortOrder = 2),
                PrayerEntryEntity("maghrib", "Maghrib", "18:50", isAdhkar = false, sortOrder = 3),
                PrayerEntryEntity("isha", "Isha", "20:15", isAdhkar = false, sortOrder = 4),
                PrayerEntryEntity("adhkar_am", "Morning Adhkar", "06:15", isAdhkar = true, sortOrder = 5),
                PrayerEntryEntity("adhkar_pm", "Evening Adhkar", "18:30", isAdhkar = true, sortOrder = 6),
                PrayerEntryEntity("adhkar_sleep", "Before-sleep reflection", "22:30", isAdhkar = true, sortOrder = 7)
            )
        )
    }

    suspend fun clearAll(dao: LifeBuilderDao) {
        dao.clearAgendaItems()
        dao.clearNotes()
        dao.clearProjects()
        dao.clearSubprojects()
        dao.clearProjectTasks()
        dao.clearExpenses()
        dao.clearHabits()
        dao.clearLearningSessions()
        dao.clearHealthLogs()
        dao.clearArticleProgress()
        dao.clearPrayerEntries()
    }
}
