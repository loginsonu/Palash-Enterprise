package com.example.data.api.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LoginResponse(
    @Json(name = "success") val success: Boolean,
    @Json(name = "message") val message: String?,
    @Json(name = "supplier") val supplier: SupplierDto?
)


data class FcmTokenRegisterResponse(
     val success: Boolean,
    val message: String?
)
