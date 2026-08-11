package com.example.domain.model

data class Product(
    val id: String,
    val name: String,
    val groupName: String = "Agri Inputs",
    val category: String,
    val subCategory: String = "General",
    val unit: String = "Kg",
    val packageSize: String = "1 Kg",
    val price: Double? = null,
    val stock: Int = 0,
    val supplierName: String = "",
    val imageUrl: String? = null,
    val isApproved: Boolean = false,
    val isRejected: Boolean = false,
    val negotiationStatus: String? = null,
    val lastStatus: String? = null,
    val rejectRemarks: String? = null,
    val rawProductId: Int? = null,
    val rawPackageId: Int? = null,
    val rawSupplierId: Int? = null
)

