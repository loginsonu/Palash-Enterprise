package com.example.domain.usecase

import com.example.domain.repository.PurchaseOrderRepository

class GenerateBillUseCase(private val repository: PurchaseOrderRepository) {
    suspend operator fun invoke(orderId: String, invoiceNo: String, supplierId: Int? = null): Result<String> {
        if (invoiceNo.isBlank()) {
            return Result.failure(IllegalArgumentException("Invoice number cannot be empty"))
        }
        return repository.generateBill(orderId, invoiceNo, supplierId)
    }
}
