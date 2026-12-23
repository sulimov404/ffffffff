package com.addonstudio.ai.ui.mob

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.addonstudio.ai.ui.AddonStudioUiState
import com.addonstudio.ai.ui.components.AddonCard
import com.addonstudio.ai.ui.components.SectionTitle
import com.addonstudio.ai.ui.components.StatusRow
import com.addonstudio.ai.preview.VoxelPreviewView

@Composable
fun MobWizardScreen(
    state: AddonStudioUiState,
    onCreatePlan: (String) -> Unit,
    onApply: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var description by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf(state.blueprint == null) }
    val mob = state.blueprint?.mobs?.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionTitle(if (editing || mob == null) "Моб с ИИ · шаг 1 из 2" else "План моба · шаг 2 из 2")
        if (editing || mob == null) {
            OutlinedTextField(
                value = description,
                onValueChange = { if (it.length <= 800) description = it },
                label = { Text("Опишите моба") },
                placeholder = { Text("Например: Цыплёнок Цыпа") },
                modifier = Modifier.fillMaxWidth(),
                supportingText = { Text("${description.length}/800") }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Боевой моб", "Улучшить моба", "Скелет").forEach { idea ->
                    FilterChip(
                        selected = false,
                        onClick = { description = idea },
                        label = { Text(idea) }
                    )
                }
            }
            Button(
                onClick = { onCreatePlan(description) },
                modifier = Modifier.fillMaxWidth(),
                enabled = description.isNotBlank() && !state.isArchitecting
            ) {
                Text("Создать план")
            }
            if (state.isArchitecting) {
                CircularProgressIndicator(modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally))
                Text("ИИ проектирует модель, текстуру и поведение...")
            }
        } else {
            VoxelPreviewView(
                mob = mob,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            )
            Button(onClick = onApply, modifier = Modifier.fillMaxWidth()) { Text("▶ В игре") }
            AddonCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusRow("Имя моба", mob.name)
                    StatusRow("ID", mob.id)
                    StatusRow("Источник плана", state.architectWarning ?: "AI Architect")
                    StatusRow("Поведение", mob.behavior)
                    StatusRow("Здоровье", mob.health.toString())
                }
            }
            Button(onClick = onApply, modifier = Modifier.fillMaxWidth()) { Text("Применить план") }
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
