package com.example.data.api.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UpdateStockRequestDto(
    @Json(name = "supplierId") val supplierId: Int,
    @Json(name = "productId") val productId: Int,
    @Json(name = "packSize") val packSize: Int,
    @Json(name = "stockAvailable") val stockAvailable: Int,
    @Json(name = "stockUpdateBy") val stockUpdateBy: String
)

@JsonClass(generateAdapter = true)
data class UpdateStockResponseDto(
    @Json(name = "success") val success: Boolean?,
    @Json(name = "message") val message: String?
)
