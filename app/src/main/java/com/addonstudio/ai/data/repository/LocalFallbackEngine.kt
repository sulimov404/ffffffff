package com.addonstudio.ai.data.repository

import com.addonstudio.ai.domain.model.BlueprintBlock
import com.addonstudio.ai.domain.model.BlueprintItem
import com.addonstudio.ai.domain.model.BlueprintMob
import com.addonstudio.ai.domain.model.BlueprintRecipe
import com.addonstudio.ai.domain.model.BlueprintScript
import com.addonstudio.ai.domain.model.ModBlueprint
import com.addonstudio.ai.domain.model.ModScale
import kotlinx.serialization.json.Json

class LocalFallbackEngine(private val json: Json) {
    fun complete(systemPrompt: String, userPrompt: String): String {
        if (systemPrompt.contains("mod_blueprint", ignoreCase = true) ||
            systemPrompt.contains("ModBlueprint", ignoreCase = true)
        ) {
            return json.encodeToString(ModBlueprint.serializer(), createBlueprint(userPrompt))
        }
        return "Локальный план:\n$userPrompt\n\nСетевой ИИ недоступен, поэтому создан базовый офлайн-план."
    }

    fun createBlueprint(description: String): ModBlueprint {
        val text = description.lowercase()
        val scale = when {
            text.contains("global") || text.contains("глобальн") -> ModScale.GLOBAL
            text.contains("mini") || text.contains("мини") -> ModScale.MINI
            else -> ModScale.MEDIUM
        }
        val crystal = text.contains("кристал") || text.contains("crystal") || text.contains("маг")
        val prefix = if (crystal) "crystal" else "arcane"
        val color = if (crystal) "#55E6FF" else "#B28CFF"
        val dark = if (crystal) "#2178A8" else "#5B3A9E"
        val namespace = "mymod"

        val blocks = mutableListOf(
            BlueprintBlock(
                id = "$namespace:${prefix}_ore",
                name = "Руда $prefix",
                archetype = "ore",
                primaryColor = color,
                secondaryColor = dark
            )
        )
        if (scale != ModScale.MINI) {
            blocks += BlueprintBlock(
                id = "$namespace:${prefix}_block",
                name = "Блок $prefix",
                archetype = "block",
                primaryColor = color,
                secondaryColor = dark
            )
        }

        val items = mutableListOf(
            BlueprintItem(
                id = "$namespace:${prefix}_ingot",
                name = "Слиток $prefix",
                archetype = "ingot",
                primaryColor = color,
                secondaryColor = dark
            ),
            BlueprintItem(
                id = "$namespace:${prefix}_sword",
                name = "Меч $prefix",
                archetype = "sword",
                primaryColor = color,
                secondaryColor = "#8B5A2B",
                armorSlot = null
            )
        )
        if (scale != ModScale.MINI) {
            items += BlueprintItem(
                id = "$namespace:${prefix}_pickaxe",
                name = "Кирка $prefix",
                archetype = "pickaxe",
                primaryColor = color,
                secondaryColor = "#8B5A2B"
            )
        }
        if (scale == ModScale.GLOBAL) {
            listOf("helmet", "chestplate", "leggings", "boots").forEach { slot ->
                items += BlueprintItem(
                    id = "$namespace:${prefix}_$slot",
                    name = "Деталь брони $slot",
                    archetype = slot,
                    primaryColor = color,
                    secondaryColor = dark,
                    armorSlot = slot
                )
            }
            items += BlueprintItem(
                id = "$namespace:${prefix}_staff",
                name = "Посох $prefix",
                archetype = "staff",
                primaryColor = color,
                secondaryColor = "#6B4226"
            )
        }

        val mobs = mutableListOf(
            BlueprintMob(
                id = "$namespace:${prefix}_golem",
                name = "Голем $prefix",
                behavior = "Агрессивный, ближний бой",
                health = if (scale == ModScale.GLOBAL) 80 else 30,
                archetype = "golem",
                primaryColor = color,
                secondaryColor = dark
            )
        )
        if (scale != ModScale.MINI) {
            mobs += BlueprintMob(
                id = "$namespace:${prefix}_wraith",
                name = "Призрак $prefix",
                behavior = "Мирный, бродит",
                health = 16,
                archetype = "wraith",
                primaryColor = color,
                secondaryColor = dark
            )
        }
        if (scale == ModScale.GLOBAL) {
            mobs += BlueprintMob(
                id = "$namespace:ancient_guardian",
                name = "Древний страж",
                behavior = "Босс, ближний бой и призыв",
                health = 200,
                archetype = "dragon",
                primaryColor = dark,
                secondaryColor = color,
                boss = true
            )
        }

        val recipes = mutableListOf(
            BlueprintRecipe(
                resultId = "$namespace:${prefix}_ingot",
                ingredients = listOf("$namespace:${prefix}_ore"),
                shaped = false
            ),
            BlueprintRecipe(
                resultId = "$namespace:${prefix}_sword",
                ingredients = listOf(
                    "$namespace:${prefix}_ingot",
                    "$namespace:${prefix}_ingot",
                    "minecraft:stick"
                ),
                shaped = true
            )
        )
        if (scale != ModScale.MINI) {
            recipes += BlueprintRecipe(
                resultId = "$namespace:${prefix}_pickaxe",
                ingredients = listOf(
                    "$namespace:${prefix}_ingot",
                    "$namespace:${prefix}_ingot",
                    "$namespace:${prefix}_ingot",
                    "minecraft:stick",
                    "minecraft:stick"
                ),
                shaped = true
            )
        }

        val scriptsEnabled = optionEnabled(description, "scripts") ||
            text.contains("скрипт") || text.contains("способност")
        val scripts = if (scriptsEnabled) {
            listOf(
                BlueprintScript(
                    id = "magic_weapon",
                    targetId = "$namespace:${prefix}_sword",
                    event = "itemUse",
                    description = "Нанести урон и создать частицы при использовании меча"
                ),
                BlueprintScript(
                    id = "golem_hit",
                    targetId = "$namespace:${prefix}_golem",
                    event = "entityHitEntity",
                    description = "Применить эффект при попадании по голему"
                )
            )
        } else {
            emptyList()
        }

        return ModBlueprint(
            namespace = namespace,
            name = if (crystal) "Древняя магия кристаллов" else "Арканный мод",
            description = description,
            scale = scale,
            blocks = blocks,
            items = items,
            mobs = mobs,
            recipes = recipes,
            scripts = scripts,
            generateOreFeatures = optionEnabled(description, "ore") || text.contains("генерац"),
            generateScriptAbilities = scriptsEnabled,
            translateToRussian = optionEnabled(description, "russian") || text.contains("перевод")
        )
    }

    private fun optionEnabled(text: String, name: String): Boolean =
        Regex("$name\\s*=\\s*true", RegexOption.IGNORE_CASE).containsMatchIn(text)
}
