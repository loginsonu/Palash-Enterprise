package com.example.data.repository

import com.example.domain.model.User
import com.example.domain.model.UserRole
import com.example.domain.repository.AuthRepository
import kotlinx.coroutines.delay

class AuthRepositoryImpl : AuthRepository {

    // Simple delay to simulate a network call, preparing the architecture for the API transition.
    override suspend fun login(
        userRole: UserRole,
        username: String,
        password: String
    ): Result<User> {
        delay(800) // simulated network delay

        val roleCredentials = getDemoCredentials(userRole)
        val expectedUser = roleCredentials.first
        val expectedPass = roleCredentials.second

        if (username.trim() == expectedUser && password == expectedPass) {
            val fullName = "Rajesh Verma (Palash Agro)"
            val email = "supplier@palashagro.com"

            return Result.success(
                User(
                    username = username.trim(),
                    role = userRole,
                    fullName = fullName,
                    email = email
                )
            )
        }

        return Result.failure(Exception("Invalid username or password for ${userRole.displayName}"))
    }

    override suspend fun getDemoCredentials(role: UserRole): Pair<String, String> {
        return Pair("vendor", "vendor123")
    }
}
