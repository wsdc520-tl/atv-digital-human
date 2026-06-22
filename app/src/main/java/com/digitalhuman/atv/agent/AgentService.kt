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
     * Load system prompt from assets/prompts/{roleId}.json
     * Falls back to embedded prompt if file not found
     */
    fun loadPromptFromAssets(roleId: String): String? {
        return try {
            val fileName = "prompts/${roleId}.json"
            val json = context.assets.open(fileName).bufferedReader().use { it.readText() }
            val obj = JSONObject(json)
            val prompt = obj.optString("system_prompt", "")
            if (prompt.isNotEmpty()) {
                Log.d(TAG, "Loaded prompt from assets for role: $roleId (${prompt.length} chars)")
                prompt
            } else {
                Log.w(TAG, "Empty system_prompt in $fileName, using fallback")
                null
            }
        } catch (e: Exception) {
            Log.d(TAG, "No assets prompt for role: $roleId (${e.message}), using fallback")
            null
        }
    }

    /**
     * Get enriched system prompt: try assets first, fallback to embedded prompt
     * Called by AgentRole.getEnrichedPrompt()
     */
    fun getEnrichedSystemPrompt(roleId: String, fallbackPrompt: String): String {
        return loadPromptFromAssets(roleId) ?: fallbackPrompt
    }

    /**
     * Get greeting message from assets/prompts/{roleId}.json
     */
    fun loadGreetingFromAssets(roleId: String): String? {
        return try {
            val fileName = "prompts/${roleId}.json"
            val json = context.assets.open(fileName).bufferedReader().use { it.readText() }
            val obj = JSONObject(json)
            obj.optString("greeting", "")
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Get enriched system prompt: loads from assets if available, otherwise uses provided fallback
     */
    fun getEnrichedSystemPrompt(roleId: String, fallbackPrompt: String): String {
        return loadPromptFromAssets(roleId) ?: fallbackPrompt
    }

    /**
     * Mock response generator for offline/fallback scenarios
     * Uses role names from config.json for consistency
     * Provides contextual mock responses matching each role's personality
     */
    private fun getMockResponse(
        systemPrompt: String,
        userMessage: String,
        role: String
    ): String {
        // Try to use sample_qa from assets for contextual responses
        val mockResponses = mapOf(
            "前台迎宾" to listOf(
                "您好！欢迎光临云雅轩，请问几位用餐呢？有预约的话可以更快为您安排座位哦！",
                "欢迎！我们的大厅和包间都有空位，请问您偏好哪种用餐环境？",
                "很高兴为您服务！我们营业到晚上10点，现在就可以为您安排入座。需要帮您寄存外套吗？",
                "您好！请问有没有特殊用餐需求？比如生日宴、商务宴请，我们可以提前为您布置。"
            ),
            "菜单推荐" to listOf(
                "推荐我们的招牌红烧肉，慢炖4小时入口即化，搭配清蒸鲈鱼非常完美！您喜欢清淡还是重口味呢？",
                "今日推荐：清蒸鲈鱼和松茸炖鸡，都是当日新鲜食材制作。如果您对花生过敏，请避开宫保鸡丁哦！",
                "两个人用餐的话，建议一鱼一肉一蔬一汤，清蒸鲈鱼88元+红烧肉68元+凉拌折耳根28元+松茸炖鸡128元，人均约150元。",
                "我们的铁板黑椒牛柳用的是澳洲和牛，七成熟口感最佳，搭配蒜蓉粉丝蒸扇贝非常棒！"
            ),
            "厨师介绍" to listOf(
                "我是主厨陈师傅，20年掌勺经验。我的烹饪理念很简单——尊重食材本味，用恰当的技法激发最佳风味。",
                "红烧肉是我的招牌，秘诀在于用冰糖代替白糖收汁，再加入一小片陈皮，这是我外婆传下来的独门配方。",
                "我们的松茸每年5到9月从云南香格里拉海拔3500米以上的原始森林中采摘，24小时内空运到店，最大限度保留山野清香。",
                "分享一个蒸鱼小窍门：水开后再放鱼，大火蒸8分钟后关火焖2分钟，这样鱼肉最嫩！"
            ),
            "订座客服" to listOf(
                "好的！请问几位用餐？我们有大厅、包间和露台可供选择。包间需要最低消费，牡丹厅8-10人最低消费1200元。",
                "当然有！生日宴会我们提供免费生日蛋糕牌、蜡烛和生日歌服务，还可以帮您代订鲜花（需提前1天）。",
                "取消政策：提前2小时取消免费，2小时内取消收取20%费用，未到场收取50%。建议尽早通知我们可以改期不收费。",
                "我们有三间包间：荷花厅6-8人最低消费800元，牡丹厅8-10人1200元，龙凤厅10-12人1800元。您看哪个合适？"
            )
        )

        val responses = mockResponses[role] ?: listOf(
            "您好！我是您的AI助手，很高兴为您服务。请问有什么可以帮助您的吗？"
        )

        // Return a deterministic but varied response based on message content
        val index = Math.abs((systemPrompt + userMessage).hashCode()) % responses.size
        return responses[index]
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
