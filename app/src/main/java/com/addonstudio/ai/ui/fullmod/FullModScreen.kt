package com.addonstudio.ai.ui.fullmod

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.addonstudio.ai.domain.model.ModScale
import com.addonstudio.ai.ui.AddonStudioUiState
import com.addonstudio.ai.ui.components.AddonCard
import com.addonstudio.ai.ui.components.SectionTitle

@Composable
fun FullModScreen(
    state: AddonStudioUiState,
    onCreatePlan: (String, ModScale, Boolean, Boolean, Boolean, Boolean) -> Unit,
    onStartGeneration: () -> Unit,
    onEdit: () -> Unit,
    onRemoveEntry: (String, Int) -> Unit,
    onExport: () -> Unit,
    modifier: Modifier = Modifier
) {
    var description by remember { mutableStateOf("") }
    var scale by remember { mutableStateOf(ModScale.MEDIUM) }
    var recipes by remember { mutableStateOf(true) }
    var oreFeatures by remember { mutableStateOf(true) }
    var scripts by remember { mutableStateOf(true) }
    var russian by remember { mutableStateOf(true) }
    var editing by remember { mutableStateOf(state.blueprint == null) }
    val blueprint = state.blueprint
    val generation = state.generations.firstOrNull { it.id == state.currentGenerationId }
        ?: state.generations.firstOrNull { it.projectId == state.currentProjectId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionTitle("Создать полный мод с ИИ")
        if (editing || blueprint == null) {
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Описание концепции мода") },
                placeholder = {
                    Text("Древняя магия кристаллов: руда, слитки, броня, посохи, мобы, босс и рецепты")
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4
            )
            Text("Масштаб мода", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ModScale.entries.forEach { item ->
                    FilterChip(
                        selected = scale == item,
                        onClick = { scale = item },
                        label = {
                            Text(
                                when (item) {
                                    ModScale.MINI -> "Мини"
                                    ModScale.MEDIUM -> "Средний"
                                    ModScale.GLOBAL -> "Глобальный"
                                }
                            )
                        }
                    )
                }
            }
            OptionSwitch("Генерировать рецепты крафта и переплавки", recipes) { recipes = it }
            OptionSwitch("Генерировать руды/структуры в мире", oreFeatures) { oreFeatures = it }
            OptionSwitch("Спецспособности на Script API", scripts) { scripts = it }
            OptionSwitch("Автоперевод названий на ru_RU.lang", russian) { russian = it }
            Button(
                onClick = { onCreatePlan(description, scale, recipes, oreFeatures, scripts, russian) },
                modifier = Modifier.fillMaxWidth(),
                enabled = description.isNotBlank() && !state.isArchitecting
            ) {
                Text(if (state.isArchitecting) "Архитектор работает..." else "Создать план")
            }
        } else {
            state.architectWarning?.let { warning ->
                AddonCard {
                    Text(warning, modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error)
                }
            }
            Text("План мода · можно удалить любой пункт", style = MaterialTheme.typography.titleMedium)
            PlanCategory("Блоки", blueprint.blocks.map { it.name to it.id }) { index ->
                onRemoveEntry("blocks", index)
            }
            PlanCategory("Предметы", blueprint.items.map { it.name to it.id }) { index ->
                onRemoveEntry("items", index)
            }
            PlanCategory("Мобы", blueprint.mobs.map { it.name to it.id }) { index ->
                onRemoveEntry("mobs", index)
            }
            PlanCategory("Рецепты", blueprint.recipes.map { it.resultId to it.ingredients.joinToString() }) { index ->
                onRemoveEntry("recipes", index)
            }
            PlanCategory("Скрипты", blueprint.scripts.map { it.id to it.event }) { index ->
                onRemoveEntry("scripts", index)
            }
            generation?.let { item ->
                AddonCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Шаг ${item.progress}/16: ${item.currentStep}", style = MaterialTheme.typography.titleMedium)
                        LinearProgressIndicator(
                            progress = { item.progress / item.totalSteps.toFloat() },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        )
                        Text(item.detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        item.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    }
                }
            }
            Button(onClick = onStartGeneration, modifier = Modifier.fillMaxWidth()) {
                Text("Сгенерировать мод")
            }
            Button(onClick = onExport, modifier = Modifier.fillMaxWidth()) {
                Text("Экспорт и запуск")
            }
            TextButton(onClick = {
                editing = true
                onEdit()
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Изменить описание")
            }
        }
        state.message?.let { message ->
            AddonCard {
                Text(message, modifier = Modifier.padding(16.dp))
            }
        }
    }
}

@Composable
private fun OptionSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun PlanCategory(
    title: String,
    entries: List<Pair<String, String>>,
    onRemove: (Int) -> Unit
) {
    AddonCard {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            entries.forEachIndexed { index, entry ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(entry.first)
                        Text(entry.second, style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { onRemove(index) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Удалить")
                    }
                }
            }
            if (entries.isEmpty()) Text("Пусто", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
