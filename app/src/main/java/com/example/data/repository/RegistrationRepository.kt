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
    val negotiationStatus: String? = null // "Pending", "Approved", "Rejected" or null (Only when isApproved = true)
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
                groupName = "Food & Grains",
                category = "Groceries",
                subCategory = "Flour",
                unit = "Bag",
                packageSize = "10 Kg",
                price = 380.0,
                stock = 150,
                supplierName = "Palash Agro-Chemicals Pvt Ltd",
                imageUrl = "https://images.unsplash.com/photo-1574323347407-f5e1ad6d020b",
                isApproved = false,
                isRejected = false,
                negotiationStatus = null
            ),
            ProductRegistration(
                id = "PROD-202",
                name = "Organic Mustard Oil (Cold Pressed)",
                groupName = "Edible Oils",
                category = "Oils",
                subCategory = "Mustard Oil",
                unit = "Bottle",
                packageSize = "1 Ltr",
                price = 195.0,
                stock = 80,
                supplierName = "Palash Agro-Chemicals Pvt Ltd",
                imageUrl = "https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5",
                isApproved = true,
                isRejected = false,
                negotiationStatus = null
            ),
            ProductRegistration(
                id = "PROD-203",
                name = "Bio-NPK Liquid Fertilizer",
                groupName = "Agri Inputs",
                category = "Fertilizers",
                subCategory = "Bio-Fertilizer",
                unit = "Can",
                packageSize = "5 Ltr",
                price = 450.0,
                stock = 120,
                supplierName = "Palash Agro-Chemicals Pvt Ltd",
                imageUrl = "https://images.unsplash.com/photo-1585314062340-f1a5a7c9328d",
                isApproved = true,
                isRejected = false,
                negotiationStatus = "Pending"
            ),
            ProductRegistration(
                id = "PROD-204",
                name = "Neem-Shield Organic Pesticide",
                groupName = "Agri Inputs",
                category = "Pesticides",
                subCategory = "Botanical",
                unit = "Bottle",
                packageSize = "500 ml",
                price = 320.0,
                stock = 200,
                supplierName = "Palash Agro-Chemicals Pvt Ltd",
                imageUrl = "https://images.unsplash.com/photo-1530836369250-ef72a3f5cda8",
                isApproved = true,
                isRejected = false,
                negotiationStatus = "Approved"
            ),
            ProductRegistration(
                id = "PROD-205",
                name = "Synthetic Chemical Weedicide",
                groupName = "Agri Inputs",
                category = "Weedicides",
                subCategory = "Chemical",
                unit = "Pack",
                packageSize = "250 ml",
                price = 850.0,
                stock = 0,
                supplierName = "Palash Agro-Chemicals Pvt Ltd",
                imageUrl = "https://images.unsplash.com/photo-1585314062340-f1a5a7c9328d",
                isApproved = false,
                isRejected = true,
                negotiationStatus = null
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
