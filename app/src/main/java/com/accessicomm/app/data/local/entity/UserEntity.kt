package com.accessicomm.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * User entity for Room database
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val email: String,
    val phone: String? = null,
    val name: String,
    val avatar: String? = null,
    val primaryAccessibilityMode: String,
    val secondaryAccessibilityModes: String, // JSON string
    val preferredLanguage: String = "en",
    val ttsVoice: String? = null,
    val hapticIntensity: String = "MEDIUM",
    val fontSize: String = "MEDIUM",
    val highContrast: Boolean = false,
    val screenReaderEnabled: Boolean = false,
    val voiceCommandsEnabled: Boolean = false,
    val reduceMotion: Boolean = false,
    val emergencyContacts: String, // JSON string
    val medicalInfo: String? = null, // JSON string
    val createdAt: Long,
    val updatedAt: Long,
    val isOnline: Boolean = false,
    val lastSeen: Long? = null
)
