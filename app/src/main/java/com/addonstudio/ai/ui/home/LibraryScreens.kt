package com.addonstudio.ai.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.addonstudio.ai.ui.AddonStudioUiState
import com.addonstudio.ai.ui.components.AddonCard
import com.addonstudio.ai.ui.components.PixelArtIcon
import com.addonstudio.ai.ui.components.SectionTitle
import com.addonstudio.ai.ui.theme.AccentGreen
import com.addonstudio.ai.ui.theme.SecondaryText

@Composable
fun AddonsScreen(
    state: AddonStudioUiState,
    onOpenProject: (Long) -> Unit,
    onCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    var token by remember { mutableStateOf("") }
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .padding(bottom = 180.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            state.projects.forEach { project ->
                AddonCard {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PixelArtIcon(
                            archetype = "block",
                            modifier = Modifier.size(56.dp),
                            primaryColor = "#22C55E",
                            secondaryColor = "#8B5A2B"
                        )
                        Column(modifier = Modifier.padding(horizontal = 12.dp).weight(1f)) {
                            Text(project.name, style = MaterialTheme.typography.titleLarge)
                            Text("Автор неизвестен", color = SecondaryText)
                            Text(
                                "Обновлено: 23 дек. 2026 г. 14:50",
                                color = SecondaryText,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        IconButton(onClick = { onOpenProject(project.id) }) {
                            Icon(Icons.Filled.Cloud, contentDescription = "Облако", tint = AccentGreen)
                        }
                        IconButton(onClick = { onOpenProject(project.id) }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "Ещё", tint = SecondaryText)
                        }
                    }
                }
            }
            if (state.projects.isEmpty()) {
                Text("Проекты появятся здесь после создания плана.", color = SecondaryText)
            }
            Button(onClick = onCreate, modifier = Modifier.fillMaxWidth()) { Text("+ Создать аддон") }
        }
        AddonCard(modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("?", color = AccentGreen, modifier = Modifier.padding(end = 8.dp))
                    Text("Вход по токену", style = MaterialTheme.typography.titleMedium)
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = token,
                        onValueChange = { token = it },
                        placeholder = { Text("Токен приглашения") },
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Войти")
                    }
                }
            }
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
                    Text(description, color = SecondaryText)
                    Button(onClick = { onTemplate(title) }) { Text("Использовать") }
                }
            }
        }
    }
}
