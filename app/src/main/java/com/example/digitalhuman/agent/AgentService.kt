package com.example.digitalhuman.agent

import android.content.Context
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * AgentService - Manages AI Agent interactions
 * Handles communication with backend AI services
 */
class AgentService(private val context: Context) {
    companion object {
        private const val TAG = "AgentService"
        private const val DEFAULT_API_URL = "https://api.openai.com/v1/chat/completions"
        private const val TIMEOUT_MS = 30000
    }
    
    private var apiKey: String = ""
    private var baseUrl: String = DEFAULT_API_URL
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    /**
     * Initialize with user configuration
     */
    fun configure(apiKey: String, baseUrl: String = DEFAULT_API_URL) {
        this.apiKey = apiKey
        this.baseUrl = baseUrl
        Log.d(TAG, "AgentService configured with API key: ${apiKey.take(5)}...")
    }
    
    /**
     * Get AI response for a given prompt
     */
    suspend fun getResponse(
        systemPrompt: String,
        userMessage: String,
        role: String = "Unknown"
    ): String {
        return withContext(Dispatchers.IO) {
            try {
                val url = URL(baseUrl)
                val connection = url.openConnection() as HttpURLConnection
                
                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Authorization", "Bearer $apiKey")
                connection.doOutput = true
                connection.connectTimeout = TIMEOUT_MS
                connection.readTimeout = TIMEOUT_MS
                
                val messagesArray = org.json.JSONArray()
                messagesArray.put(JSONObject().apply {
                    put("role", "system")
                    put("content", systemPrompt)
                })
                messagesArray.put(JSONObject().apply {
                    put("role", "user")
                    put("content", userMessage)
                })
                
                val requestBody = JSONObject().apply {
                    put("model", "gpt-4")
                    put("messages", messagesArray)
                    put("max_tokens", 500)
                    put("temperature", 0.7)
                }
                
                connection.outputStream.use { outputStream ->
                    outputStream.write(requestBody.toString().toByteArray())
                }
                
                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val response = connection.inputStream.bufferedReader().readText()
                    val jsonResponse = JSONObject(response)
                    val content = jsonResponse
                        .getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONObject("message")
                        .getString("content")
                    
                    Log.d(TAG, "Response from $role: $content")
                    content
                } else {
                    Log.e(TAG, "API error: $responseCode")
                    "抱歉，服务暂时不可用"
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "Error getting response", e)
                "网络连接失败，请检查设置"
            }
        }
    }
    
    /**
     * Stream response (for real-time conversation)
     */
    fun streamResponse(
        systemPrompt: String,
        userMessage: String
    ): Flow<String> = flow {
        // Implementation for streaming responses
        // Would use Server-Sent Events or WebSocket in production
        emit("思考中...")
        delay(1000)
        emit("这是示例回复")
    }
    
    /**
     * Shutdown service
     */
    fun shutdown() {
        scope.cancel()
        Log.d(TAG, "AgentService shut down")
    }
}
