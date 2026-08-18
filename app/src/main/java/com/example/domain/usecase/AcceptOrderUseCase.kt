package com.example.domain.usecase

import com.example.domain.repository.PurchaseOrderRepository

class AcceptOrderUseCase(private val repository: PurchaseOrderRepository) {
    suspend operator fun invoke(orderId: String, supplierId: Int? = null): Result<String> {
        if (orderId.isBlank()) {
            return Result.failure(IllegalArgumentException("Order ID cannot be empty"))
        }
        return repository.acceptOrder(orderId, supplierId)
    }
}
