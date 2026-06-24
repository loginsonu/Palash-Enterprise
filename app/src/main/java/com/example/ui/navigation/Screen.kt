package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object LoginRoute

@Serializable
data class AdminDashboardRoute(
    val username: String,
    val fullName: String,
    val email: String
)

@Serializable
data class PlaceholderDashboardRoute(
    val roleDisplayName: String,
    val username: String,
    val fullName: String
)
