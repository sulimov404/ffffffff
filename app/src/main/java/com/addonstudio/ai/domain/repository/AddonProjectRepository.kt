package com.addonstudio.ai.domain.repository

import com.addonstudio.ai.domain.model.GenerationItem
import com.addonstudio.ai.domain.model.ProjectItem
import kotlinx.coroutines.flow.Flow

interface AddonProjectRepository {
    val projects: Flow<List<ProjectItem>>
    val generations: Flow<List<GenerationItem>>

    suspend fun getProject(id: Long): ProjectItem?
    suspend fun createProject(name: String, description: String): Long
    suspend fun saveBlueprint(projectId: Long, blueprintJson: String)
    suspend fun createGeneration(projectId: Long): Long
    suspend fun getGeneration(id: Long): GenerationItem?
    suspend fun updateGeneration(generation: GenerationItem)
}
