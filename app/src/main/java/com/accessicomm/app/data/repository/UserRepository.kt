package com.accessicomm.app.data.repository

import com.accessicomm.app.data.model.User
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for user operations
 */
interface UserRepository {
    fun getUserById(userId: String): Flow<User?>
    suspend fun getUserByEmail(email: String): User?
    fun getAllUsers(): Flow<List<User>>
    suspend fun insertUser(user: User)
    suspend fun updateUser(user: User)
    suspend fun deleteUser(user: User)
    suspend fun deleteUserById(userId: String)
}
