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
    val isApproved: Boolean = false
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
                supplierName = "Vikas Organic Farms",
                isApproved = true
            ),
            ProductRegistration(
                id = "PROD-202",
                name = "Organic Mustard Oil (Cold Pressed)",
                category = "Edible Oils",
                price = 195.0,
                stock = 80,
                supplierName = "Golden Grain Mills",
                isApproved = false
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
