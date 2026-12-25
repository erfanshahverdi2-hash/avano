package com.avano.ui.screens.diet

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.avano.data.diet.DietEngine
import com.avano.data.diet.DietResult
import com.avano.data.local.entity.DietPlanEntity
import com.avano.data.local.entity.ProfileEntity
import com.avano.di.AppContainer
import com.avano.ui.common.AppTopBar
import com.avano.ui.common.SectionCard
import kotlinx.coroutines.launch

@Composable
fun DietScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onEditProfile: () -> Unit
) {
    var profile by remember { mutableStateOf<ProfileEntity?>(null) }
    var result by remember { mutableStateOf<DietResult?>(null) }
    var aiText by remember { mutableStateOf<String?>(null) }
    var generating by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        profile = container.profileRepository.profile()
        profile?.let { p ->
            val r = DietEngine.calculate(p)
            result = r
            container.profileRepository.savePlan(
                DietPlanEntity(
                    totalCalories = r.calories, proteinG = r.proteinG, carbsG = r.carbsG,
                    fatG = r.fatG, mealsJson = kotlinx.serialization.json.Json.encodeToString(
                        kotlinx.serialization.builtins.ListSerializer(
                            com.avano.data.diet.Meal.serializer()
                        ), r.meals
                    ),
                    source = "OFFLINE", createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    Scaffold(topBar = { AppTopBar("رژیم غذایی", onBack) }) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (profile == null) {
                Text("هنوز پروفایل نداری. برای شخصی‌سازی، پروفایلت را کامل کن.")
                Spacer(Modifier.height(12.dp))
                Button(onClick = onEditProfile) { Text("ساخت پروفایل") }
                return@Column
            }

            val r = result
            if (r == null) { CircularProgressIndicator(); return@Column }

            Text("برآورد روزانهٔ شما", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("${r.calories}", "کالری", Modifier.weight(1f))
                StatCard("${r.proteinG}g", "پروتئین", Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("${r.carbsG}g", "کربوهیدرات", Modifier.weight(1f))
                StatCard("${r.fatG}g", "چربی", Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Text("BMR ≈ ${r.bmr} kcal • TDEE ≈ ${r.tdee} kcal",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(Modifier.height(16.dp))
            r.meals.forEach { meal ->
                SectionCard(Modifier.padding(bottom = 12.dp)) {
                    Text(meal.slot, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    meal.items.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                }
            }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))

            OutlinedButton(
                onClick = {
                    generating = true; aiError = null
                    scope.launch {
                        val p = profile!!
                        val summary = "سن ${p.age}، قد ${p.heightCm}، وزن ${p.weightKg}، هدف ${p.goal}، " +
                            "فعالیت ${p.activity}، حساسیت‌ها: ${p.allergies.ifBlank { "ندارد" }}"
                        val text = container.aiClient.generateDiet(summary)
                        generating = false
                        if (text.isNullOrBlank()) aiError = "تولید آنلاین در دسترس نیست (اینترنت/کلید AI)."
                        else aiText = text
                    }
                },
                enabled = !generating,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (generating) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text("نسخهٔ شخصی‌سازی‌شده با AI (نیازمند اینترنت)")
            }
            aiError?.let { Spacer(Modifier.height(6.dp)); Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            aiText?.let {
                Spacer(Modifier.height(12.dp))
                SectionCard { Text(it, style = MaterialTheme.typography.bodyMedium) }
            }

            Spacer(Modifier.height(16.dp))
            Text(r.disclaimer, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    SectionCard(modifier) {
        Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}
