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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.avano.data.local.entity.ModuleEntity
import com.avano.di.AppContainer
import com.avano.ui.common.AnimatedBrandBackground
import com.avano.ui.common.GradientButton
import com.avano.ui.common.LevelBadge
import com.avano.ui.common.toAccentColor
import com.avano.ui.theme.accentGradient
import com.avano.ui.theme.adminGradient
import com.avano.ui.theme.progressGradient
import com.avano.ui.theme.scienceGradient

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

    LaunchedEffect(modules.size) {
        progress = container.contentRepository.overallProgress()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("آوانو", fontWeight = FontWeight.ExtraBold)
                },
                actions = {
                    IconButton(onClick = onOpenScience) { Icon(Icons.Default.MenuBook, "کتابخانه علمی") }
                    IconButton(onClick = onOpenAdmin) { Icon(Icons.Default.AutoAwesome, "مدیریت محتوا با AI") }
                    IconButton(onClick = onOpenProfile) { Icon(Icons.Default.Person, "پروفایل") }
                    IconButton(onClick = onOpenSettings) { Icon(Icons.Default.Settings, "تنظیمات") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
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
                AnimatedBrandBackground(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(22.dp)) {
                        Text("آوانو", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text("آموزش فن بیان، گویندگی و دوبلاژ", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "از مبتدی تا فوق‌حرفه‌ای — سلفژ، صداسازی، نت‌شناسی، صداشناسی + کتابخانه علمی حنجره",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }

            item {
                val (completed, total, moduleCount) = progress
                val frac = if (total > 0) completed.toFloat() / total else 0f
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(progressGradient())
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Insights, null, tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text("پیشرفت کلی شما", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("$completed از $total درس تکمیل شد • $moduleCount بخش فعال",
                            style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { frac },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.28f)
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
                GradientButton(onClick = onOpenScience, modifier = Modifier.fillMaxWidth(), brush = scienceGradient()) {
                    Icon(Icons.Default.MenuBook, null, tint = Color.White)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("کتابخانه علمی", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("حنجره‌شناسی و فیزیولوژی آوا (آفلاین)", color = Color.White.copy(alpha = 0.92f), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item {
                Text("بخش‌های آموزشی", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }

            items(modules, key = { it.moduleId }) { module ->
                ModuleCard(module, onClick = { onOpenModule(module.moduleId) })
            }

            item {
                GradientButton(onClick = onOpenAdmin, modifier = Modifier.fillMaxWidth(), brush = adminGradient()) {
                    Icon(Icons.Default.AutoAwesome, null, tint = Color.White)
                    Spacer(Modifier.width(12.dp))
                    Text("پنل ادمین — تولید درس/آزمون/تمرین با AI", color = Color.White, fontWeight = FontWeight.SemiBold)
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
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accentGradient(module.accentHex)),
                contentAlignment = Alignment.Center
            ) { Icon(iconFor(module.iconKey), null, tint = Color.White) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(module.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text(module.subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                LevelBadge(module.level)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = accent)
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
