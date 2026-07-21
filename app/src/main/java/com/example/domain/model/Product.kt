package com.example.domain.model

data class Product(
    val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val stock: Int,
    val supplierName: String,
    val isApproved: Boolean = false,
    val isRejected: Boolean = false,
    val negotiationStatus: String? = null // "Pending", "Approved", "Rejected" or null
)

