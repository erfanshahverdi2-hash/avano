package com.avano.ui.screens.quiz

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.avano.data.local.entity.QuizQuestionEntity
import com.avano.di.AppContainer
import com.avano.ui.common.AppTopBar
import kotlinx.coroutines.launch

@Composable
fun QuizScreen(
    container: AppContainer,
    lessonId: String,
    onBack: () -> Unit,
    onGoToExercises: (String) -> Unit
) {
    var questions by remember { mutableStateOf<List<QuizQuestionEntity>>(emptyList()) }
    var moduleId by remember { mutableStateOf<String?>(null) }
    val answers = remember { mutableStateMapOf<String, Int>() }
    var submitted by remember { mutableStateOf(false) }
    var score by remember { mutableStateOf(0) }
    var showResult by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(lessonId) {
        val lesson = container.contentRepository.lesson(lessonId)
        moduleId = lesson?.moduleId
        questions = container.contentRepository.quizForLesson(lessonId)
    }

    Scaffold(topBar = { AppTopBar("آزمون", onBack) }) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (questions.isEmpty()) {
                Text("این درس هنوز سؤال آزمون ندارد.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { onGoToExercises(moduleId ?: "") }, modifier = Modifier.fillMaxWidth()) {
                    Text("رفتن به تمرین‌ها")
                }
                return@Column
            }

            Text("به همهٔ سؤال‌ها پاسخ دهید تا آزمون ثبت شود.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))

            questions.forEachIndexed { qi, q ->
                Card(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("${qi + 1}. ${q.prompt}", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        q.options.forEachIndexed { oi, opt ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .selectable(
                                        selected = answers[q.questionId] == oi,
                                        enabled = !submitted,
                                        onClick = { answers[q.questionId] = oi }
                                    )
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = answers[q.questionId] == oi, onClick = null)
                                Spacer(Modifier.width(8.dp))
                                Text(opt)
                            }
                        }
                        if (submitted) {
                            val correct = answers[q.questionId] == q.correctIndex
                            Text(
                                if (correct) "✅ درست" else "❌ پاسخ درست: ${q.options[q.correctIndex]}",
                                color = if (correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    val allAnswered = questions.all { answers.containsKey(it.questionId) }
                    if (!allAnswered) return@Button
                    val s = questions.count { answers[it.questionId] == it.correctIndex }
                    score = s
                    submitted = true
                    val passed = s * 1.0 / questions.size >= 0.7
                    if (passed) {
                        scope.launch {
                            container.progressRepository.markQuizPassed(lessonId, s * 100 / questions.size)
                        }
                    }
                    showResult = true
                },
                enabled = !submitted,
                modifier = Modifier.fillMaxWidth()
            ) { Text("ثبت پاسخ‌ها") }
        }
    }

    if (showResult) {
        val passed = score * 1.0 / questions.size >= 0.7
        AlertDialog(
            onDismissRequest = { if (!passed) showResult = false },
            title = { Text(if (passed) "آفرین! قبول شدید" else "دوباره تلاش کنید") },
            text = { Text("نمرهٔ شما: $score از ${questions.size}") },
            confirmButton = {
                if (passed) {
                    Button(onClick = { onGoToExercises(moduleId ?: "") }) { Text("برو به تمرین‌ها") }
                } else {
                    Button(onClick = {
                        submitted = false; answers.clear(); showResult = false
                    }) { Text("تلاش دوباره") }
                }
            }
        )
    }
}
