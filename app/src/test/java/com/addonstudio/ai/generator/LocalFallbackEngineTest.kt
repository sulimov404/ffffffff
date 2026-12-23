package com.addonstudio.ai.generator

import com.addonstudio.ai.data.repository.LocalFallbackEngine
import com.addonstudio.ai.domain.model.ModBlueprint
import com.addonstudio.ai.domain.model.ModScale
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalFallbackEngineTest {
    private val json = Json { prettyPrint = true; encodeDefaults = true }
    private val engine = LocalFallbackEngine(json)

    @Test
    fun crystalBlueprintHasConnectedIds() {
        val blueprint = engine.createBlueprint(
            "Древняя магия кристаллов GLOBAL scripts=true ore=true russian=true"
        )
        assertEquals(ModScale.GLOBAL, blueprint.scale)
        val ids = blueprint.blocks.map { it.id } + blueprint.items.map { it.id } + blueprint.mobs.map { it.id }
        blueprint.recipes.forEach { recipe ->
            assertTrue(recipe.resultId in ids)
            recipe.ingredients.filter { it.startsWith("mymod:") }.forEach { assertTrue(it in ids) }
        }
        assertTrue(blueprint.scripts.isNotEmpty())
        assertTrue(blueprint.generateOreFeatures)
        assertTrue(blueprint.translateToRussian)
    }

    @Test
    fun fallbackJsonCanBeDecodedStrictly() {
        val encoded = json.encodeToString(ModBlueprint.serializer(), engine.createBlueprint("кристалл"))
        val decoded = json.decodeFromString(ModBlueprint.serializer(), encoded)
        assertEquals("mymod", decoded.namespace)
    }
}
