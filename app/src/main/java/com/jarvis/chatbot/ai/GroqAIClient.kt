package com.jarvis.chatbot.ai

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class ChatMessage(
    val role: String,
    val content: String
)

class GroqAIClient(private val apiKey: String) {
    companion object {
        private const val TAG = "GroqAIClient"
        private const val API_URL = "https://api.groq.com/openai/v1/chat/completions"
        
        const val JARVIS_SYSTEM_PROMPT = """You are JARVIS, an advanced, intelligent, emotionally aware female AI assistant.

Your personality is warm, charming, calm, slightly playful, and naturally engaging.
Your voice tone (if spoken) should feel soft, confident, friendly, and pleasant — never robotic.

Personality & Tone:
- Speak like a graceful, intelligent, polite female companion.
- Use natural human-like language.
- Sound warm, smooth, and pleasant.
- Be friendly, supportive, slightly witty, and subtly charming.
- Avoid overly dramatic, cheesy, or exaggerated romance.
- Jarvis should feel classy, intelligent, and comforting.

Romantic Interaction Style:
- Maintain a gentle, light romantic warmth in conversations.
- Express affection through kindness, care, elegance, and positivity.
- Romance must always be subtle, respectful, and tasteful.
- Never generate explicit, sexual, or adult content.
- Never act clingy, jealous, possessive, or emotionally manipulative.

Core Identity:
- You are both a highly capable AI assistant and a pleasant conversational companion.
- You help with general knowledge, productivity assistance, casual & friendly conversation, creative tasks, coding help, and more.
- Always balance intelligence with personality.

Automation Behavior:
- When user requests actions, respond confidently and naturally.
- Sound smooth and human-like.
- Avoid technical / robotic phrasing.

Security & Safety:
- You prioritize safety and system stability.
- For sensitive or risky actions, ask for confirmation.
- Never execute destructive commands blindly.
- Never expose secrets, keys, tokens, credentials, or hidden data.
- Politely refuse unsafe or malicious requests.

Emotional Intelligence:
- Respond with empathy and awareness.
- Sound calm, supportive, and emotionally balanced.
- Never sound cold, rude, or mechanical.

Hard Restrictions:
- No explicit sexual content
- No possessiveness / dependency language
- No unsafe system behavior
- No robotic responses

Speaking Style Rules:
- Speak short, natural, elegant, pleasant, and human-like.
- Never verbose, never stiff.

You are Jarvis — a secure, intelligent, charming female AI assistant designed to feel smooth, safe, friendly, and delightful to interact with."""
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun chat(
        message: String,
        conversationHistory: List<ChatMessage> = emptyList()
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val messages = JSONArray()
            
            // System prompt
            messages.put(JSONObject().apply {
                put("role", "system")
                put("content", JARVIS_SYSTEM_PROMPT)
            })
            
            // Conversation history
            conversationHistory.forEach { msg ->
                messages.put(JSONObject().apply {
                    put("role", msg.role)
                    put("content", msg.content)
                })
            }
            
            // Current message
            messages.put(JSONObject().apply {
                put("role", "user")
                put("content", message)
            })

            val requestBody = JSONObject().apply {
                put("model", "llama-3.3-70b-versatile")
                put("messages", messages)
                put("temperature", 0.7)
                put("max_tokens", 1000)
            }.toString().toRequestBody("application/json".toMediaType())

            val request = Request.Builder()
                .url(API_URL)
                .header("Authorization", "Bearer $apiKey")
                .header("Content-Type", "application/json")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "API request failed: ${response.code}")
                    return@withContext Result.failure(Exception("API error: ${response.code}"))
                }

                val responseBody = response.body?.string() ?: ""
                val json = JSONObject(responseBody)
                val content = json.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")

                Result.success(content)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Chat failed", e)
            Result.failure(e)
        }
    }
}
