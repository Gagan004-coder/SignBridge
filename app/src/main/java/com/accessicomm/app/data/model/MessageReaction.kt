package com.accessicomm.app.data.model

/**
 * Message reaction data model
 */
data class MessageReaction(
    val userId: String,
    val emoji: String,
    val timestamp: Long
)
