package com.example.domain.usecase

import com.example.domain.model.Product
import com.example.domain.repository.ProductRepository

class RefreshProductsUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(supplierId: Int? = null): Result<List<Product>> {
        return repository.refreshSupplierProducts(supplierId)
    }
}
