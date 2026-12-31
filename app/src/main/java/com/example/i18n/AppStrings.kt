package com.example.i18n

interface AppStrings {
    // Brand & Welcome
    val appName: String
    val welcomeBadge: String
    val welcomeTitle: String
    val welcomeSubtitle: String
    val tryDemo: String
    val signInLocal: String
    val localProfileTitle: String
    val localProfileDesc: String
    val displayNameLabel: String
    val saveAndEnter: String
    val featureFocusTitle: String
    val featureFocusDesc: String
    val featureProjectsTitle: String
    val featureProjectsDesc: String
    val featurePrivacyTitle: String
    val featurePrivacyDesc: String
    val phonePreviewDate: String
    val phonePreviewGreeting: String
    val phonePreviewTasks: String
    val previewModeNote: String
    val backToWelcome: String

    // Navigation & Common
    val navToday: String
    val navAgenda: String
    val navLearn: String
    val navPlay: String
    val navProfile: String
    val offlineSavedLabel: String
    val sampleDataBadge: String
    val demoContentBadge: String
    val save: String
    val cancel: String
    val delete: String
    val edit: String
    val add: String
    val close: String
    val undo: String
    val search: String
    val back: String
    val confirm: String
    val done: String
    val requiredFieldError: String
    val invalidNumberError: String
    val ok: String
    val reset: String
    val open: String
    val all: String
    val viewAll: String
    val emptyActionHint: String

    // Today Screen
    val greetingMorning: String
    val greetingAfternoon: String
    val greetingEvening: String
    val tasksProgressFormat: (Int, Int) -> String
    val quickCapturePlaceholder: String
    val captureButton: String
    val noteSavedMessage: String
    val quickCaptureEmptyError: String
    val cardOfTheDay: String
    val cardMenuDesc: String
    val cardModeDailyOverview: String
    val cardModeMyProjects: String
    val cardModeAffirmation: String
    val cardModeBriefing: String
    val chooseCardPrompt: String
    val marketsSampleTitle: String
    val marketsSampleNote: String
    val affirmationText: String
    val affirmationSubtext: String
    val briefingBullet1: String
    val briefingBullet2: String
    val briefingBullet3: String
    val morningBlock: String
    val afternoonBlock: String
    val eveningBlock: String
    val addTask: String
    val taskCompletedUndo: String
    val taskAddedMsg: String
    val shortcutsTitle: String
    val shortcutNotes: String
    val shortcutProjects: String
    val shortcutAgenda: String
    val shortcutExpenses: String
    val shortcutHabits: String
    val shortcutHealth: String
    val shortcutProgrammes: String
    val shortcutPrayer: String
    val todayExpensesLabel: String
    val emptyTasksMessage: String
    val xpEarnedToast: (Int) -> String

    // Agenda Screen
    val agendaTitle: String
    val viewDay: String
    val viewWeek: String
    val viewMonth: String
    val typeTask: String
    val typeAppointment: String
    val typeReminder: String
    val titleLabel: String
    val notesLabel: String
    val dateLabel: String
    val timeLabel: String
    val categoryLabel: String
    val priorityLabel: String
    val recurrenceLabel: String
    val priorityHigh: String
    val priorityMedium: String
    val priorityLow: String
    val recurrenceNone: String
    val recurrenceDaily: String
    val recurrenceWeekly: String
    val createAgendaItem: String
    val editAgendaItem: String
    val emptyAgendaMsg: String
    val timeBlockLabel: String

    // Notes & Idea Vault
    val notesTitle: String
    val notesTabAll: String
    val notesTabInbox: String
    val notesTabVault: String
    val groupLabel: String
    val subgroupLabel: String
    val tagsLabel: String
    val tagsPlaceholder: String
    val groupInbox: String
    val groupBusiness: String
    val groupPersonal: String
    val groupIdeas: String
    val vaultStatusCaptured: String
    val vaultStatusExploring: String
    val vaultStatusReady: String
    val newNote: String
    val editNote: String
    val pinNote: String
    val unpinNote: String
    val pinnedSection: String
    val subgroupsTitle: String
    val emptyNotesMsg: String
    val noteBodyPlaceholder: String
    val noteDeletedMsg: String

