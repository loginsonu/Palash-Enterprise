package com.example.domain.usecase

import com.example.domain.model.TimelineItem
import com.example.domain.repository.ProductRepository

class GetSupplierTimelineUseCase(
    private val productRepository: ProductRepository
) {
    suspend operator fun invoke(
        supplierId: Int,
        productId: Int,
        packageId: Int
    ): Result<List<TimelineItem>> {
        return productRepository.getSupplierTimeline(supplierId, productId, packageId)
    }
}
