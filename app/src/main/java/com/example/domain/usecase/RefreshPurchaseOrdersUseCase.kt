package com.example.domain.usecase

import com.example.domain.model.PurchaseOrder
import com.example.domain.repository.PurchaseOrderRepository

class RefreshPurchaseOrdersUseCase(private val repository: PurchaseOrderRepository) {
    suspend operator fun invoke(supplierId: Int? = null): Result<List<PurchaseOrder>> {
        return repository.refreshPurchaseOrders(supplierId)
    }
}
