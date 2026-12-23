package com.addonstudio.ai.domain.model

data class ProjectItem(
    val id: Long = 0,
    val name: String,
    val description: String,
    val blueprintJson: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
    val minecraftVersion: String = "1.26.62",
    val status: String = "Черновик"
)

data class GenerationItem(
    val id: Long = 0,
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
