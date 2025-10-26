package com.accessicomm.app.ml.models

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.gpu.CompatibilityList
import org.tensorflow.lite.gpu.GpuDelegate
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Base class for all ML models in AccessiComm
 * 
 * Provides common functionality for model loading, inference, and resource management
 * Supports both CPU and GPU acceleration
 */
@Singleton
abstract class MLModelBase (
    protected val context: Context
) {
    protected val TAG = this::class.java.simpleName
    
    protected var interpreter: Interpreter? = null
    protected var gpuDelegate: GpuDelegate? = null
    protected var isInitialized = false
    
    // Model configuration
    protected abstract val modelFileName: String
    protected abstract val modelInputWidth: Int
    protected abstract val modelInputHeight: Int
    protected abstract val modelInputChannels: Int
    protected abstract val modelOutputSize: Int
    
    // Buffers for inference
    protected var inputBuffer: ByteBuffer? = null
    protected var outputBuffer: Array<FloatArray>? = null
    
    /**
     * Initialize the ML model
     */
    suspend fun initialize(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Initializing model: $modelFileName")
            
            // Load model file
            val modelFile = loadModelFile()
            if (modelFile == null) {
                return@withContext Result.failure(Exception("Model file not found: $modelFileName"))
            }
            
            // Set up GPU delegate if available
            val options = setupInterpreterOptions()
            
            // Create interpreter
            interpreter = Interpreter(modelFile, options)
            
            // Initialize buffers
            initializeBuffers()
            
            isInitialized = true
            Log.d(TAG, "Model initialized successfully")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize model", e)
            isInitialized = false
            Result.failure(e)
        }
    }
    
    /**
     * Load model file from assets or downloaded models directory
     */
    private fun loadModelFile(): ByteBuffer? {
        // First try to load from downloaded models directory
        val modelsDir = File(context.filesDir, "ml_models")
        val modelFile = File(modelsDir, modelFileName)
        
        return if (modelFile.exists()) {
            Log.d(TAG, "Loading model from downloaded directory: ${modelFile.absolutePath}")
            modelFile.readBytes().let { bytes ->
                ByteBuffer.allocateDirect(bytes.size).apply {
                    put(bytes)
                    rewind()
                }
            }
        } else {
            // Fallback to assets
            try {
                Log.d(TAG, "Loading model from assets: $modelFileName")
                context.assets.open("ml_models/$modelFileName").use { inputStream ->
                    val bytes = inputStream.readBytes()
                    ByteBuffer.allocateDirect(bytes.size).apply {
                        put(bytes)
                        rewind()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load model from assets", e)
                null
            }
        }
    }
    
    /**
     * Set up interpreter options with GPU acceleration if available
     */
    private fun setupInterpreterOptions(): Interpreter.Options {
        val compatList = CompatibilityList()
        
        return if (compatList.isDelegateSupportedOnThisDevice) {
            Log.d(TAG, "GPU acceleration available, setting up GPU delegate")
            val gpuOptions = compatList.bestOptionsForThisDevice
            gpuDelegate = GpuDelegate(gpuOptions)
            Interpreter.Options().apply {
                addDelegate(gpuDelegate)
                setNumThreads(4)
                setUseNNAPI(true)
            }
        } else {
            Log.d(TAG, "GPU acceleration not available, using CPU")
            Interpreter.Options().apply {
                setNumThreads(4)
                setUseNNAPI(true)
            }
        }
    }
    
    /**
     * Initialize input and output buffers
     */
    private fun initializeBuffers() {
        val inputSize = modelInputWidth * modelInputHeight * modelInputChannels * 4
        inputBuffer = ByteBuffer.allocateDirect(inputSize).apply {
            order(ByteOrder.nativeOrder())
        }
        
        outputBuffer = Array(1) { FloatArray(modelOutputSize) }
    }
    
    /**
     * Preprocess input image for model inference
     */
    protected fun preprocessImage(bitmap: Bitmap): ByteBuffer {
        val resizedBitmap = Bitmap.createScaledBitmap(
            bitmap, 
            modelInputWidth, 
            modelInputHeight, 
            true
        )
        
        val buffer = ByteBuffer.allocateDirect(
            modelInputWidth * modelInputHeight * modelInputChannels * 4
        ).apply {
            order(ByteOrder.nativeOrder())
        }
        
        // Convert bitmap to float array and normalize
        val pixels = IntArray(modelInputWidth * modelInputHeight)
        resizedBitmap.getPixels(pixels, 0, modelInputWidth, 0, 0, modelInputWidth, modelInputHeight)
        
        for (pixel in pixels) {
            val r = ((pixel shr 16) and 0xFF) / 255.0f
            val g = ((pixel shr 8) and 0xFF) / 255.0f
            val b = (pixel and 0xFF) / 255.0f
            
            buffer.putFloat(r)
            buffer.putFloat(g)
            buffer.putFloat(b)
        }
        
        buffer.rewind()
        return buffer
    }
    
    /**
     * Run inference on the model
     */
    protected fun runInference(input: ByteBuffer): FloatArray? {
        if (!isInitialized || interpreter == null) {
            Log.e(TAG, "Model not initialized")
            return null
        }
        
        return try {
            interpreter?.run(input, outputBuffer)
            outputBuffer?.get(0)?.copyOf()
        } catch (e: Exception) {
            Log.e(TAG, "Inference failed", e)
            null
        }
    }
    
    /**
     * Get model information
     */
    fun getModelInfo(): ModelInfo {
        return ModelInfo(
            name = modelFileName,
            displayName = getModelDisplayName(),
            version = getModelVersion(),
            fileName = modelFileName,
            downloadUrl = getModelDownloadUrl(),
            sizeBytes = getModelSizeBytes(),
            description = getModelDescription(),
            supportedLanguages = getSupportedLanguages(),
            minSdkVersion = 21,
            requiredPermissions = getRequiredPermissions(),
            updateFrequency = UpdateFrequency.MONTHLY
        )
    }
    
    // Abstract methods to be implemented by subclasses
    protected abstract fun getModelDisplayName(): String
    protected abstract fun getModelVersion(): String
    protected abstract fun getModelDownloadUrl(): String
    protected abstract fun getModelSizeBytes(): Long
    protected abstract fun getModelDescription(): String
    protected abstract fun getSupportedLanguages(): List<String>
    protected abstract fun getRequiredPermissions(): List<String>
    
    /**
     * Clean up resources
     */
    fun cleanup() {
        try {
            interpreter?.close()
            gpuDelegate?.close()
            interpreter = null
            gpuDelegate = null
            isInitialized = false
            Log.d(TAG, "Model cleaned up")
        } catch (e: Exception) {
            Log.e(TAG, "Error during cleanup", e)
        }
    }
    
    /**
     * Check if model is ready for inference
     */
    fun isReady(): Boolean = isInitialized && interpreter != null
}

/**
 * Model information data class
 */
data class ModelInfo(
    val name: String,
    val displayName: String,
    val version: String,
    val fileName: String,
    val downloadUrl: String,
    val sizeBytes: Long,
    val description: String,
    val supportedLanguages: List<String>,
    val minSdkVersion: Int,
    val requiredPermissions: List<String>,
    val updateFrequency: UpdateFrequency
)

/**
 * Model update frequency enum
 */
enum class UpdateFrequency {
    DAILY, WEEKLY, MONTHLY, QUARTERLY, YEARLY, NEVER
}
