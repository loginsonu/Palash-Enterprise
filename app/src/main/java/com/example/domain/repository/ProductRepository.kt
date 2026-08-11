package com.example.domain.repository

import com.example.domain.model.Product
import com.example.domain.model.TimelineItem
import kotlinx.coroutines.flow.StateFlow

interface ProductRepository {
    fun getProducts(): StateFlow<List<Product>>
    suspend fun refreshSupplierProducts(supplierId: Int? = null): Result<List<Product>>
    suspend fun addProduct(product: Product)
    suspend fun updateStock(
        supplierId: Int,
        productId: Int,
        packSize: Int,
        stockAvailable: Int,
        stockUpdateBy: String
    ): Result<String>
    suspend fun getSupplierTimeline(
        supplierId: Int,
        productId: Int,
        packageId: Int
    ): Result<List<TimelineItem>>
}
