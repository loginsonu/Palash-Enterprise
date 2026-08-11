package com.example.data.api.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SupplierDto(
    @Json(name = "id") val id: Int?,
    @Json(name = "name") val name: String?,
    @Json(name = "mobileNumber") val mobileNumber: String?,
    @Json(name = "email") val email: String?,
    @Json(name = "address") val address: String?,
    @Json(name = "status") val status: String?,
    @Json(name = "bankName") val bankName: String?,
    @Json(name = "accountNo") val accountNo: String?,
    @Json(name = "ifscCode") val ifscCode: String?
)
