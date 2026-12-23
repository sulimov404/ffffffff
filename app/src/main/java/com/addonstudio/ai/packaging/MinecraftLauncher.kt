package com.addonstudio.ai.packaging

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

class MinecraftLauncher(private val context: Context) {
    fun openAddon(addonFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            addonFile
        )
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/octet-stream")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            .setPackage("com.mojang.minecraftpe")
        context.startActivity(intent)
    }

    fun launchMinecraft() {
        context.packageManager.getLaunchIntentForPackage("com.mojang.minecraftpe")?.let {
            context.startActivity(it)
        } ?: throw IllegalStateException("Minecraft Bedrock Edition is not installed")
    }

    fun uriFor(file: File): Uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
}
