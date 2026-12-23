package com.addonstudio.ai.ui.export

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.addonstudio.ai.packaging.WorldInfo
import com.addonstudio.ai.ui.AddonStudioUiState
import com.addonstudio.ai.ui.components.AddonCard
import com.addonstudio.ai.ui.components.SectionTitle
import com.addonstudio.ai.ui.components.StatusRow

@Composable
fun ExportScreen(
    state: AddonStudioUiState,
    onExport: () -> Unit,
    onDownload: () -> Unit,
    onPreview: () -> Unit,
    onRefreshWorlds: () -> Unit,
    onRequestShizuku: () -> Unit,
    onSelectWorld: (WorldInfo?) -> Unit,
    onManualWorld: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    var showWorldSheet by remember { mutableStateOf(false) }
    val blueprint = state.blueprint
    val project = state.projects.firstOrNull { it.id == state.currentProjectId }
    val bpFiles = (blueprint?.blocks?.size ?: 0) + (blueprint?.items?.size ?: 0) +
        (blueprint?.mobs?.size ?: 0) * 3 + (blueprint?.recipes?.size ?: 0) +
        (blueprint?.scripts?.size ?: 0) + 2
    val rpFiles = (blueprint?.items?.size ?: 0) + (blueprint?.blocks?.size ?: 0) +
        (blueprint?.mobs?.size ?: 0) * 4 + 4

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionTitle("Экспорт и запуск")
        AddonCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(blueprint?.name ?: project?.name ?: "MyNewAddon2250", style = MaterialTheme.typography.titleLarge)
                StatusRow("Путь сохранения", "Download/${blueprint?.namespace ?: "mymod"}_${state.currentProjectId ?: 0}.mcaddon")
                StatusRow("Файлов BP / RP", "$bpFiles / $rpFiles")
                StatusRow("Версия Minecraft", project?.minecraftVersion ?: "1.26.62")
            }
        }
        AddonCard {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Мир для автоматической установки", style = MaterialTheme.typography.titleMedium)
                Text(
                    state.selectedWorld?.let { "Выбран: ${it.name}" } ?: "Без мира — импорт всего аддона",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                Button(onClick = { showWorldSheet = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Выбрать мир")
                }
            }
        }
        AddonCard {
            Column(modifier = Modifier.padding(16.dp)) {
                StatusRow(
                    "Доступ через Shizuku",
                    if (state.shizukuConnected) "подключён" else "отключён"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onRequestShizuku) { Text("Подключить") }
                    TextButton(onClick = onRefreshWorlds) { Text("Обновить миры") }
                }
            }
        }
        Button(onClick = onExport, modifier = Modifier.fillMaxWidth()) {
            Text("Экспортировать и запустить Minecraft")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onPreview, modifier = Modifier.weight(1f)) { Text("Предпросмотр") }
            Button(onClick = onDownload, modifier = Modifier.weight(1f)) { Text("Только .mcaddon") }
        }
        AddonCard {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Как работает одна кнопка", style = MaterialTheme.typography.titleMedium)
                Text(
                    "1. Упаковываем BP и RP в .mcaddon. 2. Если выбран мир, копируем пакеты и добавляем pack_id " +
                        "в world_*_packs.json через Shizuku. 3. Запускаем Minecraft. Для импорта без мира используется FileProvider.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
        state.message?.let { message ->
            AddonCard {
                Text(message, modifier = Modifier.padding(16.dp))
            }
        }
    }

    if (showWorldSheet) {
        WorldSheet(
            state = state,
            onSelect = {
                onSelectWorld(it)
                showWorldSheet = false
            },
            onRefresh = onRefreshWorlds,
            onManualWorld = {
                onManualWorld(it)
                showWorldSheet = false
            },
            onOpenWith = {
                onSelectWorld(null)
                onExport()
                showWorldSheet = false
            },
            onDismiss = { showWorldSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WorldSheet(
    state: AddonStudioUiState,
    onSelect: (WorldInfo?) -> Unit,
    onRefresh: () -> Unit,
    onManualWorld: (Uri) -> Unit,
    onOpenWith: () -> Unit,
    onDismiss: () -> Unit
) {
    var manualPath by remember { mutableStateOf("") }
    val treeLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        uri?.let(onManualWorld)
    }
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Выберите мир", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = { onSelect(null) }) {
                Text("Без мира — импорт всего аддона в Minecraft")
            }
            Text("Миры через Shizuku", style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = onRefresh) { Text("Обновить миры") }
            state.worlds.forEach { world ->
                TextButton(onClick = { onSelect(world) }) {
                    Text("${world.name} · ${world.path}")
                }
            }
            Button(onClick = { treeLauncher.launch(null) }) { Text("Выбрать папку мира вручную (SAF)") }
            OutlinedTextField(
                value = manualPath,
                onValueChange = { manualPath = it },
                label = { Text("Путь к папке мира") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    if (manualPath.isNotBlank()) onSelect(WorldInfo("Ручной мир", manualPath, null))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Использовать путь")
            }
            TextButton(onClick = onOpenWith) { Text("Открыть с помощью...") }
        }
    }
}