    // Projects & Kanban
    val projectsTitle: String
    val newProject: String
    val projectDescLabel: String
    val dueDateLabel: String
    val tabOverview: String
    val tabKanban: String
    val tabSubprojects: String
    val statusTodo: String
    val statusInProgress: String
    val statusBlocked: String
    val statusDone: String
    val phasesAndMilestones: String
    val addProjectTask: String
    val moveStatus: String
    val dragHint: String
    val completionLabel: String
    val emptyProjectsMsg: String
    val tasksCountFormat: (Int, Int) -> String
    val addSubproject: String
    val subprojectTitleLabel: String

    // Finance
    val financeTitle: String
    val financeDisclaimer: String
    val monthlyTotal: String
    val monthlyBudget: String
    val remainingBudget: String
    val editBudget: String
    val addExpense: String
    val amountLabel: String
    val paymentMethodLabel: String
    val categoryTotals: String
    val recentExpenses: String
    val emptyExpensesMsg: String
    val catFood: String
    val catTransport: String
    val catHousing: String
    val catWork: String
    val catHealth: String
    val catLeisure: String
    val budgetSavedMsg: String
    val expenseAddedMsg: String

    // Health & Well-being
    val healthTitle: String
    val healthDisclaimer: String
    val healthPrivateBadge: String
    val logMeal: String
    val logWorkout: String
    val logSleep: String
    val logWeight: String
    val caloriesApproxLabel: String
    val durationMinLabel: String
    val sleepHoursLabel: String
    val weightKgLabel: String
    val approxNote: String
    val emptyHealthMsg: String

    // Habits, Learning Paths & Reviews
    val habitsTitle: String
    val addHabit: String
    val frequencyLabel: String
    val reminderLabel: String
    val streakFormat: (Int) -> String
    val xpTotalLabel: String
    val xpRulesTitle: String
    val xpRulesDesc: String
    val dailyReviewTitle: String
    val weeklyReviewTitle: String
    val reviewNeutralMsg: String
    val programmesTitle: String
    val sessionsCompletedFormat: (Int, Int) -> String
    val emptyHabitsMsg: String

    // Learn
    val learnTitle: String
    val readingProgressLabel: String
    val markSectionRead: String
    val articleCompleted: String
    val minReadFormat: (Int) -> String

    // Play (Business IQ Quiz)
    val playTitle: String
    val quizIntroTitle: String
    val quizIntroDesc: String
    val startQuiz: String
    val nextQuestion: String
    val finishQuiz: String
    val playAgain: String
    val questionProgressFormat: (Int, Int) -> String
    val correctLabel: String
    val incorrectLabel: String
    val finalScoreLabel: String
    val bestScoreLabel: String

    // Prayer & Adhkar (Optional)
    val prayerTitle: String
    val prayerDisabledTitle: String
    val prayerDisabledDesc: String
    val enablePrayerModule: String
    val prayerDemoBadge: String
    val prayerDemoDisclaimer: String
    val cityLabel: String
    val adhkarSectionTitle: String
    val editSchedule: String

    // Profile, Privacy & Data
    val profileTitle: String
    val languageLabel: String
    val themeLabel: String
    val themeLight: String
    val themeDark: String
    val themeSystem: String
    val timezoneLabel: String
    val notificationsLabel: String
    val modulesTitle: String
    val moduleHealthLabel: String
    val modulePrayerLabel: String
    val moduleFinanceLabel: String
    val dataPrivacyTitle: String
    val exportJson: String
    val exportCsv: String
    val resetDemoData: String
    val resetDemoConfirm: String
    val deleteAllData: String
    val deleteAllConfirm: String
    val dataResetDone: String
    val dataDeletedDone: String
    val exportReadyMsg: String
    val editName: String
    val levelLabel: (Int) -> String
    val reducedMotionNote: String
}

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.EN -> StringsEn
    AppLanguage.FR -> StringsFr
    AppLanguage.AR -> StringsAr
    AppLanguage.DAR -> StringsDar
}
