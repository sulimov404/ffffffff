package com.addonstudio.ai.generator

import com.addonstudio.ai.domain.model.BlueprintMob
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeoModelGeneratorTest {
    private val generator = GeoModelGenerator()
    private val mob = BlueprintMob(
        id = "mymod:golem",
        name = "Golem",
        behavior = "Aggressive",
        health = 20,
        archetype = "golem",
        primaryColor = "#55E6FF",
        secondaryColor = "#2178A8"
    )

    @Test
    fun geometryContainsBonesAndCubes() {
        val root = Json.parseToJsonElement(generator.generate(mob)).jsonObject
        assertEquals("1.12.0", root.getValue("format_version").toString().trim('"'))
        val geometry = root.getValue("minecraft:geometry").jsonArray.single().jsonObject
        val bones = geometry.getValue("bones").jsonArray
        assertTrue(bones.size >= 4)
        assertTrue(bones.all { it.jsonObject.containsKey("cubes") })
    }

    @Test
    fun animationIsValidJson() {
        val root = Json.parseToJsonElement(generator.generateAnimation(mob)).jsonObject
        assertTrue(root.containsKey("animations"))
    }
}
