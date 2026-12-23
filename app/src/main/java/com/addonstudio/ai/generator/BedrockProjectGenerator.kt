package com.addonstudio.ai.generator

import com.addonstudio.ai.domain.model.BlueprintMob
import com.addonstudio.ai.domain.model.BlueprintRecipe
import com.addonstudio.ai.domain.model.ModBlueprint
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.File
import java.util.UUID

data class GeneratedProject(
    val behaviorPack: File,
    val resourcePack: File,
    val fileCount: Int
)

class BedrockProjectGenerator(
    private val pixelArtGenerator: PixelArtGenerator = PixelArtGenerator(),
    private val geoModelGenerator: GeoModelGenerator = GeoModelGenerator(),
    private val scriptApiGenerator: ScriptApiGenerator = ScriptApiGenerator()
) {
    private val prettyJson = Json { prettyPrint = true }

    suspend fun generate(
        blueprint: ModBlueprint,
        outputRoot: File,
        onProgress: suspend (Int, String) -> Unit = { _, _ -> }
    ): GeneratedProject {
        onProgress(1, "Подготовка пакетов")
        outputRoot.deleteRecursively()
        val behaviorPack = File(outputRoot, "behavior_packs/addon_studio").apply { mkdirs() }
        val resourcePack = File(outputRoot, "resource_packs/addon_studio").apply { mkdirs() }

        onProgress(2, "Манифесты BP/RP")
        writeManifests(behaviorPack, resourcePack, blueprint)
        onProgress(3, "Иконки пакетов")
        writeIcons(behaviorPack, resourcePack, blueprint)
        onProgress(4, "Пиксель-арт предметов")
        writeItems(behaviorPack, resourcePack, blueprint)
        onProgress(5, "Текстуры блоков")
        writeBlocks(behaviorPack, resourcePack, blueprint)
        onProgress(6, "Рецепты крафта")
        writeRecipes(behaviorPack, blueprint)
        onProgress(7, "3D-модели и мобы")
        writeMobs(behaviorPack, resourcePack, blueprint)
        onProgress(8, "Правила генерации в мире")
        writeFeatureRules(behaviorPack, blueprint)
        onProgress(9, "Script API")
        writeScripts(behaviorPack, blueprint)
        onProgress(10, "Локализации")
        writeLang(resourcePack, blueprint)
        onProgress(11, "Ассеты собраны")
        val fileCount = outputRoot.walkTopDown().count { it.isFile }
        onProgress(12, "Файлов сгенерировано: $fileCount")

        return GeneratedProject(
            behaviorPack = behaviorPack,
            resourcePack = resourcePack,
            fileCount = fileCount
        )
    }

    private fun writeManifests(behaviorPack: File, resourcePack: File, blueprint: ModBlueprint) {
        val hasScripts = blueprint.scripts.isNotEmpty()
        val behaviorModules = buildJsonArray {
            add(
                buildJsonObject {
                    put("type", "data")
                    put("uuid", UUID.randomUUID().toString())
                    put("version", intArray(1, 0, 0))
                }
            )
            if (hasScripts) {
                add(
                    buildJsonObject {
                        put("type", "script")
                        put("language", "javascript")
                        put("uuid", UUID.randomUUID().toString())
                        put("version", intArray(1, 0, 0))
                    }
                )
            }
        }
        val behaviorManifest = buildJsonObject {
            put("format_version", 2)
            put(
                "header",
                buildJsonObject {
                    put("name", "${blueprint.name} BP")
                    put("description", blueprint.description)
                    put("uuid", UUID.randomUUID().toString())
                    put("version", intArray(1, 0, 0))
                    put("min_engine_version", intArray(1, 26, 0))
                }
            )
            put("modules", behaviorModules)
            if (hasScripts) {
                put(
                    "dependencies",
                    buildJsonArray {
                        add(
                            buildJsonObject {
                                put("module_name", "@minecraft/server")
                                put("version", "2.0.0")
                            }
                        )
                    }
                )
            }
        }
        val resourceManifest = buildJsonObject {
            put("format_version", 2)
            put(
                "header",
                buildJsonObject {
                    put("name", "${blueprint.name} RP")
                    put("description", blueprint.description)
                    put("uuid", UUID.randomUUID().toString())
                    put("version", intArray(1, 0, 0))
                    put("min_engine_version", intArray(1, 26, 0))
                }
            )
            put(
                "modules",
                buildJsonArray {
                    add(
                        buildJsonObject {
                            put("type", "resources")
                            put("uuid", UUID.randomUUID().toString())
                            put("version", intArray(1, 0, 0))
                        }
                    )
                }
            )
        }
        writeJson(File(behaviorPack, "manifest.json"), behaviorManifest)
        writeJson(File(resourcePack, "manifest.json"), resourceManifest)
    }

    private fun writeIcons(behaviorPack: File, resourcePack: File, blueprint: ModBlueprint) {
        val primary = blueprint.blocks.firstOrNull()?.primaryColor
            ?: blueprint.items.firstOrNull()?.primaryColor
            ?: "#22C55E"
        val secondary = blueprint.blocks.firstOrNull()?.secondaryColor ?: "#0E1712"
        val spec = PixelArtSpec("block", primary, secondary, size = 64)
        writePng(File(behaviorPack, "pack_icon.png"), spec)
        writePng(File(resourcePack, "pack_icon.png"), spec)
    }

    private fun writeItems(behaviorPack: File, resourcePack: File, blueprint: ModBlueprint) {
        val behaviorItems = mutableMapOf<String, JsonElement>()
        val resourceItems = mutableListOf<JsonElement>()
        val textureData = mutableMapOf<String, JsonElement>()
        blueprint.items.forEach { item ->
            val key = item.id.replace(':', '_')
            behaviorItems.put(
                item.id,
                buildJsonObject {
                    put(
                        "components",
                        buildJsonObject {
                            put("minecraft:icon", key)
                            put(
                                "minecraft:display_name",
                                buildJsonObject { put("value", "item.${item.id}.name") }
                            )
                            put("minecraft:max_stack_size", if (item.armorSlot == null) 64 else 1)
                        }
                    )
                }
            )
            resourceItems.add(
                buildJsonObject {
                    put("name", "item.${item.id}.name")
                    put("id", item.id)
                }
            )
            textureData.put(
                key,
                buildJsonObject { put("textures", "textures/item/$key") }
            )
            writePng(
                File(resourcePack, "textures/item/$key.png"),
                PixelArtSpec(item.archetype, item.primaryColor, item.secondaryColor)
            )
        }
        writeJson(File(behaviorPack, "items.json"), JsonObject(behaviorItems))
        writeJson(File(resourcePack, "items.json"), JsonArray(resourceItems))
        writeJson(
            File(resourcePack, "textures/item_texture.json"),
            buildJsonObject { put("texture_data", JsonObject(textureData)) }
        )
    }

    private fun writeBlocks(behaviorPack: File, resourcePack: File, blueprint: ModBlueprint) {
        val resourceBlocks = mutableMapOf<String, JsonElement>()
        val textureData = mutableMapOf<String, JsonElement>()
        blueprint.blocks.forEach { block ->
            val key = block.id.replace(':', '_')
            val shortName = block.id.substringAfter(':')
            val materialInstances = buildJsonObject {
                put(
                    "*",
                    buildJsonObject {
                        put("texture", key)
                        put("render_method", "alpha_test")
                    }
                )
            }
            resourceBlocks.put(
                block.id,
                buildJsonObject {
                    put(
                        "components",
                        buildJsonObject { put("minecraft:material_instances", materialInstances) }
                    )
                }
            )
            textureData.put(
                key,
                buildJsonObject { put("textures", "textures/blocks/$key") }
            )
            writePng(
                File(resourcePack, "textures/blocks/$key.png"),
                PixelArtSpec(block.archetype, block.primaryColor, block.secondaryColor)
            )
            writeText(
                File(resourcePack, "models/blocks/$key.geo.json"),
                geoModelGenerator.generate(
                    BlueprintMob(
                        id = block.id,
                        name = block.name,
                        behavior = "block",
                        health = 1,
                        archetype = "block",
                        primaryColor = block.primaryColor,
                        secondaryColor = block.secondaryColor
                    )
                )
            )
            writeJson(
                File(behaviorPack, "blocks/$shortName.json"),
                buildJsonObject {
                    put("format_version", "1.26.70")
                    put(
                        "minecraft:block",
                        buildJsonObject {
                            put(
                                "description",
                                buildJsonObject {
                                    put("identifier", block.id)
                                    put(
                                        "menu_category",
                                        buildJsonObject { put("category", "items") }
                                    )
                                }
                            )
                            put(
                                "components",
                                buildJsonObject {
                                    put("minecraft:geometry", "geometry.$key")
                                    put("minecraft:material_instances", materialInstances)
                                    put(
                                        "minecraft:sound",
                                        buildJsonObject { put("sound", "stone") }
                                    )
                                }
                            )
                        }
                    )
                }
            )
        }
        writeJson(File(resourcePack, "blocks.json"), JsonObject(resourceBlocks))
        writeJson(
            File(resourcePack, "textures/terrain_texture.json"),
            buildJsonObject { put("texture_data", JsonObject(textureData)) }
        )
    }

    private fun writeRecipes(behaviorPack: File, blueprint: ModBlueprint) {
        blueprint.recipes.forEachIndexed { index, recipe ->
            val name = recipe.resultId.substringAfter(':')
            writeJson(File(behaviorPack, "recipes/${name}_$index.json"), recipeJson(recipe, index))
            if (!recipe.shaped && recipe.resultId.endsWith("_ingot")) {
                writeJson(
                    File(behaviorPack, "recipes/${name}_smelting.json"),
                    furnaceRecipeJson(recipe, index)
                )
            }
        }
    }

    private fun recipeJson(recipe: BlueprintRecipe, index: Int): JsonObject {
        val result = buildJsonObject {
            put("item", recipe.resultId)
            put("count", 1)
        }
        val description = buildJsonObject {
            put("identifier", recipeIdentifier(recipe, index))
        }
        val tags = buildJsonArray { add("crafting_table") }
        return buildJsonObject {
            put("format_version", "1.12")
            if (recipe.shaped) {
                val rows = recipe.ingredients.chunked(3)
                put(
                    "minecraft:recipe_shaped",
                    buildJsonObject {
                        put("description", description)
                        put("tags", tags)
                        put(
                            "pattern",
                            buildJsonArray {
                                rows.forEachIndexed { rowIndex, row ->
                                    add(
                                        row.indices.joinToString("") { column ->
                                            ('A'.code + rowIndex * 3 + column).toChar().toString()
                                        }
                                    )
                                }
                            }
                        )
                        put(
                            "key",
                            buildJsonObject {
                                recipe.ingredients.forEachIndexed { ingredientIndex, ingredient ->
                                    put(
                                        ('A'.code + ingredientIndex).toChar().toString(),
                                        buildJsonObject { put("item", ingredient) }
                                    )
                                }
                            }
                        )
                        put("result", result)
                    }
                )
            } else {
                put(
                    "minecraft:recipe_shapeless",
                    buildJsonObject {
                        put("description", description)
                        put("tags", tags)
                        put(
                            "ingredients",
                            buildJsonArray {
                                recipe.ingredients.forEach { ingredient ->
                                    add(buildJsonObject { put("item", ingredient) })
                                }
                            }
                        )
                        put("result", result)
                    }
                )
            }
        }
    }

    private fun furnaceRecipeJson(recipe: BlueprintRecipe, index: Int): JsonObject = buildJsonObject {
        put("format_version", "1.12")
        put(
            "minecraft:recipe_furnace",
            buildJsonObject {
                put(
                    "description",
                    buildJsonObject { put("identifier", recipeIdentifier(recipe, index)) }
                )
                put(
                    "tags",
                    buildJsonArray {
                        add("furnace")
                        add("smoker")
                        add("campfire")
                        add("soul_campfire")
                    }
                )
                put(
                    "input",
                    buildJsonObject { put("item", recipe.ingredients.first()) }
                )
                put("output", recipe.resultId)
            }
        )
    }

    private fun recipeIdentifier(recipe: BlueprintRecipe, index: Int): String =
        "${recipe.resultId.substringBefore(':')}:recipe_${recipe.resultId.substringAfter(':')}_$index"

    private fun writeMobs(behaviorPack: File, resourcePack: File, blueprint: ModBlueprint) {
        blueprint.mobs.forEach { mob ->
            val key = mob.id.replace(':', '_')
            val shortName = mob.id.substringAfter(':')
            val entity = buildJsonObject {
                put("format_version", "1.20.0")
                put(
                    "minecraft:entity",
                    buildJsonObject {
                        put(
                            "description",
                            buildJsonObject {
                                put("identifier", mob.id)
                                put("is_spawnable", true)
                                put("is_summonable", true)
                                put("is_experimental", false)
                            }
                        )
                        put(
                            "components",
                            buildJsonObject {
                                put("minecraft:health", buildJsonObject { put("value", mob.health) })
                                put("minecraft:movement", buildJsonObject { put("value", 0.25) })
                                put("minecraft:nameable", buildJsonObject {})
                                put(
                                    "minecraft:behavior.melee_attack",
                                    buildJsonObject { put("priority", 2) }
                                )
                                put(
                                    "minecraft:behavior.random_look_around",
                                    buildJsonObject { put("priority", 3) }
                                )
                                put(
                                    "minecraft:behavior.random_walk",
                                    buildJsonObject { put("priority", 4) }
                                )
                            }
                        )
                    }
                )
            }
            writeJson(File(behaviorPack, "entities/$shortName.json"), entity)
            writeJson(
                File(behaviorPack, "spawn_rules/$shortName.json"),
                buildJsonObject {
                    put("format_version", "1.20.0")
                    put(
                        "minecraft:spawn_rules",
                        buildJsonObject {
                            put(
                                "description",
                                buildJsonObject { put("identifier", mob.id) }
                            )
                            put(
                                "conditions",
                                buildJsonArray {
                                    add(
                                        buildJsonObject {
                                            put("minecraft:spawn_surface", "ground")
                                            put("max_count", if (mob.boss) 1 else 8)
                                        }
                                    )
                                }
                            )
                        }
                    )
                }
            )
            val dropId = blueprint.items.firstOrNull { it.id.endsWith("_ingot") }?.id
                ?: blueprint.blocks.firstOrNull()?.id
                ?: "minecraft:stick"
            writeJson(
                File(behaviorPack, "loot_tables/entities/$shortName.json"),
                buildJsonObject {
                    put(
                        "pools",
                        buildJsonArray {
                            add(
                                buildJsonObject {
                                    put("rolls", 1)
                                    put(
                                        "entries",
                                        buildJsonArray {
                                            add(
                                                buildJsonObject {
                                                    put("type", "item")
                                                    put("name", dropId)
                                                }
                                            )
                                        }
                                    )
                                }
                            )
                        }
                    )
                }
            )

            writeJson(
                File(resourcePack, "entity/$shortName.entity.json"),
                buildJsonObject {
                    put("format_version", "1.10.0")
                    put(
                        "minecraft:client_entity",
                        buildJsonObject {
                            put(
                                "description",
                                buildJsonObject {
                                    put("identifier", mob.id)
                                    put(
                                        "materials",
                                        buildJsonObject { put("default", "entity_alphatest") }
                                    )
                                    put(
                                        "textures",
                                        buildJsonObject {
                                            put("default", "textures/entity/$key")
                                        }
                                    )
                                    put(
                                        "geometry",
                                        buildJsonObject { put("default", "geometry.$key") }
                                    )
                                    put(
                                        "animations",
                                        buildJsonObject {
                                            put("walk", "animation.$key.walk")
                                        }
                                    )
                                    put(
                                        "scripts",
                                        buildJsonObject {
                                            put(
                                                "animate",
                                                buildJsonArray {
                                                    add(
                                                        buildJsonObject { put("walk", "walk") }
                                                    )
                                                }
                                            )
                                        }
                                    )
                                }
                            )
                        }
                    )
                }
            )
            writeText(
                File(resourcePack, "models/entity/$key.geo.json"),
                geoModelGenerator.generate(mob)
            )
            writeText(
                File(resourcePack, "animations/$key.animation.json"),
                geoModelGenerator.generateAnimation(mob)
            )
            writePng(
                File(resourcePack, "textures/entity/$key.png"),
                PixelArtSpec(mob.archetype, mob.primaryColor, mob.secondaryColor, size = 32)
            )
        }
    }

    private fun writeFeatureRules(behaviorPack: File, blueprint: ModBlueprint) {
        if (!blueprint.generateOreFeatures) return
        val ores = blueprint.blocks.filter { it.archetype == "ore" }
        writeJson(
            File(behaviorPack, "feature_rules.json"),
            buildJsonObject {
                put("format_version", "1.20.0")
                put(
                    "feature_rules",
                    buildJsonArray {
                        ores.forEach { ore ->
                            add(
                                buildJsonObject {
                                    put("priority", 1)
                                    put(
                                        "features",
                                        buildJsonArray { add(ore.id) }
                                    )
                                }
                            )
                        }
                    }
                )
            }
        )
    }

    private fun writeScripts(behaviorPack: File, blueprint: ModBlueprint) {
        scriptApiGenerator.generate(blueprint)?.let { script ->
            writeText(File(behaviorPack, "scripts/main.js"), script)
        }
        blueprint.scripts.forEach { script ->
            writeText(
                File(behaviorPack, "functions/${script.id}.mcfunction"),
                "say ${script.id}\n"
            )
        }
    }

    private fun writeLang(resourcePack: File, blueprint: ModBlueprint) {
        val english = StringBuilder()
        val russian = StringBuilder()
        blueprint.blocks.forEach { block ->
            english.append("tile.${block.id}.name=${block.name}\n")
            russian.append("tile.${block.id}.name=${block.name}\n")
        }
        blueprint.items.forEach { item ->
            english.append("item.${item.id}.name=${item.name}\n")
            russian.append("item.${item.id}.name=${item.name}\n")
        }
        blueprint.mobs.forEach { mob ->
            english.append("entity.${mob.id}.name=${mob.name}\n")
            russian.append("entity.${mob.id}.name=${mob.name}\n")
        }
        writeText(File(resourcePack, "texts/languages/en_US.lang"), english.toString())
        if (blueprint.translateToRussian) {
            writeText(File(resourcePack, "texts/languages/ru_RU.lang"), russian.toString())
        }
    }

    private fun writeJson(file: File, element: JsonElement) {
        writeText(file, prettyJson.encodeToString(JsonElement.serializer(), element))
    }

    private fun writeText(file: File, text: String) {
        file.parentFile?.mkdirs()
        file.writeText(text)
    }

    private fun writePng(file: File, spec: PixelArtSpec) {
        file.parentFile?.mkdirs()
        val bitmap = pixelArtGenerator.generate(spec)
        file.writeBytes(pixelArtGenerator.encodePng(bitmap))
        bitmap.recycle()
    }

    private fun intArray(vararg values: Int): JsonArray = buildJsonArray {
        values.forEach { add(it) }
    }
}
