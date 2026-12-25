package com.avano.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.avano.data.local.entity.ProfileEntity
import com.avano.di.AppContainer
import com.avano.ui.common.AppTopBar
import kotlinx.coroutines.launch

private val GENDERS = listOf("male" to "مرد", "female" to "زن", "unspecified" to "نامشخص")
private val ACTIVITIES = listOf(
    "sedentary" to "کم‌تحرک", "light" to "سبک", "moderate" to "متوسط",
    "active" to "فعال", "athlete" to "ورزشکار"
)
private val GOALS = listOf("lose" to "کاهش وزن", "maintain" to "حفظ وزن", "gain" to "افزایش وزن")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(container: AppContainer, onBack: () -> Unit) {
    var state by remember { mutableStateOf<ProfileEntity?>(null) }
    val scope = rememberCoroutineScope()
    var saved by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        state = container.profileRepository.profile() ?: ProfileEntity()
    }

    Scaffold(topBar = { AppTopBar("پروفایل کاربر", onBack) }) { padding ->
        val p = state
        if (p == null) {
            Box(Modifier.padding(padding)) { CircularProgressIndicator() }
            return@Scaffold
        }
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text("این اطلاعات برای شخصی‌سازی رژیم غذایی استفاده می‌شود.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(value = p.name, onValueChange = { state = p.copy(name = it) },
                label = { Text("نام") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))

            LabeledDropdown("جنسیت", GENDERS, p.gender) { state = state!!.copy(gender = it) }
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NumberField("سن", p.age) { state = state!!.copy(age = it) }
                NumberField("قد (cm)", p.heightCm) { state = state!!.copy(heightCm = it) }
                NumberField("وزن (kg)", p.weightKg) { state = state!!.copy(weightKg = it) }
            }
            Spacer(Modifier.height(12.dp))

            LabeledDropdown("سطح فعالیت", ACTIVITIES, p.activity) { state = state!!.copy(activity = it) }
            Spacer(Modifier.height(12.dp))
            LabeledDropdown("هدف", GOALS, p.goal) { state = state!!.copy(goal = it) }
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(value = p.allergies, onValueChange = { state = state!!.copy(allergies = it) },
                label = { Text("حساسیت/غذاهای ممنوع") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(value = p.notes, onValueChange = { state = state!!.copy(notes = it) },
                label = { Text("توضیحات") }, modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(20.dp))
            Button(onClick = {
                scope.launch {
                    container.profileRepository.saveProfile(p)
                    saved = true
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("ذخیره") }

            if (saved) {
                Spacer(Modifier.height(8.dp))
                Text("ذخیره شد ✅", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun RowScope.NumberField(label: String, value: Int, onChange: (Int) -> Unit) {
    OutlinedTextField(
        value = value.toString(),
        onValueChange = { it.filter(Char::isDigit).toIntOrNull()?.let(onChange) ?: onChange(0) },
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.weight(1f)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LabeledDropdown(label: String, options: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selected }?.second ?: selected
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (value, text) ->
                DropdownMenuItem(text = { Text(text) }, onClick = { onSelect(value); expanded = false })
            }
        }
    }
}
