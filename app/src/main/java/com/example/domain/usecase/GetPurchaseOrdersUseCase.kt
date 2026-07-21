package com.example.domain.usecase

import com.example.domain.model.PurchaseOrder
import com.example.domain.repository.PurchaseOrderRepository
import kotlinx.coroutines.flow.StateFlow

class GetPurchaseOrdersUseCase(private val repository: PurchaseOrderRepository) {
    operator fun invoke(): StateFlow<List<PurchaseOrder>> {
        return repository.getPurchaseOrders()
    }
}
