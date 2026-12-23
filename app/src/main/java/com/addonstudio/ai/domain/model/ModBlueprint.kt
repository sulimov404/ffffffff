package com.addonstudio.ai.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class ModScale {
    MINI,
    MEDIUM,
    GLOBAL
}

@Serializable
data class ModBlueprint(
    val schemaVersion: Int = 1,
    val namespace: String,
    val name: String,
    val description: String,
    val scale: ModScale,
    val blocks: List<BlueprintBlock> = emptyList(),
    val items: List<BlueprintItem> = emptyList(),
    val mobs: List<BlueprintMob> = emptyList(),
    val recipes: List<BlueprintRecipe> = emptyList(),
    val scripts: List<BlueprintScript> = emptyList(),
    val generateOreFeatures: Boolean = false,
    val generateScriptAbilities: Boolean = false,
    val translateToRussian: Boolean = false
)

@Serializable
data class BlueprintBlock(
    val id: String,
    val name: String,
    val archetype: String,
    val primaryColor: String,
    val secondaryColor: String
)

@Serializable
data class BlueprintItem(
    val id: String,
    val name: String,
    val archetype: String,
    val primaryColor: String,
    val secondaryColor: String,
    val armorSlot: String? = null
)

@Serializable
data class BlueprintMob(
    val id: String,
    val name: String,
    val behavior: String,
    val health: Int,
    val archetype: String,
    val primaryColor: String,
    val secondaryColor: String,
    val boss: Boolean = false
)

@Serializable
data class BlueprintRecipe(
    val resultId: String,
    val ingredients: List<String>,
    val shaped: Boolean = true
)

@Serializable
data class BlueprintScript(
    val id: String,
    val targetId: String,
    val event: String,
    val description: String
)

data class BlueprintValidationResult(
    val errors: List<String> = emptyList(),
    val warnings: List<String> = emptyList()
) {
    val valid: Boolean get() = errors.isEmpty()
}
