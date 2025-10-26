package com.accessicomm.app.data.model

/**
 * Emergency Contact data model
 * 
 * Represents an emergency contact with their information
 */
data class EmergencyContact(
    val id: String,
    val name: String,
    val phone: String,
    val email: String? = null,
    val relationship: String? = null,
    val isPrimary: Boolean = false,
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

