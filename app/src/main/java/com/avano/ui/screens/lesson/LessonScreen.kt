package com.avano.ui.screens.lesson

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.avano.data.local.entity.LessonEntity
import com.avano.di.AppContainer
import com.avano.ui.common.AppTopBar
import com.avano.ui.common.LevelBadge
import kotlinx.coroutines.launch

@Composable
fun LessonScreen(
    container: AppContainer,
    lessonId: String,
    onBack: () -> Unit,
    onStartQuiz: () -> Unit
) {
    var lesson by remember { mutableStateOf<LessonEntity?>(null) }
    var extra by remember { mutableStateOf<String?>(null) }
    var generating by remember { mutableStateOf(false) }
    var genError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(lessonId) { lesson = container.contentRepository.lesson(lessonId) }

    Scaffold(topBar = { AppTopBar(lesson?.title ?: "درس", onBack) }) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            lesson?.let { l ->
                LevelBadge(l.level)
                Spacer(Modifier.height(12.dp))
                Text(l.body, style = MaterialTheme.typography.bodyLarge)

                if (extra != null) {
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))
                    Text("محتوای تکمیلی (AI)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(extra!!, style = MaterialTheme.typography.bodyMedium)
                }

                genError?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(Modifier.height(20.dp))
                OutlinedButton(
                    onClick = {
                        generating = true; genError = null
                        scope.launch {
                            val mod = container.contentRepository.module(l.moduleId)
                            val text = container.aiClient.generateLesson(
                                mod?.title ?: "", l.title, l.level.labelFa
                            )
                            generating = false
                            if (text.isNullOrBlank()) genError =
                                "تولید آنلاین در دسترس نیست (اینترنت یا کلید AI را در تنظیمات بررسی کنید)."
                            else extra = (extra?.plus("\n\n") ?: "") + text
                        }
                    },
                    enabled = !generating,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (generating) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Text("تولید محتوای بیشتر با AI (نیازمند اینترنت)")
                }

                Spacer(Modifier.height(20.dp))
                Button(onClick = onStartQuiz, modifier = Modifier.fillMaxWidth()) {
                    Text("شروع آزمون این درس")
                }
            } ?: run { CircularProgressIndicator() }
        }
    }
}
