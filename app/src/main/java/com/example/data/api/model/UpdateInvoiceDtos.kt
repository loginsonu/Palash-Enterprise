package com.example.data.api.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UpdateInvoiceRequestDto(
    @Json(name = "orderNo") val orderNo: String,
    @Json(name = "invoiceNO") val invoiceNO: String
)

@JsonClass(generateAdapter = true)
data class UpdateInvoiceResponseDto(
    @Json(name = "success") val success: Boolean?,
    @Json(name = "message") val message: String?
)
