package com.addonstudio.ai.ui.fullmod

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.addonstudio.ai.ui.AddonStudioUiState
import com.addonstudio.ai.ui.components.AddonCard
import com.addonstudio.ai.ui.components.SectionTitle

@Composable
fun UniversalGeneratorScreen(
    state: AddonStudioUiState,
    onGenerate: (String, String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedType by remember { mutableStateOf(BedrockFileTypes.first()) }
    var prompt by remember { mutableStateOf("") }
    var pro by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionTitle("Создать любую вещь с ИИ")
        Text("Тип Bedrock-файла", style = MaterialTheme.typography.titleMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(BedrockFileTypes) { type ->
                FilterChip(
                    selected = selectedType == type,
                    onClick = { selectedType = type },
                    label = { Text(type) }
                )
            }
        }
        OutlinedTextField(
            value = prompt,
            onValueChange = { prompt = it },
            label = { Text("Опишите $selectedType") },
            placeholder = { Text("Например: кристальный меч с голубым свечением") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { prompt = exampleFor(selectedType) }) { Text("Подставить пример") }
            Spacer(Modifier.weight(1f))
            Text("Про-режим", modifier = Modifier.padding(end = 8.dp))
            Switch(checked = pro, onCheckedChange = { pro = it })
        }
        Button(
            onClick = { onGenerate(selectedType, prompt, pro) },
            modifier = Modifier.fillMaxWidth(),
            enabled = prompt.isNotBlank() && !state.isUniversalLoading
        ) {
            Text("Создать с ИИ")
        }
        if (state.isUniversalLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        }
        state.universalResult?.let { result ->
            AddonCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Результат", style = MaterialTheme.typography.titleMedium)
                    Text(result, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
        state.message?.let { message ->
            AddonCard {
                Text(message, modifier = Modifier.padding(16.dp))
            }
        }
    }
}

private val BedrockFileTypes = listOf(
    "Предмет",
    "Перевод имени предмета",
    "Блок",
    "Запись в blocks.json",
    "Рецепт (по форме)",
    "Рецепт печи",
    "Лут-таблица (сундук)",
    "Функция (команды)",
    "tick.json",
    "Script API модуль",
    "Клиентская сущность",
    "Анимация",
    "Контроллер прорисовки",
    "Атлас предметов",
    "Атлас блоков",
    "Частица",
    "Звук",
    "Геометрия (модель)"
)

private fun exampleFor(type: String): String = when (type) {
    "Рецепт (по форме)" -> "Кристальный меч: два кристаллических слитка и палка"
    "Рецепт печи" -> "Переплавить кристаллическую руду в кристаллический слиток"
    "Script API модуль" -> "При использовании меча нанести урон и создать частицы"
    "Геометрия (модель)" -> "Кристальный голем с телом, головой, руками и ногами"
    else -> "Создай $type с идентификатором mymod:example и согласованными ссылками"
}
