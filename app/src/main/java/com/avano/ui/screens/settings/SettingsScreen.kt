package com.avano.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.avano.di.AppContainer
import com.avano.ui.common.AppTopBar
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(container: AppContainer, onBack: () -> Unit) {
    val settings by container.prefs.aiSettingsFlow.collectAsStateWithLifecycle(
        initialValue = com.avano.data.settings.AiSettings()
    )
    val scope = rememberCoroutineScope()

    Scaffold(topBar = { AppTopBar("تنظیمات", onBack) }) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text("تولید محتوا با AI (اختیاری)", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "اپ بدون اینترنت هم کامل کار می‌کند. با فعال‌کردن این گزینه و وارد‌کردن کلید، " +
                    "می‌توانی درس/محتوای بیشتر به‌صورت آنلاین تولید کنی. هر سرویس سازگار با OpenAI کار می‌کند.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("فعال‌سازی تولید آنلاین", modifier = Modifier.weight(1f))
                Switch(
                    checked = settings.enabled,
                    onCheckedChange = { scope.launch { container.prefs.setEnabled(it) } }
                )
            }
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = settings.baseUrl,
                onValueChange = { scope.launch { container.prefs.setBaseUrl(it) } },
                label = { Text("Base URL") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = settings.model,
                onValueChange = { scope.launch { container.prefs.setModel(it) } },
                label = { Text("مدل") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = settings.apiKey,
                onValueChange = { scope.launch { container.prefs.setApiKey(it) } },
                label = { Text("کلید API") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))
            Text("درباره", style = MaterialTheme.typography.titleMedium)
            Text("آوانو • نسخهٔ ۰.۱.۰ — نمونهٔ اولیهٔ آموزشی.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
