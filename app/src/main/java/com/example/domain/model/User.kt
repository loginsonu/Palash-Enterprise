package com.example.domain.model

import java.io.Serializable

enum class UserRole(val displayName: String) {
    SUPPLIER("Supplier / Vendor");

    companion object {
        fun fromDisplayName(name: String): UserRole? {
            return entries.find { it.displayName.equals(name, ignoreCase = true) }
        }
    }
}

data class User(
    val username: String,
    val phoneNumber: String,
    val gstNumber: String,
    val bankName:String,
    val bankAccount:String,
    val bankIfsc:String,
    val role: UserRole,
    val fullName: String,
    val email: String,
    val address: String = "",
    val status: String = "Active",
    val id: Int? = null,
    val branch: String = "Main Branch"
) : Serializable

