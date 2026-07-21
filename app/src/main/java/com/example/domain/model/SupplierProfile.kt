package com.example.domain.model

data class SupplierProfile(
    val companyName: String,
    val gstNumber: String,
    val contactPerson: String,
    val phone: String,
    val email: String,
    val address: String,
    val bankName: String,
    val bankAccount: String,
    val bankIfsc: String
)
