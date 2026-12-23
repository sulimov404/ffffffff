package com.addonstudio.ai.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val blueprintJson: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
    val minecraftVersion: String = "1.26.62"
)

@Entity(
    tableName = "generations",
    foreignKeys = [ForeignKey(
        entity = ProjectEntity::class,
        parentColumns = ["id"],
        childColumns = ["projectId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("projectId")]
)
data class GenerationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val status: String,
    val progress: Int = 0,
    val currentStep: String = "",
    val totalSteps: Int = 16,
    val detail: String = "",
    val error: String? = null,
    val outputPath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
