package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.DemoArticle
import com.example.data.DemoCatalog
import com.example.ui.MainUiState
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.BadgePill
import com.example.ui.components.LifeCard
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.SageContainer
import com.example.ui.theme.SageSuccess

@Composable
fun LearnScreen(
    state: MainUiState,
    onAdvanceProgress: (String, Int) -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val articles = remember(language) { DemoCatalog.articles(language) }
    var activeArticle by remember { mutableStateOf<DemoArticle?>(null) }

    Box(
        modifier = Modifier.fillMaxSize().padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.learnTitle, style = MaterialTheme.typography.headlineMedium)
                    BadgePill(
                        text = strings.demoContentBadge,
                        containerColor = AmberContainer,
                        contentColor = AmberAccent,
                        icon = Icons.Rounded.AutoStories
                    )
                }
            }

            items(articles, key = { it.id }) { article ->
                val progress = state.articleProgress[article.id] ?: 0
                val previewPainter = if (LocalInspectionMode.current) painterResource(article.imageRes) else null
                LifeCard(onClick = { activeArticle = article }) {
                    AsyncImage(
                        model = article.imageRes,
                        contentDescription = article.title,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BadgePill(text = article.category)
                        Text(
                            text = strings.minReadFormat(article.readMinutes),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (progress >= 100) {
                            BadgePill(
                                text = strings.articleCompleted,
                                containerColor = SageContainer,
                                contentColor = SageSuccess,
                                icon = Icons.Rounded.CheckCircle
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(article.title, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = article.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.readingProgressLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$progress%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    AnimatedProgressBar(progress = progress / 100f, height = 6.dp)
                }
            }
        }
    }

    activeArticle?.let { article ->
        val progress = state.articleProgress[article.id] ?: 0
        AlertDialog(
            onDismissRequest = { activeArticle = null },
            title = { Text(article.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BadgePill(
                        text = strings.demoContentBadge,
                        containerColor = AmberContainer,
                        contentColor = AmberAccent
                    )
                    article.sections.forEachIndexed { idx, para ->
                        Text("${idx + 1}. $para", style = MaterialTheme.typography.bodyMedium)
                    }
                    AnimatedProgressBar(progress = progress / 100f)
                }
            },
            confirmButton = {
                if (progress < 100) {
                    Button(onClick = { onAdvanceProgress(article.id, progress) }) {
                        Text(strings.markSectionRead)
                    }
                } else {
                    Button(onClick = { activeArticle = null }) { Text(strings.done) }
                }
            },
            dismissButton = {
                TextButton(onClick = { activeArticle = null }) { Text(strings.close) }
            }
        )
    }
}

private enum class QuizStage { INTRO, PLAYING, SUMMARY }

@Composable
fun PlayScreen(
    state: MainUiState,
    onAwardAnswerXp: () -> Unit,
    onFinishQuiz: (Int) -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val questions = remember(language) { DemoCatalog.quizQuestions(language) }

    var stage by remember { mutableStateOf(QuizStage.INTRO) }
    var currentIdx by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier.fillMaxSize().padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.playTitle, style = MaterialTheme.typography.headlineMedium)
                    BadgePill(
                        text = "${strings.bestScoreLabel}: ${state.prefs.quizBestScore}/${questions.size}",
                        containerColor = AmberContainer,
                        contentColor = AmberAccent,
                        icon = Icons.Rounded.EmojiEvents
                    )
                }
            }

            when (stage) {
                QuizStage.INTRO -> {
                    item {
                        LifeCard {
                            Icon(
                                imageVector = Icons.Rounded.Quiz,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(strings.quizIntroTitle, style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = strings.quizIntroDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    currentIdx = 0
                                    selectedOption = null
                                    score = 0
                                    stage = QuizStage.PLAYING
                                },
                                modifier = Modifier.fillMaxWidth().testTag("start_quiz_button")
                            ) {
                                Text(strings.startQuiz)
                            }
                        }
                    }
                }

                QuizStage.PLAYING -> {
                    val q = questions[currentIdx]
                    item {
                        LifeCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = strings.questionProgressFormat(currentIdx + 1, questions.size),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text("$score / ${questions.size}", style = MaterialTheme.typography.labelSmall, color = AmberAccent)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            AnimatedProgressBar(progress = (currentIdx + 1).toFloat() / questions.size)
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(q.prompt, style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(14.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                q.options.forEachIndexed { idx, option ->
                                    val answered = selectedOption != null
                                    val isChosen = selectedOption == idx
                                    val isCorrect = idx == q.correctIndex
                                    val bg = when {
                                        !answered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                        isCorrect -> SageContainer
                                        isChosen && !isCorrect -> CoralContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                    }
                                    val border = when {
                                        answered && isCorrect -> SageSuccess
                                        answered && isChosen && !isCorrect -> CoralAlert
                                        else -> MaterialTheme.colorScheme.outline
                                    }
                                    Surface(
                                        onClick = {
                                            if (selectedOption == null) {
                                                selectedOption = idx
                                                if (idx == q.correctIndex) {
                                                    score++
                                                    onAwardAnswerXp()
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        color = bg,
                                        border = BorderStroke(1.dp, border),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("quiz_option_$idx")
                                    ) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }
                            }

                            if (selectedOption != null) {
                                val right = selectedOption == q.correctIndex
                                Spacer(modifier = Modifier.height(12.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (right) SageContainer else CoralContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = if (right) strings.correctLabel else strings.incorrectLabel,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (right) SageSuccess else CoralAlert
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(q.explanation, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        if (currentIdx < questions.lastIndex) {
                                            currentIdx++
                                            selectedOption = null
                                        } else {
                                            onFinishQuiz(score)
                                            stage = QuizStage.SUMMARY
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("quiz_next_button")
                                ) {
                                    Text(if (currentIdx < questions.lastIndex) strings.nextQuestion else strings.finishQuiz)
                                }
                            }
                        }
                    }
                }

                QuizStage.SUMMARY -> {
                    item {
                        LifeCard {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = AmberAccent
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(strings.finalScoreLabel, style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = "$score / ${questions.size}",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = {
                                        currentIdx = 0
                                        selectedOption = null
                                        score = 0
                                        stage = QuizStage.PLAYING
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(strings.playAgain)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
