package com.avano.ui.screens.exercises

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.avano.audio.LivePitch
import com.avano.audio.MicPitchStream
import com.avano.audio.NoteNames
import com.avano.data.local.entity.ExerciseEntity
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private val REQUIRED_IN_TUNE_MS = 1500L
private val TOLERANCE_CENTS = 50

@Composable
fun PitchTrainer(
    exercise: ExerciseEntity,
    hasMicPermission: Boolean,
    onRequestMic: () -> Unit,
    onComplete: () -> Unit
) {
    val target = exercise.targetFreqHz ?: 440.0
    val scope = rememberCoroutineScope()
    var listening by remember { mutableStateOf(false) }
    var live by remember { mutableStateOf<LivePitch?>(null) }
    var inTuneMs by remember { mutableStateOf(0L) }
    var achieved by remember { mutableStateOf(false) }
    val stream = remember { MicPitchStream(scope) }

    DisposableEffect(Unit) { onDispose { stream.stop() } }

    Column {
        Text("نت هدف: ${exercise.targetNote ?: "A4"} (${target.roundToInt()} Hz)",
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))

        val cents = live?.note?.centsOff
        // Gauge: -50..+50 cents
        Box(
            Modifier
                .fillMaxWidth()
                .height(16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            // center target line
            Box(Modifier.align(Alignment.Center).width(2.dp).fillMaxHeight()
                .background(MaterialTheme.colorScheme.primary))
            if (cents != null) {
                val frac = (cents.coerceIn(-TOLERANCE_CENTS, TOLERANCE_CENTS) + TOLERANCE_CENTS) / (2f * TOLERANCE_CENTS)
                Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = (frac * 280).dp.coerceIn(0.dp, 280.dp))
                        .size(width = 10.dp, height = 16.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (abs(cents) <= TOLERANCE_CENTS) MaterialTheme.colorScheme.primary else Color(0xFFFF7A9C))
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("بم‌تر", style = MaterialTheme.typography.bodySmall)
            Text(
                live?.note?.let { "${it.label}  (${if (it.centsOff >= 0) "+" else ""}${it.centsOff} سنت)" } ?: "—",
                style = MaterialTheme.typography.bodyMedium
            )
            Text("زیرتر", style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(12.dp))
        if (!hasMicPermission) {
            Button(onClick = onRequestMic, modifier = Modifier.fillMaxWidth()) { Text("اجازهٔ میکروفون") }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilledTonalButton(onClick = {
                    if (listening) { stream.stop(); listening = false }
                    else {
                        inTuneMs = 0
                        stream.start { p ->
                            live = p
                            val ok = p.freqHz != null && NoteNames.inTune(p.freqHz, target, TOLERANCE_CENTS)
                            if (ok && !achieved) {
                                inTuneMs += 60
                                if (inTuneMs >= REQUIRED_IN_TUNE_MS) { achieved = true; onComplete() }
                            } else if (!ok) {
                                inTuneMs = 0
                            }
                        }
                        listening = true
                    }
                }, modifier = Modifier.weight(1f)) {
                    Text(if (listening) "توقف" else "شروع")
                }
            }
            Spacer(Modifier.height(8.dp))
            val progress = (inTuneMs.toFloat() / REQUIRED_IN_TUNE_MS).coerceIn(0f, 1f)
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)))
            Spacer(Modifier.height(8.dp))
            when {
                achieved -> Text("✅ آفرین! نت را دقیق گرفتی.", color = MaterialTheme.colorScheme.primary)
                listening -> Text("نت هدف را با صدایت بگیر و پایدار نگه‌دار…", style = MaterialTheme.typography.bodySmall)
                else -> Text("برای تمرین «شروع» را بزن.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
