package com.avano.ui.screens.science

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * Offline, in-app animated "visual lesson" of phonation: the vocal folds open under
 * subglottic pressure and close again via tissue elasticity + the Bernoulli effect,
 * and the resulting sound wave is drawn below. Speed/amplitude respond to an F0 slider.
 *
 * This is an educational animation (not a recorded video) so it stays fully offline
 * and adds no heavy media assets to the app.
 */
@Composable
fun VocalFoldVisualizer(modifier: Modifier = Modifier) {
    var f0 by remember { mutableStateOf(160f) } // fundamental frequency in Hz
    var phase by remember { mutableStateOf(0f) } // 0..1 across one open/close cycle

    LaunchedEffect(f0) {
        var last = 0L
        while (true) {
            val t = withFrameNanos { }
            if (last != 0L) {
                val dt = (t - last) / 1_000_000_000f
                val cyclesPerSecond = (f0 / 40f).coerceIn(1f, 6f) // visually slowed for clarity
                phase = (phase + dt * cyclesPerSecond) % 1f
            }
            last = t
        }
    }

    val open = sin(phase * 2f * PI.toFloat()) * 0.5f + 0.5f // 0..1 glottal opening

    Column(modifier) {
        Text("مدل تعاملی آوازدهی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
            "تارهای صوتی با فشار هوا باز و با کشسانی بافت + اثر برنولی دوباره بسته می‌شوند؛ همین چرخهٔ مکرر موج صوتی را می‌سازد.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))

        // Glottis (top view) opening and closing
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0E1A22))
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxGap = size.width * 0.16f
            val gap = maxGap * open
            val foldColor = Color(0xFFFF8FA3)
            val foldHeight = size.height * 0.56f
            val top = cy - foldHeight / 2f
            val foldWidth = cx - gap / 2f

            drawRoundRect(
                color = foldColor,
                topLeft = Offset(0f, top),
                size = Size(foldWidth, foldHeight),
                cornerRadius = CornerRadius(28f, 28f)
            )
            drawRoundRect(
                color = foldColor,
                topLeft = Offset(cx + gap / 2f, top),
                size = Size(foldWidth, foldHeight),
                cornerRadius = CornerRadius(28f, 28f)
            )

            // airflow arrow from below when the glottis is open
            if (open > 0.15f) {
                val arrowColor = Color(0xFF4FB8FF)
                val baseY = top + foldHeight + 6f
                val len = 26f * open
                drawLine(arrowColor, Offset(cx, baseY), Offset(cx, baseY - len), strokeWidth = 7f)
            }
        }

        Spacer(Modifier.height(12.dp))

        // Resulting sound wave
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(80.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0E1A22))
        ) {
            val midY = size.height / 2f
            val amp = size.height * 0.38f
            val cycles = (f0 / 40f).coerceIn(2f, 10f)
            val steps = 140
            val path = Path()
            for (i in 0..steps) {
                val x = size.width * i / steps
                val p = (i.toFloat() / steps) * cycles * 2f * PI.toFloat() + phase * 2f * PI.toFloat()
                val y = midY + sin(p) * amp
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, Color(0xFF16C79A), style = Stroke(width = 4f))
        }

        Spacer(Modifier.height(10.dp))
        Text(
            "فرکانس پایه (F0): ${f0.toInt()} هرتز • دورهٔ تناوب: ${(1000f / f0).toInt()} میلی‌ثانیه",
            style = MaterialTheme.typography.bodyMedium
        )
        Slider(
            value = f0,
            onValueChange = { f0 = it },
            valueRange = 80f..400f,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            "نکته: سرعت نمایش برای درک بهتر، آهسته‌تر از لرزش واقعی (صدها بار بر ثانیه) است.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
