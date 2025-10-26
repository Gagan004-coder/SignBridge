package com.accessicomm.app.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.YuvImage
import android.util.Size
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Camera Manager for AccessiComm
 *
 * Handles camera initialization, preview, and image capture
 * Optimized for real-time sign language detection
 */
@Singleton
class CameraManager @Inject constructor(
    private val context: Context
) {
    private var cameraProvider: ProcessCameraProvider? = null
    private var camera: Camera? = null
    private var imageAnalyzer: ImageAnalysis? = null

    private val _cameraState = MutableStateFlow(CameraState.IDLE)
    val cameraState: StateFlow<CameraState> = _cameraState.asStateFlow()

    private val _latestImage = MutableStateFlow<Bitmap?>(null)
    val latestImage: StateFlow<Bitmap?> = _latestImage.asStateFlow()

    // Camera configuration
    private val targetResolution = Size(1280, 720)
    private val targetFrameRate = 30

    /**
     * Initialize camera system
     */
    suspend fun initialize(): Result<Unit> {
        return try {
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            cameraProvider = cameraProviderFuture.get()

            _cameraState.value = CameraState.INITIALIZED
            Result.success(Unit)
        } catch (e: Exception) {
            _cameraState.value = CameraState.ERROR
            Result.failure(e)
        }
    }

    /**
     * Start camera preview and analysis
     */
    suspend fun startCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        onImageCaptured: (Bitmap) -> Unit
    ): Result<Unit> {
        return try {
            val cameraProvider = cameraProvider ?: return Result.failure(Exception("Camera not initialized"))

            // Preview use case
            val preview = Preview.Builder()
                .setTargetResolution(targetResolution)
                .build()
                .also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

            // Image analysis use case for ML processing
            imageAnalyzer = ImageAnalysis.Builder()
                .setTargetResolution(targetResolution)
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(
                        ContextCompat.getMainExecutor(context)
                    ) { imageProxy ->
                        processImageProxy(imageProxy, onImageCaptured)
                    }
                }

            // Camera selection (front camera for sign language)
            val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

            // Bind use cases to camera
            camera = cameraProvider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview,
                imageAnalyzer
            )

            _cameraState.value = CameraState.ACTIVE
            Result.success(Unit)
        } catch (e: Exception) {
            _cameraState.value = CameraState.ERROR
            Result.failure(e)
        }
    }

    /**
     * Stop camera
     */
    suspend fun stopCamera(): Result<Unit> {
        return try {
            cameraProvider?.unbindAll()
            camera = null
            imageAnalyzer = null

            _cameraState.value = CameraState.IDLE
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Switch between front and back camera
     */
    suspend fun switchCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        onImageCaptured: (Bitmap) -> Unit
    ): Result<Unit> {
        return try {
            stopCamera()
            startCamera(lifecycleOwner, previewView, onImageCaptured)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Capture a single image
     */
    suspend fun captureImage(): Result<Bitmap> {
        return try {
            val image = _latestImage.value
            if (image != null) {
                Result.success(image)
            } else {
                Result.failure(Exception("No image available"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Process image proxy from camera
     */
    private fun processImageProxy(imageProxy: ImageProxy, onImageCaptured: (Bitmap) -> Unit) {
        val bitmap = imageProxyToBitmap(imageProxy)
        if (bitmap != null) {
            _latestImage.value = bitmap
            onImageCaptured(bitmap)
        }
        imageProxy.close()
    }

    /**
     * Convert ImageProxy to Bitmap
     */
    private fun imageProxyToBitmap(imageProxy: ImageProxy): Bitmap? {
        val buffer: ByteBuffer = imageProxy.planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)

        return when (imageProxy.format) {
            ImageFormat.YUV_420_888 -> {
                val yuvImage = YuvImage(
                    bytes,
                    ImageFormat.NV21,
                    imageProxy.width,
                    imageProxy.height,
                    null
                )
                val out = ByteArrayOutputStream()
                yuvImage.compressToJpeg(
                    Rect(0, 0, imageProxy.width, imageProxy.height),
                    100,
                    out
                )
                val imageBytes = out.toByteArray()
                android.graphics.BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
            }
            ImageFormat.JPEG -> {
                android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }
            else -> null
        }
    }

    /**
     * Rotate bitmap based on camera orientation
     */
    fun rotateBitmap(bitmap: Bitmap, rotationDegrees: Int): Bitmap {
        if (rotationDegrees == 0) return bitmap

        val matrix = Matrix().apply {
            postRotate(rotationDegrees.toFloat())
        }

        return Bitmap.createBitmap(
            bitmap,
            0,
            0,
            bitmap.width,
            bitmap.height,
            matrix,
            true
        )
    }

    /**
     * Get camera capabilities
     */
    fun getCameraCapabilities(): CameraCapabilities {
        val camera = camera ?: return CameraCapabilities()

        return CameraCapabilities(
            hasFlash = camera.cameraInfo.hasFlashUnit(),
            hasZoom = camera.cameraInfo.zoomState.value?.maxZoomRatio ?: 1f > 1f,
            supportedResolutions = listOf(
                Size(640, 480),
                Size(1280, 720),
                Size(1920, 1080)
            ),
            maxZoomRatio = camera.cameraInfo.zoomState.value?.maxZoomRatio ?: 1f,
            minZoomRatio = camera.cameraInfo.zoomState.value?.minZoomRatio ?: 1f
        )
    }

    /**
     * Set zoom level
     */
    fun setZoom(zoomRatio: Float): Result<Unit> {
        return try {
            val camera = camera ?: return Result.failure(Exception("Camera not available"))
            val zoomState = camera.cameraInfo.zoomState.value

            if (zoomState != null && zoomRatio in zoomState.minZoomRatio..zoomState.maxZoomRatio) {
                camera.cameraControl.setZoomRatio(zoomRatio)
                Result.success(Unit)
            } else {
                Result.failure(Exception("Invalid zoom ratio"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Enable/disable flash
     */
    fun setFlashEnabled(enabled: Boolean): Result<Unit> {
        return try {
            val camera = camera ?: return Result.failure(Exception("Camera not available"))

            if (camera.cameraInfo.hasFlashUnit()) {
                camera.cameraControl.enableTorch(enabled)
                Result.success(Unit)
            } else {
                Result.failure(Exception("Flash not available"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Clean up resources
     */
    fun cleanup() {
        cameraProvider?.unbindAll()
        cameraProvider = null
        camera = null
        imageAnalyzer = null
        _cameraState.value = CameraState.IDLE
    }
}

/**
 * Camera states
 */
enum class CameraState {
    IDLE,
    INITIALIZING,
    INITIALIZED,
    ACTIVE,
    ERROR
}

/**
 * Camera capabilities
 */
data class CameraCapabilities(
    val hasFlash: Boolean = false,
    val hasZoom: Boolean = false,
    val supportedResolutions: List<Size> = emptyList(),
    val maxZoomRatio: Float = 1f,
    val minZoomRatio: Float = 1f
)