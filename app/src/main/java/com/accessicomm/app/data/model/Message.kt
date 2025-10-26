package com.accessicomm.app.data.model

import java.util.Date


/**
 * Message data model with multi-modal support
 */
data class Message(
    val id: String,
    val conversationId: String,
    val senderId: String,
    val recipientId: String?,
    val type: MessageType,
    val content: MessageContent,
    val timestamp: Long,
    val read: Boolean,
    val delivered: Boolean,
    val edited: Boolean,
    val editedAt: Long?,
    val replyTo: String?, // Message ID being replied to
    val reactions: List<MessageReaction>
)

/**
 * Message types supported
 */
enum class MessageType {
    TEXT,
    VOICE,
    SIGN_VIDEO,
    IMAGE,
    VIDEO,
    AUDIO,
    FILE,
    LOCATION,
    CONTACT,
    SYSTEM
}

/**
 * Message content with multi-modal data
 */
data class MessageContent(
    val text: String?,
    val mediaUrl: String?,
    val mediaThumbnail: String?,
    val transcription: String?,
    val translation: String?,
    val signLanguageVideo: String?,
    val audioDuration: Long?, // in milliseconds
    val fileSize: Long?, // in bytes
    val fileName: String?,
    val mimeType: String?,
    val location: LocationData?,
    val contact: ContactData?
)

/**
 * Location data for location messages
 */
data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val address: String?,
    val accuracy: Float?
)

/**
 * Contact data for contact messages
 */
data class ContactData(
    val name: String,
    val phone: String?,
    val email: String?,
    val avatar: String?
)


/**
 * Quick phrase categories
 */
enum class QuickPhraseCategory {
    GREETINGS,
    QUESTIONS,
    EMERGENCY,
    SHOPPING,
    DIRECTIONS,
    MEDICAL,
    CUSTOM
}

/**
 * Voice message data
 */
data class VoiceMessage(
    val id: String,
    val audioUrl: String,
    val duration: Long,
    val transcription: String?,
    val waveform: List<Float>?,
    val createdAt: Long
)

/**
 * Sign language video data
 */
data class SignLanguageVideo(
    val id: String,
    val videoUrl: String,
    val thumbnailUrl: String,
    val duration: Long,
    val transcription: String?,
    val translation: String?,
    val createdAt: Long
)
