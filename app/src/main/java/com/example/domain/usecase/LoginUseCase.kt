package com.example.domain.usecase

import com.example.domain.model.User
import com.example.domain.model.UserRole
import com.example.domain.repository.AuthRepository

class LoginUseCase(private val authRepository: AuthRepository) {

    suspend operator fun invoke(
        userRole: UserRole,
        username: String,
        password: String
    ): Result<User> {
        val trimmedUser = username.trim()
        if (trimmedUser.isEmpty()) {
            return Result.failure(Exception("Username cannot be empty"))
        }
        if (password.isEmpty()) {
            return Result.failure(Exception("Password cannot be empty"))
        }
        if (password.length < 4) {
            return Result.failure(Exception("Password must be at least 4 characters long"))
        }

        return authRepository.login(userRole, trimmedUser, password)
    }

    suspend fun getDemoCredentials(role: UserRole): Pair<String, String> {
        return authRepository.getDemoCredentials(role)
    }
}
