package com.example.digitalhuman.render

import android.content.Context
import android.util.Log
import android.webkit.WebView

/**
 * ModelLoader - Handles 3D model loading via WebView+Three.js
 * MVP: Uses web-based rendering instead of native Filament
 */
class ModelLoader(private val context: Context) {
    companion object {
        private const val TAG = "ModelLoader"
    }
    
    private var webView: WebView? = null
    private var isInitialized = false
    
    /**
     * Initialize WebView-based 3D engine
     */
    fun initialize(webView: WebView) {
        this.webView = webView
        this.isInitialized = true
        Log.d(TAG, "WebView-based 3D engine initialized")
    }
    
    /**
     * Load a 3D model from assets via WebView
     */
    fun loadModel(assetPath: String) {
        if (!isInitialized || webView == null) {
            Log.e(TAG, "Engine not initialized - call initialize(webView) first")
            return
        }
        // Sanitize path: only allow alphanumeric, dashes, underscores, dots, slashes
        val sanitizedPath = assetPath.replace(Regex("[^a-zA-Z0-9_\\-./]"), "")
        if (sanitizedPath.isEmpty() || sanitizedPath != assetPath) {
            Log.e(TAG, "Invalid model path rejected: contains unsafe characters")
            return
        }
        // Prevent path traversal
        if (sanitizedPath.contains("..")) {
            Log.e(TAG, "Path traversal attempt rejected: $sanitizedPath")
            return
        }
        val jsCode = "if(window.loadModel) window.loadModel('${sanitizedPath}');"
        webView?.evaluateJavascript(jsCode, null)
        Log.d(TAG, "Model load requested: $sanitizedPath")
    }
    
    /**
     * Cleanup resources
     */
    fun cleanup() {
        webView = null
        isInitialized = false
        Log.d(TAG, "Resources cleaned up")
    }
}
