package com.accessicomm.app.service

import android.content.Context
import android.graphics.Bitmap
import com.accessicomm.app.camera.CameraManager
import com.accessicomm.app.ml.hand_tracking.HandTracker
import com.accessicomm.app.ml.hand_tracking.HandDetection
import com.accessicomm.app.ml.hand_tracking.GestureAnalysis
import com.accessicomm.app.ml.sign_language.SignLanguageDetector
import com.accessicomm.app.ml.sign_language.SignLanguageResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Sign Language Service
 * 
 * Coordinates camera, hand tracking, and sign language detection
 * Provides real-time sign language translation
 */
@Singleton
class SignLanguageService @Inject constructor(
    private val context: Context,
    private val cameraManager: CameraManager,
    private val handTracker: HandTracker,
    private val signLanguageDetector: SignLanguageDetector
) {
    private val coroutineScope = CoroutineScope(Dispatchers.Main)
    
    private val _isActive = MutableStateFlow(false)
    val isActive: StateFlow<Boolean> = _isActive.asStateFlow()
    
    private val _latestDetection = MutableStateFlow<SignLanguageResult?>(null)
    val latestDetection: StateFlow<SignLanguageResult?> = _latestDetection.asStateFlow()
    
    private val _latestHands = MutableStateFlow<List<HandDetection>>(emptyList())
    val latestHands: StateFlow<List<HandDetection>> = _latestHands.asStateFlow()
    
    private val _latestGesture = MutableStateFlow<GestureAnalysis?>(null)
    val latestGesture: StateFlow<GestureAnalysis?> = _latestGesture.asStateFlow()
    
    private val _detectionHistory = MutableStateFlow<List<SignLanguageResult>>(emptyList())
    val detectionHistory: StateFlow<List<SignLanguageResult>> = _detectionHistory.asStateFlow()
    
    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()
    
    // Configuration
    private var minConfidenceThreshold = 0.7f
    private var maxHistorySize = 50
    private var isHandTrackingEnabled = true
    private var isGestureAnalysisEnabled = true
    
    /**
     * Initialize the sign language service
     */
    suspend fun initialize(): Result<Unit> {
        return try {
            // Initialize camera manager
            cameraManager.initialize().getOrThrow()
            
            // Initialize hand tracker
            handTracker.initialize().getOrThrow()
            
            // Initialize sign language detector
            signLanguageDetector.initialize().getOrThrow()
            
            _isInitialized.value = true
            Result.success(Unit)
        } catch (e: Exception) {
            _isInitialized.value = false
            Result.failure(e)
        }
    }
    
    /**
     * Start sign language detection
     */
    suspend fun startDetection(): Result<Unit> {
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
     * Stop sign language detection
     */
    suspend fun stopDetection(): Result<Unit> {
        return try {
            _isActive.value = false
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Process camera frame for sign language detection
     */
    fun processFrame(bitmap: Bitmap) {
        if (!_isActive.value) return
        
        coroutineScope.launch {
            try {
                // Process hand tracking if enabled
                if (isHandTrackingEnabled) {
                    handTracker.detectHands(bitmap)
                        .onSuccess { hands ->
                            _latestHands.value = hands
                            
                            // Analyze gestures if enabled
                            if (isGestureAnalysisEnabled && hands.isNotEmpty()) {
                                val gesture = handTracker.analyzeGesture(hands.first())
                                _latestGesture.value = gesture
                            }
                        }
                }
                
                // Process sign language detection
                signLanguageDetector.detectSignLanguage(bitmap)
                    .onSuccess { result ->
                        if (result.confidence >= minConfidenceThreshold) {
                            _latestDetection.value = result
                            addToHistory(result)
                        }
                    }
            } catch (e: Exception) {
                // Handle errors silently to avoid disrupting the flow
            }
        }
    }
    
    /**
     * Add detection result to history
     */
    private fun addToHistory(result: SignLanguageResult) {
        val currentHistory = _detectionHistory.value.toMutableList()
        currentHistory.add(result)
        
        // Keep only the most recent detections
        if (currentHistory.size > maxHistorySize) {
            currentHistory.removeAt(0)
        }
        
        _detectionHistory.value = currentHistory
    }
    
    /**
     * Get the most recent sign detection
     */
    fun getLatestSign(): SignLanguageResult? {
        return _latestDetection.value
    }
    
    /**
     * Get detection history
     */
    fun getDetectionHistory(): List<SignLanguageResult> {
        return _detectionHistory.value
    }
    
    /**
     * Clear detection history
     */
    fun clearHistory() {
        _detectionHistory.value = emptyList()
    }
    
    /**
     * Set confidence threshold
     */
    fun setConfidenceThreshold(threshold: Float) {
        minConfidenceThreshold = threshold.coerceIn(0f, 1f)
    }
    
    /**
     * Enable/disable hand tracking
     */
    fun setHandTrackingEnabled(enabled: Boolean) {
        isHandTrackingEnabled = enabled
    }
    
    /**
     * Enable/disable gesture analysis
     */
    fun setGestureAnalysisEnabled(enabled: Boolean) {
        isGestureAnalysisEnabled = enabled
    }
    
    /**
     * Get supported signs
     */
    fun getSupportedSigns(): List<String> {
        return signLanguageDetector.getSupportedSigns()
    }
    
    /**
     * Check if a sign is supported
     */
    fun isSignSupported(sign: String): Boolean {
        return signLanguageDetector.isSignSupported(sign)
    }
    
    /**
     * Get detection statistics
     */
    fun getDetectionStats(): DetectionStats {
        val history = _detectionHistory.value
        val totalDetections = history.size
        val highConfidenceDetections = history.count { it.confidence >= 0.9f }
        val mediumConfidenceDetections = history.count { it.confidence in 0.7f..0.89f }
        val lowConfidenceDetections = history.count { it.confidence < 0.7f }
        
        val averageConfidence = if (history.isNotEmpty()) {
            history.map { it.confidence }.average()
        } else {
            0.0
        }
        
        val mostDetectedSign = history.groupBy { it.sign }
            .maxByOrNull { it.value.size }
            ?.key ?: "None"
        
        return DetectionStats(
            totalDetections = totalDetections,
            highConfidenceDetections = highConfidenceDetections,
            mediumConfidenceDetections = mediumConfidenceDetections,
            lowConfidenceDetections = lowConfidenceDetections,
            averageConfidence = averageConfidence.toFloat(),
            mostDetectedSign = mostDetectedSign,
            isActive = _isActive.value,
            isHandTrackingEnabled = isHandTrackingEnabled,
            isGestureAnalysisEnabled = isGestureAnalysisEnabled
        )
    }
    
    /**
     * Export detection data
     */
    fun exportDetectionData(): DetectionExport {
        return DetectionExport(
            detections = _detectionHistory.value,
            hands = _latestHands.value,
            gesture = _latestGesture.value,
            stats = getDetectionStats(),
            timestamp = System.currentTimeMillis()
        )
    }
    
    /**
     * Clean up resources
     */
    fun cleanup() {
        coroutineScope.launch {
            stopDetection()
            cameraManager.cleanup()
            handTracker.cleanup()
            signLanguageDetector.cleanup()
            _isInitialized.value = false
        }
    }
}

/**
 * Detection statistics
 */
data class DetectionStats(
    val totalDetections: Int,
    val highConfidenceDetections: Int,
    val mediumConfidenceDetections: Int,
    val lowConfidenceDetections: Int,
    val averageConfidence: Float,
    val mostDetectedSign: String,
    val isActive: Boolean,
    val isHandTrackingEnabled: Boolean,
    val isGestureAnalysisEnabled: Boolean
)

/**
 * Detection data export
 */
data class DetectionExport(
    val detections: List<SignLanguageResult>,
    val hands: List<HandDetection>,
    val gesture: GestureAnalysis?,
    val stats: DetectionStats,
    val timestamp: Long
)
