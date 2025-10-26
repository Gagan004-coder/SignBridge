package com.accessicomm.app.data.model

import java.util.Date

/**
 * Conversation data model
 */
data class Conversation(
    val id: String,
    val participants: List<String>,
    val isGroup: Boolean,
    val name: String?,
    val lastMessage: Message?,
    val lastMessageTime: Date?,
    val unreadCount: Int,
    val isArchived: Boolean,
    val createdAt: Date,
    val updatedAt: Date
)
