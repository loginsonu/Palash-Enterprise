package com.example.domain.usecase

import com.example.data.api.model.FcmTokenRegisterResponse
import com.example.domain.model.User
import com.example.domain.model.UserRole
import com.example.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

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

        return authRepository.login(userRole, trimmedUser, password)
    }

    suspend fun getDemoCredentials(role: UserRole): Pair<String, String> {
        return authRepository.getDemoCredentials(role)
    }

    fun getCurrentUser(): Flow<User?> {
        return authRepository.getCurrentUser()
    }

    suspend fun registerFCMToken(
        token:String,
        userId: Int
    ): Result<FcmTokenRegisterResponse>{
        return authRepository.registerFCMToken(token,userId)
    }
}
