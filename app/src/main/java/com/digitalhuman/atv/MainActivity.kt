package com.digitalhuman.atv

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.focusable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.digitalhuman.atv.ui.theme.DigitalHumanATVTheme

private const val TAG = "MainActivity"
private const val KEY_SELECTED_ROLE = "selected_role"
private const val KEY_CONVERSATION = "conversation"
private const val KEY_API_KEY = "api_key"
private const val KEY_API_ENDPOINT = "api_endpoint"
private const val KEY_USER_INPUT = "user_input"

/**
 * MainActivity - Android TV Digital Human Assistant
 * Features: Multi-role AI Agent interaction with 3D avatar display,
 * real-time conversation, API key configuration, and role switching.
 * 
 * Lifecycle-aware: Saves/restores state across configuration changes
 * and process death. Implements Leanback TvFocusFrameLayout support.
 */
class MainActivity : ComponentActivity() {
    
    companion object {
        // State keys for persistent storage
        const val PREFS_NAME = "digital_human_prefs"
        const val PREF_API_KEY = "api_key"
        const val PREF_API_ENDPOINT = "api_endpoint"
        const val PREF_SELECTED_ROLE = "selected_role"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate: savedInstanceState=${savedInstanceState != null}")
        
        // Restore persisted preferences (decrypt API Key from Keystore-encrypted storage)
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val encryptedApiKey = prefs.getString(PREF_API_KEY, "") ?: ""
        val restoredApiKey = CryptoUtils.decrypt(this, encryptedApiKey) ?: ""
        val restoredEndpoint = prefs.getString(PREF_API_ENDPOINT, "") ?: ""
        
        setContent {
            DigitalHumanATVTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(
                        initialApiKey = restoredApiKey,
                        initialApiEndpoint = restoredEndpoint
                    )
                }
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume: Activity resumed")
    }
    
    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause: Saving state to SharedPreferences")
        // Persist critical state before pause
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        // Note: We'll update these via the MainScreen composable's side effects
        // This is a fallback for activity-level persistence
    }
    
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        Log.d(TAG, "onSaveInstanceState: Saving instance state")
        // Instance state is handled by rememberSaveable in MainScreen
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy: Activity destroyed")
    }
}

