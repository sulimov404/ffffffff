package com.addonstudio.ai.work

import android.content.Context
import android.os.Environment
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.addonstudio.ai.AddonStudioApp
import com.addonstudio.ai.domain.model.GenerationItem
import com.addonstudio.ai.domain.model.ModBlueprint
import com.addonstudio.ai.domain.model.ModScale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class FullModGenerationWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val generationId = inputData.getLong(KEY_GENERATION_ID, -1L)
        val projectId = inputData.getLong(KEY_PROJECT_ID, -1L)
        if (generationId < 0 || projectId < 0) return Result.failure()

        val container = (applicationContext as AddonStudioApp).container
        val repository = container.projectRepository
        var generation = repository.getGeneration(generationId) ?: return Result.failure()
        val project = repository.getProject(projectId) ?: return Result.failure()

        suspend fun update(
            status: String,
            progress: Int,
            step: String,
            detail: String = "",
            error: String? = null,
            outputPath: String? = null
        ) {
            generation = generation.copy(
                status = status,
                progress = progress.coerceIn(0, generation.totalSteps),
                currentStep = step,
                detail = detail,
                error = error,
                outputPath = outputPath
            )
            repository.updateGeneration(generation)
        }

        return try {
            update("RUNNING", 0, "Чтение плана мода")
            val blueprint = project.blueprintJson?.let { json ->
                container.strictJson.decodeFromString(ModBlueprint.serializer(), json)
            } ?: run {
                val architectResult = container.architect.createBlueprint(
                    description = project.description,
                    scale = ModScale.MEDIUM,
                    recipes = true,
                    oreFeatures = true,
                    scripts = true,
                    russian = true
                )
                repository.saveBlueprint(project.id, container.strictJson.encodeToString(
                    ModBlueprint.serializer(),
                    architectResult.blueprint
                ))
                architectResult.blueprint
            }

            val baseDir = applicationContext.getExternalFilesDir(null) ?: applicationContext.filesDir
            val outputRoot = File(baseDir, "generated/$projectId")
            val generated = withContext(Dispatchers.IO) {
                container.projectGenerator.generate(blueprint, outputRoot) { step, detail ->
                    update("RUNNING", step, detail)
                }
            }

            update("RUNNING", 13, "Проверка аддона")
            val report = withContext(Dispatchers.IO) { container.validator.validate(generated) }
            if (!report.valid) throw IllegalStateException(report.errors.joinToString())

            update("RUNNING", 14, "Упаковка .mcaddon")
            val downloadDir = applicationContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                ?: baseDir
            val addonFile = File(downloadDir, "${blueprint.namespace}_$projectId.mcaddon")
            withContext(Dispatchers.IO) {
                container.packager.packageAddon(generated, addonFile)
            }
            update("RUNNING", 15, "Файл готов", addonFile.absolutePath, outputPath = addonFile.absolutePath)
            update("SUCCEEDED", 16, "Готов к установке", outputPath = addonFile.absolutePath)
            Result.success()
        } catch (cancelled: CancellationException) {
            update("CANCELLED", generation.progress, "Отменено")
            throw cancelled
        } catch (error: Exception) {
            update("FAILED", generation.progress, "Ошибка", error = error.message ?: error.javaClass.simpleName)
            Result.failure()
        }
    }

    companion object {
        const val KEY_GENERATION_ID = "generationId"
        const val KEY_PROJECT_ID = "projectId"
    }
}
