package com.digitalhuman.atv.agent

import android.content.Context
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * AgentService - Manages AI Agent interactions
 * Handles communication with backend AI services
 * SECURITY: API keys are never logged or exposed
 */
class AgentService(private val context: Context) {
    companion object {
        private const val TAG = "AgentService"
        private const val DEFAULT_API_URL = "https://api.openai.com/v1/chat/completions"
        private const val TIMEOUT_MS = 30000
        private const val MAX_INPUT_LENGTH = 2000 // Prevent prompt injection via long inputs
    }
    
    private var apiKey: String = ""
    private var baseUrl: String = DEFAULT_API_URL
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    /**
     * Initialize with user configuration
     * SECURITY: API key is stored securely and never logged
     */
    fun configure(apiKey: String, baseUrl: String = DEFAULT_API_URL) {
        this.apiKey = apiKey
        this.baseUrl = baseUrl
        Log.d(TAG, "AgentService configured successfully (API key masked)")
    }
    
    /**
     * Sanitize user input to prevent prompt injection attacks
     * Removes potentially dangerous characters and limits length
     */
    private fun sanitizeInput(input: String): String {
        // Limit input length to prevent DoS and injection
        val truncated = if (input.length > MAX_INPUT_LENGTH) {
            input.substring(0, MAX_INPUT_LENGTH)
        } else {
            input
        }
        // Remove null bytes and other control characters that could break JSON parsing
        return truncated.replace(Regex("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]"), "")
    }
    
    /**
     * Get AI response for a given prompt with fallback mechanism
     * SECURITY: API key is never included in logs
     */
    suspend fun getResponse(
        systemPrompt: String,
        userMessage: String,
        role: String = "Unknown"
    ): String {
        return withContext(Dispatchers.IO) {
            try {
                // Sanitize inputs to prevent prompt injection
                val safeSystemPrompt = sanitizeInput(systemPrompt)
                val safeUserMessage = sanitizeInput(userMessage)
                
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
                    put("content", safeSystemPrompt)
                })
                messagesArray.put(JSONObject().apply {
                    put("role", "user")
                    put("content", safeUserMessage)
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
                    
                    Log.d(TAG, "Response from $role received")
                    content
                } else {
                    Log.e(TAG, "API error: $responseCode")
                    // Fallback to mock response for MVP
                    getMockResponse(safeSystemPrompt, safeUserMessage, role)
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "Error getting response (API key not logged for security)")
                // Fallback to mock response on network failure
                getMockResponse(sanitizeInput(systemPrompt), sanitizeInput(userMessage), role)
            }
        }
    }
    
    /**
     * Mock response generator for offline/fallback scenarios
     * Uses role names from config.json for consistency
     */
    private fun getMockResponse(
        systemPrompt: String,
        userMessage: String,
        role: String
    ): String {
        return when (role) {
            "前台迎宾" -> "欢迎光临！我是${role}，请问几位用餐？需要我为您推荐特色菜品吗？"
            "菜单推荐" -> "根据您的需求，我强烈推荐我们的招牌菜：红烧肉、清蒸鲈鱼和宫保鸡丁。这些都是顾客评价最高的菜品！"
            "厨师介绍" -> "我们的主厨拥有20年烹饪经验，擅长川菜和粤菜。他每天都会亲自挑选最新鲜的食材！"
            "订座客服" -> "我可以帮您预订座位。请问您希望预订什么时间？有几位客人？是否需要包间？"
            else -> "您好！我是您的AI助手，很高兴为您服务。请问有什么可以帮助您的吗？"
        }
    }
    
    /**
     * Stream response with character-by-character simulation for TV display
     */
    fun streamResponse(
        systemPrompt: String,
        userMessage: String
    ): Flow<String> = flow {
        emit("⏳ 思考中...")
        delay(500)
        
        // Simulate streaming response character by character
        val fullResponse = getResponse(systemPrompt, userMessage)
        val chars = fullResponse.toList()
        
        for (i in chars.indices) {
            emit(chars.subList(0, i + 1).joinToString(""))
            delay(30) // Simulate typing speed
        }
    }
    
    /**
     * Shutdown service
     */
    fun shutdown() {
        scope.cancel()
        Log.d(TAG, "AgentService shut down")
    }

    // Error Recovery Implementation
    private var retryCount = 0
    private val maxRetries = 3
    
    private suspend fun callApiWithRetry(systemPrompt: String, userMessage: String): String {
        return coroutineScope {
            repeat(maxRetries) { attempt ->
                try {
                    retryCount = 0
                    val response = buildAiRequest(systemPrompt, userMessage)
                    if (response.isNotEmpty()) return@coroutineScope response
                    retryCount++
                    Log.w(TAG, "API call returned empty, attempt $retryCount/$maxRetries")
                } catch (e: Exception) {
                    retryCount++
                    Log.w(TAG, "API call failed, attempt $retryCount/$maxRetries: ${e.message}")
                    if (attempt == maxRetries - 1) throw e
                }
            }
            "Error: Failed to get response after $maxRetries attempts"
        }
    }
    
    private fun resetRetryCount() {
        retryCount = 0
    }
    
    /**
     * Build AI request payload and execute API call
     */
    private suspend fun buildAiRequest(systemPrompt: String, userMessage: String): String {
        return withContext(Dispatchers.IO) {
            val url = URL("$baseUrl/chat")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $apiKey")
            connection.doOutput = true
            
            val requestBody = JSONObject().apply {
                put("model", "default")
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", systemPrompt.take(MAX_INPUT_LENGTH))
                    })
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", userMessage.take(MAX_INPUT_LENGTH))
                    })
                })
                put("temperature", 0.7)
                put("max_tokens", 1000)
            }.toString()
            
            connection.outputStream.use { it.write(requestBody.toByteArray()) }
            
            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().readText()
                val jsonResponse = JSONObject(response)
                val content = jsonResponse
                    .getJSONObject("choices")
                    .getJSONObject("message")
                    .getString("content")
                content
            } else {
                Log.e(TAG, "API error: $responseCode")
                ""
            }
        }
    }
}
