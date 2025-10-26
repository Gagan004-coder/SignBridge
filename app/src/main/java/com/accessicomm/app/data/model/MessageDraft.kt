package com.accessicomm.app.data.model

/**
 * Message draft data model
 */
data class MessageDraft(
    val id: String,
    val conversationId: String,
    val content: String,
    val type: MessageType,
    val attachments: List<String>,
    val createdAt: Long,
    val updatedAt: Long
)
