package com.addonstudio.ai.packaging

import com.addonstudio.ai.generator.GeneratedProject
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File

data class AddonValidationReport(
    val errors: List<String>,
    val warnings: List<String>
) {
    val valid: Boolean get() = errors.isEmpty()
}

class AddonValidator {
    fun validate(project: GeneratedProject): AddonValidationReport {
        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        val uuids = mutableMapOf<String, String>()
        val root = project.behaviorPack.parentFile?.parentFile
        if (root == null) return AddonValidationReport(listOf("Invalid project path"), warnings)
        val jsonFiles = root.walkTopDown()
            .filter { it.isFile && it.extension == "json" }
            .toList()

        jsonFiles.forEach { file ->
            val element = runCatching { Json.parseToJsonElement(file.readText()) }
                .getOrElse { error ->
                    errors += "${file.name}: ${error.message}"
                    return@forEach
                }
            collectUuids(element, file.name, uuids, errors)
        }

        listOf(
            File(project.resourcePack, "textures/item_texture.json") to "item",
            File(project.resourcePack, "textures/terrain_texture.json") to "terrain"
        ).forEach { (file, kind) ->
            if (!file.exists()) {
                warnings += "$kind texture atlas is missing"
                return@forEach
            }
            val atlas = runCatching { Json.parseToJsonElement(file.readText()).jsonObject }
                .getOrNull() ?: return@forEach
            val textureData = atlas["texture_data"] as? JsonObject ?: return@forEach
            textureData.values.forEach { entry ->
                val texturePath = (entry as? JsonObject)?.get("textures")?.jsonPrimitive?.content
                if (texturePath == null) {
                    warnings += "$kind atlas entry has no textures path"
                } else if (!File(project.resourcePack, "$texturePath.png").exists()) {
                    errors += "$kind texture not found: $texturePath.png"
                }
            }
        }

        if (jsonFiles.isEmpty()) errors += "No JSON files were generated"
        return AddonValidationReport(errors = errors, warnings = warnings)
    }

    private fun collectUuids(
        element: kotlinx.serialization.json.JsonElement,
        fileName: String,
        uuids: MutableMap<String, String>,
        errors: MutableList<String>
    ) {
        when (element) {
            is JsonObject -> element.values.forEach { collectUuids(it, fileName, uuids, errors) }
            is JsonArray -> element.forEach { collectUuids(it, fileName, uuids, errors) }
            is JsonNull -> Unit
            else -> {
                val key = element.jsonPrimitive.content
                if (key.matches(UUID_REGEX)) {
                    val previous = uuids.put(key, fileName)
                    if (previous != null) errors += "Duplicate UUID $key in $fileName and $previous"
                }
            }
        }
    }

    private companion object {
        val UUID_REGEX = Regex(
            "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}"
        )
    }
}
