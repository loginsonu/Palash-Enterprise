package com.example.domain.model

import java.io.Serializable

enum class UserRole(val displayName: String) {
    SUPER_ADMIN("Super Admin"),
    ADMIN("Admin"),
    SUPPLY_MANAGER("Supply Manager"),
    SALES_MANAGER("Sales Manager"),
    STOCK_MANAGER("Stock Manager"),
    CASHIER("Cashier");

    companion object {
        fun fromDisplayName(name: String): UserRole? {
            return entries.find { it.displayName.equals(name, ignoreCase = true) }
        }
    }
}

data class User(
    val username: String,
    val role: UserRole,
    val fullName: String,
    val email: String,
    val branch: String = "Main Branch"
) : Serializable
