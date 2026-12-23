package com.addonstudio.ai.packaging

import android.content.Context
import android.content.pm.PackageManager
import android.util.Base64
import com.addonstudio.ai.generator.GeneratedProject
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import moe.shizuku.server.IShizukuService
import rikka.shizuku.Shizuku
import java.io.File
import java.io.FileInputStream
import java.io.IOException

data class WorldInfo(
    val name: String,
    val path: String,
    val iconPath: String?
)

class ShizukuWorldManager(context: Context) {
    private val appContext = context.applicationContext

    fun isConnected(): Boolean = runCatching {
        Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    fun requestPermission() {
        if (Shizuku.pingBinder() && !isConnected()) Shizuku.requestPermission(REQUEST_CODE)
    }

    fun listWorlds(): List<WorldInfo> {
        val output = runShell("find $WORLDS_ROOT -mindepth 1 -maxdepth 1 -type d")
        return output.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { path ->
                val name = runCatching { runShell("cat ${shellQuote("$path/levelname.txt")}") }
                    .getOrDefault(File(path).name)
                    .trim()
                    .ifEmpty { File(path).name }
                val icon = "$path/world_icon.jpeg"
                WorldInfo(name = name, path = path, iconPath = if (icon.isNotEmpty()) icon else null)
            }
            .toList()
    }

    fun installToWorld(world: WorldInfo, project: GeneratedProject) {
        require(isConnected()) { "Shizuku permission is not granted" }
        val behaviorTarget = "${world.path}/behavior_packs"
        val resourceTarget = "${world.path}/resource_packs"
        runShell(
            "mkdir -p ${shellQuote(behaviorTarget)} ${shellQuote(resourceTarget)} && " +
                "cp -R ${shellQuote(project.behaviorPack.absolutePath + "/")} ${shellQuote(behaviorTarget)} && " +
                "cp -R ${shellQuote(project.resourcePack.absolutePath + "/")} ${shellQuote(resourceTarget)}"
        )
        val behaviorManifest = Json.parseToJsonElement(project.behaviorPack.resolve("manifest.json").readText())
        val resourceManifest = Json.parseToJsonElement(project.resourcePack.resolve("manifest.json").readText())
        updatePackList(
            "${world.path}/world_behavior_packs.json",
            behaviorManifest.jsonObject["header"]!!.jsonObject
        )
        updatePackList(
            "${world.path}/world_resource_packs.json",
            resourceManifest.jsonObject["header"]!!.jsonObject
        )
    }

    fun launchMinecraft() {
        appContext.packageManager.getLaunchIntentForPackage("com.mojang.minecraftpe")?.let {
            appContext.startActivity(it)
        } ?: throw IllegalStateException("Minecraft Bedrock Edition is not installed")
    }

    private fun updatePackList(path: String, header: kotlinx.serialization.json.JsonObject) {
        val existing = runCatching { runShell("cat ${shellQuote(path)}") }.getOrDefault("[]")
        val array = runCatching { Json.parseToJsonElement(existing).jsonArray }.getOrDefault(JsonArray(emptyList()))
        val packId = header["uuid"]?.toString()?.trim('"') ?: return
        val version = header["version"] ?: return
        if (array.none { it.jsonObject["pack_id"]?.toString()?.trim('"') == packId }) {
            val updated = JsonArray(array + buildJsonObject {
                put("pack_id", packId)
                put("version", version)
            })
            val encoded = Base64.encodeToString(updated.toString().toByteArray(), Base64.NO_WRAP)
            runShell("printf '%s' ${shellQuote(encoded)} | base64 -d > ${shellQuote(path)}")
        }
    }

    private fun runShell(command: String): String {
        val binder = Shizuku.getBinder() ?: throw IOException("Shizuku binder is not connected")
        val service = IShizukuService.Stub.asInterface(binder)
        val process = service.newProcess(arrayOf("sh", "-c", command), null, null)
        try {
            val output = FileInputStream(process.inputStream.fileDescriptor).bufferedReader().use { it.readText() }
            val error = FileInputStream(process.errorStream.fileDescriptor).bufferedReader().use { it.readText() }
            val code = process.waitFor()
            if (code != 0) throw IOException("Shell command failed ($code): ${error.take(300)}")
            return output
        } finally {
            process.destroy()
        }
    }

    private fun shellQuote(value: String): String = "'" + value.replace("'", "'\"'\"'") + "'"

    private companion object {
        const val REQUEST_CODE = 7341
        const val WORLDS_ROOT = "/storage/emulated/0/Android/data/com.mojang.minecraftpe/files/games/com.mojang/minecraftWorlds"
    }
}
