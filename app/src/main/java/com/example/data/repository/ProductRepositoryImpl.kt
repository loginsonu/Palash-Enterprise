package com.example.data.repository

import com.example.domain.model.Product
import com.example.domain.repository.ProductRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ProductRepositoryImpl : ProductRepository {
    private val scope = CoroutineScope(Dispatchers.Default)

    private val productsFlow = RegistrationStore.products.map { list ->
        list.map { it.toDomain() }
    }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    override fun getProducts(): StateFlow<List<Product>> {
        return productsFlow
    }

    override suspend fun addProduct(product: Product) {
        RegistrationStore.addProduct(product.toData())
    }

    private fun ProductRegistration.toDomain(): Product {
        return Product(
            id = id,
            name = name,
            category = category,
            price = price,
            stock = stock,
            supplierName = supplierName,
            isApproved = isApproved,
            isRejected = isRejected,
            negotiationStatus = negotiationStatus
        )
    }

    private fun Product.toData(): ProductRegistration {
        return ProductRegistration(
            id = id,
            name = name,
            category = category,
            price = price,
            stock = stock,
            supplierName = supplierName,
            isApproved = isApproved,
            isRejected = isRejected,
            negotiationStatus = negotiationStatus
        )
    }
}
