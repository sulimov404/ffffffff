package com.addonstudio.ai.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class AiRequestStyle {
    OPENAI_COMPATIBLE,
    POLLINATIONS
}

data class AiConfig(
    val enabled: Boolean = true,
    val endpoint: String = DEFAULT_ENDPOINT,
    val model: String = DEFAULT_MODEL,
    val apiKey: String = "",
    val timeoutSeconds: Int = 60,
    val requestStyle: AiRequestStyle = AiRequestStyle.OPENAI_COMPATIBLE
) {
    companion object {
        const val DEFAULT_ENDPOINT = "https://api.groq.com/openai/v1/chat/completions"
        const val DEFAULT_MODEL = "qwen/qwen3.8-27b"
    }
}

data class AiGenerationResult(
    val content: String,
    val source: AiSource,
    val warning: String? = null
)

enum class AiSource {
    REMOTE,
    LOCAL_FALLBACK
}

@Serializable
data class ChatMessage(
    val role: String,
    val content: String
)

@Serializable
data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Float = 0.4f,
    @SerialName("response_format")
    val responseFormat: ResponseFormat? = null
) {
    @Serializable
    data class ResponseFormat(
        val type: String = "json_object"
    )
}

@Serializable
data class ChatResponse(
    val choices: List<Choice> = emptyList()
) {
    @Serializable
    data class Choice(
        val message: ChatMessage = ChatMessage("assistant", "")
    )
}
