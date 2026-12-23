package com.addonstudio.ai.data.remote

import com.addonstudio.ai.domain.model.AiConfig
import com.addonstudio.ai.domain.model.AiRequestStyle
import com.addonstudio.ai.domain.model.ChatMessage
import com.addonstudio.ai.domain.model.ChatRequest
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

class AiRemoteDataSource(
    private val api: AiApi,
    private val json: Json
) {
    suspend fun generate(
        config: AiConfig,
        systemPrompt: String,
        userPrompt: String,
        jsonResponse: Boolean
    ): String {
        val messages = listOf(
            ChatMessage("system", systemPrompt),
            ChatMessage("user", userPrompt)
        )
        val authorization = config.apiKey.takeIf { it.isNotBlank() }?.let { "Bearer $it" }
        val response = if (config.requestStyle == AiRequestStyle.POLLINATIONS) {
            api.pollinations(
                url = config.endpoint,
                model = config.model,
                messages = json.encodeToString(ListSerializer(ChatMessage.serializer()), messages),
                authorization = authorization
            )
        } else {
            api.chat(
                url = config.endpoint,
                authorization = authorization,
                request = ChatRequest(
                    model = config.model,
                    messages = messages,
                    responseFormat = if (jsonResponse) {
                        ChatRequest.ResponseFormat()
                    } else {
                        null
                    }
                )
            )
        }
        return response.choices.firstOrNull()?.message?.content?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: error("AI provider returned an empty response")
    }
}
