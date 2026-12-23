package com.addonstudio.ai.generator

import com.addonstudio.ai.domain.model.ModBlueprint
import kotlinx.serialization.json.JsonPrimitive

class ScriptApiGenerator {
    fun generate(blueprint: ModBlueprint): String? {
        if (blueprint.scripts.isEmpty()) return null
        val usesTick = blueprint.scripts.any { it.event == "tick" }
        return buildString {
            append("import { world")
            if (usesTick) append(", system")
            append(" } from \"@minecraft/server\";\n\n")
            blueprint.scripts.forEach { script ->
                when (script.event) {
                    "itemUse" -> appendItemUse(this, script.targetId)
                    "entityHitEntity" -> appendEntityHit(this, script.targetId)
                    "tick" -> appendTick(this, script.targetId)
                }
            }
        }
    }

    private fun appendItemUse(output: StringBuilder, targetId: String) {
        output.append(
            """
world.afterEvents.itemUse.subscribe((event) => {
    if (event.itemStack.typeId === ${quote(targetId)}) {
        const entity = event.source;
        entity.dimension.spawnParticle("minecraft:basic_attack_damage", entity.location);
    }
});

""".trimIndent()
        )
    }

    private fun appendEntityHit(output: StringBuilder, targetId: String) {
        output.append(
            """
world.afterEvents.entityHitEntity.subscribe((event) => {
    if (event.hitEntity.typeId === ${quote(targetId)}) {
        event.hitEntity.applyDamage(2, {
            cause: "entityAttack",
            source: event.damagingEntity
        });
    }
});

""".trimIndent()
        )
    }

    private fun appendTick(output: StringBuilder, targetId: String) {
        output.append(
            """
system.runInterval(() => {
    world.getAllEntities().forEach((entity) => {
        if (entity.typeId === ${quote(targetId)}) {
            entity.dimension.spawnParticle("minecraft:basic_attack_damage", entity.location);
        }
    });
}, 20);

""".trimIndent()
        )
    }

    private fun quote(value: String): String = JsonPrimitive(value).toString()
}
