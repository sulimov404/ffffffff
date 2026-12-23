package com.addonstudio.ai.generator

import com.addonstudio.ai.data.repository.LocalFallbackEngine
import com.addonstudio.ai.domain.model.AiSource
import com.addonstudio.ai.domain.model.ModBlueprint
import com.addonstudio.ai.domain.model.ModScale
import com.addonstudio.ai.domain.repository.AiClientRepository
import kotlinx.serialization.json.Json

class FullModArchitect(
    private val ai: AiClientRepository,
    private val json: Json,
    private val fallback: LocalFallbackEngine,
    private val validator: BlueprintValidator = BlueprintValidator()
) {
    data class Result(
        val blueprint: ModBlueprint,
        val source: AiSource,
        val warning: String?,
        val validationErrors: List<String>
    )

    suspend fun createBlueprint(
        description: String,
        scale: ModScale,
        recipes: Boolean,
        oreFeatures: Boolean,
        scripts: Boolean,
        russian: Boolean
    ): Result {
        require(description.isNotBlank()) { "Опишите концепцию мода" }
        val options = "DESCRIPTION: $description\nSCALE: ${scale.name}\n" +
            "OPTIONS: recipes=$recipes; ore=$oreFeatures; scripts=$scripts; russian=$russian"
        val response = ai.complete(SYSTEM_PROMPT, options, jsonResponse = true)
        val parsed = runCatching {
            json.decodeFromString(ModBlueprint.serializer(), extractJson(response.content))
        }.getOrNull()
        val validation = parsed?.let(validator::validate)
        if (parsed != null && validation?.valid == true) {
            return Result(parsed, response.source, response.warning, validation.warnings)
        }

        val local = fallback.createBlueprint(options)
        val localValidation = validator.validate(local)
        val warning = buildString {
            append(response.warning ?: "Ответ ИИ не прошёл схему")
            if (!validation?.errors.isNullOrEmpty()) {
                append("; ошибки blueprint: ${validation.errors.joinToString()}")
            }
        }
        require(localValidation.valid) { localValidation.errors.joinToString() }
        return Result(local, AiSource.LOCAL_FALLBACK, warning, localValidation.warnings)
    }

    private fun extractJson(content: String): String {
        val trimmed = content.trim()
        val start = trimmed.indexOf('{')
        val end = trimmed.lastIndexOf('}')
        require(start >= 0 && end > start) { "AI response does not contain a JSON object" }
        return trimmed.substring(start, end + 1)
    }

    companion object {
        val SYSTEM_PROMPT = """
You are the architecture engine for Minecraft Bedrock Edition 1.26+ addons.
Return exactly one JSON object matching ModBlueprint and no markdown, no commentary.
The JSON must have these fields: schemaVersion (number), namespace (lowercase string),
name, description, scale (MINI, MEDIUM or GLOBAL), blocks, items, mobs, recipes, scripts,
generateOreFeatures (boolean), generateScriptAbilities (boolean), translateToRussian (boolean).
Each block has id, name, archetype, primaryColor, secondaryColor.
Each item has id, name, archetype, primaryColor, secondaryColor and nullable armorSlot.
Each mob has id, name, behavior, health (integer), archetype, primaryColor, secondaryColor, boss (boolean).
Each recipe has resultId, ingredients (array of item/block IDs), shaped (boolean).
Each script has id, targetId, event (itemUse, entityHitEntity or tick), description.
Every custom ID must use the same namespace and follow namespace:name.
Recipes, drops, loot and scripts must reference IDs that actually exist in this blueprint.
Do not invent extra fields. Return raw JSON only.
""".trimIndent()
    }
}
