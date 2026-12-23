package com.addonstudio.ai.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.addonstudio.ai.ui.AddonStudioUiState
import com.addonstudio.ai.ui.components.AddonCard
import com.addonstudio.ai.ui.components.PixelArtIcon
import com.addonstudio.ai.ui.components.SectionTitle

@Composable
fun AddonsScreen(
    state: AddonStudioUiState,
    onOpenProject: (Long) -> Unit,
    onCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionTitle("Мои аддоны")
        Button(onClick = onCreate, modifier = Modifier.fillMaxWidth()) { Text("+ Создать аддон") }
        state.projects.forEach { project ->
            AddonCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(project.name, style = MaterialTheme.typography.titleMedium)
                    Text(project.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Minecraft ${project.minecraftVersion} · ${project.status}")
                    Button(onClick = { onOpenProject(project.id) }) { Text("Открыть") }
                }
            }
        }
        if (state.projects.isEmpty()) {
            Text("Проекты появятся здесь после создания плана.")
        }
    }
}

@Composable
fun TemplatesScreen(
    onTemplate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionTitle("Шаблоны")
        listOf(
            Triple("Моб", "golem", "Создать моба с моделью и поведением"),
            Triple("Предмет", "sword", "Меч, кирка, слиток или броня"),
            Triple("Блок", "block", "Руда и декоративный блок"),
            Triple("Полный мод", "staff", "Связанный набор блоков, предметов, мобов и скриптов")
        ).forEach { (title, icon, description) ->
            AddonCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    PixelArtIcon(icon)
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = { onTemplate(title) }) { Text("Использовать") }
                }
            }
        }
    }
}
