package com.avano.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.avano.ai.GenLesson
import com.avano.ai.LessonJson
import com.avano.data.local.entity.ExerciseEntity
import com.avano.data.local.entity.Level
import com.avano.data.local.entity.ModuleEntity
import com.avano.data.local.entity.QuizQuestionEntity
import com.avano.di.AppContainer
import com.avano.ui.common.AppTopBar
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(container: AppContainer, onBack: () -> Unit) {
    var modules by remember { mutableStateOf<List<ModuleEntity>>(emptyList()) }
    var selectedModule by remember { mutableStateOf<ModuleEntity?>(null) }
    var level by remember { mutableStateOf(Level.BEGINNER) }
    var topic by remember { mutableStateOf("") }

    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var preview by remember { mutableStateOf<GenLesson?>(null) }
    var saved by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        selectedModule = container.contentRepository.observeModules().first().also { modules = it }.firstOrNull()
    }

    Scaffold(topBar = { AppTopBar("مدیریت محتوا با AI", onBack) }) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                "این پنل، نقش «ادمین» را به هوش مصنوعی داخلی می‌سپارد: موضوع و سطح را بده، درس + آزمون + تمرین تولید و به کتابخانهٔ آفلاین اضافه می‌شود. نیازمند اینترنت و کلید AI (در تنظیمات) است.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))

            if (modules.isNotEmpty()) {
                SimpleDropdown(
                    label = "ماژول",
                    options = modules.map { it.moduleId to it.title },
                    selected = selectedModule?.moduleId,
                    onSelect = { id -> selectedModule = modules.firstOrNull { it.moduleId == id } }
                )
                Spacer(Modifier.height(12.dp))
            }

            SimpleDropdown(
                label = "سطح",
                options = Level.entries.map { it.name to it.labelFa },
                selected = level.name,
                onSelect = { name -> level = Level.valueOf(name) }
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = topic,
                onValueChange = { topic = it },
                label = { Text("موضوع درس") },
                placeholder = { Text("مثلاً: کنترل لرزش صدا") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    val m = selectedModule ?: return@Button
                    if (topic.isBlank()) { error = "موضوع را وارد کن."; return@Button }
                    busy = true; error = null; preview = null; saved = false
                    scope.launch {
                        val gen = container.aiClient.generateLessonPackage(m.title, topic, level.labelFa)
                        busy = false
                        if (gen == null) error = "تولید ناموفق بود. کلید AI/اینترنت را در تنظیمات بررسی کن."
                        else preview = gen
                    }
                },
                enabled = !busy && selectedModule != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text("تولید درس با AI")
            }

            error?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            preview?.let { g ->
                Spacer(Modifier.height(20.dp))
                HorizontalDivider()
                Spacer(Modifier.height(16.dp))
                Text("پیش‌نمایش", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(g.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(g.body, style = MaterialTheme.typography.bodyMedium)
                        g.questions?.let { qs ->
                            Spacer(Modifier.height(12.dp))
                            Text("سؤالات (${qs.size})", style = MaterialTheme.typography.titleSmall)
                            qs.forEachIndexed { i, qu ->
                                Spacer(Modifier.height(6.dp))
                                Text("${i + 1}. ${qu.prompt}")
                                qu.options.forEachIndexed { oi, opt ->
                                    val mark = if (oi == qu.correctIndex) "✅ " else "   "
                                    Text("$mark$opt", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        g.exercises?.let { es ->
                            Spacer(Modifier.height(12.dp))
                            Text("تمرین‌ها (${es.size})", style = MaterialTheme.typography.titleSmall)
                            es.forEach { e ->
                                Spacer(Modifier.height(4.dp))
                                Text("• ${e.title} (${e.type})", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        val m = selectedModule ?: return@Button
                        val ts = System.currentTimeMillis()
                        val questions = (g.questions ?: emptyList()).mapIndexed { i, qu ->
                            val opts = qu.options.filter { it.isNotBlank() }.ifEmpty { listOf("—") }.take(4)
                            QuizQuestionEntity(
                                questionId = "genq-$ts-$i",
                                lessonId = "temp",
                                prompt = qu.prompt,
                                options = opts,
                                correctIndex = qu.correctIndex.coerceIn(0, opts.size - 1),
                                orderIndex = i
                            )
                        }
                        val exercises = (g.exercises ?: emptyList()).mapIndexed { i, e ->
                            ExerciseEntity(
                                exerciseId = "genex-$ts-$i",
                                moduleId = m.moduleId,
                                lessonId = "temp",
                                title = e.title.ifBlank { "تمرین" },
                                instructions = e.instructions,
                                type = LessonJson.toExerciseType(e.type),
                                level = level,
                                orderIndex = i,
                                targetFreqHz = noteFreq(e.targetNote),
                                targetNote = e.targetNote,
                                passage = e.passage
                            )
                        }
                        busy = true
                        scope.launch {
                            container.contentRepository.addGeneratedLesson(
                                module = m, title = g.title, body = g.body, level = level,
                                questions = questions, exercises = exercises
                            )
                            busy = false
                            saved = true
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("افزودن به کتابخانه") }

                if (saved) {
                    Spacer(Modifier.height(8.dp))
                    Text("✅ به کتابخانهٔ ماژول «${selectedModule?.title}» اضافه شد.",
                        color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

private fun noteFreq(note: String?): Double? = when (note?.trim()) {
    "C4" -> 261.63; "D4" -> 293.66; "E4" -> 329.63; "F4" -> 349.23
    "G4" -> 392.00; "A4" -> 440.00; "B4" -> 493.88; "C5" -> 523.25
    else -> null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimpleDropdown(
    label: String,
    options: List<Pair<String, String>>,
    selected: String?,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selected }?.second ?: label
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (value, text) ->
                DropdownMenuItem(text = { Text(text) }, onClick = { onSelect(value); expanded = false })
            }
        }
    }
}
