package com.addonstudio.ai.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.addonstudio.ai.domain.model.AiConfig
import com.addonstudio.ai.domain.model.AiRequestStyle
import com.addonstudio.ai.ui.AddonStudioUiState
import com.addonstudio.ai.ui.components.AddonCard
import com.addonstudio.ai.ui.components.SectionTitle
import com.addonstudio.ai.ui.components.StatusRow
import com.addonstudio.ai.ui.theme.ThemeMode

@Composable
fun SettingsScreen(
    state: AddonStudioUiState,
    onConfigChange: (AiConfig) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onValidate: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAiSheet by remember { mutableStateOf(false) }
    var showThemeSheet by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf(state.aiConfig) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionTitle("Настройки")
        AddonCard {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Войти в аккаунт", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Облако и совместная работа",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = { }) { Text("Войти") }
            }
        }
        AddonCard {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Приложение", style = MaterialTheme.typography.titleMedium)
                StatusRow("Язык", "Системный · Русский")
                TextButton(onClick = { showThemeSheet = true }) {
                    Text("Тема: ${state.themeMode.name}")
                }
                TextButton(onClick = { }) { Text("О приложении") }
            }
        }
        AddonCard {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Подключение нейросети", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (state.aiConfig.enabled) {
                        "Подключена · ${state.aiConfig.model} · ${state.aiConfig.endpoint} · " +
                            "${if (state.aiConfig.apiKey.isBlank()) "без ключа" else "свой ключ"} · " +
                            "до ${state.aiConfig.timeoutSeconds} с на задачу"
                    } else {
                        "Отключена · используется локальный планировщик"
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                Button(onClick = { showAiSheet = true }) { Text("Настроить нейросеть") }
            }
        }
        AddonCard {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Инструменты", style = MaterialTheme.typography.titleMedium)
                Text("Проверка JSON, UUID и привязок текстур", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = onValidate) { Text("Проверка аддона") }
                state.validationReport?.let { report ->
                    Text(
                        if (report.valid) "Аддон валиден" else "Ошибки: ${report.errors.joinToString()}",
                        color = if (report.valid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    report.warnings.forEach { warning -> Text("• $warning") }
                }
            }
        }
    }

    if (showThemeSheet) {
        ThemeSheet(
            selected = state.themeMode,
            onSelect = { mode ->
                onThemeChange(mode)
                showThemeSheet = false
            },
            onDismiss = { showThemeSheet = false }
        )
    }
    if (showAiSheet) {
        AiSettingsSheet(
            draft = draft,
            onDraftChange = { draft = it },
            onSave = {
                onConfigChange(draft)
                showAiSheet = false
            },
            onDismiss = { showAiSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeSheet(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Тема оформления", style = MaterialTheme.typography.titleLarge)
            ThemeMode.entries.forEach { mode ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(mode.name, modifier = Modifier.weight(1f))
                    if (selected == mode) Text("✓")
                    TextButton(onClick = { onSelect(mode) }) { Text("Выбрать") }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AiSettingsSheet(
    draft: AiConfig,
    onDraftChange: (AiConfig) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Нейросеть", style = MaterialTheme.typography.titleLarge)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Нейросеть включена", modifier = Modifier.weight(1f))
                Switch(
                    checked = draft.enabled,
                    onCheckedChange = { onDraftChange(draft.copy(enabled = it)) }
                )
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AiPresets) { preset ->
                    FilterChip(
                        selected = draft.endpoint == preset.endpoint && draft.model == preset.model,
                        onClick = {
                            onDraftChange(
                                draft.copy(
                                    endpoint = preset.endpoint,
                                    model = preset.model,
                                    requestStyle = preset.style,
                                    apiKey = if (preset.requiresKey) draft.apiKey else ""
                                )
                            )
                        },
                        label = { Text(preset.label) }
                    )
                }
            }
            OutlinedTextField(
                value = draft.endpoint,
                onValueChange = { onDraftChange(draft.copy(endpoint = it)) },
                label = { Text("Адрес API (полный endpoint чата)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = draft.model,
                onValueChange = { onDraftChange(draft.copy(model = it)) },
                label = { Text("Модель") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = draft.apiKey,
                onValueChange = { onDraftChange(draft.copy(apiKey = it)) },
                label = { Text("API-ключ (необязательно)") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = draft.timeoutSeconds.toString(),
                onValueChange = { value ->
                    value.toIntOrNull()?.let { onDraftChange(draft.copy(timeoutSeconds = it.coerceIn(10, 120))) }
                },
                label = { Text("Максимальное время на одну задачу, сек") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) { Text("Сохранить") }
        }
    }
}

private data class AiPreset(
    val label: String,
    val endpoint: String,
    val model: String,
    val style: AiRequestStyle,
    val requiresKey: Boolean
)

private val AiPresets = listOf(
    AiPreset(
        "Pollinations · бесплатно",
        "https://text.pollinations.ai/",
        "openai",
        AiRequestStyle.POLLINATIONS,
        false
    ),
    AiPreset(
        "Pollinations · ключ",
        "https://text.pollinations.ai/",
        "openai",
        AiRequestStyle.POLLINATIONS,
        true
    ),
    AiPreset(
        "LLM7",
        "https://llm7.io/api/v1/chat/completions",
        "llm7/qwen3.8-27b",
        AiRequestStyle.OPENAI_COMPATIBLE,
        true
    ),
    AiPreset(
        "OpenRouter",
        "https://openrouter.ai/api/v1/chat/completions",
        "qwen/qwen3.8-27b",
        AiRequestStyle.OPENAI_COMPATIBLE,
        true
    ),
    AiPreset(
        "DeepSeek",
        "https://api.deepseek.com/chat/completions",
        "deepseek-chat",
        AiRequestStyle.OPENAI_COMPATIBLE,
        true
    ),
    AiPreset(
        "Groq",
        AiConfig.DEFAULT_ENDPOINT,
        AiConfig.DEFAULT_MODEL,
        AiRequestStyle.OPENAI_COMPATIBLE,
        true
    ),
    AiPreset(
        "Groq · GPT-OSS 120B",
        AiConfig.DEFAULT_ENDPOINT,
        "openai/gpt-oss-120b",
        AiRequestStyle.OPENAI_COMPATIBLE,
        true
    )
)
