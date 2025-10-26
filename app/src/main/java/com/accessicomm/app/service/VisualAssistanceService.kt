package com.accessicomm.app.service

import android.content.Context
import android.graphics.Bitmap
import com.accessicomm.app.camera.CameraManager
import com.accessicomm.app.ml.object_detection.DetectedObject
import com.accessicomm.app.ml.object_detection.ObjectDetector
import com.accessicomm.app.ml.ocr.OCRProcessor
import com.accessicomm.app.ml.ocr.OCRResult
import com.accessicomm.app.ml.face_recognition.FaceRecognizer
import com.accessicomm.app.ml.face_recognition.RecognizedFace
import com.accessicomm.app.ml.scene_description.SceneDescriber
import com.accessicomm.app.ml.scene_description.SceneDescription
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Visual Assistance Service
 * 
 * Coordinates camera, object detection, OCR, face recognition, and scene description
 * Provides comprehensive visual assistance for blind/visually impaired users
 */
@Singleton
class VisualAssistanceService @Inject constructor(
    private val context: Context,
    private val cameraManager: CameraManager,
    private val objectDetector: ObjectDetector,
    private val ocrProcessor: OCRProcessor,
    private val faceRecognizer: FaceRecognizer,
    private val sceneDescriber: SceneDescriber
) {
    private val coroutineScope = CoroutineScope(Dispatchers.Main)
    
    private val _isActive = MutableStateFlow(false)
    val isActive: StateFlow<Boolean> = _isActive.asStateFlow()
    
    private val _latestObjects = MutableStateFlow<List<DetectedObject>>(emptyList())
    val latestObjects: StateFlow<List<DetectedObject>> = _latestObjects.asStateFlow()
    
    private val _latestText = MutableStateFlow<OCRResult?>(null)
    val latestText: StateFlow<OCRResult?> = _latestText.asStateFlow()
    
    private val _latestFaces = MutableStateFlow<List<RecognizedFace>>(emptyList())
    val latestFaces: StateFlow<List<RecognizedFace>> = _latestFaces.asStateFlow()
    
    private val _latestSceneDescription = MutableStateFlow<SceneDescription?>(null)
    val latestSceneDescription: StateFlow<SceneDescription?> = _latestSceneDescription.asStateFlow()
    
    private val _analysisHistory = MutableStateFlow<List<SceneDescription>>(emptyList())
    val analysisHistory: StateFlow<List<SceneDescription>> = _analysisHistory.asStateFlow()
    
    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()
    
    // Configuration
    private var isObjectDetectionEnabled = true
    private var isOCREnabled = true
    private var isFaceRecognitionEnabled = true
    private var isSceneDescriptionEnabled = true
    private var analysisInterval = 1000L // 1 second
    private var maxHistorySize = 20
    
    /**
     * Initialize the visual assistance service
     */
    suspend fun initialize(): Result<Unit> {
        return try {
            // Initialize camera manager
            cameraManager.initialize().getOrThrow()
            
            // Initialize scene describer (which initializes all ML components)
            sceneDescriber.initialize().getOrThrow()
            
            _isInitialized.value = true
            Result.success(Unit)
        } catch (e: Exception) {
            _isInitialized.value = false
            Result.failure(e)
        }
    }
    
    /**
     * Start visual assistance
     */
    suspend fun startAssistance(): Result<Unit> {
        if (!_isInitialized.value) {
            return Result.failure(Exception("Service not initialized"))
        }
        
        return try {
            _isActive.value = true
            Result.success(Unit)
        } catch (e: Exception) {
            _isActive.value = false
            Result.failure(e)
        }
    }
    
    /**
     * Stop visual assistance
     */
    suspend fun stopAssistance(): Result<Unit> {
        return try {
            _isActive.value = false
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Process camera frame for visual analysis
     */
    fun processFrame(bitmap: Bitmap) {
        if (!_isActive.value) return
        
        coroutineScope.launch {
            try {
                // Run comprehensive scene analysis
                if (isSceneDescriptionEnabled) {
                    sceneDescriber.describeScene(bitmap)
                        .onSuccess { sceneDesc ->
                            _latestSceneDescription.value = sceneDesc
                            addToHistory(sceneDesc)
                        }
                }
                
                // Run individual analyses if enabled
                if (isObjectDetectionEnabled) {
                    objectDetector.detectObjects(bitmap)
                        .onSuccess { objects ->
                            _latestObjects.value = objects
                        }
                }
                
                if (isOCREnabled) {
                    ocrProcessor.extractText(bitmap)
                        .onSuccess { text ->
                            _latestText.value = text
                        }
                }
                
                if (isFaceRecognitionEnabled) {
                    faceRecognizer.recognizeFaces(bitmap)
                        .onSuccess { faces ->
                            _latestFaces.value = faces
                        }
                }
            } catch (e: Exception) {
                // Handle errors silently to avoid disrupting the flow
            }
        }
    }
    
    /**
     * Analyze specific image
     */
    suspend fun analyzeImage(bitmap: Bitmap): Result<SceneDescription> {
        return try {
            sceneDescriber.describeScene(bitmap)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get quick scene summary
     */
    suspend fun getQuickSummary(bitmap: Bitmap): Result<String> {
        return try {
            sceneDescriber.getQuickSummary(bitmap)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Analyze region of interest
     */
    suspend fun analyzeRegion(
        bitmap: Bitmap,
        region: android.graphics.Rect
    ): Result<SceneDescription> {
        return try {
            sceneDescriber.analyzeRegion(bitmap, region)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Add scene description to history
     */
    private fun addToHistory(sceneDesc: SceneDescription) {
        val currentHistory = _analysisHistory.value.toMutableList()
        currentHistory.add(sceneDesc)
        
        // Keep only the most recent analyses
        if (currentHistory.size > maxHistorySize) {
            currentHistory.removeAt(0)
        }
        
        _analysisHistory.value = currentHistory
    }
    
    /**
     * Clear analysis history
     */
    fun clearHistory() {
        _analysisHistory.value = emptyList()
        _latestSceneDescription.value = null
        _latestObjects.value = emptyList()
        _latestText.value = null
        _latestFaces.value = emptyList()
    }
    
    /**
     * Enable/disable object detection
     */
    fun setObjectDetectionEnabled(enabled: Boolean) {
        isObjectDetectionEnabled = enabled
    }
    
    /**
     * Enable/disable OCR
     */
    fun setOCREnabled(enabled: Boolean) {
        isOCREnabled = enabled
    }
    
    /**
     * Enable/disable face recognition
     */
    fun setFaceRecognitionEnabled(enabled: Boolean) {
        isFaceRecognitionEnabled = enabled
    }
    
    /**
     * Enable/disable scene description
     */
    fun setSceneDescriptionEnabled(enabled: Boolean) {
        isSceneDescriptionEnabled = enabled
    }
    
    /**
     * Set analysis interval
     */
    fun setAnalysisInterval(intervalMs: Long) {
        analysisInterval = intervalMs.coerceAtLeast(500L) // Minimum 500ms
    }
    
    /**
     * Get analysis statistics
     */
    fun getAnalysisStats(): AnalysisStats {
        val history = _analysisHistory.value
        val totalAnalyses = history.size
        val analysesWithObjects = history.count { it.objects.isNotEmpty() }
        val analysesWithText = history.count { it.text.hasText }
        val analysesWithFaces = history.count { it.faces.isNotEmpty() }
        
        val averageElements = if (history.isNotEmpty()) {
            history.map { it.elementCount }.average()
        } else {
            0.0
        }
        
        return AnalysisStats(
            totalAnalyses = totalAnalyses,
            analysesWithObjects = analysesWithObjects,
            analysesWithText = analysesWithText,
            analysesWithFaces = analysesWithFaces,
            averageElementsPerAnalysis = averageElements.toFloat(),
            isActive = _isActive.value,
            isObjectDetectionEnabled = isObjectDetectionEnabled,
            isOCREnabled = isOCREnabled,
            isFaceRecognitionEnabled = isFaceRecognitionEnabled,
            isSceneDescriptionEnabled = isSceneDescriptionEnabled
        )
    }
    
    /**
     * Export analysis data
     */
    fun exportAnalysisData(): AnalysisExport {
        return AnalysisExport(
            analyses = _analysisHistory.value,
            objects = _latestObjects.value,
            text = _latestText.value,
            faces = _latestFaces.value,
            sceneDescription = _latestSceneDescription.value,
            stats = getAnalysisStats(),
            timestamp = System.currentTimeMillis()
        )
    }
    
    /**
     * Get accessibility-friendly description
     */
    fun getAccessibilityDescription(): String {
        val sceneDesc = _latestSceneDescription.value
        return if (sceneDesc != null) {
            sceneDescriber.getAccessibilityDescription(sceneDesc)
        } else {
            "No scene analysis available"
        }
    }
    
    /**
     * Clean up resources
     */
    fun cleanup() {
        coroutineScope.launch {
            stopAssistance()
            cameraManager.cleanup()
            sceneDescriber.cleanup()
            _isInitialized.value = false
        }
    }
}

/**
 * Analysis statistics
 */
data class AnalysisStats(
    val totalAnalyses: Int,
    val analysesWithObjects: Int,
    val analysesWithText: Int,
    val analysesWithFaces: Int,
    val averageElementsPerAnalysis: Float,
    val isActive: Boolean,
    val isObjectDetectionEnabled: Boolean,
    val isOCREnabled: Boolean,
    val isFaceRecognitionEnabled: Boolean,
    val isSceneDescriptionEnabled: Boolean
)

/**
 * Analysis data export
 */
data class AnalysisExport(
    val analyses: List<SceneDescription>,
    val objects: List<DetectedObject>,
    val text: OCRResult?,
    val faces: List<RecognizedFace>,
    val sceneDescription: SceneDescription?,
    val stats: AnalysisStats,
    val timestamp: Long
)
