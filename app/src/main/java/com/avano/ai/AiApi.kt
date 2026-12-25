package com.avano.ai

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

data class ChatMessage(
    val role: String,
    val content: String
)

data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Double = 0.7,
    @SerializedName("max_tokens") val maxTokens: Int = 900
)

data class ChatChoice(val message: ChatMessage)

data class ChatResponse(val choices: List<ChatChoice>)

/**
 * OpenAI-compatible chat completions endpoint. Base URL and key are user-configurable
 * in Settings so any provider exposing /chat/completions works. Used only when online.
 */
interface AiApi {
    @POST("chat/completions")
    suspend fun complete(
        @Header("Authorization") auth: String,
        @Body body: ChatRequest
    ): ChatResponse
}
