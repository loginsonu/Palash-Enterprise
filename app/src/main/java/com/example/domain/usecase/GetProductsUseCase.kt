package com.example.domain.usecase

import com.example.domain.model.Product
import com.example.domain.repository.ProductRepository
import kotlinx.coroutines.flow.StateFlow

class GetProductsUseCase(private val repository: ProductRepository) {
    operator fun invoke(): StateFlow<List<Product>> {
        return repository.getProducts()
    }
}
