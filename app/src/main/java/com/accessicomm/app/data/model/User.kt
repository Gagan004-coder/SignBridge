package com.accessicomm.app.data.model

import java.util.Date

/**
 * User data model representing an AccessiComm user
 */
data class User(
    val id: String,
    val email: String,
    val phone: String? = null,
    val name: String,
    val avatar: String? = null,
    val accessibilityProfile: AccessibilityProfile,
    val emergencyContacts: List<EmergencyContact> = emptyList(),
    val medicalInfo: MedicalInfo? = null,
    val createdAt: Date,
    val updatedAt: Date,
    val isOnline: Boolean = false,
    val lastSeen: Date? = null
)

/**
 * User's accessibility profile configuration
 */
data class AccessibilityProfile(
    val primaryMode: AccessibilityMode,
    val secondaryModes: List<SecondaryAccessibilityMode> = emptyList(),
    val preferredLanguage: String = "en",
    val ttsVoice: String? = null,
    val hapticIntensity: HapticIntensity = HapticIntensity.MEDIUM,
    val fontSize: FontSize = FontSize.MEDIUM,
    val highContrast: Boolean = false,
    val screenReaderEnabled: Boolean = false,
    val voiceCommandsEnabled: Boolean = false,
    val reduceMotion: Boolean = false
)


/**
 * Haptic feedback intensity levels
 */
enum class HapticIntensity(val displayName: String, val multiplier: Float) {
    LOW("Low", 0.5f),
    MEDIUM("Medium", 1.0f),
    HIGH("High", 1.5f)
}

/**
 * Font size options for accessibility
 */
enum class FontSize(val displayName: String, val scale: Float) {
    SMALL("Small", 0.85f),
    MEDIUM("Medium", 1.0f),
    LARGE("Large", 1.3f),
    EXTRA_LARGE("Extra Large", 1.6f)
}
