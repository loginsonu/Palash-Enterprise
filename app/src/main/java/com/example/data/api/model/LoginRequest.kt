package com.example.data.api.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LoginRequest(
    @Json(name = "mobileNumber") val mobileNumber: String,
    @Json(name = "password") val password: String
)
