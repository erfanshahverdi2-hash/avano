package com.avano.ui.screens.science

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.avano.science.ScienceArticle
import com.avano.science.ScienceLibrary
import com.avano.ui.common.AnimatedBrandBackground
import com.avano.ui.common.AppTopBar

@Composable
fun ScienceLibraryScreen(
    onBack: () -> Unit,
    onOpenArticle: (String) -> Unit
) {
    Scaffold(topBar = { AppTopBar("کتابخانه علمی", onBack) }) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AnimatedBrandBackground(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Text("حنجره‌شناسی و فیزیولوژی آوا", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "مرجع علمی آفلاین دربارهٔ آناتومی حنجره، ساختار تارهای صوتی، مکانیزم تولید صدا، کنترل زیر و بمی، تشدید و بهداشت صدا.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }
            items(ScienceLibrary.articles, key = { it.id }) { article ->
                ArticleCard(article) { onOpenArticle(article.id) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArticleCard(article: ScienceArticle, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AssistChip(onClick = onClick, label = { Text(article.tag) })
                Spacer(Modifier.width(8.dp))
                Text(
                    "${article.readMinutes} دقیقه مطالعه",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(article.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(article.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
