package com.accessicomm.app.data.repository

import com.accessicomm.app.data.local.dao.UserDao
import com.accessicomm.app.data.local.entity.UserEntity
import com.accessicomm.app.data.model.User
import com.accessicomm.app.data.model.AccessibilityProfile
import com.accessicomm.app.data.model.AccessibilityMode
import com.accessicomm.app.data.model.SecondaryAccessibilityMode
import com.accessicomm.app.data.model.HapticIntensity
import com.accessicomm.app.data.model.FontSize
import com.accessicomm.app.data.model.EmergencyContact
import com.accessicomm.app.data.model.MedicalInfo
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Date
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of AuthRepository
 *
 * This is a mock implementation for demonstration purposes.
 * In a real app, this would integrate with Firebase Auth or another authentication service.
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val gson: Gson
) : AuthRepository {

    private var currentUserId: String? = null

    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            // Mock authentication - in real app, this would call Firebase Auth
            val user = userDao.getUserByEmail(email)
            if (user != null) {
                currentUserId = user.id
                Result.success(user.toUser(gson))
            } else {
                Result.failure(Exception("User not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(user: User, password: String): Result<User> {
        return try {
            // Mock registration - in real app, this would call Firebase Auth
            val newUser = user.copy(
                id = UUID.randomUUID().toString(),
                createdAt = Date(),
                updatedAt = Date()
            )
            userDao.insertUser(newUser.toEntity(gson))
            currentUserId = newUser.id
            Result.success(newUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            currentUserId = null
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun forgotPassword(email: String): Result<Unit> {
        return try {
            // Mock password reset - in real app, this would call Firebase Auth
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun verifyEmail(email: String, code: String): Result<Unit> {
        return try {
            // Mock email verification - in real app, this would call Firebase Auth
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun resendVerificationEmail(email: String): Result<Unit> {
        return try {
            // Mock resend verification - in real app, this would call Firebase Auth
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> {
        return try {
            // Mock password change - in real app, this would call Firebase Auth
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteAccount(): Result<Unit> {
        return try {
            currentUserId?.let { userId ->
                userDao.deleteUserById(userId)
            }
            currentUserId = null
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getCurrentUser(): Flow<User?> {
        return currentUserId?.let { userId ->
            userDao.getUserById(userId).map { it?.toUser(gson) }
        } ?: kotlinx.coroutines.flow.flowOf(null)
    }

    override fun isLoggedIn(): Flow<Boolean> {
        return kotlinx.coroutines.flow.flowOf(currentUserId != null)
    }

    override suspend fun enableBiometricAuth(): Result<Unit> {
        return try {
            // Mock biometric enable - in real app, this would integrate with Android Biometric API
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun disableBiometricAuth(): Result<Unit> {
        return try {
            // Mock biometric disable - in real app, this would integrate with Android Biometric API
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun authenticateWithBiometric(): Result<User> {
        return try {
            // Mock biometric authentication - in real app, this would integrate with Android Biometric API
            currentUserId?.let { userId ->
                val user = userDao.getUserByEmail("") // This would be retrieved differently
                if (user != null) {
                    Result.success(user.toUser(gson))
                } else {
                    Result.failure(Exception("User not found"))
                }
            } ?: Result.failure(Exception("No current user"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun loginWithGoogle(idToken: String): Result<User> {
        return try {
            // Mock Google login - in real app, this would call Firebase Auth with Google
            val mockUser = User(
                id = UUID.randomUUID().toString(),
                email = "user@gmail.com",
                name = "Google User",
                accessibilityProfile = AccessibilityProfile(
                    primaryMode = AccessibilityMode.NONE,
                    preferredLanguage = "en",
                    hapticIntensity = HapticIntensity.MEDIUM,
                    fontSize = FontSize.MEDIUM
                ),
                createdAt = Date(),
                updatedAt = Date()
            )
            userDao.insertUser(mockUser.toEntity(gson))
            currentUserId = mockUser.id
            Result.success(mockUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun loginWithApple(idToken: String): Result<User> {
        return try {
            // Mock Apple login - in real app, this would call Firebase Auth with Apple
            val mockUser = User(
                id = UUID.randomUUID().toString(),
                email = "user@icloud.com",
                name = "Apple User",
                accessibilityProfile = AccessibilityProfile(
                    primaryMode = AccessibilityMode.NONE,
                    preferredLanguage = "en",
                    hapticIntensity = HapticIntensity.MEDIUM,
                    fontSize = FontSize.MEDIUM
                ),
                createdAt = Date(),
                updatedAt = Date()
            )
            userDao.insertUser(mockUser.toEntity(gson))
            currentUserId = mockUser.id
            Result.success(mockUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

/**
 * Extension function to convert UserEntity to User
 */
private fun UserEntity.toUser(gson: Gson): User {
    return User(
        id = id,
        email = email,
        phone = phone,
        name = name,
        avatar = avatar,
        accessibilityProfile = AccessibilityProfile(
            primaryMode = AccessibilityMode.valueOf(primaryAccessibilityMode),
            secondaryModes = try {
                gson.fromJson(secondaryAccessibilityModes, Array<SecondaryAccessibilityMode>::class.java).toList()
            } catch (e: Exception) {
                emptyList()
            },
            preferredLanguage = preferredLanguage,
            ttsVoice = ttsVoice,
            hapticIntensity = HapticIntensity.valueOf(hapticIntensity),
            fontSize = FontSize.valueOf(fontSize),
            highContrast = highContrast,
            screenReaderEnabled = screenReaderEnabled,
            voiceCommandsEnabled = voiceCommandsEnabled,
            reduceMotion = reduceMotion
        ),
        emergencyContacts = try {
            gson.fromJson(emergencyContacts, Array<EmergencyContact>::class.java).toList()
        } catch (e: Exception) {
            emptyList()
        },
        medicalInfo = medicalInfo?.let {
            try {
                gson.fromJson(it, MedicalInfo::class.java)
            } catch (e: Exception) {
                null
            }
        },
        createdAt = Date(createdAt),
        updatedAt = Date(updatedAt),
        isOnline = isOnline,
        lastSeen = lastSeen?.let { Date(it) }
    )
}

/**
 * Extension function to convert User to UserEntity
 */
private fun User.toEntity(gson: Gson): UserEntity {
    return UserEntity(
        id = id,
        email = email,
        phone = phone,
        name = name,
        avatar = avatar,
        primaryAccessibilityMode = accessibilityProfile.primaryMode.name,
        secondaryAccessibilityModes = gson.toJson(accessibilityProfile.secondaryModes),
        preferredLanguage = accessibilityProfile.preferredLanguage,
        ttsVoice = accessibilityProfile.ttsVoice,
        hapticIntensity = accessibilityProfile.hapticIntensity.name,
        fontSize = accessibilityProfile.fontSize.name,
        highContrast = accessibilityProfile.highContrast,
        screenReaderEnabled = accessibilityProfile.screenReaderEnabled,
        voiceCommandsEnabled = accessibilityProfile.voiceCommandsEnabled,
        reduceMotion = accessibilityProfile.reduceMotion,
        emergencyContacts = gson.toJson(emergencyContacts),
        medicalInfo = medicalInfo?.let { gson.toJson(it) },
        createdAt = createdAt.time,
        updatedAt = updatedAt.time,
        isOnline = isOnline,
        lastSeen = lastSeen?.time
    )
}