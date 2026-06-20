package com.example.digitalhuman

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import androidx.tv.material3.ListItem
import com.example.digitalhuman.ui.theme.DigitalHumanATVTheme

/**
 * MainActivity - Main entry point for Android TV
 * Demonstrates the digital human avatar with AI Agent interaction
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DigitalHumanATVTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
}

@Composable
fun MainScreen() {
    var selectedRole by remember { mutableStateOf(AgentRole.WELCOME) }
    var conversationHistory by remember { mutableStateOf(listOf<ChatMessage>()) }
    var isLoading by remember { mutableStateOf(false) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Text(
            text = "Digital Human Assistant",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // 3D Avatar Display Area
        DigitalHumanAvatar(
            role = selectedRole,
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Role Selection
        Text(
            text = "Select Agent Role:",
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold
        )
        
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items(AgentRole.entries) { role ->
                AgentRoleButton(
                    role = role,
                    isSelected = selectedRole == role,
                    onClick = { selectedRole = role }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Conversation History
        Text(
            text = "Conversation",
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        ConversationList(
            messages = conversationHistory,
            isLoading = isLoading
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Action Buttons
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            StartConversationButton(onClick = {
                isLoading = true
                // Simulate AI response
                conversationHistory += ChatMessage(
                    role = "Assistant",
                    message = "你好！我是${selectedRole.displayName}，有什么可以帮助你的吗？"
                )
                isLoading = false
            })
            
            ClearConversationButton(onClick = {
                conversationHistory = emptyList()
            })
        }
    }
}

@Composable
fun DigitalHumanAvatar(role: AgentRole, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Placeholder for 3D model rendering
        // In production, this would use Filament or WebView + Three.js
        Card(
            modifier = Modifier.fillMaxSize(),
            shape = MaterialTheme.shapes.large
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "3D Avatar",
                    modifier = Modifier.size(120.dp),
                    tint = role.color
                )
                
                Text(
                    text = role.displayName,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.align(Alignment.BottomCenter)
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
        modifier = Modifier.padding(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) role.color else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Text(text = role.displayName, fontSize = 16.sp)
    }
}

@Composable
fun ConversationList(
    messages: List<ChatMessage>,
    isLoading: Boolean
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(messages) { message ->
            ChatBubble(message)
        }
        
        if (isLoading) {
            item {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium
    ) {
        Text(
            text = "${message.role}: ${message.message}",
            modifier = Modifier.padding(16.dp),
            fontSize = 18.sp
        )
    }
}

@Composable
fun StartConversationButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.padding(8.dp)
    ) {
        Text("Start Conversation")
    }
}

@Composable
fun ClearConversationButton(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.padding(8.dp)
    ) {
        Text("Clear")
    }
}

// Data Models
data class ChatMessage(
    val role: String,
    val message: String
)

enum class AgentRole(
    val displayName: String,
    val color: Color,
    val systemPrompt: String
) {
    WELCOME(
        displayName = "前台迎宾",
        color = Color(0xFF6200EE),
        systemPrompt = "你是餐厅的前台迎宾，负责欢迎客人并引导他们入座。"
    ),
    WAITER(
        displayName = "菜单推荐",
        color = Color(0xFF03DAC5),
        systemPrompt = "你是餐厅的菜单推荐专家，根据客人喜好推荐菜品。"
    ),
    CHEF(
        displayName = "厨师介绍",
        color = Color(0xFFFF6200),
        systemPrompt = "你是餐厅的主厨，介绍菜品制作工艺和特色。"
    ),
    BOOKING(
        displayName = "订座客服",
        color = Color(0xFFFFD700),
        systemPrompt = "你是订座客服，帮助客人预订座位和处理特殊需求。"
    )
}
