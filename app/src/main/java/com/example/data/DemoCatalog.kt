package com.example.data

import androidx.annotation.DrawableRes
import com.example.R
import com.example.i18n.AppLanguage

data class DemoArticle(
    val id: String,
    @DrawableRes val imageRes: Int,
    val readMinutes: Int,
    val title: String,
    val category: String,
    val summary: String,
    val sections: List<String>
)

data class QuizQuestion(
    val id: Int,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

object DemoCatalog {
    fun articles(language: AppLanguage): List<DemoArticle> = when (language) {
        AppLanguage.FR -> listOf(
            DemoArticle(
                id = "focus_rituals",
                imageRes = R.drawable.img_learn_focus_1798732439052,
                readMinutes = 4,
                title = "Concevoir une matinée calme avant les écrans",
                category = "Focus",
                summary = "Comment protéger les 60 premières minutes pour clarifier votre priorité du jour.",
                sections = listOf(
                    "Commencez par une intention claire plutôt qu'une longue liste de notifications.",
                    "Séparez votre journée en trois blocs souples : Matin, Après-midi et Soir.",
                    "Notez les idées passagères dans la Capture rapide pour rester présent."
                )
            ),
            DemoArticle(
                id = "systems_goals",
                imageRes = R.drawable.img_learn_systems_1798732439412,
                readMinutes = 5,
                title = "Des systèmes simples plutôt que des objectifs rigides",
                category = "Systèmes",
                summary = "Découpez un grand projet en sous-projets visibles et étapes réalisables.",
                sections = listOf(
                    "Un tableau Kanban clair rend les blocages visibles sans surcharge.",
                    "Reliez les tâches terminées à une progression réelle pour garder confiance.",
                    "Révisez vos jalons chaque semaine en restant neutre et bienveillant."
                )
            ),
            DemoArticle(
                id = "gentle_habits",
                imageRes = R.drawable.img_learn_habits_1798732439836,
                readMinutes = 3,
                title = "Construire des habitudes durables sans culpabilité",
                category = "Habitudes",
                summary = "Pourquoi la régularité tranquille bat toujours la perfection.",
                sections = listOf(
                    "Réduisez une nouvelle habitude à sa version de 5 minutes pour faciliter le départ.",
                    "Les jours manqués sont des pauses normales, jamais des pénalités.",
                    "Célébrez chaque action terminée pour renforcer votre élan."
                )
            )
        )
        AppLanguage.AR -> listOf(
            DemoArticle(
                id = "focus_rituals",
                imageRes = R.drawable.img_learn_focus_1798732439052,
                readMinutes = 4,
                title = "تصميم صباح هادئ قبل الشاشات",
                category = "التركيز",
                summary = "كيف تحمي أول 60 دقيقة لتوضيح أهم أولوية في يومك.",
                sections = listOf(
                    "ابدأ بنية واضحة بدلاً من الانشغال بسيل الإشعارات.",
                    "قسّم يومك إلى ثلاث فترات مرنة: الصباح والظهيرة والمساء.",
                    "دوّن الأفكار العابرة في الالتقاط السريع لتحافظ على حضورك."
                )
            ),
            DemoArticle(
                id = "systems_goals",
                imageRes = R.drawable.img_learn_systems_1798732439412,
                readMinutes = 5,
                title = "أنظمة بسيطة بدلاً من أهداف مرهقة",
                category = "الأنظمة",
                summary = "قسّم المشروع الكبير إلى مشاريع فرعية واضحة ومراحل قابلة للتنفيذ.",
                sections = listOf(
                    "لوحة كانبان الواضحة تُظهر العوائق مبكراً دون تعقيد.",
                    "اربط المهام المكتملة بنسبة إنجاز حقيقية لبناء الثقة.",
                    "راجع المراحل أسبوعياً بأسلوب هادئ وغير قاسٍ."
                )
            ),
            DemoArticle(
                id = "gentle_habits",
                imageRes = R.drawable.img_learn_habits_1798732439836,
                readMinutes = 3,
                title = "بناء عادات مستدامة دون شعور بالذنب",
                category = "العادات",
                summary = "لماذا تتفوق الاستمرارية الهادئة دائماً على المثالية.",
                sections = listOf(
                    "ابدأ بالنسخة المصغرة ذات الخمس دقائق لتسهيل الانطلاق.",
                    "توقف يوم واحد ليس فشلاً ولا يستحق خصماً من نقاطك.",
                    "احتفل بكل خطوة مكتملة لتقوية الزخم."
                )
            )
        )
        AppLanguage.DAR -> listOf(
            DemoArticle(
                id = "focus_rituals",
                imageRes = R.drawable.img_learn_focus_1798732439052,
                readMinutes = 4,
                title = "كيفاش تبدا صباحك بهدوء قبل التليفون",
                category = "التركيز",
                summary = "خلي أول ساعة ديالك واضحة وبلا صداع باش تنظم نهارك.",
                sections = listOf(
                    "بدا بالأولوية وحدة واضحة قبل ما تحل الرسائل والإشعارات.",
                    "قسّم نهارك لتلاتة ديال الأوقات: الصباح والعشية والليل.",
                    "أي فكرة جاتك دغيا سجلها فالتقاط سريع ورجع لخدمتك."
                )
            ),
            DemoArticle(
                id = "systems_goals",
                imageRes = R.drawable.img_learn_systems_1798732439412,
                readMinutes = 5,
                title = "سيستيم خفيف أحسن من أهداف صعيبة",
                category = "النظام",
                summary = "فرّق المشروع الكبير لمهام صغار ومراحل باينين.",
                sections = listOf(
                    "لوحة كانبان كتوريك فين واقف بلا تعقيد.",
                    "كل مهمة كمّلتها كتزيد النسبة الحقيقية ديال المشروع.",
                    "دير مراجعة خفيفة كل سيمانة بلا ضغط على راسك."
                )
            ),
            DemoArticle(
                id = "gentle_habits",
                imageRes = R.drawable.img_learn_habits_1798732439836,
                readMinutes = 3,
                title = "عادات كيدومو بلا تأنيب ضمير",
                category = "العادات",
                summary = "المداومة بشوية بشوية ديما كتغلب الزربة والمثالية.",
                sections = listOf(
                    "بدا غير بـ 5 دقائق باش ما تعكزيش.",
                    "إلى فاتك نهار عادي جداً، ما كاين لا خصم لا مشكل.",
                    "فرح بكل خطوة صغيرة كتكملها."
                )
            )
        )
        AppLanguage.EN -> listOf(
            DemoArticle(
                id = "focus_rituals",
                imageRes = R.drawable.img_learn_focus_1798732439052,
                readMinutes = 4,
                title = "Designing a Calm Morning Before Screens",
                category = "Focus",
                summary = "How protecting your first 60 minutes turns reactive days into intentional ones.",
                sections = listOf(
                    "Start with one clear intention before opening chat or social notifications.",
                    "Group your day into three gentle blocks: Morning, Afternoon, and Evening.",
                    "Offload passing ideas into Quick Capture so your mind stays uncluttered."
                )
            ),
            DemoArticle(
                id = "systems_goals",
                imageRes = R.drawable.img_learn_systems_1798732439412,
                readMinutes = 5,
                title = "Calm Systems Beat Rigid Goals",
                category = "Systems",
                summary = "Turn big ambitions into visible subprojects, Kanban stages, and steady weekly progress.",
                sections = listOf(
                    "A simple Kanban board surfaces blockers early without overwhelming dashboards.",
                    "Derive progress percentages from completed tasks so momentum feels real and earned.",
                    "Review milestones once a week with neutral, practical reflection."
                )
            ),
            DemoArticle(
                id = "gentle_habits",
                imageRes = R.drawable.img_learn_habits_1798732439836,
                readMinutes = 3,
                title = "Building Lasting Habits Without Guilt",
                category = "Habits",
                summary = "Why steady five-minute actions outperform punishing streaks every time.",
                sections = listOf(
                    "Shrink any habit to a 5-minute starter version on busy days.",
                    "Treat missed days as ordinary pauses — never punish yourself or zero out XP.",
                    "Reward completed actions immediately with quiet, visible feedback."
                )
            )
        )
    }

    fun quizQuestions(language: AppLanguage): List<QuizQuestion> = when (language) {
        AppLanguage.FR -> listOf(
            QuizQuestion(1, "Quel est le meilleur moyen de valider une nouvelle idée de produit ?", listOf("Construire toute l'application pendant 6 mois", "Tester une page simple avec 10 vrais utilisateurs", "Imprimer des cartes de visite", "Attendre un design parfait"), 1, "Un petit test rapide réduit le risque et révèle ce que les gens valorisent vraiment."),
            QuizQuestion(2, "Quelle métrique montre le mieux la santé d'un projet actif ?", listOf("Le nombre de réunions", "Les tâches réellement terminées vers les jalons", "Le nombre d'heures passées sur le logo", "La longueur de la liste de souhaits"), 1, "Mesurer les tâches terminées garde la progression honnête et concrète."),
            QuizQuestion(3, "Quand vous êtes bloqué sur une tâche Kanban, que faire en premier ?", listOf("La supprimer", "La marquer « Bloqué » et noter la prochaine petite action", "Tout recommencer", "L'ignorer deux semaines"), 1, "Rendre le blocage visible permet de le résoudre calmement sans freiner le reste."),
            QuizQuestion(4, "Pourquoi séparer une journée en Matin, Après-midi et Soir ?", listOf("Pour travailler 14 heures", "Pour adapter les tâches exigeantes à votre énergie", "Pour remplir plus de cases", "Pour éviter les pauses"), 1, "Regrouper par moment réduit la fatigue décisionnelle et améliore la concentration."),
            QuizQuestion(5, "Quel est l'avantage principal d'une boîte de réception « Capture rapide » ?", listOf("Ne plus jamais réfléchir", "Éviter les interruptions en gardant l'idée pour plus tard", "Envoyer des e-mails automatiques", "Remplacer votre calendrier"), 1, "Capturer une idée en une ligne protège votre bloc de travail actuel."),
            QuizQuestion(6, "Quelle approche budgétaire reste la plus simple à tenir ?", listOf("Suivre vos catégories et revoir le total mensuel", "Deviner à la fin de l'année", "Ignorer les petites dépenses", "Changer de tableur chaque semaine"), 0, "Des totaux mensuels clairs par catégorie facilitent les décisions sans stress.")
        )
        AppLanguage.AR -> listOf(
            QuizQuestion(1, "ما هي أفضل طريقة لاختبار فكرة منتج جديد؟", listOf("بناء التطبيق الكامل لستة أشهر", "تجربة صفحة بسيطة مع 10 مستخدمين حقيقيين", "طباعة بطاقات العمل", "انتظار التصميم المثالي"), 1, "الاختبار السريع مع مستخدمين حقيقيين يقلل المخاطر ويكشف القيمة الفعلية."),
            QuizQuestion(2, "أي مؤشر يعكس فعلاً تقدّم المشروع؟", listOf("عدد الاجتماعات", "المهام المكتملة فعلياً نحو المراحل", "ساعات تعديل الشعار", "طول قائمة الأمنيات"), 1, "حساب المهام المكتملة يجعل نسبة الإنجاز صادقة وواضحة."),
            QuizQuestion(3, "عندما تتعطل مهمة في لوحة كانبان، ما التصرف الأفضل؟", listOf("حذفها", "تغيير حالتها إلى «متوقف» وتحديد الخطوة التالية", "إعادة المشروع من الصفر", "تجاهلها أسبوعين"), 1, "إظهار العائق بوضوح يساعدك على معالجته دون تعطيل بقية العمل."),
            QuizQuestion(4, "لماذا نقسّم اليوم إلى الصباح والظهيرة والمساء؟", listOf("للعمل 14 ساعة", "لمطابقة المهام المهمة مع مستوى طاقتك", "لملء مربعات أكثر", "لإلغاء الاستراحات"), 1, "تجميع المهام حسب فترة اليوم يقلل إرهاق القرارات."),
            QuizQuestion(5, "ما الفائدة الأساسية من «الالتقاط السريع»؟", listOf("تجاهل التفكير", "حفظ الفكرة فوراً دون قطع تركيزك الحالي", "إرسال رسائل تلقائية", "استبدال التقويم"), 1, "كتابة الفكرة في سطر واحد تحمي جلسة عملك الحالية."),
            QuizQuestion(6, "ما أبسط طريقة عملية لمتابعة الميزانية؟", listOf("تسجيل الفئات ومراجعة الإجمالي الشهري", "التخمين آخر السنة", "تجاهل المصاريف الصغيرة", "تغيير الأداة كل أسبوع"), 0, "وضوح إجمالي الشهر والفئات يساعد على قرارات هادئة.")
        )
        AppLanguage.DAR -> listOf(
            QuizQuestion(1, "شنو هي أحسن طريقة تجرب بيها فكرة مشروع جديد؟", listOf("تخدم 6 شهور فالسكات", "تجرب صفحة بسيطة مع 10 د الناس حقيقيين", "تطبع كارط فيزيت", "تسنى حتى يكون كلشي بيرفيكت"), 1, "تجربة صغيرة مع ناس حقيقيين كتوريك شنو خدام بلا ما تضيع الوقت."),
            QuizQuestion(2, "شنو اللي كيبين بالصح واش المشروع غادي مزيان؟", listOf("شحال د الاجتماعات", "المهام اللي كمّلتهم فعلاً", "شحال بقيتي فاللوغو", "طول الليستة"), 1, "الحساب بالمهام المكملة كيبين التقدم الحقيقي."),
            QuizQuestion(3, "إلى حبسات شي مهمة فكانبان شنو خاصك دير؟", listOf("تمسحها", "تبدلها لـ «حبسات» وتكتب الخطوة الصغيرة الجاية", "تعاود من الزيرو", "تنساها"), 1, "منين كيبان البلوكاج كتقدر تحلّو بسهولة."),
            QuizQuestion(4, "علاش كنقسمو النهار لصباح وعشية وليل؟", listOf("باش نخدمو بلا حبس", "باش نديرو كل مهمة فوقت الطاقة ديالها", "غير للديكور", "باش نلغيو الراحة"), 1, "هاد التقسيم كينقص الحيرة وكيعاونك تركز."),
            QuizQuestion(5, "شنو الدور ديال «التسجيل السريع»؟", listOf("ما تبقاش تفكر", "تسجل الفكرة دغيا وتبقى مركز فالخدمة ديالك", "يصيفط ميساجات", "يعوض الأجندة"), 1, "سطر واحد كيحمي التركيز ديالك بلا ما تضيع الفكرة."),
            QuizQuestion(6, "شنو هي أسهل طريقة تتابع بيها مصاريفك؟", listOf("تسجل الأنواع وتشوف مجموع الشهر", "تخمن آخر العام", "تنسى المصاريف الصغار", "تبدل الأبليكاسيون كل سيمانة"), 0, "المتابعة الشهرية البسيطة كتخليك واضح بلا ستريس.")
        )
        AppLanguage.EN -> listOf(
            QuizQuestion(1, "What is the best first step to validate a new product idea?", listOf("Build silently for 6 months", "Test a simple landing page with 10 real users", "Print business cards", "Wait for a flawless logo"), 1, "Small real-world tests reduce risk quickly and reveal what people genuinely value."),
            QuizQuestion(2, "Which signal best reflects real progress on an active project?", listOf("Number of meetings held", "Tasks actually moved to Done toward milestones", "Hours spent tweaking colors", "Length of your wishlist"), 1, "Counting completed tasks keeps completion percentages honest and actionable."),
            QuizQuestion(3, "When a Kanban card gets stuck, what is the smartest next move?", listOf("Delete the card", "Mark it Blocked and note the smallest unblocking action", "Restart the entire project", "Ignore it for two weeks"), 1, "Surfacing blockers clearly keeps the rest of the project moving smoothly."),
            QuizQuestion(4, "Why group today's tasks into Morning, Afternoon, and Evening?", listOf("To work 14 hours straight", "To match demanding work with your natural energy windows", "To add more checkboxes", "To skip breaks"), 1, "Time-blocking lowers decision fatigue and protects calm focus."),
            QuizQuestion(5, "What is the main benefit of a one-line Quick Capture field?", listOf("Never reviewing notes again", "Saving an idea instantly without breaking focus", "Automating emails", "Replacing your calendar"), 1, "Capturing thoughts into your Inbox keeps your current block distraction-free."),
            QuizQuestion(6, "Which budgeting habit is easiest to sustain long term?", listOf("Tracking category totals against a simple monthly budget", "Guessing at year end", "Ignoring small daily spends", "Switching spreadsheets weekly"), 0, "Simple monthly category totals give clear visibility without unnecessary friction.")
        )
    }
}
