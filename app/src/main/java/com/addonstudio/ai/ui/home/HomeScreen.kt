package com.addonstudio.ai.ui.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.addonstudio.ai.ui.AddonStudioUiState
import com.addonstudio.ai.ui.components.AddonCard
import com.addonstudio.ai.ui.components.GradientBorderBox
import com.addonstudio.ai.ui.components.PixelArtIcon
import com.addonstudio.ai.ui.components.SectionTitle
import com.addonstudio.ai.ui.theme.AccentGreen
import com.addonstudio.ai.ui.theme.CardBackground
import com.addonstudio.ai.ui.theme.CardBorder
import com.addonstudio.ai.ui.theme.SecondaryText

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
                .padding(bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = CardBackground, shape = RoundedCornerShape(14.dp)) {
                    IconButton(onClick = { }) {
                        Icon(Icons.Filled.Person, contentDescription = "Профиль", tint = AccentGreen)
                    }
                }
                Spacer(Modifier.weight(1f))
                PixelArtIcon("block", modifier = Modifier.size(30.dp))
                Text(
                    text = "ADDON STUDIO",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Spacer(Modifier.weight(1f))
                Surface(color = CardBackground, shape = RoundedCornerShape(14.dp)) {
                    Box {
                        IconButton(onClick = { }) {
                            Icon(
                                Icons.AutoMirrored.Filled.Chat,
                                contentDescription = "Обратная связь",
                                tint = AccentGreen
                            )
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
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle("Недавнее", modifier = Modifier.weight(1f))
                TextButton(onClick = onExport) { Text("Все проекты") }
            }
            val recent = state.projects.firstOrNull()
            AddonCard {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .background(Color(0xFFE5E7EB)),
                        contentAlignment = Alignment.Center
                    ) {
                        PixelArtIcon(
                            archetype = "block",
                            modifier = Modifier.size(120.dp),
                            primaryColor = "#8B5CF6",
                            secondaryColor = "#4C1D95"
                        )
                        Text(
                            "Последний проект",
                            color = SecondaryText,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(recent?.name ?: "MyNewAddon2250", style = MaterialTheme.typography.titleLarge)
                            Text(
                                recent?.let { "Изменено сегодня, 14:50" } ?: "Создайте первый аддон",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                            Text(
                                "Minecraft ${recent?.minecraftVersion ?: "1.26.62"} · мод v1.0.2",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                        }
                        IconButton(onClick = onExport) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Открыть", tint = AccentGreen)
                        }
                    }
                }
            }

            SectionTitle("Быстрый старт")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickStartCard(
                    title = "Моб",
                    archetype = "golem",
                    background = Color(0xFF123B2A),
                    onClick = onMob,
                    modifier = Modifier.weight(1f)
                )
                QuickStartCard(
                    title = "Предмет",
                    archetype = "sword",
                    background = Color(0xFF172554),
                    onClick = onUniversal,
                    modifier = Modifier.weight(1f)
                )
                QuickStartCard(
                    title = "Блок",
                    archetype = "block",
                    background = Color(0xFF3B2416),
                    onClick = onUniversal,
                    modifier = Modifier.weight(1f)
                )
            }

            ToolCard(
                title = "Создать любую вещь с ИИ",
                subtitle = "Моб, предмет, блок, рецепт, лут, функция, скрипт, частица, звук или модель — опишите словами.",
                icon = "staff",
                onClick = onUniversal
            )
            ToolCard(
                title = "Студия скинов",
                subtitle = "Рисуй в 3D, выбери скин или опиши идею",
                icon = "spawn_egg",
                onClick = { }
            )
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
                            color = SecondaryText,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        Button(onClick = onFullMod) { Text("Создать мод") }
                    }
                }
            }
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
                        color = SecondaryText,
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
                .height(56.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentGreen,
                contentColor = Color.White
            )
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White)
            Text("Создать аддон", modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
private fun QuickStartCard(
    title: String,
    archetype: String,
    background: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = background,
        border = BorderStroke(1.dp, CardBorder),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PixelArtIcon(
                archetype = archetype,
                modifier = Modifier.size(72.dp),
                primaryColor = if (archetype == "block") "#8B5CF6" else "#22C55E",
                secondaryColor = "#0E1712"
            )
            Spacer(Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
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
            Surface(color = CardBorder, shape = RoundedCornerShape(14.dp)) {
                Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = AccentGreen)
                }
            }
            Column(modifier = Modifier.padding(horizontal = 12.dp).weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
            }
            IconButton(onClick = onClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = AccentGreen)
            }
        }
    }
}
