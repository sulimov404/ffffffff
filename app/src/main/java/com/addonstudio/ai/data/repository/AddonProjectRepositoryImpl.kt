package com.addonstudio.ai.data.repository

import com.addonstudio.ai.data.local.AddonDao
import com.addonstudio.ai.data.local.GenerationEntity
import com.addonstudio.ai.data.local.ProjectEntity
import com.addonstudio.ai.domain.model.GenerationItem
import com.addonstudio.ai.domain.model.ProjectItem
import com.addonstudio.ai.domain.repository.AddonProjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AddonProjectRepositoryImpl(private val dao: AddonDao) : AddonProjectRepository {
    override val projects: Flow<List<ProjectItem>> = dao.observeProjects().map { entities ->
        entities.map(::toDomain)
    }

    override val generations: Flow<List<GenerationItem>> = dao.observeGenerations().map { entities ->
        entities.map(::toDomain)
    }

    override suspend fun getProject(id: Long): ProjectItem? = dao.getProject(id)?.let(::toDomain)

    override suspend fun createProject(name: String, description: String): Long {
        val now = System.currentTimeMillis()
        return dao.insertProject(
            ProjectEntity(
                name = name,
                description = description,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    override suspend fun saveBlueprint(projectId: Long, blueprintJson: String) {
        dao.updateBlueprint(projectId, blueprintJson, System.currentTimeMillis())
    }

    override suspend fun createGeneration(projectId: Long): Long = dao.insertGeneration(
        GenerationEntity(projectId = projectId, status = "QUEUED")
    )

    override suspend fun getGeneration(id: Long): GenerationItem? =
        dao.getGeneration(id)?.let(::toDomain)

    override suspend fun updateGeneration(generation: GenerationItem) {
        dao.updateGeneration(
            GenerationEntity(
                id = generation.id,
                projectId = generation.projectId,
                status = generation.status,
                progress = generation.progress,
                currentStep = generation.currentStep,
                totalSteps = generation.totalSteps,
                detail = generation.detail,
                error = generation.error,
                outputPath = generation.outputPath,
                createdAt = generation.createdAt
            )
        )
    }

    private fun toDomain(entity: ProjectEntity) = ProjectItem(
        id = entity.id,
        name = entity.name,
        description = entity.description,
        blueprintJson = entity.blueprintJson,
        createdAt = entity.createdAt,
        updatedAt = entity.updatedAt,
        minecraftVersion = entity.minecraftVersion
    )

    private fun toDomain(entity: GenerationEntity) = GenerationItem(
        id = entity.id,
        projectId = entity.projectId,
        status = entity.status,
        progress = entity.progress,
        currentStep = entity.currentStep,
        totalSteps = entity.totalSteps,
        detail = entity.detail,
        error = entity.error,
        outputPath = entity.outputPath,
        createdAt = entity.createdAt
    )
}
