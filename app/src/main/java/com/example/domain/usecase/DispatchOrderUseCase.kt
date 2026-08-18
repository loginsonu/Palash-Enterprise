package com.example.domain.usecase

import com.example.domain.repository.PurchaseOrderRepository

class DispatchOrderUseCase(private val repository: PurchaseOrderRepository) {
    suspend operator fun invoke(orderId: String, supplierId: Int? = null): Result<String> {
        if (orderId.isBlank()) {
            return Result.failure(IllegalArgumentException("Order ID cannot be empty"))
        }
        return repository.dispatchOrder(orderId, supplierId)
    }
}
