package com.avano.ui.screens.module

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.avano.data.local.entity.ModuleEntity
import com.avano.data.repository.LessonState
import com.avano.data.repository.LessonWithState
import com.avano.di.AppContainer
import com.avano.ui.common.AppTopBar
import com.avano.ui.common.LevelBadge
import kotlinx.coroutines.launch

@Composable
fun ModuleScreen(
    container: AppContainer,
    moduleId: String,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit
) {
    var module by remember { mutableStateOf<ModuleEntity?>(null) }
    var lessons by remember { mutableStateOf<List<LessonWithState>>(emptyList()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(moduleId) {
        module = container.contentRepository.module(moduleId)
        lessons = container.contentRepository.lessonsWithState(moduleId)
    }

    Scaffold(topBar = { AppTopBar(module?.title ?: "", onBack) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            module?.let { m ->
                Column(Modifier.padding(16.dp)) {
                    Text(m.description, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    LevelBadge(m.level)
                }
                HorizontalDivider()
            }
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(lessons, key = { it.lesson.lessonId }) { item ->
                    LessonRow(item) {
                        if (item.state != LessonState.LOCKED) onOpenLesson(item.lesson.lessonId)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LessonRow(item: LessonWithState, onClick: () -> Unit) {
    val planned = item.lesson.planned
    val locked = item.state == LessonState.LOCKED
    Card(
        onClick = onClick,
        enabled = !locked,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            val icon = when {
                planned -> Icons.Default.Schedule
                item.state == LessonState.COMPLETED -> Icons.Default.CheckCircle
                item.state == LessonState.LOCKED -> Icons.Default.Lock
                else -> Icons.Default.PlayCircle
            }
            Icon(icon, null, tint = if (locked) MaterialTheme.colorScheme.onSurfaceVariant
                else if (item.state == LessonState.COMPLETED) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(item.lesson.title, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                if (planned) {
                    Text("این درس در نسخه‌های بعدی افزوده می‌شود",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    LevelBadge(item.lesson.level)
                } else {
                    Text("${item.lesson.level.labelFa} • حدود ${item.lesson.estMinutes} دقیقه",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (planned) {
                Text("به‌زودی", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else if (item.state == LessonState.IN_PROGRESS) {
                Text("ادامه", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
