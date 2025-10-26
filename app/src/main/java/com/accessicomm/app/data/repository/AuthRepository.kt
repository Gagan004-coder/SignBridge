package com.accessicomm.app.data.repository

import com.accessicomm.app.data.model.User
import kotlinx.coroutines.flow.Flow

/**
 * Authentication repository interface
 */
interface AuthRepository {
    suspend fun login(email: String, password: String): Result<User>
    suspend fun register(user: User, password: String): Result<User>
    suspend fun logout(): Result<Unit>
    suspend fun forgotPassword(email: String): Result<Unit>
    suspend fun verifyEmail(email: String, code: String): Result<Unit>
    suspend fun resendVerificationEmail(email: String): Result<Unit>
    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit>
    suspend fun deleteAccount(): Result<Unit>
    
    fun getCurrentUser(): Flow<User?>
    fun isLoggedIn(): Flow<Boolean>
    
    // Biometric authentication
    suspend fun enableBiometricAuth(): Result<Unit>
    suspend fun disableBiometricAuth(): Result<Unit>
    suspend fun authenticateWithBiometric(): Result<User>
    
    // Social authentication
    suspend fun loginWithGoogle(idToken: String): Result<User>
    suspend fun loginWithApple(idToken: String): Result<User>
}
