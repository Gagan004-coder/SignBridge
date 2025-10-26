package com.accessicomm.app.data.model

/**
 * Quick phrase data model
 */
data class QuickPhrase(
    val id: String,
    val text: String,
    val category: String,
    val isCustom: Boolean,
    val createdAt: Long
)
