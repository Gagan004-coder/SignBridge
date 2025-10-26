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
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Date
import javax.inject.Inject

/**
 * Implementation of UserRepository
 */
class UserRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val gson: Gson
) : UserRepository {
    
    override fun getUserById(userId: String): Flow<User?> {
        return userDao.getUserById(userId).map { it?.toUser() }
    }
    
    override suspend fun getUserByEmail(email: String): User? {
        return userDao.getUserByEmail(email)?.toUser()
    }
    
    override fun getAllUsers(): Flow<List<User>> {
        return userDao.getAllUsers().map { entities ->
            entities.map { it.toUser() }
        }
    }
    
    override suspend fun insertUser(user: User) {
        userDao.insertUser(user.toEntity())
    }
    
    override suspend fun updateUser(user: User) {
        userDao.updateUser(user.toEntity())
    }
    
    override suspend fun deleteUser(user: User) {
        userDao.deleteUser(user.toEntity())
    }
    
    override suspend fun deleteUserById(userId: String) {
        userDao.deleteUserById(userId)
    }
    
    private fun UserEntity.toUser(): User {
        return User(
            id = id,
            email = email,
            phone = phone,
            name = name,
            avatar = avatar,
            accessibilityProfile = AccessibilityProfile(
                primaryMode = AccessibilityMode.valueOf(primaryAccessibilityMode),
                secondaryModes = gson.fromJson<List<String>>(secondaryAccessibilityModes, object : TypeToken<List<String>>() {}.type)
                    .map { SecondaryAccessibilityMode.valueOf(it) },
                preferredLanguage = preferredLanguage,
                ttsVoice = ttsVoice,
                hapticIntensity = HapticIntensity.valueOf(hapticIntensity),
                fontSize = FontSize.valueOf(fontSize),
                highContrast = highContrast,
                screenReaderEnabled = screenReaderEnabled,
                voiceCommandsEnabled = voiceCommandsEnabled,
                reduceMotion = reduceMotion
            ),
            emergencyContacts = gson.fromJson<List<EmergencyContact>>(emergencyContacts, object : TypeToken<List<EmergencyContact>>() {}.type),
            medicalInfo = medicalInfo?.let { gson.fromJson(it, MedicalInfo::class.java) },
            createdAt = Date(createdAt),
            updatedAt = Date(updatedAt),
            isOnline = isOnline,
            lastSeen = lastSeen?.let { Date(it) }
        )
    }
    
    private fun User.toEntity(): UserEntity {
        return UserEntity(
            id = id,
            email = email,
            phone = phone,
            name = name,
            avatar = avatar,
            primaryAccessibilityMode = accessibilityProfile.primaryMode.name,
            secondaryAccessibilityModes = gson.toJson(accessibilityProfile.secondaryModes.map { it.name }),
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
}
