package com.example.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SupplierRegistration(
    val id: String,
    val name: String,
    val contactPerson: String,
    val phone: String,
    val email: String,
    val address: String,
    val isApproved: Boolean = false
)

data class ProductRegistration(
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

object RegistrationStore {
    private val _suppliers = MutableStateFlow<List<SupplierRegistration>>(
        listOf(
            SupplierRegistration(
                id = "SUP-101",
                name = "Vikas Organic Farms",
                contactPerson = "Vikas Patel",
                phone = "9876543210",
                email = "vikas@organicfarms.com",
                address = "Gujarat Grains Market, Road 4",
                isApproved = true
            ),
            SupplierRegistration(
                id = "SUP-102",
                name = "Golden Grain Mills",
                contactPerson = "Harpreet Singh",
                phone = "9822334455",
                email = "contact@goldengrains.in",
                address = "Industrial Area Phase II, Ludhiana",
                isApproved = false
            )
        )
    )
    val suppliers: StateFlow<List<SupplierRegistration>> = _suppliers.asStateFlow()

    private val _products = MutableStateFlow<List<ProductRegistration>>(
        listOf(
            ProductRegistration(
                id = "PROD-201",
                name = "Premium Wheat Flour (Chakki Atta)",
                category = "Groceries",
                price = 380.0,
                stock = 150,
                supplierName = "Palash Agro-Chemicals Pvt Ltd",
                isApproved = true,
                isRejected = false,
                negotiationStatus = null
            ),
            ProductRegistration(
                id = "PROD-202",
                name = "Organic Mustard Oil (Cold Pressed)",
                category = "Edible Oils",
                price = 195.0,
                stock = 80,
                supplierName = "Palash Agro-Chemicals Pvt Ltd",
                isApproved = false,
                isRejected = false,
                negotiationStatus = null
            ),
            ProductRegistration(
                id = "PROD-203",
                name = "Bio-NPK Liquid Fertilizer",
                category = "Fertilizers",
                price = 450.0,
                stock = 120,
                supplierName = "Palash Agro-Chemicals Pvt Ltd",
                isApproved = true,
                isRejected = false,
                negotiationStatus = null
            ),
            ProductRegistration(
                id = "PROD-204",
                name = "Neem-Shield Organic Pesticide",
                category = "Pesticides",
                price = 320.0,
                stock = 200,
                supplierName = "Palash Agro-Chemicals Pvt Ltd",
                isApproved = false,
                isRejected = false,
                negotiationStatus = null
            ),
            ProductRegistration(
                id = "PROD-205",
                name = "Synthetic Chemical Weedicide (Banned Grade)",
                category = "Weedicides",
                price = 850.0,
                stock = 0,
                supplierName = "Palash Agro-Chemicals Pvt Ltd",
                isApproved = false,
                isRejected = true,
                negotiationStatus = null
            ),
            ProductRegistration(
                id = "PROD-206",
                name = "Organic Compost Soil Manure",
                category = "Fertilizers",
                price = 120.0,
                stock = 500,
                supplierName = "Palash Agro-Chemicals Pvt Ltd",
                isApproved = true,
                isRejected = false,
                negotiationStatus = "Pending"
            ),
            ProductRegistration(
                id = "PROD-207",
                name = "Premium Basmati Rice (Export Grade)",
                category = "Groceries",
                price = 720.0,
                stock = 300,
                supplierName = "Palash Agro-Chemicals Pvt Ltd",
                isApproved = true,
                isRejected = false,
                negotiationStatus = "Approved"
            ),
            ProductRegistration(
                id = "PROD-208",
                name = "Chemical Insecticide (High-Toxicity Grade)",
                category = "Pesticides",
                price = 610.0,
                stock = 150,
                supplierName = "Palash Agro-Chemicals Pvt Ltd",
                isApproved = true,
                isRejected = false,
                negotiationStatus = "Rejected"
            )
        )
    )
    val products: StateFlow<List<ProductRegistration>> = _products.asStateFlow()

    fun addSupplier(supplier: SupplierRegistration) {
        _suppliers.value = _suppliers.value + supplier
    }

    fun addProduct(product: ProductRegistration) {
        _products.value = _products.value + product
    }

    fun approveSupplier(supplierId: String) {
        _suppliers.value = _suppliers.value.map {
            if (it.id == supplierId) it.copy(isApproved = true) else it
        }
    }

    fun rejectSupplier(supplierId: String) {
        _suppliers.value = _suppliers.value.filter { it.id != supplierId }
    }

    fun approveProduct(productId: String) {
        _products.value = _products.value.map {
            if (it.id == productId) it.copy(isApproved = true) else it
        }
    }

    fun rejectProduct(productId: String) {
        _products.value = _products.value.filter { it.id != productId }
    }
}
