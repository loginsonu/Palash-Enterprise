package com.example.data.api.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SupplierOrderPaymentDto(
    @Json(name = "orderNo") val orderNo: String?,
    @Json(name = "amount") val amount: Double?,
    @Json(name = "status") val status: String?,
    @Json(name = "invoiceNumber") val invoiceNumber: String?,
    @Json(name = "invoiceUrl") val invoiceUrl: String? = null,
    @Json(name = "paymentDate") val paymentDate: String?,
    @Json(name = "paymentstatus") val paymentstatus: String? = null,
    @Json(name = "orderItems") val orderItems: List<SupplierOrderItemDto>?,
    @Json(name = "challans") val challans: List<SupplierChallanDto>?
)

@JsonClass(generateAdapter = true)
data class SupplierOrderItemDto(
    @Json(name = "productname") val productname: String?,
    @Json(name = "orderquantity") val orderquantity: Int?,
    @Json(name = "unit") val unit: String?,
    @Json(name = "pricePerUnit") val pricePerUnit: Double?,
    @Json(name = "receivedQty") val receivedQty: Int? = null,
    @Json(name = "orderItemstatus") val orderItemstatus: String? = null
)

@JsonClass(generateAdapter = true)
data class SupplierChallanDto(
    @Json(name = "challanNo") val challanNo: String?,
    @Json(name = "fileName") val fileName: String?,
    @Json(name = "url") val url: String?,
    @Json(name = "date") val date: String?,
    @Json(name = "amount") val amount: Double?
)
