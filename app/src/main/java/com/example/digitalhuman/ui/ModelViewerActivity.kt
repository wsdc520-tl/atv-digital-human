package com.example.digitalhuman.ui

import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.example.digitalhuman.R

/**
 * 3D模型查看器Activity
 * 使用WebView集成Three.js进行3D渲染
 */
class ModelViewerActivity : AppCompatActivity() {
    
    private companion object {
        private const val TAG = "ModelViewerActivity"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "Creating Model Viewer Activity")
        
        // 创建WebView容器
        val webView = WebView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            
            // 启用JavaScript
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            
            // 设置WebViewClient以处理页面加载
            webViewClient = WebViewClient()
            
            // 加载内嵌的3D查看器HTML
            loadUrl("file:///android_asset/viewer.html")
        }
        
        setContentView(webView)
        
        // 从Intent获取模型路径
        val modelPath = intent.getStringExtra("MODEL_PATH") ?: "models/default.glb"
        Log.d(TAG, "Loading model: $modelPath")
        
        // 通知WebView加载指定模型
        val jsCode = "window.loadModel('$modelPath');"
        webView.evaluateJavascript(jsCode, null)
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Destroying Model Viewer")
    }
}
