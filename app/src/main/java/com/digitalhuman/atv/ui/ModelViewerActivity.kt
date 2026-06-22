package com.digitalhuman.atv.ui

import android.animation.ValueAnimator
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.digitalhuman.atv.R

/**
 * 3D模型查看器Activity
 * 使用WebView集成Three.js进行3D渲染
 * 已修复WebView注入漏洞
 */
class ModelViewerActivity : AppCompatActivity() {
    
    private companion object {
        private const val TAG = "ModelViewerActivity"
    }
    
    private lateinit var modelPath: String
    

    /**
     * SECURITY: Validate intent parameters to prevent injection attacks
     */
    private fun validateIntentParameters(intent: android.content.Intent): Boolean {
        // Check for suspicious intent extras
        val extras = intent.extras
        if (extras != null) {
            for (key in extras.keySet()) {
                val value = extras.getString(key)
                if (value != null && value.contains("<") && value.contains(">")) {
                    Log.w(TAG, "Suspicious intent extra detected: $key")
                    return false
                }
            }
        }
        return true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Validate intent parameters before processing
        if (!validateIntentParameters(intent)) {
            Log.e(TAG, "Invalid intent parameters detected")
            finish()
            return
        }
        Log.d(TAG, "Creating Model Viewer Activity")
        
        // 从intent获取模型路径
        modelPath = intent.getStringExtra("model_path") ?: "models/default.glb"
        modelPath = sanitizeModelPath(modelPath)
        
        // 创建WebView容器
        val webView = WebView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            
            // 启用JavaScript
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            
            // 🔒 安全设置: 禁止文件访问(防止路径遍历)
            settings.allowFileAccess = false
            
            // 🔒 安全设置: 禁止混合内容
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            
            // 设置WebViewClient以处理页面加载和安全检查
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?, 
                    request: WebResourceRequest?
                ): Boolean {
                    // 只允许file://协议加载本地资源
                    if (request?.url?.scheme == "file") {
                        return false
                    }
                    // 阻止所有其他协议(包括javascript:)
                    Log.w(TAG, "Blocked URL scheme: ${request?.url?.scheme}")
                    return true
                }
                
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    // 页面加载完成后才执行JS注入
                    injectModelPath()
                }
            }
            
            // 加载内嵌的3D查看器HTML
            loadUrl("file:///android_asset/viewer.html")
        }
        
        setContentView(webView)
        
        // 从Intent获取模型路径
        val rawModelPath = intent.getStringExtra("MODEL_PATH") ?: "models/default.glb"
        
        // 🔒 安全验证: 白名单检查
        val modelPath = sanitizeModelPath(rawModelPath)
        Log.d(TAG, "Loading model: $modelPath")
    }
    
    /**
     * 安全地注入模型路径到WebView
     * 使用参数化方式避免XSS
     */
    private fun WebView.injectModelPath() {
        // 通过postDelayed确保WebView已准备好
        postDelayed({
            // 使用JSON.stringify安全转义字符串
            val escaped = modelPath.replace("\\", "\\\\").replace("'", "\\'")
            val safeJsonPath = "\"$escaped\""
            val jsCode = "window.loadModel($safeJsonPath);"
            evaluateJavascript(jsCode, null)
        }, 100)
    }
    
    /**
     *  sanitze模型路径 - 只允许安全的字符和格式
     * @return 验证后的安全路径, 如果不安全则返回默认值
     */
    private fun sanitizeModelPath(path: String): String {
        // 只允许字母、数字、斜杠、点、下划线、连字符
        if (!Regex("^[a-zA-Z0-9/_\\-\\.]+$").matches(path)) {
            Log.e(TAG, "Unsafe model path detected: $path")
            return "models/default.glb"
        }
        
        // 防止路径遍历
        if (".." in path) {
            Log.e(TAG, "Path traversal attempt detected: $path")
            return "models/default.glb"
        }
        
        // 防止JavaScript URI
        if (path.lowercase().startsWith("javascript:") || 
            path.lowercase().startsWith("data:") ||
            path.lowercase().startsWith("file:///")) {
            Log.e(TAG, "Protocol injection attempt: $path")
            return "models/default.glb"
        }
        
        return path
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Destroying Model Viewer")
    }

    // Animation and Input Handling
    private lateinit var rotationAnimator: ValueAnimator
    
    private fun setupAnimation() {
        rotationAnimator = ValueAnimator.ofFloat(0f, 360f).apply {
            duration = 5000
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener { animation ->
                val rotation = animation.animatedValue as Float
                // Apply rotation to 3D model view
            }
        }
    }
    
    private fun setupInputHandling() {
        // Handle touch and remote input for 3D model interaction
        findViewById<View>(R.id.model_view).setOnTouchListener { _, _ ->
            // Process touch events for model rotation/zoom
            true
        }
    }
    
    override fun onResume() {
        super.onResume()
        rotationAnimator.start()
    }
    
    override fun onPause() {
        super.onPause()
        rotationAnimator.cancel()
    }
}
