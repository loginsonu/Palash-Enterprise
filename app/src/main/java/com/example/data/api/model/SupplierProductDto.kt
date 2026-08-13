package com.example.data.api.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SupplierProductDto(
    @Json(name = "productId") val productId: Int?,
    @Json(name = "supplierName") val supplierName: String?,
    @Json(name = "productName") val productName: String?,
    @Json(name = "categoryGroupID") val categoryGroupID: Int?,
    @Json(name = "categoryGroupName") val categoryGroupName: String?,
    @Json(name = "categoryID") val categoryID: Int?,
    @Json(name = "categoryName") val categoryName: String?,
    @Json(name = "subCategoryID") val subCategoryID: Int?,
    @Json(name = "subCategoryName") val subCategoryName: String?,
    @Json(name = "packageID") val packageID: Int?,
    @Json(name = "sizeValue") val sizeValue: String?,
    @Json(name = "unitName") val unitName: String?,
    @Json(name = "imagePath") val imagePath: String?,
    @Json(name = "verifiedImagePath") val verifiedImagePath: String?,
    @Json(name = "rejectRemarks") val rejectRemarks: String?,
    @Json(name = "status") val status: String?,
    @Json(name = "negotiationStatus") val negotiationStatus: String?,
    @Json(name = "lastStatus") val lastStatus: String?,
    @Json(name = "mrp") val mrp: Double?,
    @Json(name = "stockAvailable") val stockAvailable: Int? = 0
)
