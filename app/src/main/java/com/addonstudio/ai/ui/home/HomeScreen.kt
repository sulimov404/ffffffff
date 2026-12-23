package com.addonstudio.ai.ui.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.addonstudio.ai.ui.AddonStudioUiState
import com.addonstudio.ai.ui.components.AddonCard
import com.addonstudio.ai.ui.components.GradientBorderBox
import com.addonstudio.ai.ui.components.PixelArtIcon
import com.addonstudio.ai.ui.components.SectionTitle
import com.addonstudio.ai.ui.theme.AccentGreen

@Composable
fun HomeScreen(
    state: AddonStudioUiState,
    onFullMod: () -> Unit,
    onUniversal: () -> Unit,
    onMob: () -> Unit,
    onExport: () -> Unit,
    onImport: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(onImport)
    }
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .padding(bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { }) {
                    Icon(Icons.Filled.Person, contentDescription = "Профиль")
                }
                PixelArtIcon("block", modifier = Modifier.size(30.dp))
                Text(
                    text = "ADDON STUDIO",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onExport) { Text("Все проекты") }
                Box {
                    IconButton(onClick = { }) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Обратная связь")
                    }
                    Surface(
                        color = AccentGreen,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Text("1", modifier = Modifier.padding(horizontal = 4.dp))
                    }
                }
            }

            SectionTitle("Недавнее")
            val recent = state.projects.firstOrNull()
            AddonCard {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PixelArtIcon(
                        archetype = recent?.blueprintJson?.let { "block" } ?: "block",
                        primaryColor = "#22C55E"
                    )
                    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text(recent?.name ?: "Пока нет проектов", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = recent?.let {
                                "Изменено сегодня · Minecraft ${it.minecraftVersion} · мод v1.0.2"
                            } ?: "Создайте первый аддон",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onExport) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Открыть")
                    }
                }
            }

            SectionTitle("Быстрый старт")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickStartCard("Моб", "golem", onMob, Modifier.weight(1f))
                QuickStartCard("Предмет", "sword", onFullMod, Modifier.weight(1f))
                QuickStartCard("Блок", "block", onFullMod, Modifier.weight(1f))
            }

            SectionTitle("Инструменты")
            GradientBorderBox {
                AddonCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Создать полный мод с ИИ", style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.weight(1f))
                            Surface(color = AccentGreen, shape = RoundedCornerShape(6.dp)) {
                                Text("NEW", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                        Text(
                            "Один текстовый запрос → связанный мод, текстуры, модели, рецепты и Script API",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        Button(onClick = onFullMod) { Text("Создать мод") }
                    }
                }
            }
            ToolCard(
                title = "Создать любую вещь с ИИ",
                subtitle = "Моб, предмет, блок, рецепт, лут, функция, скрипт, частица, звук или модель",
                icon = "staff",
                onClick = onUniversal
            )
            ToolCard(
                title = "Студия скинов",
                subtitle = "Рисуй в 3D, выбери скин или опиши идею",
                icon = "spawn_egg",
                onClick = { }
            )
            ToolCard(
                title = "Импорт аддона",
                subtitle = "Открыть аддон из файла .mcaddon, .mcpack или .zip",
                icon = "ingot",
                onClick = { importer.launch(arrayOf("application/octet-stream", "application/zip")) }
            )
            ToolCard(
                title = "Баги и идеи",
                subtitle = "Расскажите, что не работает или каких функций не хватает",
                icon = "wraith",
                onClick = { }
            )
            AddonCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Гайды · 3 шага", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Как включить аддон в Minecraft",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                    TextButton(onClick = { }) { Text("Все гайды >") }
                }
            }
        }
        Button(
            onClick = onFullMod,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Text("Создать аддон", modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
private fun QuickStartCard(
    title: String,
    archetype: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AddonCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PixelArtIcon(archetype)
            Text(title, style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onClick) { Text("Создать") }
        }
    }
}

@Composable
private fun ToolCard(
    title: String,
    subtitle: String,
    icon: String,
    onClick: () -> Unit
) {
    AddonCard {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PixelArtIcon(icon)
            Column(modifier = Modifier.padding(horizontal = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
        }
    }
}
