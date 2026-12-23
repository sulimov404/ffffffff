package com.addonstudio.ai.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AddonDao {
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getProject(id: Long): ProjectEntity?

    @Insert
    suspend fun insertProject(project: ProjectEntity): Long

    @Query("UPDATE projects SET blueprintJson = :json, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateBlueprint(id: Long, json: String, updatedAt: Long)

    @Query("SELECT * FROM generations ORDER BY createdAt DESC")
    fun observeGenerations(): Flow<List<GenerationEntity>>

    @Query("SELECT * FROM generations WHERE id = :id")
    suspend fun getGeneration(id: Long): GenerationEntity?

    @Insert
    suspend fun insertGeneration(generation: GenerationEntity): Long

    @Update
    suspend fun updateGeneration(generation: GenerationEntity)
}
