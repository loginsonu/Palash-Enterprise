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
            val fullName = when (userRole) {
                UserRole.SUPER_ADMIN -> "Rajesh Palash (Director)"
                UserRole.ADMIN -> "Vikrant Sharma (General Manager)"
                UserRole.SUPPLY_MANAGER -> "Arun Patel (Logistics Head)"
                UserRole.SALES_MANAGER -> "Neha Roy (Regional Sales)"
                UserRole.STOCK_MANAGER -> "Sanjay Gupta (Stock Controller)"
                UserRole.CASHIER -> "Priya Nair (Cashier Main)"
            }
            val email = when (userRole) {
                UserRole.SUPER_ADMIN -> "rajesh@palashenterprise.com"
                UserRole.ADMIN -> "vikram@palashenterprise.com"
                UserRole.SUPPLY_MANAGER -> "arun.supply@palashenterprise.com"
                UserRole.SALES_MANAGER -> "neha.sales@palashenterprise.com"
                UserRole.STOCK_MANAGER -> "sanjay.stock@palashenterprise.com"
                UserRole.CASHIER -> "priya.cash@palashenterprise.com"
            }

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
        return when (role) {
            UserRole.SUPER_ADMIN -> Pair("superadmin", "admin123")
            UserRole.ADMIN -> Pair("admin", "admin123")
            UserRole.SUPPLY_MANAGER -> Pair("supply", "supply123")
            UserRole.SALES_MANAGER -> Pair("sales", "sales123")
            UserRole.STOCK_MANAGER -> Pair("stock", "stock123")
            UserRole.CASHIER -> Pair("cashier", "cashier123")
        }
    }
}
