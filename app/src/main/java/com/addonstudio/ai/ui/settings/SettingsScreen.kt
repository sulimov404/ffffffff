package com.addonstudio.ai.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.addonstudio.ai.domain.model.AiConfig
import com.addonstudio.ai.domain.model.AiRequestStyle
import com.addonstudio.ai.ui.AddonStudioUiState
import com.addonstudio.ai.ui.components.AddonCard
import com.addonstudio.ai.ui.components.SectionTitle
import com.addonstudio.ai.ui.theme.AccentGreen
import com.addonstudio.ai.ui.theme.CardBorder
import com.addonstudio.ai.ui.theme.ProfileCardGreen
import com.addonstudio.ai.ui.theme.SecondaryText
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
        Text("Настройки", style = MaterialTheme.typography.headlineMedium)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = ProfileCardGreen
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = CardBorder, shape = RoundedCornerShape(16.dp)) {
                    Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = AccentGreen)
                    }
                }
                Column(modifier = Modifier.padding(start = 16.dp)) {
                    Text("Профиль автора", color = SecondaryText)
                    Text("Войти в аккаунт", style = MaterialTheme.typography.titleLarge)
                    Text("Облако и совместная работа", color = SecondaryText)
                }
            }
        }

        SectionTitle("Приложение")
        AddonCard {
            Column {
                SettingsRow(
                    icon = Icons.Filled.Language,
                    title = "Язык",
                    subtitle = "Системный · Русский (Россия)",
                    onClick = { }
                )
                HorizontalDivider(color = CardBorder)
                SettingsRow(
                    icon = Icons.Filled.Palette,
                    title = "Тема оформления",
                    subtitle = state.themeMode.name,
                    onClick = { showThemeSheet = true }
                )
                HorizontalDivider(color = CardBorder)
                SettingsRow(
                    icon = Icons.Filled.Info,
                    title = "О приложении",
                    subtitle = "Стиль, функции, фишки и настройки",
                    onClick = { }
                )
            }
        }

        SectionTitle("Нейросеть")
        AddonCard {
            SettingsRow(
                icon = Icons.Filled.AutoAwesome,
                title = "Подключение нейросети",
                subtitle = if (state.aiConfig.enabled) {
                    "Подключена · ${state.aiConfig.model} · ${state.aiConfig.endpoint} · " +
                        "${if (state.aiConfig.apiKey.isBlank()) "без ключа" else "свой ключ"} · " +
                        "до ${state.aiConfig.timeoutSeconds} с на задачу"
                } else {
                    "Отключена · используется локальный планировщик"
                },
                onClick = { showAiSheet = true }
            )
        }

        SectionTitle("Инструменты")
        AddonCard {
            SettingsRow(
                icon = Icons.Filled.Build,
                title = "Проверка аддона",
                subtitle = "Найти ошибки в моделях, текстурах, топливе и манифестах",
                onClick = onValidate
            )
            state.validationReport?.let { report ->
                Text(
                    if (report.valid) "Аддон валиден" else "Ошибки: ${report.errors.joinToString()}",
                    color = if (report.valid) AccentGreen else MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }

    if (showThemeSheet) {
        ThemeSheet(
            selected = state.themeMode,
            onSelect = {
                onThemeChange(it)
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

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(color = CardBorder, shape = RoundedCornerShape(14.dp)) {
            Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = AccentGreen)
            }
        }
        Column(modifier = Modifier.padding(horizontal = 12.dp).weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, color = SecondaryText, style = MaterialTheme.typography.bodySmall)
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = AccentGreen)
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
    AiPreset("Pollinations · бесплатно", "https://text.pollinations.ai/", "openai", AiRequestStyle.POLLINATIONS, false),
    AiPreset("Pollinations · ключ", "https://text.pollinations.ai/", "openai", AiRequestStyle.POLLINATIONS, true),
    AiPreset("LLM7", "https://llm7.io/api/v1/chat/completions", "llm7/qwen3.8-27b", AiRequestStyle.OPENAI_COMPATIBLE, true),
    AiPreset("OpenRouter", "https://openrouter.ai/api/v1/chat/completions", "qwen/qwen3.8-27b", AiRequestStyle.OPENAI_COMPATIBLE, true),
    AiPreset("DeepSeek", "https://api.deepseek.com/chat/completions", "deepseek-chat", AiRequestStyle.OPENAI_COMPATIBLE, true),
    AiPreset("Groq", AiConfig.DEFAULT_ENDPOINT, AiConfig.DEFAULT_MODEL, AiRequestStyle.OPENAI_COMPATIBLE, true),
    AiPreset("Groq · GPT-OSS 120B", AiConfig.DEFAULT_ENDPOINT, "openai/gpt-oss-120b", AiRequestStyle.OPENAI_COMPATIBLE, true)
)
