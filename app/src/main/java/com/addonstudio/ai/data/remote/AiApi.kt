package com.addonstudio.ai.data.remote

import com.addonstudio.ai.domain.model.ChatRequest
import com.addonstudio.ai.domain.model.ChatResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Url

interface AiApi {
    @POST
    suspend fun chat(
        @Url url: String,
        @Header("Authorization") authorization: String?,
        @Body request: ChatRequest
    ): ChatResponse

    @GET
    suspend fun pollinations(
        @Url url: String,
        @Query("model") model: String,
        @Query("messages") messages: String,
        @Header("Authorization") authorization: String?
    ): ChatResponse
}
