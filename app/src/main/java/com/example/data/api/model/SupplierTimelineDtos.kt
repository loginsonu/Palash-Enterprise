package com.example.data.api.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SupplierTimelineResponseDto(
    @Json(name = "supplierProducts") val supplierProducts: List<SupplierTimelineProductDto>?
)

@JsonClass(generateAdapter = true)
data class SupplierTimelineProductDto(
    @Json(name = "productId") val productId: Int?,
    @Json(name = "productName") val productName: String?,
    @Json(name = "categoryName") val categoryName: String?,
    @Json(name = "status") val status: String?,
    @Json(name = "lastStatus") val lastStatus: String?,
    @Json(name = "mrp") val mrp: Double?,
    @Json(name = "rejectRemarks") val rejectRemarks: String?,
    @Json(name = "timeline") val timeline: List<TimelineItemDto>?
)

@JsonClass(generateAdapter = true)
data class TimelineItemDto(
    @Json(name = "title") val title: String?,
    @Json(name = "status") val status: String?,
    @Json(name = "description") val description: String?,
    @Json(name = "date") val date: String?
)
