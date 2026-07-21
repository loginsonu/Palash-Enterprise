package com.example.domain.repository

import com.example.domain.model.Product
import kotlinx.coroutines.flow.StateFlow

interface ProductRepository {
    fun getProducts(): StateFlow<List<Product>>
    suspend fun addProduct(product: Product)
}
