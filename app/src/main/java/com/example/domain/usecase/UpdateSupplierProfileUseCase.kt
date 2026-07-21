package com.example.domain.usecase

import com.example.domain.model.SupplierProfile
import com.example.domain.repository.PurchaseOrderRepository

class UpdateSupplierProfileUseCase(private val repository: PurchaseOrderRepository) {
    suspend operator fun invoke(profile: SupplierProfile): Result<Unit> {
        if (profile.companyName.isBlank()) {
            return Result.failure(IllegalArgumentException("Company name cannot be empty"))
        }
        if (profile.gstNumber.isBlank()) {
            return Result.failure(IllegalArgumentException("GST number cannot be empty"))
        }
        if (profile.contactPerson.isBlank()) {
            return Result.failure(IllegalArgumentException("Contact person cannot be empty"))
        }
        repository.updateProfile(profile)
        return Result.success(Unit)
    }
}
