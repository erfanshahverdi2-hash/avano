package com.avano.ui.screens.exercises

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.avano.data.local.entity.ExerciseEntity
import com.avano.di.AppContainer
import com.avano.ui.common.AppTopBar
import com.avano.ui.common.LevelBadge
import kotlinx.coroutines.launch

@Composable
fun ExercisesScreen(
    container: AppContainer,
    lessonId: String,
    onBack: () -> Unit,
    onFinished: () -> Unit
) {
    var exercises by remember { mutableStateOf<List<ExerciseEntity>>(emptyList()) }
    val done = remember { mutableStateListOf<String>() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasMicPermission = granted }

    LaunchedEffect(lessonId) {
        exercises = container.contentRepository.exercisesForLesson(lessonId)
    }

    val allDone = exercises.isNotEmpty() && done.size >= exercises.size

    Scaffold(topBar = { AppTopBar("تمرین‌ها", onBack) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        "همهٔ تمرین‌ها را انجام دهید تا این درس کامل شود و درس بعدی باز شود.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (exercises.isEmpty()) {
                    item { Text("این درس تمرینی ندارد.") }
                }
                items(exercises, key = { it.exerciseId }) { ex ->
                    val isDone = done.contains(ex.exerciseId)
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                Text(ex.title, style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                if (isDone) Icon(Icons.Default.CheckCircle, null,
                                    tint = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.height(4.dp))
                            LevelBadge(ex.level)
                            Spacer(Modifier.height(8.dp))
                            Text(ex.instructions, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(12.dp))

                            ExerciseInteraction(
                                exercise = ex,
                                hasMicPermission = hasMicPermission,
                                onRequestMic = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                                onComplete = { if (!done.contains(ex.exerciseId)) done.add(ex.exerciseId) }
                            )
                        }
                    }
                }
            }

            HorizontalDivider()
            Button(
                onClick = {
                    scope.launch {
                        container.progressRepository.markExercisesDone(lessonId)
                        onFinished()
                    }
                },
                enabled = allDone,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) { Text(if (allDone) "پایان درس و رفتن به درس بعدی" else "اول همهٔ تمرین‌ها را کامل کنید (${done.size}/${exercises.size})") }
        }
    }
}

@Composable
private fun ExerciseInteraction(
    exercise: ExerciseEntity,
    hasMicPermission: Boolean,
    onRequestMic: () -> Unit,
    onComplete: () -> Unit
) {
    when (exercise.type) {
        com.avano.data.local.entity.ExerciseType.PITCH ->
            PitchTrainer(exercise, hasMicPermission, onRequestMic, onComplete)
        com.avano.data.local.entity.ExerciseType.LISTENING ->
            IntervalTrainer(exercise, onComplete)
        com.avano.data.local.entity.ExerciseType.NOTE_READING ->
            NoteTrainer(exercise, onComplete)
        com.avano.data.local.entity.ExerciseType.RECORDING,
        com.avano.data.local.entity.ExerciseType.READING,
        com.avano.data.local.entity.ExerciseType.DUBBING,
        com.avano.data.local.entity.ExerciseType.TONGUE_TWISTER,
        com.avano.data.local.entity.ExerciseType.BREATH,
        com.avano.data.local.entity.ExerciseType.RHYTHM ->
            VoiceDrill(exercise, hasMicPermission, onRequestMic, onComplete)
    }
}
