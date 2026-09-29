package com.example.domain.repository

import com.example.data.api.model.FcmTokenRegisterResponse
import com.example.domain.model.User
import com.example.domain.model.UserRole
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(
        userRole: UserRole,
        username: String,
        password: String
    ): Result<User>

    suspend fun registerFCMToken(
        token: String,
        userId: Int,
        deviceName: String = "Android"
    ): Result<FcmTokenRegisterResponse>

    fun getCurrentUser(): Flow<User?>
    suspend fun getDemoCredentials(role: UserRole): Pair<String, String>
}
