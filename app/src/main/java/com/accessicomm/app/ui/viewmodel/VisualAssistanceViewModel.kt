package com.accessicomm.app.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accessicomm.app.ml.object_detection.DetectedObject
import com.accessicomm.app.ml.ocr.OCRResult
import com.accessicomm.app.ml.face_recognition.RecognizedFace
import com.accessicomm.app.ml.scene_description.SceneDescription
import com.accessicomm.app.service.VisualAssistanceService
import com.accessicomm.app.service.AnalysisStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Visual Assistance ViewModel
 * 
 * Manages visual assistance state and operations
 */
@HiltViewModel
class VisualAssistanceViewModel @Inject constructor(
    private val visualAssistanceService: VisualAssistanceService
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(VisualAssistanceUiState())
    val uiState: StateFlow<VisualAssistanceUiState> = _uiState.asStateFlow()
    
    // Service state flows
    val isActive = visualAssistanceService.isActive
    val latestObjects = visualAssistanceService.latestObjects
    val latestText = visualAssistanceService.latestText
    val latestFaces = visualAssistanceService.latestFaces
    val latestSceneDescription = visualAssistanceService.latestSceneDescription
    val analysisHistory = visualAssistanceService.analysisHistory
    val isInitialized = visualAssistanceService.isInitialized
    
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
            latestObjects.collect { objects ->
                _uiState.value = _uiState.value.copy(
                    detectedObjects = objects,
                    objectCount = objects.size
                )
            }
        }
        
        viewModelScope.launch {
            latestText.collect { text ->
                _uiState.value = _uiState.value.copy(
                    detectedText = text,
                    hasText = text?.hasText ?: false
                )
            }
        }
        
        viewModelScope.launch {
            latestFaces.collect { faces ->
                _uiState.value = _uiState.value.copy(
                    detectedFaces = faces,
                    faceCount = faces.size
                )
            }
        }
        
        viewModelScope.launch {
            latestSceneDescription.collect { sceneDesc ->
                _uiState.value = _uiState.value.copy(
                    sceneDescription = sceneDesc,
                    sceneSummary = sceneDesc?.summary ?: ""
                )
            }
        }
    }
    
    /**
     * Initialize the visual assistance service
     */
    fun initialize() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            visualAssistanceService.initialize()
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
     * Start visual assistance
     */
    fun startAssistance() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            visualAssistanceService.startAssistance()
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isActive = true
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Failed to start assistance"
                    )
                }
        }
    }
    
    /**
     * Stop visual assistance
     */
    fun stopAssistance() {
        viewModelScope.launch {
            visualAssistanceService.stopAssistance()
                .onSuccess {
                    _uiState.value = _uiState.value.copy(isActive = false)
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = exception.message ?: "Failed to stop assistance"
                    )
                }
        }
    }
    
    /**
     * Process camera frame
     */
    fun processFrame(bitmap: Bitmap) {
        visualAssistanceService.processFrame(bitmap)
    }
    
    /**
     * Analyze specific image
     */
    fun analyzeImage(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isAnalyzing = true)
            
            visualAssistanceService.analyzeImage(bitmap)
                .onSuccess { sceneDesc ->
                    _uiState.value = _uiState.value.copy(
                        isAnalyzing = false,
                        sceneDescription = sceneDesc,
                        sceneSummary = sceneDesc.summary
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isAnalyzing = false,
                        errorMessage = exception.message ?: "Analysis failed"
                    )
                }
        }
    }
    
    /**
     * Get quick summary
     */
    fun getQuickSummary(bitmap: Bitmap) {
        viewModelScope.launch {
            visualAssistanceService.getQuickSummary(bitmap)
                .onSuccess { summary ->
                    _uiState.value = _uiState.value.copy(quickSummary = summary)
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = exception.message ?: "Failed to get summary"
                    )
                }
        }
    }
    
    /**
     * Enable/disable object detection
     */
    fun setObjectDetectionEnabled(enabled: Boolean) {
        visualAssistanceService.setObjectDetectionEnabled(enabled)
        _uiState.value = _uiState.value.copy(isObjectDetectionEnabled = enabled)
    }
    
    /**
     * Enable/disable OCR
     */
    fun setOCREnabled(enabled: Boolean) {
        visualAssistanceService.setOCREnabled(enabled)
        _uiState.value = _uiState.value.copy(isOCREnabled = enabled)
    }
    
    /**
     * Enable/disable face recognition
     */
    fun setFaceRecognitionEnabled(enabled: Boolean) {
        visualAssistanceService.setFaceRecognitionEnabled(enabled)
        _uiState.value = _uiState.value.copy(isFaceRecognitionEnabled = enabled)
    }
    
    /**
     * Enable/disable scene description
     */
    fun setSceneDescriptionEnabled(enabled: Boolean) {
        visualAssistanceService.setSceneDescriptionEnabled(enabled)
        _uiState.value = _uiState.value.copy(isSceneDescriptionEnabled = enabled)
    }
    
    /**
     * Clear analysis history
     */
    fun clearHistory() {
        visualAssistanceService.clearHistory()
        _uiState.value = _uiState.value.copy(
            sceneDescription = null,
            sceneSummary = "",
            detectedObjects = emptyList(),
            objectCount = 0,
            detectedText = null,
            hasText = false,
            detectedFaces = emptyList(),
            faceCount = 0
        )
    }
    
    /**
     * Get analysis statistics
     */
    fun getAnalysisStats(): AnalysisStats {
        return visualAssistanceService.getAnalysisStats()
    }
    
    /**
     * Export analysis data
     */
    fun exportAnalysisData() {
        viewModelScope.launch {
            try {
                val exportData = visualAssistanceService.exportAnalysisData()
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
     * Toggle assistance mode
     */
    fun toggleAssistance() {
        if (_uiState.value.isActive) {
            stopAssistance()
        } else {
            startAssistance()
        }
    }
    
    /**
     * Reset to default settings
     */
    fun resetSettings() {
        setObjectDetectionEnabled(true)
        setOCREnabled(true)
        setFaceRecognitionEnabled(true)
        setSceneDescriptionEnabled(true)
        clearHistory()
    }
    
    /**
     * Get accessibility description
     */
    fun getAccessibilityDescription(): String {
        return visualAssistanceService.getAccessibilityDescription()
    }
    
    override fun onCleared() {
        super.onCleared()
        visualAssistanceService.cleanup()
    }
}

/**
 * UI state for visual assistance
 */
data class VisualAssistanceUiState(
    val isLoading: Boolean = false,
    val isInitialized: Boolean = false,
    val isActive: Boolean = false,
    val isAnalyzing: Boolean = false,
    val errorMessage: String? = null,
    val sceneDescription: SceneDescription? = null,
    val sceneSummary: String = "",
    val quickSummary: String = "",
    val detectedObjects: List<DetectedObject> = emptyList(),
    val objectCount: Int = 0,
    val detectedText: OCRResult? = null,
    val hasText: Boolean = false,
    val detectedFaces: List<RecognizedFace> = emptyList(),
    val faceCount: Int = 0,
    val isObjectDetectionEnabled: Boolean = true,
    val isOCREnabled: Boolean = true,
    val isFaceRecognitionEnabled: Boolean = true,
    val isSceneDescriptionEnabled: Boolean = true,
    val exportData: com.accessicomm.app.service.AnalysisExport? = null,
    val showExportDialog: Boolean = false
)
