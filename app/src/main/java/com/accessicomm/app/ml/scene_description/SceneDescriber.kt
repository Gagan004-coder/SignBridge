package com.accessicomm.app.ml.scene_description

import android.content.Context
import android.graphics.Bitmap
import com.accessicomm.app.ml.object_detection.DetectedObject
import com.accessicomm.app.ml.object_detection.ObjectDetector
import com.accessicomm.app.ml.ocr.OCRProcessor
import com.accessicomm.app.ml.ocr.OCRResult
import com.accessicomm.app.ml.face_recognition.FaceRecognizer
import com.accessicomm.app.ml.face_recognition.RecognizedFace
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Scene Description System for Visual Assistance
 * 
 * Combines object detection, OCR, and face recognition to provide
 * comprehensive scene descriptions for blind/visually impaired users
 */
@Singleton
class SceneDescriber @Inject constructor(
    private val context: Context,
    private val objectDetector: ObjectDetector,
    private val ocrProcessor: OCRProcessor,
    private val faceRecognizer: FaceRecognizer
) {
    private var isInitialized = false
    
    /**
     * Initialize the scene description system
     */
    suspend fun initialize(): Result<Unit> {
        return try {
            // Initialize all ML components
            objectDetector.initialize().getOrThrow()
            ocrProcessor.initialize().getOrThrow()
            faceRecognizer.initialize().getOrThrow()
            
            isInitialized = true
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Analyze scene and generate comprehensive description
     */
    suspend fun describeScene(bitmap: Bitmap): Result<SceneDescription> {
        if (!isInitialized) {
            return Result.failure(Exception("Scene describer not initialized"))
        }
        
        return try {
            coroutineScope {
                // Run all analyses in parallel
                val objectsDeferred = async { objectDetector.detectObjects(bitmap) }
                val textDeferred = async { ocrProcessor.extractText(bitmap) }
                val facesDeferred = async { faceRecognizer.recognizeFaces(bitmap) }
                
                // Wait for all results
                val objects = objectsDeferred.await().getOrElse { emptyList() }
                val text = textDeferred.await().getOrElse { 
                    OCRResult("", emptyList(), 0f, System.currentTimeMillis()) 
                }
                val faces = facesDeferred.await().getOrElse { emptyList() }
                
                // Generate comprehensive description
                val description = generateSceneDescription(objects, text, faces)
                
                Result.success(description)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Generate comprehensive scene description
     */
    private fun generateSceneDescription(
        objects: List<DetectedObject>,
        text: OCRResult,
        faces: List<RecognizedFace>
    ): SceneDescription {
        val description = StringBuilder()
        val details = mutableListOf<String>()
        
        // Start with overall scene assessment
        val totalElements = objects.size + if (text.hasText) 1 else 0 + faces.size
        description.append(when {
            totalElements == 0 -> "I don't see any recognizable objects, text, or people in this image."
            totalElements == 1 -> "I can see one element in this image:"
            totalElements <= 3 -> "I can see a few things in this image:"
            else -> "I can see several things in this image:"
        })
        
        // Describe faces first (most important for social context)
        if (faces.isNotEmpty()) {
            description.append("\n\nPeople:")
            faces.forEach { recognizedFace ->
                val faceDesc = faceRecognizer.getFaceDescription(recognizedFace)
                description.append("\n• $faceDesc")
                details.add("Face: ${recognizedFace.detectedFace.boundingBox}")
            }
        }
        
        // Describe objects
        if (objects.isNotEmpty()) {
            description.append("\n\nObjects:")
            objects.forEach { obj ->
                description.append("\n• ${obj.description}")
                details.add("Object: ${obj.className} (${(obj.confidence * 100).toInt()}%)")
            }
        }
        
        // Describe text
        if (text.hasText) {
            description.append("\n\nText:")
            val textSummary = ocrProcessor.getTextSummary(text)
            description.append("\n• $textSummary")
            if (text.fullText.length <= 100) {
                description.append(" The text reads: \"${text.fullText}\"")
            }
            details.add("Text: ${text.wordCount} words, ${text.lineCount} lines")
        }
        
        // Add spatial relationships if multiple elements
        if (totalElements > 1) {
            description.append("\n\nSpatial relationships:")
            description.append(generateSpatialDescription(objects, faces, text))
        }
        
        return SceneDescription(
            fullDescription = description.toString(),
            objects = objects,
            text = text,
            faces = faces,
            summary = generateSummary(objects, text, faces),
            timestamp = System.currentTimeMillis()
        )
    }
    
    /**
     * Generate spatial relationships description
     */
    private fun generateSpatialDescription(
        objects: List<DetectedObject>,
        faces: List<RecognizedFace>,
        text: OCRResult
    ): String {
        val spatialDesc = StringBuilder()
        
        // Describe relative positions
        val allElements = mutableListOf<ElementWithPosition>()
        
        objects.forEach { obj ->
            allElements.add(ElementWithPosition("${obj.className}", obj.boundingBox))
        }
        
        faces.forEach { face ->
            allElements.add(ElementWithPosition("person", face.detectedFace.boundingBox))
        }
        
        if (text.hasText) {
            // Use first text block for position
            val firstBlock = text.textBlocks.firstOrNull()
            if (firstBlock != null) {
                allElements.add(ElementWithPosition("text", firstBlock.boundingBox))
            }
        }
        
        // Sort by position (left to right, top to bottom)
        allElements.sortWith(compareBy<ElementWithPosition> { it.boundingBox.top }
            .thenBy { it.boundingBox.left })
        
        if (allElements.size >= 2) {
            spatialDesc.append("\n• From left to right, I can see: ")
            spatialDesc.append(allElements.joinToString(", ") { it.name })
        }
        
        return spatialDesc.toString()
    }
    
    /**
     * Generate brief summary
     */
    private fun generateSummary(
        objects: List<DetectedObject>,
        text: OCRResult,
        faces: List<RecognizedFace>
    ): String {
        val summaryParts = mutableListOf<String>()
        
        if (faces.isNotEmpty()) {
            summaryParts.add("${faces.size} person${if (faces.size > 1) "s" else ""}")
        }
        
        if (objects.isNotEmpty()) {
            val objectNames = objects.take(3).map { it.className }
            summaryParts.add(objectNames.joinToString(", "))
        }
        
        if (text.hasText) {
            summaryParts.add("text")
        }
        
        return when {
            summaryParts.isEmpty() -> "Empty scene"
            summaryParts.size == 1 -> summaryParts.first()
            else -> summaryParts.joinToString(", ")
        }
    }
    
    /**
     * Get quick scene summary (for notifications)
     */
    suspend fun getQuickSummary(bitmap: Bitmap): Result<String> {
        return try {
            val sceneDesc = describeScene(bitmap).getOrThrow()
            Result.success(sceneDesc.summary)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Analyze specific region of interest
     */
    suspend fun analyzeRegion(
        bitmap: Bitmap,
        region: android.graphics.Rect
    ): Result<SceneDescription> {
        return try {
            // Crop bitmap to region
            val croppedBitmap = Bitmap.createBitmap(
                bitmap,
                region.left,
                region.top,
                region.width(),
                region.height()
            )
            
            describeScene(croppedBitmap)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get accessibility-friendly description
     */
    fun getAccessibilityDescription(sceneDesc: SceneDescription): String {
        val desc = StringBuilder()
        
        desc.append("Scene analysis complete. ")
        desc.append(sceneDesc.summary)
        desc.append(". ")
        
        if (sceneDesc.faces.isNotEmpty()) {
            desc.append("${sceneDesc.faces.size} person${if (sceneDesc.faces.size > 1) "s" else ""} detected. ")
        }
        
        if (sceneDesc.objects.isNotEmpty()) {
            desc.append("${sceneDesc.objects.size} object${if (sceneDesc.objects.size > 1) "s" else ""} identified. ")
        }
        
        if (sceneDesc.text.hasText) {
            desc.append("Text content found. ")
        }
        
        return desc.toString()
    }
    
    /**
     * Clean up resources
     */
    fun cleanup() {
        objectDetector.cleanup()
        ocrProcessor.cleanup()
        faceRecognizer.cleanup()
        isInitialized = false
    }
}

/**
 * Comprehensive scene description
 */
data class SceneDescription(
    val fullDescription: String,
    val objects: List<DetectedObject>,
    val text: OCRResult,
    val faces: List<RecognizedFace>,
    val summary: String,
    val timestamp: Long
) {
    val hasContent: Boolean
        get() = objects.isNotEmpty() || text.hasText || faces.isNotEmpty()
    
    val elementCount: Int
        get() = objects.size + if (text.hasText) 1 else 0 + faces.size
}

/**
 * Helper class for spatial analysis
 */
private data class ElementWithPosition(
    val name: String,
    val boundingBox: android.graphics.RectF
)
