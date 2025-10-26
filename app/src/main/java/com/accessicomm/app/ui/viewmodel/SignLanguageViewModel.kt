package com.accessicomm.app.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accessicomm.app.ml.sign_language.SignLanguageResult
import com.accessicomm.app.ml.hand_tracking.HandDetection
import com.accessicomm.app.ml.hand_tracking.GestureAnalysis
import com.accessicomm.app.service.SignLanguageService
import com.accessicomm.app.service.DetectionStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Sign Language ViewModel
 * 
 * Manages sign language detection state and operations
 */
@HiltViewModel
class SignLanguageViewModel @Inject constructor(
    private val signLanguageService: SignLanguageService
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SignLanguageUiState())
    val uiState: StateFlow<SignLanguageUiState> = _uiState.asStateFlow()
    
    // Service state flows
    val isActive = signLanguageService.isActive
    val latestDetection = signLanguageService.latestDetection
    val latestHands = signLanguageService.latestHands
    val latestGesture = signLanguageService.latestGesture
    val detectionHistory = signLanguageService.detectionHistory
    val isInitialized = signLanguageService.isInitialized
    
    init {
        // Observe service state changes
        viewModelScope.launch {
            isInitialized.collect { initialized ->
                _uiState.value = _uiState.value.copy(isInitialized = initialized)
            }
        }
        
        viewModelScope.launch {
            isActive.collect { active ->
                _uiState.value = _uiState.value.copy(isActive = active)
            }
        }
        
        viewModelScope.launch {
            latestDetection.collect { detection ->
                _uiState.value = _uiState.value.copy(
                    latestDetection = detection,
                    currentSign = detection?.sign ?: "",
                    confidence = detection?.confidence ?: 0f
                )
            }
        }
        
        viewModelScope.launch {
            latestHands.collect { hands ->
                _uiState.value = _uiState.value.copy(
                    detectedHands = hands,
                    handCount = hands.size
                )
            }
        }
        
        viewModelScope.launch {
            latestGesture.collect { gesture ->
                _uiState.value = _uiState.value.copy(
                    latestGesture = gesture,
                    gestureType = gesture?.gestureType?.displayName ?: ""
                )
            }
        }
    }
    
    /**
     * Initialize the sign language service
     */
    fun initialize() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            signLanguageService.initialize()
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isInitialized = true
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Initialization failed"
                    )
                }
        }
    }
    
    /**
     * Start sign language detection
     */
    fun startDetection() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            signLanguageService.startDetection()
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isActive = true
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Failed to start detection"
                    )
                }
        }
    }
    
    /**
     * Stop sign language detection
     */
    fun stopDetection() {
        viewModelScope.launch {
            signLanguageService.stopDetection()
                .onSuccess {
                    _uiState.value = _uiState.value.copy(isActive = false)
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = exception.message ?: "Failed to stop detection"
                    )
                }
        }
    }
    
    /**
     * Process camera frame
     */
    fun processFrame(bitmap: Bitmap) {
        signLanguageService.processFrame(bitmap)
    }
    
    /**
     * Set confidence threshold
     */
    fun setConfidenceThreshold(threshold: Float) {
        signLanguageService.setConfidenceThreshold(threshold)
        _uiState.value = _uiState.value.copy(confidenceThreshold = threshold)
    }
    
    /**
     * Enable/disable hand tracking
     */
    fun setHandTrackingEnabled(enabled: Boolean) {
        signLanguageService.setHandTrackingEnabled(enabled)
        _uiState.value = _uiState.value.copy(isHandTrackingEnabled = enabled)
    }
    
    /**
     * Enable/disable gesture analysis
     */
    fun setGestureAnalysisEnabled(enabled: Boolean) {
        signLanguageService.setGestureAnalysisEnabled(enabled)
        _uiState.value = _uiState.value.copy(isGestureAnalysisEnabled = enabled)
    }
    
    /**
     * Clear detection history
     */
    fun clearHistory() {
        signLanguageService.clearHistory()
        _uiState.value = _uiState.value.copy(
            latestDetection = null,
            currentSign = "",
            confidence = 0f
        )
    }
    
    /**
     * Get detection statistics
     */
    fun getDetectionStats(): DetectionStats {
        return signLanguageService.getDetectionStats()
    }
    
    /**
     * Get supported signs
     */
    fun getSupportedSigns(): List<String> {
        return signLanguageService.getSupportedSigns()
    }
    
    /**
     * Check if a sign is supported
     */
    fun isSignSupported(sign: String): Boolean {
        return signLanguageService.isSignSupported(sign)
    }
    
    /**
     * Export detection data
     */
    fun exportDetectionData() {
        viewModelScope.launch {
            try {
                val exportData = signLanguageService.exportDetectionData()
                _uiState.value = _uiState.value.copy(
                    exportData = exportData,
                    showExportDialog = true
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to export data: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Dismiss export dialog
     */
    fun dismissExportDialog() {
        _uiState.value = _uiState.value.copy(showExportDialog = false)
    }
    
    /**
     * Clear error message
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
    
    /**
     * Toggle detection mode
     */
    fun toggleDetection() {
        if (_uiState.value.isActive) {
            stopDetection()
        } else {
            startDetection()
        }
    }
    
    /**
     * Reset to default settings
     */
    fun resetSettings() {
        setConfidenceThreshold(0.7f)
        setHandTrackingEnabled(true)
        setGestureAnalysisEnabled(true)
        clearHistory()
    }
    
    override fun onCleared() {
        super.onCleared()
        signLanguageService.cleanup()
    }
}

/**
 * UI state for sign language detection
 */
data class SignLanguageUiState(
    val isLoading: Boolean = false,
    val isInitialized: Boolean = false,
    val isActive: Boolean = false,
    val errorMessage: String? = null,
    val latestDetection: SignLanguageResult? = null,
    val currentSign: String = "",
    val confidence: Float = 0f,
    val detectedHands: List<HandDetection> = emptyList(),
    val handCount: Int = 0,
    val latestGesture: GestureAnalysis? = null,
    val gestureType: String = "",
    val confidenceThreshold: Float = 0.7f,
    val isHandTrackingEnabled: Boolean = true,
    val isGestureAnalysisEnabled: Boolean = true,
    val exportData: com.accessicomm.app.service.DetectionExport? = null,
    val showExportDialog: Boolean = false
)
