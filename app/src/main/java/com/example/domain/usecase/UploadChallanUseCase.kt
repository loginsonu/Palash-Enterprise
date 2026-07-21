package com.example.domain.usecase

import com.example.domain.repository.PurchaseOrderRepository

class UploadChallanUseCase(private val repository: PurchaseOrderRepository) {
    suspend operator fun invoke(
        orderId: String,
        fileName: String,
        purchaseManagerName: String,
        storeManagerName: String
    ): Result<Unit> {
        if (fileName.isBlank()) {
            return Result.failure(IllegalArgumentException("Challan file name cannot be empty"))
        }
        if (purchaseManagerName.isBlank()) {
            return Result.failure(IllegalArgumentException("Purchase Manager signature is required"))
        }
        if (storeManagerName.isBlank()) {
            return Result.failure(IllegalArgumentException("Store Manager signature is required"))
        }
        repository.uploadChallan(orderId, fileName, purchaseManagerName, storeManagerName)
        return Result.success(Unit)
    }
}
