package com.addonstudio.ai.di

import android.content.Context
import com.addonstudio.ai.data.local.AddonDatabase
import com.addonstudio.ai.data.remote.AiRemoteDataSource
import com.addonstudio.ai.data.remote.NetworkModule
import com.addonstudio.ai.data.repository.AddonProjectRepositoryImpl
import com.addonstudio.ai.data.repository.AiClientRepositoryImpl
import com.addonstudio.ai.data.repository.LocalFallbackEngine
import com.addonstudio.ai.data.repository.SecureAiConfigStore
import com.addonstudio.ai.generator.BedrockProjectGenerator
import com.addonstudio.ai.generator.BlueprintValidator
import com.addonstudio.ai.generator.FullModArchitect
import com.addonstudio.ai.generator.GeoModelGenerator
import com.addonstudio.ai.generator.PixelArtGenerator
import com.addonstudio.ai.generator.ScriptApiGenerator
import com.addonstudio.ai.packaging.AddonPackager
import com.addonstudio.ai.packaging.AddonValidator
import com.addonstudio.ai.packaging.MinecraftLauncher
import com.addonstudio.ai.packaging.ShizukuWorldManager
import com.addonstudio.ai.domain.repository.AddonProjectRepository
import com.addonstudio.ai.domain.repository.AiClientRepository
import kotlinx.serialization.json.Json

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: AddonDatabase by lazy { AddonDatabase.get(appContext) }
    val configStore: SecureAiConfigStore by lazy { SecureAiConfigStore(appContext) }
    val projectRepository: AddonProjectRepository by lazy {
        AddonProjectRepositoryImpl(database.addonDao())
    }
    val strictJson: Json by lazy {
        Json {
            prettyPrint = true
            ignoreUnknownKeys = false
            explicitNulls = false
            encodeDefaults = true
        }
    }
    private val aiApi by lazy { NetworkModule.createApi() }
    private val remoteDataSource by lazy {
        AiRemoteDataSource(aiApi, NetworkModule.responseJson())
    }
    private val fallbackEngine by lazy { LocalFallbackEngine(strictJson) }
    val aiRepository: AiClientRepository by lazy {
        AiClientRepositoryImpl(configStore, remoteDataSource, fallbackEngine)
    }
    val architect: FullModArchitect by lazy {
        FullModArchitect(aiRepository, strictJson, fallbackEngine, BlueprintValidator())
    }
    val pixelArtGenerator: PixelArtGenerator by lazy { PixelArtGenerator() }
    val geoModelGenerator: GeoModelGenerator by lazy { GeoModelGenerator() }
    val projectGenerator: BedrockProjectGenerator by lazy {
        BedrockProjectGenerator(
            pixelArtGenerator = pixelArtGenerator,
            geoModelGenerator = geoModelGenerator,
            scriptApiGenerator = ScriptApiGenerator()
        )
    }
    val packager: AddonPackager by lazy { AddonPackager() }
    val validator: AddonValidator by lazy { AddonValidator() }
    val shizukuWorldManager: ShizukuWorldManager by lazy {
        ShizukuWorldManager(appContext)
    }
    val minecraftLauncher: MinecraftLauncher by lazy { MinecraftLauncher(appContext) }
}
