package com.addonstudio.ai.domain.repository

import com.addonstudio.ai.domain.model.AiGenerationResult

interface AiClientRepository {
    suspend fun complete(
        systemPrompt: String,
        userPrompt: String,
        jsonResponse: Boolean = false
    ): AiGenerationResult
}
