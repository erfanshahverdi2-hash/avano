package com.avano.ui.screens.exercises

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.avano.audio.AudioPlayer
import com.avano.audio.NoteNames
import com.avano.audio.TonePlayer
import com.avano.audio.VoiceRecorder
import com.avano.data.local.entity.ExerciseEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

private data class Interval(val name: String, val semitones: Int)
private val INTERVALS = listOf(
    Interval("پنجم کامل (P5)", 7),
    Interval("هشت‌گانه (P8)", 12),
    Interval("سوم بزرگ (M3)", 4),
    Interval("ششم بزرگ (M6)", 9),
    Interval("چهارم کامل (P4)", 5)
)

/** Ear training: play a random interval, user identifies it. */
@Composable
fun IntervalTrainer(exercise: ExerciseEntity, onComplete: () -> Unit) {
    val tone = remember { TonePlayer() }
    val scope = rememberCoroutineScope()
    var current by remember { mutableStateOf<Interval?>(null) }
    var answered by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) { onDispose { tone.stop() } }

    val options = remember(current) {
        (listOfNotNull(current) + INTERVALS.filter { it != current }).shuffled()
    }

    Column {
        Text("فاصله را گوش کن و نام آن را انتخاب کن.", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = {
                val iv = INTERVALS.random()
                current = iv; answered = null
                scope.launch {
                    tone.play(NoteNames.freqOf(-12), 500) // root A3-ish
                    delay(650)
                    tone.play(NoteNames.freqOf(-12 + iv.semitones), 700)
                }
            }) {
                Icon(Icons.Default.PlayArrow, null)
                Spacer(Modifier.width(4.dp))
                Text("پخش فاصله")
            }
        }
        Spacer(Modifier.height(12.dp))
        options.forEach { iv ->
            OutlinedButton(
                onClick = {
                    answered = iv.name
                    if (iv.name == current?.name) onComplete()
                },
                enabled = current != null,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) { Text(iv.name) }
        }
        answered?.let {
            Text(
                if (it == current?.name) "✅ درست!" else "❌ درست: ${current?.name}",
                color = if (it == current?.name) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
        }
    }
}

/** Note reading: hear/see a note, pick its solfège syllable (fixed-do on C major). */
@Composable
fun NoteTrainer(exercise: ExerciseEntity, onComplete: () -> Unit) {
    val tone = remember { TonePlayer() }
    var current by remember { mutableStateOf<Pair<String, Double>?>(null) }
    var answered by remember { mutableStateOf<String?>(null) }

    val notes = remember {
        listOf(
            "do" to 261.63, "re" to 293.66, "mi" to 329.63, "fa" to 349.23,
            "sol" to 392.00, "la" to 440.00, "si" to 493.88
        )
    }

    DisposableEffect(Unit) { onDispose { tone.stop() } }

    Column {
        Text("نت را بشنو و هجای درست را انتخاب کن.", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(10.dp))
        Button(onClick = {
            val n = notes.random()
            current = n; answered = null
            tone.play(n.second, 700)
        }) { Text("پخش نت") }
        Spacer(Modifier.height(12.dp))
        val cols = notes.map { it.first }.shuffled()
        Column {
            cols.chunked(4).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { syl ->
                        OutlinedButton(
                            onClick = {
                                answered = syl
                                if (syl == current?.first) onComplete()
                            },
                            enabled = current != null,
                            modifier = Modifier.weight(1f)
                        ) { Text(syl) }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
        answered?.let {
            Text(
                if (it == current?.first) "✅ درست!" else "❌ درست: ${current?.first}",
                color = if (it == current?.first) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
        }
    }
}

/** Voice drill: record the passage with the mic, play it back, then self-mark done. */
@Composable
fun VoiceDrill(
    exercise: ExerciseEntity,
    hasMicPermission: Boolean,
    onRequestMic: () -> Unit,
    onComplete: () -> Unit
) {
    val context = LocalContext.current
    val recorder = remember { VoiceRecorder(context) }
    val player = remember { AudioPlayer() }
    val scope = rememberCoroutineScope()

    var recording by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }
    var elapsed by remember { mutableStateOf(0) }
    var recorded by remember { mutableStateOf<File?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            recorder.release()
            player.release()
        }
    }

    LaunchedEffect(recording) {
        if (recording) {
            while (recording) { delay(1000); elapsed++ }
        }
    }

    Column {
        if (!exercise.passage.isNullOrBlank()) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "«${exercise.passage}»",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        if (!hasMicPermission) {
            Button(onClick = onRequestMic, modifier = Modifier.fillMaxWidth()) { Text("اجازهٔ میکروفون") }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilledTonalButton(
                    onClick = {
                        if (recording) {
                            recorded = recorder.stop()
                            recording = false
                        } else {
                            elapsed = 0
                            recorded = null
                            player.stop(); playing = false
                            recorded = recorder.start()
                            recording = recorded != null
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(if (recording) Icons.Default.Stop else Icons.Default.Mic, null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (recording) "توقف ($elapsed s)" else "شروع ضبط")
                }
            }

            recorded?.let { file ->
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = {
                            if (playing) { player.stop(); playing = false }
                            else {
                                player.play(file, onFinished = { playing = false })
                                playing = true
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(if (playing) Icons.Default.Stop else Icons.Default.PlayArrow, null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (playing) "توقف پخش" else "پخش ضبط")
                    }
                    IconButton(onClick = {
                        player.stop(); playing = false
                        file.delete()
                        recorded = null
                    }) {
                        Icon(Icons.Default.Delete, "حذف", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onComplete, modifier = Modifier.fillMaxWidth()) {
            Text("این تمرین را انجام دادم ✓")
        }
    }
}
