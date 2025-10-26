package com.accessicomm.app.service

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Haptic Feedback Service
 * 
 * Provides customizable haptic feedback patterns for accessibility
 * Supports different intensity levels and patterns
 */
@Singleton
class HapticFeedbackService @Inject constructor(
    private val context: Context
) {
    private val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }
    
    private var isEnabled = true
    private var intensity = HapticIntensity.MEDIUM
    
    /**
     * Enable/disable haptic feedback
     */
    fun setEnabled(enabled: Boolean) {
        isEnabled = enabled
    }
    
    /**
     * Set haptic intensity
     */
    fun setIntensity(intensity: HapticIntensity) {
        this.intensity = intensity
    }
    
    /**
     * Trigger message haptic pattern
     */
    fun message() {
        if (!isEnabled) return
        triggerPattern(HapticPattern.MESSAGE)
    }
    
    /**
     * Trigger call haptic pattern
     */
    fun call() {
        if (!isEnabled) return
        triggerPattern(HapticPattern.CALL)
    }
    
    /**
     * Trigger alert haptic pattern
     */
    fun alert() {
        if (!isEnabled) return
        triggerPattern(HapticPattern.ALERT)
    }
    
    /**
     * Trigger emergency haptic pattern
     */
    fun emergency() {
        if (!isEnabled) return
        triggerPattern(HapticPattern.EMERGENCY)
    }
    
    /**
     * Trigger success haptic pattern
     */
    fun success() {
        if (!isEnabled) return
        triggerPattern(HapticPattern.SUCCESS)
    }
    
    /**
     * Trigger error haptic pattern
     */
    fun error() {
        if (!isEnabled) return
        triggerPattern(HapticPattern.ERROR)
    }
    
    /**
     * Trigger button press haptic
     */
    fun buttonPress() {
        if (!isEnabled) return
        triggerPattern(HapticPattern.BUTTON_PRESS)
    }
    
    /**
     * Trigger navigation haptic
     */
    fun navigation() {
        if (!isEnabled) return
        triggerPattern(HapticPattern.NAVIGATION)
    }
    
    /**
     * Trigger sign language detection haptic
     */
    fun signDetected() {
        if (!isEnabled) return
        triggerPattern(HapticPattern.SIGN_DETECTED)
    }
    
    /**
     * Trigger object detection haptic
     */
    fun objectDetected() {
        if (!isEnabled) return
        triggerPattern(HapticPattern.OBJECT_DETECTED)
    }
    
    /**
     * Trigger text detected haptic
     */
    fun textDetected() {
        if (!isEnabled) return
        triggerPattern(HapticPattern.TEXT_DETECTED)
    }
    
    /**
     * Trigger face recognized haptic
     */
    fun faceRecognized() {
        if (!isEnabled) return
        triggerPattern(HapticPattern.FACE_RECOGNIZED)
    }
    
    /**
     * Trigger custom haptic pattern
     */
    fun customPattern(pattern: LongArray) {
        if (!isEnabled) return
        triggerCustomPattern(pattern)
    }
    
    /**
     * Stop all haptic feedback
     */
    fun stop() {
        vibrator.cancel()
    }
    
    /**
     * Trigger haptic pattern
     */
    private fun triggerPattern(pattern: HapticPattern) {
        val adjustedPattern = adjustPatternForIntensity(pattern)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val vibrationEffect = VibrationEffect.createWaveform(adjustedPattern, -1)
            vibrator.vibrate(vibrationEffect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(adjustedPattern, -1)
        }
    }
    
    /**
     * Trigger custom haptic pattern
     */
    private fun triggerCustomPattern(pattern: LongArray) {
        val adjustedPattern = adjustPatternForIntensity(pattern)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val vibrationEffect = VibrationEffect.createWaveform(adjustedPattern, -1)
            vibrator.vibrate(vibrationEffect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(adjustedPattern, -1)
        }
    }
    
    /**
     * Adjust pattern for intensity
     */
    private fun adjustPatternForIntensity(pattern: LongArray): LongArray {
        return when (intensity) {
            HapticIntensity.LOW -> pattern.map { (it * 0.5).toLong() }.toLongArray()
            HapticIntensity.MEDIUM -> pattern
            HapticIntensity.HIGH -> pattern.map { (it * 1.5).toLong() }.toLongArray()
        }
    }
    
    /**
     * Check if haptic feedback is supported
     */
    fun isSupported(): Boolean {
        return vibrator.hasVibrator()
    }
}

/**
 * Haptic intensity levels
 */
enum class HapticIntensity(val displayName: String, val multiplier: Float) {
    LOW("Low", 0.5f),
    MEDIUM("Medium", 1.0f),
    HIGH("High", 1.5f)
}

/**
 * Predefined haptic patterns
 */
enum class HapticPattern(val pattern: LongArray) {
    MESSAGE(longArrayOf(0, 100, 50, 100)),
    CALL(longArrayOf(0, 200, 100, 200, 100, 200)),
    ALERT(longArrayOf(0, 300, 100, 300)),
    EMERGENCY(longArrayOf(0, 500, 200, 500, 200, 500)),
    SUCCESS(longArrayOf(0, 100, 50, 100, 50, 100)),
    ERROR(longArrayOf(0, 200, 100, 200, 100, 200, 100, 200)),
    BUTTON_PRESS(longArrayOf(0, 50)),
    NAVIGATION(longArrayOf(0, 75, 25, 75)),
    SIGN_DETECTED(longArrayOf(0, 150, 50, 150)),
    OBJECT_DETECTED(longArrayOf(0, 100, 50, 100, 50, 100)),
    TEXT_DETECTED(longArrayOf(0, 75, 25, 75, 25, 75)),
    FACE_RECOGNIZED(longArrayOf(0, 200, 100, 200))
}
