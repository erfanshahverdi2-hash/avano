package com.avano.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.avano.data.local.entity.ModuleEntity
import com.avano.di.AppContainer
import com.avano.ui.common.LevelBadge
import com.avano.ui.common.toAccentColor
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    container: AppContainer,
    onOpenModule: (String) -> Unit,
    onOpenDiet: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenScience: () -> Unit
) {
    val modules by container.contentRepository.observeModules()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    var progress by remember { mutableStateOf(Triple(0, 0, 0)) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(modules.size) {
        progress = container.contentRepository.overallProgress()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("آوانو", fontWeight = FontWeight.ExtraBold) },
                actions = {
                    IconButton(onClick = onOpenScience) { Icon(Icons.Default.MenuBook, "کتابخانه علمی") }
                    IconButton(onClick = onOpenAdmin) { Icon(Icons.Default.AutoAwesome, "مدیریت محتوا با AI") }
                    IconButton(onClick = onOpenProfile) { Icon(Icons.Default.Person, "پروفایل") }
                    IconButton(onClick = onOpenSettings) { Icon(Icons.Default.Settings, "تنظیمات") }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(Modifier.fillMaxWidth()) {
                    Text("آموزش فن بیان، گویندگی و دوبلاژ", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(4.dp))
                    Text("از مبتدی تا فوق‌حرفه‌ای — سلفژ، صداسازی، نت‌شناسی و صداشناسی",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            item {
                val (completed, total, moduleCount) = progress
                val frac = if (total > 0) completed.toFloat() / total else 0f
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("پیشرفت کلی شما", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text("$completed از $total درس تکمیل شد • $moduleCount بخش فعال",
                            style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { frac },
                            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp))
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickAction("رژیم غذایی", Icons.Default.Restaurant, onOpenDiet, Modifier.weight(1f))
                    QuickAction("پروفایل", Icons.Default.Person, onOpenProfile, Modifier.weight(1f))
                    QuickAction("تنظیمات", Icons.Default.Tune, onOpenSettings, Modifier.weight(1f))
                }
            }

            item {
                FilledTonalButton(
                    onClick = onOpenScience,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    Icon(Icons.Default.MenuBook, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text("کتابخانه علمی — حنجره‌شناسی و فیزیولوژی آوا (آفلاین)")
                }
            }

            item { Text("بخش‌های آموزشی", style = MaterialTheme.typography.titleLarge) }

            items(modules, key = { it.moduleId }) { module ->
                ModuleCard(module, onClick = { onOpenModule(module.moduleId) })
            }

            item {
                OutlinedButton(onClick = onOpenAdmin, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.AutoAwesome, null)
                    Spacer(Modifier.width(8.dp))
                    Text("پنل ادمین — تولید درس/آزمون/تمرین با AI")
                }
            }

            item {
                Text(
                    "محتوای پایه آفلاین است. برای تولید درس بیشتر، در تنظیمات کلید AI را فعال کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun QuickAction(label: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FilledTonalButton(onClick = onClick, modifier = modifier, contentPadding = PaddingValues(vertical = 14.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null)
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModuleCard(module: ModuleEntity, onClick: () -> Unit) {
    val accent = module.accentHex.toAccentColor()
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) { Icon(iconFor(module.iconKey), null, tint = accent) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(module.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text(module.subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                LevelBadge(module.level)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null)
        }
    }
}

private fun iconFor(key: String): ImageVector = when (key) {
    "mic" -> Icons.Default.Mic
    "record" -> Icons.Default.FiberManualRecord
    "movie" -> Icons.Default.Movie
    "music" -> Icons.Default.MusicNote
    "graphic_eq" -> Icons.Default.GraphicEq
    "queue_music" -> Icons.Default.QueueMusic
    "hearing" -> Icons.Default.Hearing
    else -> Icons.Default.School
}
