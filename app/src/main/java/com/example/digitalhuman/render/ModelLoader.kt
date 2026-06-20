package com.example.digitalhuman.render

import android.content.Context
import android.util.Log
import com.google.android.filament.*
import com.google.android.filament.utils.Importer
import kotlinx.coroutines.*

/**
 * ModelLoader - Handles 3D model loading using Filament
 * Supports GLB/OBJ formats
 */
class ModelLoader(private val context: Context) {
    companion object {
        private const val TAG = "ModelLoader"
    }
    
    private var engine: Engine? = null
    private var renderer: Renderer? = null
    private var scene: Scene? = null
    private var camera: Camera? = null
    
    /**
     * Initialize Filament engine
     */
    fun initialize() {
        engine = Engine.create()
        renderer = engine?.let { RenderContext(it) }
        scene = Scene()
        camera = engine?.createCamera(Scene.CullFrustum()).apply {
            setViewport(0, 0, 1920, 1080) // ATV resolution
        }
        Log.d(TAG, "Filament engine initialized")
    }
    
    /**
     * Load a 3D model from assets
     */
    suspend fun loadModel(assetPath: String): Entity? {
        return withContext(Dispatchers.IO) {
            try {
                val filamentAsset = Importer.load(engine, assetPath)
                if (filamentAsset != null) {
                    scene?.let { 
                        filamentAsset.rootEntities.forEach { entity ->
                            it.addEntity(entity)
                        }
                    }
                    Log.d(TAG, "Model loaded: $assetPath")
                    filamentAsset.rootEntities.firstOrNull()
                } else {
                    Log.e(TAG, "Failed to load model: $assetPath")
                    null
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error loading model", e)
                null
            }
        }
    }
    
    /**
     * Render frame
     */
    fun render() {
        engine?.let { eng ->
            renderer?.let { rend ->
                rend.submit(engine?.createCommandBuffer()?.apply {
                    render(scene)
                })
            }
        }
    }
    
    /**
     * Cleanup resources
     */
    fun cleanup() {
        engine?.let { 
            camera?.let { cam -> engine?.destroyCamera(cam) }
            scene?.let { s -> engine?.destroyScene(s) }
            engine?.destroy()
        }
        engine = null
        renderer = null
        scene = null
        camera = null
        Log.d(TAG, "Resources cleaned up")
    }
}
