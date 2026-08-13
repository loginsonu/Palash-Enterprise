package com.example.domain.usecase

import com.example.domain.repository.ProductRepository

class UpdateStockUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(
        supplierId: Int,
        productId: Int,
        packSize: Int,
        stockAvailable: Int,
        stockUpdateBy: String
    ): Result<String> {
        return repository.updateStock(
            supplierId = supplierId,
            productId = productId,
            packSize = packSize,
            stockAvailable = stockAvailable,
            stockUpdateBy = stockUpdateBy
        )
    }
}
