package com.addonstudio.ai.generator

import com.addonstudio.ai.domain.model.BlueprintBlock
import com.addonstudio.ai.domain.model.BlueprintItem
import com.addonstudio.ai.domain.model.BlueprintMob
import com.addonstudio.ai.domain.model.BlueprintRecipe
import com.addonstudio.ai.domain.model.BlueprintScript
import com.addonstudio.ai.domain.model.ModBlueprint
import com.addonstudio.ai.domain.model.ModScale
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlueprintValidatorTest {
    private val validator = BlueprintValidator()

    @Test
    fun validBlueprintPasses() {
        val result = validator.validate(blueprint())
        assertTrue(result.errors.joinToString(), result.valid)
    }

    @Test
    fun unknownRecipeResultFails() {
        val blueprint = blueprint().copy(
            recipes = listOf(BlueprintRecipe("mymod:missing", listOf("mymod:ore")))
        )
        assertFalse(validator.validate(blueprint).valid)
    }

    @Test
    fun duplicateIdsFail() {
        val blueprint = blueprint().copy(
            items = listOf(
                BlueprintItem("mymod:ore", "Duplicate", "ingot", "#FFFFFF", "#000000")
            )
        )
        assertFalse(validator.validate(blueprint).valid)
    }

    private fun blueprint() = ModBlueprint(
        namespace = "mymod",
        name = "Test",
        description = "Test mod",
        scale = ModScale.MINI,
        blocks = listOf(
            BlueprintBlock("mymod:ore", "Ore", "ore", "#55E6FF", "#2178A8")
        ),
        items = listOf(
            BlueprintItem("mymod:ingot", "Ingot", "ingot", "#55E6FF", "#2178A8")
        ),
        mobs = listOf(
            BlueprintMob("mymod:golem", "Golem", "Aggressive", 20, "golem", "#55E6FF", "#2178A8")
        ),
        recipes = listOf(
            BlueprintRecipe("mymod:ingot", listOf("mymod:ore"), shaped = false)
        ),
        scripts = listOf(
            BlueprintScript("magic", "mymod:golem", "entityHitEntity", "Hit")
        )
    )
}
