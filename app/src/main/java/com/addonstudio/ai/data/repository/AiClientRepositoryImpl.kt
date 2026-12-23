package com.addonstudio.ai.data.repository

import com.addonstudio.ai.data.remote.AiRemoteDataSource
import com.addonstudio.ai.domain.model.AiGenerationResult
import com.addonstudio.ai.domain.model.AiSource
import com.addonstudio.ai.domain.repository.AiClientRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import retrofit2.HttpException
import java.io.IOException

class AiClientRepositoryImpl(
    private val configStore: SecureAiConfigStore,
    private val remote: AiRemoteDataSource,
    private val fallback: LocalFallbackEngine
) : AiClientRepository {
    override suspend fun complete(
        systemPrompt: String,
        userPrompt: String,
        jsonResponse: Boolean
    ): AiGenerationResult {
        val config = configStore.config
        if (!config.enabled) {
            return fallbackResult(systemPrompt, userPrompt, "ИИ-провайдер отключён")
        }
        if (config.endpoint.isBlank() || config.model.isBlank()) {
            return fallbackResult(systemPrompt, userPrompt, "endpoint или model не заполнены")
        }
        return try {
            val content = withTimeoutOrNull(config.timeoutSeconds.coerceIn(10, 120) * 1_000L) {
                remote.generate(config, systemPrompt, userPrompt, jsonResponse)
            } ?: return fallbackResult(
                systemPrompt,
                userPrompt,
                "превышено ${config.timeoutSeconds} с"
            )
            AiGenerationResult(content = content, source = AiSource.REMOTE)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (http: HttpException) {
            fallbackResult(systemPrompt, userPrompt, "HTTP ${http.code()}")
        } catch (network: IOException) {
            fallbackResult(systemPrompt, userPrompt, "сеть недоступна")
        } catch (error: Exception) {
            fallbackResult(systemPrompt, userPrompt, error.javaClass.simpleName)
        }
    }

    private fun fallbackResult(
        systemPrompt: String,
        userPrompt: String,
        reason: String
    ) = AiGenerationResult(
        content = fallback.complete(systemPrompt, userPrompt),
        source = AiSource.LOCAL_FALLBACK,
        warning = "Локальный планировщик: $reason"
    )
}
