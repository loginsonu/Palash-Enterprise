package com.example.domain.usecase

import com.example.domain.model.SupplierProfile
import com.example.domain.repository.PurchaseOrderRepository
import kotlinx.coroutines.flow.StateFlow

class GetSupplierProfileUseCase(private val repository: PurchaseOrderRepository) {
    operator fun invoke(): StateFlow<SupplierProfile> {
        return repository.getSupplierProfile()
    }
}
