package com.example.digitalhuman

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.digitalhuman.ui.theme.DigitalHumanATVTheme

/**
 * SettingsActivity - Configuration screen for API keys and model settings
 */
class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DigitalHumanATVTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SettingsScreen()
                }
            }
        }
    }
}

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    var apiKey by remember { mutableStateOf("") }
    var apiUrl by remember { mutableStateOf("https://api.openai.com/v1/chat/completions") }
    var modelName by remember { mutableStateOf("gpt-4") }
    var temperature by remember { mutableStateOf(0.7f) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "API 配置",
            fontSize = 32.sp,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        
        // API Key input
        OutlinedTextField(
            value = apiKey,
            onValueChange = { apiKey = it },
            label = { Text("API Key") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            singleLine = true,
            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
        )
        
        // API URL
        OutlinedTextField(
            value = apiUrl,
            onValueChange = { apiUrl = it },
            label = { Text("API URL") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            singleLine = true
        )
        
        // Model Name
        OutlinedTextField(
            value = modelName,
            onValueChange = { modelName = it },
            label = { Text("Model Name") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            singleLine = true
        )
        
        // Temperature slider
        Text(
            text = "Temperature: ${temperature.toInt()}%",
            fontSize = 20.sp,
            modifier = Modifier.padding(top = 16.dp)
        )
        
        Slider(
            value = temperature,
            onValueChange = { temperature = it },
            valueRange = 0f..1f,
            steps = 10,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        )
        
        // Save button
        Button(
            onClick = {
                // Save to SharedPreferences
                val prefs = context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
                prefs.edit().apply {
                    // Encrypt API key before storing
                    val encryptedApiKey = CryptoUtils.encrypt(context, apiKey)
                    putString("api_key", encryptedApiKey ?: apiKey)
                    putString("api_url", apiUrl)
                    putString("model_name", modelName)
                    putFloat("temperature", temperature)
                    apply()
                }.also {
                    Toast.makeText(context, "设置已保存", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Text("保存设置", fontSize = 24.sp)
        }
    }

    // Enhanced Validation
    private fun validateSettings(): Boolean {
        val apiKey = getApiKeyFromUI()
        if (!validateApiKey(apiKey)) {
            showValidationError("API Key must be at least 16 characters")
            return false
        }
        return true
    }
    
    private fun showValidationError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
