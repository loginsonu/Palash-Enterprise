package com.example.domain.repository

import com.example.domain.model.User
import com.example.domain.model.UserRole

interface AuthRepository {
    suspend fun login(
        userRole: UserRole,
        username: String,
        password: String
    ): Result<User>

    suspend fun getDemoCredentials(role: UserRole): Pair<String, String>
}
