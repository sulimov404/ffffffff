package com.addonstudio.ai.generator

import com.addonstudio.ai.domain.model.BlueprintValidationResult
import com.addonstudio.ai.domain.model.ModBlueprint

class BlueprintValidator {
    fun validate(blueprint: ModBlueprint): BlueprintValidationResult {
        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        val ids = mutableMapOf<String, String>()

        if (!Regex("[a-z][a-z0-9_]*").matches(blueprint.namespace)) {
            errors += "namespace должен содержать только строичные латинские буквы, цифры и _"
        }
        if (blueprint.name.isBlank()) errors += "name не может быть пустым"
        if (blueprint.blocks.isEmpty() && blueprint.items.isEmpty() && blueprint.mobs.isEmpty()) {
            errors += "Добавьте хотя бы один блок, предмет или моба"
        }

        fun register(id: String, kind: String) {
            if (!id.startsWith("${blueprint.namespace}:") || id.length <= blueprint.namespace.length + 1) {
                errors += "$kind ${id}: ID должен принадлежать namespace ${blueprint.namespace}"
            }
            if (ids.put(id, kind) != null) errors += "Дублирующийся ID: $id"
        }

        blueprint.blocks.forEach { register(it.id, "block") }
        blueprint.items.forEach { register(it.id, "item") }
        blueprint.mobs.forEach {
            register(it.id, "mob")
            if (it.health !in 1..32_000) errors += "Некорректное здоровье у ${it.id}: ${it.health}"
        }

        blueprint.recipes.forEachIndexed { index, recipe ->
            if (recipe.resultId !in ids) errors += "Рецепт ${index + 1}: неизвестный resultId ${recipe.resultId}"
            if (recipe.ingredients.isEmpty()) errors += "Рецепт ${index + 1}: пустой список ингредиентов"
            recipe.ingredients.forEach { ingredient ->
                if (ingredient.startsWith("${blueprint.namespace}:") && ingredient !in ids) {
                    errors += "Рецепт ${index + 1}: неизвестный ингредиент $ingredient"
                }
            }
        }

        val events = setOf("itemUse", "entityHitEntity", "tick")
        blueprint.scripts.forEach { script ->
            if (script.targetId !in ids) errors += "Скрипт ${script.id}: неизвестный targetId ${script.targetId}"
            if (script.event !in events) errors += "Скрипт ${script.id}: unsupported event ${script.event}"
        }

        if (blueprint.recipes.isEmpty()) warnings += "Рецепты крафта не заданы"
        if (blueprint.scripts.isEmpty() && blueprint.generateScriptAbilities) {
            warnings += "Script API включён, но scripts пуст"
        }
        return BlueprintValidationResult(errors = errors, warnings = warnings)
    }
}
