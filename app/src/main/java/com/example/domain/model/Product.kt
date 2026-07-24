package com.example.domain.model

data class Product(
    val id: String,
    val name: String,
    val groupName: String = "Agri Inputs",
    val category: String,
    val subCategory: String = "General",
    val unit: String = "Kg",
    val packageSize: String = "1 Kg",
    val price: Double,
    val stock: Int,
    val supplierName: String,
    val imageUrl: String? = null,
    val isApproved: Boolean = false,
    val isRejected: Boolean = false,
    val negotiationStatus: String? = null // "Pending", "Approved", "Rejected" or null
)

