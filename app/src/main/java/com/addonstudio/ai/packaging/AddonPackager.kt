package com.addonstudio.ai.packaging

import com.addonstudio.ai.generator.GeneratedProject
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class AddonPackager {
    fun packageAddon(project: GeneratedProject, outputFile: File): File {
        outputFile.parentFile?.mkdirs()
        val root = requireNotNull(project.behaviorPack.parentFile?.parentFile) {
            "Invalid behavior pack path"
        }
        ZipOutputStream(outputFile.outputStream().buffered()).use { zip ->
            root.walkTopDown()
                .filter { it.isFile }
                .sortedBy { it.relativeTo(root).path }
                .forEach { file ->
                    val entryName = file.relativeTo(root).invariantSeparatorsPath
                    zip.putNextEntry(ZipEntry(entryName))
                    file.inputStream().use { input -> input.copyTo(zip) }
                    zip.closeEntry()
                }
        }
        return outputFile
    }
}
