package com.example.data.api.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UpdateSupplierOrderRequestDto(
    @Json(name = "flag") val flag: String,
    @Json(name = "status") val status: String,
    @Json(name = "supplierId") val supplierId: Int,
    @Json(name = "orderNo") val orderNo: String,
    @Json(name = "invoiceNO") val invoiceNO: String = ""
)

@JsonClass(generateAdapter = true)
data class UpdateSupplierOrderResponseDto(
    @Json(name = "success") val success: Boolean?,
    @Json(name = "message") val message: String?
)
