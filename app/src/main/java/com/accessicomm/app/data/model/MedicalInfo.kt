package com.accessicomm.app.data.model

/**
 * Medical Information data model
 * 
 * Represents user's medical information for emergency situations
 */
data class MedicalInfo(
    val id: String,
    val userId: String,
    val bloodType: String? = null,
    val allergies: List<String> = emptyList(),
    val medications: List<String> = emptyList(),
    val conditions: List<String> = emptyList(),
    val emergencyNotes: String? = null,
    val doctorName: String? = null,
    val doctorPhone: String? = null,
    val insuranceInfo: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