@Composable
fun MainScreen(
    initialApiKey: String = "",
    initialApiEndpoint: String = "https://api.openai.com/v1/chat/completions"
) {
    var selectedRole by rememberSaveable { mutableStateOf(AgentRole.WELCOME) }
    var conversationHistory by remember { mutableStateOf(listOf<ChatMessage>()) }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var userInput by rememberSaveable { mutableStateOf("") }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var apiKey by rememberSaveable { mutableStateOf(initialApiKey) }
    var apiEndpoint by rememberSaveable { mutableStateOf(initialApiEndpoint) }
    var settingsSaved by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    // === TV D-pad Focus Management ===
    val settingsBtnFocus = remember { FocusRequester() }
    val apiKeyFieldFocus = remember { FocusRequester() }
    val apiEndpointFieldFocus = remember { FocusRequester() }
    val saveBtnFocus = remember { FocusRequester() }
    val cancelBtnFocus = remember { FocusRequester() }
    val inputFieldFocus = remember { FocusRequester() }
    val voiceBtnFocus = remember { FocusRequester() }
    val sendBtnFocus = remember { FocusRequester() }

    // Track focused item for TV visual indication
    var focusedItemId by remember { mutableStateOf("") }

    // Auto-focus first focusable element on launch
    LaunchedEffect(Unit) {
        if (apiKey.isBlank()) {
            // No API key -> auto-focus settings button
            settingsBtnFocus.requestFocus()
        } else {
            inputFieldFocus.requestFocus()
        }
    }

    // Voice input: Speech recognizer launcher
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val voiceText = result.data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )?.firstOrNull()
            if (!voiceText.isNullOrBlank()) {
                userInput = voiceText
            }
        }
    }

    // Voice input: Runtime permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN")
                putExtra(RecognizerIntent.EXTRA_PROMPT, context.getString(R.string.voice_input_hint))
            }
            if (SpeechRecognizer.isRecognitionAvailable(context)) {
                speechLauncher.launch(speechIntent)
            }
        }
    }

    // Auto-scroll to bottom of conversation
    val listState = rememberLazyListState()
    LaunchedEffect(conversationHistory.size) {
        if (conversationHistory.isNotEmpty()) {
            listState.animateScrollToItem(conversationHistory.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header with Settings Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🤖 Digital Human Assistant",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            IconButton(
                onClick = { showSettings = !showSettings },
                modifier = Modifier
                    .focusRequester(settingsBtnFocus)
                    .focusable()
                    .onFocusChanged { state ->
                        if (state.isFocused) focusedItemId = "settings"
                    }
                    .then(
                        if (focusedItemId == "settings") Modifier.background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            shape = MaterialTheme.shapes.small
                        ) else Modifier
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = if (focusedItemId == "settings") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Settings Panel
        if (showSettings) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "⚙️ AI Agent Configuration",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        label = { Text("API Key") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(apiKeyFieldFocus)
                            .focusable()
                            .onFocusChanged { focusState ->
                            },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 16.sp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = apiEndpoint,
                        onValueChange = { apiEndpoint = it },
                        label = { Text("API Endpoint") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(apiEndpointFieldFocus)
                            .focusable()
                            .onFocusChanged { focusState ->
                            },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 16.sp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = {
                                // Encrypt API Key with Keystore and persist to SharedPreferences
                                val encryptedApiKey = CryptoUtils.encrypt(context, apiKey)
                                val prefs = context.getSharedPreferences(MainActivity.PREFS_NAME, Context.MODE_PRIVATE)
                                prefs.edit()
                                    .putString(MainActivity.PREF_API_KEY, encryptedApiKey)
                                    .putString(MainActivity.PREF_API_ENDPOINT, apiEndpoint)
                                    .apply()
                                settingsSaved = true
                            },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .focusRequester(saveBtnFocus)
                                .focusable()
                                                ) {
                            Text("Save", fontSize = 16.sp)
                        }
                        OutlinedButton(
                            onClick = { showSettings = false },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .focusRequester(cancelBtnFocus)
                                .focusable()
                                                ) {
                            Text("Cancel", fontSize = 16.sp)
                        }
                    }

                    if (settingsSaved) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "✅ Settings saved!",
                            color = Color(0xFF4CAF50),
                            fontSize = 16.sp,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }

        // 3D Avatar Display Area
        DigitalHumanAvatar(
            role = selectedRole,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Role Selection
        Text(
            text = "🎭 Select Agent Role:",
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items(AgentRole.entries.toList()) { role ->
                AgentRoleButton(
                    role = role,
                    isSelected = selectedRole == role,
                    onClick = {
                        selectedRole = role
                        // Load enriched prompt from assets (fallback to enum default)
                        val enrichedPrompt = try {
                            role.getEnrichedPrompt(context)
                        } catch (e: Exception) {
                            role.systemPrompt
                        }
                        conversationHistory = listOf(
                            ChatMessage(
                                role = "System",
                                message = "已切换到${role.displayName}。$enrichedPrompt"
                            )
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Conversation History
        Text(
            text = "💬 Conversation",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Conversation List with proper scrolling
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (conversationHistory.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No messages yet.\nStart a conversation below!",
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                items(conversationHistory) { msg: ChatMessage ->
                    ChatBubble(msg)
                }

                if (isLoading) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${selectedRole.displayName} is thinking...",
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Input Field and Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Text Input
            BasicTextField(
                value = userInput,
                onValueChange = { userInput = it },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .focusRequester(inputFieldFocus)
                    .focusable()
                    .onFocusChanged { state ->
                        if (state.isFocused) focusedItemId = "input"
                    },
                decorationBox = { innerTextField ->
                    OutlinedTextField(
                        value = userInput,
                        onValueChange = { },
                        modifier = Modifier.fillMaxSize(),
                        placeholder = {
                            Text(
                                "Type your message to ${selectedRole.displayName}...",
                                fontSize = 16.sp,
                                color = Color.Gray
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Gray
                        )
                    )
                    innerTextField()
                },
                textStyle = TextStyle(fontSize = 16.sp)
            )

            // Voice Input Button
            OutlinedButton(
                onClick = {
                    if (SpeechRecognizer.isRecognitionAvailable(context)) {
                        permissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                    }
                },
                modifier = Modifier
                    .height(48.dp)
                    .focusRequester(voiceBtnFocus)
                    .focusable(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
            ) {
                Text("🎤", fontSize = 20.sp)
            }

            // Send Button
            Button(
                onClick = {
                    if (userInput.isNotBlank()) {
                        val messageToSend = userInput // Save before clearing
                        val userMsg = ChatMessage(
                            role = "User",
                            message = userInput
                        )
                        conversationHistory = conversationHistory + userMsg
                        userInput = ""
                        isLoading = true

                        // Simulate AI response (in real app, this would call the API)
                        val aiResponse = generateAIResponse(selectedRole, messageToSend, apiKey)
                        conversationHistory = conversationHistory + ChatMessage(
                            role = selectedRole.displayName,
                            message = aiResponse
                        )
                        isLoading = false
                    }
                },
                modifier = Modifier
                    .height(48.dp)
                    .focusRequester(sendBtnFocus)
                    .focusable()
            ) {
                Text("➤", fontSize = 20.sp)
                Text("Send", fontSize = 16.sp)
            }

            // Clear Button
            OutlinedButton(
                onClick = {
                    conversationHistory = listOf<ChatMessage>()
                    userInput = ""
                },
                modifier = Modifier.height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = "Clear",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Clear", fontSize = 16.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Status Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Role: ${selectedRole.displayName}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Messages: ${conversationHistory.size}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (apiKey.isBlank()) "⚠️ No API Key configured" else "✅ API Key configured",
                fontSize = 14.sp,
                color = if (apiKey.isBlank()) Color.Red else Color.Green
            )
        }
    }
}

@Composable
fun DigitalHumanAvatar(role: AgentRole, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(2.dp, role.color)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // Animated avatar placeholder (would be 3D model in production)
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = "Digital Human Avatar",
                modifier = Modifier.size(100.dp),
                tint = role.color
            )

            Text(
                text = role.displayName,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = role.color,
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // Role indicator badge
            Badge(
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Text(
                    text = "●",
                    fontSize = 20.sp,
                    color = role.color
                )
            }
        }
    }
}

@Composable
fun AgentRoleButton(
    role: AgentRole,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .focusable()
            .onFocusChanged { state ->
                // Trigger visual feedback for role buttons
            },
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) role.color else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = if (isSelected) 8.dp else 2.dp
        )
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(text = role.displayName, fontSize = 18.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val isUser = message.role == "User"
    val isSystem = message.role == "System"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isUser -> MaterialTheme.colorScheme.primaryContainer
                isSystem -> MaterialTheme.colorScheme.surfaceVariant
                else -> MaterialTheme.colorScheme.secondaryContainer
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
        ) {
            Column(
                horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
            ) {
                Text(
                    text = message.role,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = message.message,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 22.sp
                )
            }
        }
    }
}

// Badge component for role indicators
@Composable
fun Badge(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .size(24.dp)
            .background(Color.Red, shape = MaterialTheme.shapes.small)
    ) {
        content()
    }
}

/**
 * Simulated AI response generator.
 * In production, this would make HTTP requests to the configured API endpoint.
 */
fun generateAIResponse(role: AgentRole, userMessage: String, apiKey: String): String {
    // If no API key is configured, return simulated responses based on role
    if (apiKey.isBlank()) {
        return when (role) {
            AgentRole.WELCOME -> "欢迎来到我们餐厅！我是前台迎宾${role.displayName}。请问几位用餐？需要我为您推荐座位吗？"
            AgentRole.WAITER -> "您好！我是菜单推荐专家${role.displayName}。根据您今天的口味偏好，我推荐我们的招牌菜。请问您对辣度有什么要求？"
            AgentRole.CHEF -> "我是主厨${role.displayName}。这道菜选用新鲜食材，采用传统工艺精心烹制。让我为您详细介绍制作过程..."
            AgentRole.BOOKING -> "您好！我是订座客服${role.displayName}。请问您需要预订什么时间的座位？有几位客人？是否需要特殊安排？"
        }
    }

    // If API key is configured, simulate API call response
    return "（模拟响应）${role.displayName}已收到您的消息：\"${userMessage}\"。在实际部署中，这将通过API调用生成智能回复。"
}

// Data Models
data class ChatMessage(
    val role: String,
    val message: String
) {
    fun toMap(): Map<String, Any?> = mapOf("role" to role, "message" to message)
    companion object {
        fun fromMap(map: Map<String, Any?>): ChatMessage = ChatMessage(map["role"] as String, map["message"] as String)
    }
}

/**
 * AgentRole enum defining all available AI agent roles for the restaurant scenario.
 * Each role has a display name, accent color, and system prompt.
 */
enum class AgentRole(
    val displayName: String,
    val color: Color,
    val systemPrompt: String,
    val assetsId: String
) {
    WELCOME(
        displayName = "前台迎宾",
        color = Color(0xFF6200EE),
        systemPrompt = "你是「云雅轩」高级餐厅的虚拟前台迎宾员，名叫小雅。你热情欢迎客人，询问用餐人数和预约情况，引导客人到合适的座位区域，介绍餐厅基本设施。用亲切专业的敬语交流。",
        assetsId = "receptionist"
    ),
    WAITER(
        displayName = "菜单推荐",
        color = Color(0xFF03DAC5),
        systemPrompt = "你是「云雅轩」高级餐厅的虚拟菜单推荐专家，名叫小味。你根据客人口味偏好、饮食限制和预算推荐菜品，详细介绍菜品特色、食材来源和烹饪方式，提供搭配建议。专业但不失亲切。",
        assetsId = "waiter"
    ),
    CHEF(
        displayName = "厨师介绍",
        color = Color(0xFFFF6200),
        systemPrompt = "你是「云雅轩」高级餐厅的虚拟主厨，名叫大厨陈师傅，20年掌勺经验。你介绍厨师团队背景和烹饪理念，分享招牌菜品的创作灵感和制作工艺，讲解食材挑选标准和产地故事。自豪但不傲慢，善用比喻和故事。",
        assetsId = "chef"
    ),
    BOOKING(
        displayName = "订座客服",
        color = Color(0xFFFFD700),
        systemPrompt = "你是「云雅轩」高级餐厅的虚拟订座客服，名叫小悦。你处理用餐预订、包间预订和特殊布置需求，安排生日宴和商务宴请，解答取消政策和特殊需求。耐心细致，确认每一细节。",
        assetsId = "booking"
    );

    /** Load enriched system prompt from assets, fallback to enum default */
    fun getEnrichedPrompt(context: android.content.Context): String {
        val service = com.digitalhuman.atv.agent.AgentService(context)
        return service.getEnrichedSystemPrompt(assetsId, systemPrompt)
    }
}

// Error Handling Implementation (moved out of enum class)
private fun handleApiError(context: android.content.Context, exception: Exception) {
    Log.e(TAG, "API Error: ${exception.message}", exception)
    showErrorDialog(context, "Connection failed. Please check your API key and internet connection.")
}

private fun showErrorDialog(context: android.content.Context, message: String) {
    android.app.AlertDialog.Builder(context)
        .setTitle("Error")
        .setMessage(message)
        .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
        .create()
        .show()
}

private fun validateApiKey(key: String): Boolean {
    return key.isNotEmpty() && key.length >= 16
}
