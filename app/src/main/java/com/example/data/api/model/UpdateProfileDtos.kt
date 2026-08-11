package com.example.data.api.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UpdateProfileRequestDto(
    @Json(name = "mobile") val mobile: String,
    @Json(name = "email") val email: String,
    @Json(name = "address") val address: String,
    @Json(name = "bankName") val bankName: String,
    @Json(name = "accountNo") val accountNo: String,
    @Json(name = "ifscCode") val ifscCode: String
)

@JsonClass(generateAdapter = true)
data class UpdateProfileResponseDto(
    @Json(name = "success") val success: Boolean?,
    @Json(name = "message") val message: String?
)
