package com.avano.ui.screens.science

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.avano.audio.TtsManager
import com.avano.science.ScienceLibrary
import com.avano.ui.common.AppTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScienceArticleScreen(
    articleId: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val article = remember(articleId) { ScienceLibrary.byId(articleId) }
    val tts = remember { TtsManager(context) }
    var speaking by remember { mutableStateOf(false) }
    DisposableEffect(Unit) { onDispose { tts.shutdown() } }

    Scaffold(topBar = { AppTopBar(article?.title ?: "مقاله", onBack) }) { padding ->
        if (article == null) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) { Text("مقاله یافت نشد") }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AssistChip(onClick = {}, label = { Text(article.tag) })
                    Spacer(Modifier.width(8.dp))
                    Text("${article.readMinutes} دقیقه", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(12.dp))
                Text(article.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(article.summary, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (speaking) {
                            tts.stop(); speaking = false
                        } else {
                            val full = buildString {
                                append(article.title).append(". ")
                                append(article.summary).append(". ")
                                article.sections.forEach { s ->
                                    append(s.heading).append(". ").append(s.body).append(" ")
                                }
                            }
                            tts.speak(full)
                            speaking = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(if (speaking) Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (speaking) "توقف پخش صوتی" else "پخش صوتی مقاله (TTS آفلاین)")
                }

                if (article.showVisualizer) {
                    Spacer(Modifier.height(20.dp))
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        VocalFoldVisualizer(Modifier.padding(16.dp))
                    }
                }

                Spacer(Modifier.height(20.dp))
                article.sections.forEach { s ->
                    Text(s.heading, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(s.body, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(16.dp))
                }

                if (article.references.isNotEmpty()) {
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))
                    Text("منابع و ارجاعات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    article.references.forEach { ref ->
                        Text(
                            "\u2022 $ref",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                }

                Text(
                    "این مطلب آموزشی است و جایگزین تشخیص پزشکی یا گفتاردرمانی نیست.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
