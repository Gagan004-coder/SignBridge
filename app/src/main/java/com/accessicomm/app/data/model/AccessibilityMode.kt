package com.accessicomm.app.data.model

/**
 * Enum representing different accessibility modes supported by AccessiComm
 */
enum class AccessibilityMode(val displayName: String, val description: String) {
    DEAF("Deaf/Hard of Hearing", "Sign language translation, visual alerts, captions"),
    BLIND("Blind/Visually Impaired", "Object detection, OCR, scene description, haptic feedback"),
    SPEECH_IMPAIRED("Speech Impaired", "Text-to-speech, quick phrases, alternative communication"),
    NONE("None", "General accessibility features and communication tools")
}

/**
 * Enum representing secondary accessibility modes
 */
enum class SecondaryAccessibilityMode(val displayName: String) {
    DEAF("Deaf/Hard of Hearing"),
    BLIND("Blind/Visually Impaired"),
    SPEECH_IMPAIRED("Speech Impaired"),
    MOBILITY_IMPAIRED("Mobility Impaired"),
    COGNITIVE_IMPAIRED("Cognitive Impairment")
}
