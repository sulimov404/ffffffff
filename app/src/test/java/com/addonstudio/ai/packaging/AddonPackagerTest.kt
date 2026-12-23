package com.addonstudio.ai.packaging

import com.addonstudio.ai.generator.GeneratedProject
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.zip.ZipFile

class AddonPackagerTest {
    @Test
    fun packagesBehaviorAndResourcePacks() {
        val root = createTempDir("addon-packager")
        val behavior = File(root, "behavior_packs/addon_studio").apply { mkdirs() }
        val resource = File(root, "resource_packs/addon_studio").apply { mkdirs() }
        File(behavior, "manifest.json").writeText("{}")
        File(resource, "pack_icon.png").writeBytes(byteArrayOf(1, 2, 3))
        val output = File(root, "test.mcaddon")
        AddonPackager().packageAddon(GeneratedProject(behavior, resource, 2), output)
        ZipFile(output).use { zip ->
            assertTrue(zip.entries().toList().any { it.name == "behavior_packs/addon_studio/manifest.json" })
            assertTrue(zip.entries().toList().any { it.name == "resource_packs/addon_studio/pack_icon.png" })
        }
        root.deleteRecursively()
    }
}
