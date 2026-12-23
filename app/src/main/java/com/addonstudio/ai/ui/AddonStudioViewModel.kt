package com.addonstudio.ai.ui

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.addonstudio.ai.di.AppContainer
import com.addonstudio.ai.domain.model.AiConfig
import com.addonstudio.ai.domain.model.AiSource
import com.addonstudio.ai.domain.model.GenerationItem
import com.addonstudio.ai.domain.model.ModBlueprint
import com.addonstudio.ai.domain.model.ModScale
import com.addonstudio.ai.domain.model.ProjectItem
import com.addonstudio.ai.generator.GeneratedProject
import com.addonstudio.ai.packaging.AddonValidationReport
import com.addonstudio.ai.packaging.WorldInfo
import com.addonstudio.ai.ui.theme.ThemeMode
import com.addonstudio.ai.work.FullModGenerationWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class AddonStudioUiState(
    val projects: List<ProjectItem> = emptyList(),
    val generations: List<GenerationItem> = emptyList(),
    val aiConfig: AiConfig = AiConfig(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val blueprint: ModBlueprint? = null,
    val blueprintSource: AiSource? = null,
    val currentProjectId: Long? = null,
    val currentGenerationId: Long? = null,
    val architectWarning: String? = null,
    val isArchitecting: Boolean = false,
    val message: String? = null,
    val worlds: List<WorldInfo> = emptyList(),
    val selectedWorld: WorldInfo? = null,
    val shizukuConnected: Boolean = false,
    val validationReport: AddonValidationReport? = null,
    val universalResult: String? = null,
    val isUniversalLoading: Boolean = false
)

class AddonStudioViewModel(
    private val container: AppContainer,
    context: Context
) : ViewModel() {
    private val context = context.applicationContext
    private val preferences = context.getSharedPreferences("addon_studio_ui", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(
        AddonStudioUiState(
            aiConfig = container.configStore.config,
            themeMode = readThemeMode(),
            shizukuConnected = container.shizukuWorldManager.isConnected()
        )
    )
    val state: StateFlow<AddonStudioUiState> = _state

    init {
        viewModelScope.launch {
            combine(container.projectRepository.projects, container.projectRepository.generations) { projects, generations ->
                projects to generations
            }.collect { (projects, generations) ->
                _state.update { it.copy(projects = projects, generations = generations) }
            }
        }
    }

    fun updateAiConfig(config: AiConfig) {
        container.configStore.config = config
        _state.update { it.copy(aiConfig = config) }
    }

    fun setThemeMode(mode: ThemeMode) {
        preferences.edit().putString(KEY_THEME, mode.name).apply()
        _state.update { it.copy(themeMode = mode) }
    }

    fun createPlan(
        description: String,
        scale: ModScale,
        recipes: Boolean = true,
        oreFeatures: Boolean = true,
        scripts: Boolean = true,
        russian: Boolean = true
    ) {
        if (description.isBlank()) {
            _state.update { it.copy(message = "Введите описание мода") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isArchitecting = true, message = null, architectWarning = null) }
            try {
                val projectId = container.projectRepository.createProject(
                    name = description.lineSequence().first().take(48),
                    description = description
                )
                val result = container.architect.createBlueprint(
                    description = description,
                    scale = scale,
                    recipes = recipes,
                    oreFeatures = oreFeatures,
                    scripts = scripts,
                    russian = russian
                )
                val json = container.strictJson.encodeToString(ModBlueprint.serializer(), result.blueprint)
                container.projectRepository.saveBlueprint(projectId, json)
                _state.update {
                    it.copy(
                        currentProjectId = projectId,
                        blueprint = result.blueprint,
                        blueprintSource = result.source,
                        architectWarning = result.warning,
                        isArchitecting = false,
                        message = if (result.source == com.addonstudio.ai.domain.model.AiSource.LOCAL_FALLBACK) {
                            "Использован локальный планировщик"
                        } else {
                            null
                        }
                    )
                }
            } catch (error: Exception) {
                _state.update {
                    it.copy(
                        isArchitecting = false,
                        message = error.message ?: "Не удалось создать план"
                    )
                }
            }
        }
    }

    fun createUniversal(type: String, prompt: String, pro: Boolean) {
        if (prompt.isBlank()) {
            _state.update { it.copy(message = "Опишите объект") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isUniversalLoading = true, universalResult = null, message = null) }
            try {
                val result = container.aiRepository.complete(
                    systemPrompt = "You generate valid Minecraft Bedrock Edition 1.26+ $type files. " +
                        "Return only the requested JSON or source code, without markdown. " +
                        "Use existing vanilla IDs where appropriate and keep all references consistent.",
                    userPrompt = prompt,
                    jsonResponse = pro
                )
                _state.update {
                    it.copy(
                        universalResult = result.content,
                        isUniversalLoading = false,
                        message = result.warning
                    )
                }
            } catch (error: Exception) {
                _state.update {
                    it.copy(
                        isUniversalLoading = false,
                        message = error.message ?: "Не удалось сгенерировать объект"
                    )
                }
            }
        }
    }

    fun createMobPlan(description: String) {
        createPlan(
            description = "Создай одного моба: $description",
            scale = ModScale.MINI,
            recipes = false,
            oreFeatures = false,
            scripts = false,
            russian = true
        )
    }

    fun startGeneration() {
        val projectId = _state.value.currentProjectId ?: return
        viewModelScope.launch {
            val generationId = container.projectRepository.createGeneration(projectId)
            val request = OneTimeWorkRequestBuilder<FullModGenerationWorker>()
                .addTag("full-mod-$projectId")
                .setInputData(
                    workDataOf(
                        FullModGenerationWorker.KEY_PROJECT_ID to projectId,
                        FullModGenerationWorker.KEY_GENERATION_ID to generationId
                    )
                )
                .build()
            WorkManager.getInstance(context).enqueue(request)
            _state.update { it.copy(currentGenerationId = generationId, message = "Генерация поставлена в очередь") }
        }
    }

    fun removeBlueprintEntry(category: String, index: Int) {
        val blueprint = _state.value.blueprint ?: return
        val updated = when (category) {
            "blocks" -> blueprint.copy(blocks = blueprint.blocks.filterIndexed { i, _ -> i != index })
            "items" -> blueprint.copy(items = blueprint.items.filterIndexed { i, _ -> i != index })
            "mobs" -> blueprint.copy(mobs = blueprint.mobs.filterIndexed { i, _ -> i != index })
            "recipes" -> blueprint.copy(recipes = blueprint.recipes.filterIndexed { i, _ -> i != index })
            "scripts" -> blueprint.copy(scripts = blueprint.scripts.filterIndexed { i, _ -> i != index })
            else -> blueprint
        }
        _state.update { it.copy(blueprint = updated) }
        val projectId = _state.value.currentProjectId ?: return
        viewModelScope.launch {
            container.projectRepository.saveBlueprint(
                projectId,
                container.strictJson.encodeToString(ModBlueprint.serializer(), updated)
            )
        }
    }

    fun refreshWorlds() {
        viewModelScope.launch {
            try {
                val connected = container.shizukuWorldManager.isConnected()
                _state.update { it.copy(shizukuConnected = connected) }
                if (!connected) {
                    _state.update { it.copy(message = "Shizuku не подключён или permission не выдан") }
                    return@launch
                }
                val worlds = withContext(Dispatchers.IO) { container.shizukuWorldManager.listWorlds() }
                _state.update { it.copy(worlds = worlds, message = "Найдено миров: ${worlds.size}") }
            } catch (error: Exception) {
                _state.update { it.copy(message = error.message ?: "Не удалось прочитать миры") }
            }
        }
    }

    fun requestShizukuPermission() {
        container.shizukuWorldManager.requestPermission()
        _state.update { it.copy(shizukuConnected = container.shizukuWorldManager.isConnected()) }
    }

    fun selectWorld(world: WorldInfo?) {
        _state.update { it.copy(selectedWorld = world) }
    }

    fun selectManualWorld(uri: Uri) {
        val documentId = DocumentsContract.getTreeDocumentId(uri)
        val path = if (documentId.startsWith("primary:")) {
            "/storage/emulated/0/" + documentId.removePrefix("primary:")
        } else {
            uri.path ?: return
        }
        _state.update {
            it.copy(selectedWorld = WorldInfo(File(path).name, path, null))
        }
    }

    fun validateAddon() {
        val projectId = _state.value.currentProjectId ?: return
        viewModelScope.launch {
            try {
                val report = withContext(Dispatchers.IO) {
                    container.validator.validate(generatedProject(projectId))
                }
                _state.update { it.copy(validationReport = report) }
            } catch (error: Exception) {
                _state.update { it.copy(message = error.message ?: "Ошибка проверки") }
            }
        }
    }

    fun exportAddon() {
        val projectId = _state.value.currentProjectId ?: return
        val generation = _state.value.generations.firstOrNull {
            it.projectId == projectId && it.status == "SUCCEEDED" && it.outputPath != null
        } ?: run {
            _state.update { it.copy(message = "Сначала завершите генерацию") }
            return
        }
        val addonFile = File(generation.outputPath!!)
        val world = _state.value.selectedWorld
        viewModelScope.launch {
            try {
                if (world == null) {
                    container.minecraftLauncher.openAddon(addonFile)
                } else {
                    if (!container.shizukuWorldManager.isConnected()) {
                        _state.update { it.copy(message = "Подключите Shizuku") }
                        return@launch
                    }
                    withContext(Dispatchers.IO) {
                        container.shizukuWorldManager.installToWorld(world, generatedProject(projectId))
                        container.shizukuWorldManager.launchMinecraft()
                    }
                    _state.update { it.copy(message = "Аддон добавлен в мир ${world.name}") }
                }
            } catch (error: Exception) {
                _state.update { it.copy(message = error.message ?: "Ошибка экспорта") }
            }
        }
    }

    fun openProject(projectId: Long) {
        viewModelScope.launch {
            val project = container.projectRepository.getProject(projectId) ?: return@launch
            val blueprint = project.blueprintJson?.let { json ->
                runCatching {
                    container.strictJson.decodeFromString(ModBlueprint.serializer(), json)
                }.getOrNull()
            }
            _state.update {
                it.copy(
                    currentProjectId = project.id,
                    blueprint = blueprint,
                    blueprintSource = null,
                    currentGenerationId = null
                )
            }
        }
    }

    fun editPlan() {
        _state.update {
            it.copy(
                blueprint = null,
                blueprintSource = null,
                currentProjectId = null,
                currentGenerationId = null,
                architectWarning = null
            )
        }
    }

    fun downloadAddon() {
        val generation = _state.value.generations.firstOrNull {
            it.status == "SUCCEEDED" && it.outputPath != null
        }
        _state.update {
            it.copy(
                message = generation?.outputPath?.let { path -> "Файл сохранён: $path" }
                    ?: "Сначала завершите генерацию"
            )
        }
    }

    fun importAddon(uri: Uri) {
        viewModelScope.launch {
            try {
                val directory = context.getExternalFilesDir(null) ?: context.filesDir
                val output = File(directory, "imported_${System.currentTimeMillis()}.mcaddon")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    output.outputStream().use { outputStream -> input.copyTo(outputStream) }
                } ?: error("Не удалось открыть файл")
                _state.update { it.copy(message = "Аддон импортирован: ${output.name}") }
            } catch (error: Exception) {
                _state.update { it.copy(message = error.message ?: "Ошибка импорта") }
            }
        }
    }

    fun clearMessage() {
        _state.update { it.copy(message = null) }
    }

    private fun generatedProject(projectId: Long): GeneratedProject {
        val base = context.getExternalFilesDir(null) ?: context.filesDir
        val root = File(base, "generated/$projectId")
        val behaviorPack = File(root, "behavior_packs/addon_studio")
        val resourcePack = File(root, "resource_packs/addon_studio")
        return GeneratedProject(
            behaviorPack = behaviorPack,
            resourcePack = resourcePack,
            fileCount = root.walkTopDown().count { it.isFile }
        )
    }

    private fun readThemeMode(): ThemeMode = runCatching {
        ThemeMode.valueOf(preferences.getString(KEY_THEME, ThemeMode.SYSTEM.name).orEmpty())
    }.getOrDefault(ThemeMode.SYSTEM)

    private companion object {
        const val KEY_THEME = "theme"
    }
}

class AddonStudioViewModelFactory(
    private val container: AppContainer,
    context: Context
) : ViewModelProvider.Factory {
    private val context = context.applicationContext
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(AddonStudioViewModel::class.java))
        return AddonStudioViewModel(container, context) as T
    }
}
