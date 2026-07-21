package com.example.domain.usecase

import com.example.domain.repository.PurchaseOrderRepository

class GenerateBillUseCase(private val repository: PurchaseOrderRepository) {
    suspend operator fun invoke(orderId: String, invoiceNo: String): Result<Unit> {
        if (invoiceNo.isBlank()) {
            return Result.failure(IllegalArgumentException("Invoice number cannot be empty"))
        }
        repository.generateBill(orderId, invoiceNo)
        return Result.success(Unit)
    }
}
