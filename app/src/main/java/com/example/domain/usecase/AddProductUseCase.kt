package com.example.domain.usecase

import com.example.domain.model.Product
import com.example.domain.repository.ProductRepository

class AddProductUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(product: Product): Result<Unit> {
        if (product.name.isBlank()) {
            return Result.failure(IllegalArgumentException("Product name cannot be empty"))
        }
        if (product.category.isBlank()) {
            return Result.failure(IllegalArgumentException("Product category cannot be empty"))
        }
        if (product.price != null && product.price <= 0.0) {
            return Result.failure(IllegalArgumentException("Product price must be greater than zero"))
        }
        if (product.stock < 0) {
            return Result.failure(IllegalArgumentException("Product stock cannot be negative"))
        }
        repository.addProduct(product)
        return Result.success(Unit)
    }
}
