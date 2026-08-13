package com.example.data.repository

import com.example.data.api.ProductApiService
import com.example.data.api.RetrofitClient
import com.example.data.api.model.SupplierProductDto
import com.example.data.api.model.UpdateStockRequestDto
import com.example.data.api.model.UpdateStockResponseDto
import com.example.domain.model.Product
import com.example.domain.model.TimelineItem
import com.example.domain.repository.ProductRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class ProductRepositoryImpl(
    private val apiService: ProductApiService = RetrofitClient.productApiService
) : ProductRepository {

    private val _apiProducts = MutableStateFlow<List<Product>>(emptyList())
    val productsFlow: StateFlow<List<Product>> = _apiProducts.asStateFlow()

    override fun getProducts(): StateFlow<List<Product>> {
        return productsFlow
    }

    override suspend fun refreshSupplierProducts(supplierId: Int?): Result<List<Product>> = withContext(Dispatchers.IO) {
        val targetId = supplierId ?: SupplierStore.currentSupplierId.value
        try {
            val response = apiService.getSupplierProductStatus(targetId)
            if (response.isSuccessful && response.body() != null) {
                val dtoList = response.body()!!
                val mappedProducts = dtoList.map { dto -> dto.toDomain() }
                _apiProducts.value = mappedProducts
                Result.success(mappedProducts)
            } else {
                val errorMsg = "Failed to fetch products (Code ${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Network error fetching supplier products"))
        }
    }

    override suspend fun addProduct(product: Product) {
        val currentList = _apiProducts.value.toMutableList()
        currentList.add(0, product)
        _apiProducts.value = currentList
        RegistrationStore.addProduct(product.toData())
    }

    override suspend fun updateStock(
        supplierId: Int,
        productId: Int,
        packSize: Int,
        stockAvailable: Int,
        stockUpdateBy: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val req = UpdateStockRequestDto(
                supplierId = supplierId,
                productId = productId,
                packSize = packSize,
                stockAvailable = stockAvailable,
                stockUpdateBy = stockUpdateBy
            )
            val response = apiService.updateStock(req)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                if (body.success == true) {
                    // Update local stock in state
                    _apiProducts.value = _apiProducts.value.map { p ->
                        if (p.rawProductId == productId && p.rawPackageId == packSize) {
                            p.copy(stock = stockAvailable)
                        } else p
                    }
                    Result.success(body.message ?: "Stock updated successfully.")
                } else {
                    Result.failure(Exception(body.message ?: "Failed to update stock."))
                }
            } else {
                val errorMsg = try {
                    val errStr = response.errorBody()?.string()
                    if (!errStr.isNullOrBlank() && errStr.contains("message")) {
                        val adapter = RetrofitClient.moshi.adapter(UpdateStockResponseDto::class.java)
                        adapter.fromJson(errStr)?.message
                    } else null
                } catch (e: Exception) {
                    null
                } ?: "Error ${response.code()}: ${response.message()}"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Network error updating stock"))
        }
    }

    override suspend fun getSupplierTimeline(
        supplierId: Int,
        productId: Int,
        packageId: Int
    ): Result<List<TimelineItem>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getSupplierTimeline(
                supplierId = supplierId,
                productId = productId,
                packageId = packageId
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val productItem = body.supplierProducts?.firstOrNull()
                val items = productItem?.timeline?.map { dto ->
                    TimelineItem(
                        title = dto.title ?: "",
                        status = dto.status ?: "PENDING",
                        description = dto.description ?: "",
                        date = dto.date ?: ""
                    )
                } ?: emptyList()
                Result.success(items)
            } else {
                Result.failure(Exception("Failed to fetch timeline (Code ${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Network error fetching timeline"))
        }
    }

    private fun SupplierProductDto.toDomain(): Product {
        val sizeStr = when {
            !sizeValue.isNullOrBlank() && !unitName.isNullOrBlank() -> "$sizeValue $unitName"
            !sizeValue.isNullOrBlank() -> sizeValue
            else -> ""
        }
        val statusVal = lastStatus?.takeIf { it.isNotBlank() }
            ?: status?.takeIf { it.isNotBlank() }
            ?: "Pending at QC"
        val approved = statusVal.contains("Approved", ignoreCase = true) ||
                status?.equals("Approve", ignoreCase = true) == true
        val rejected = statusVal.contains("Rejected", ignoreCase = true) ||
                status?.equals("Reject", ignoreCase = true) == true

        return Product(
            id = productId?.toString() ?: "PROD-${System.currentTimeMillis()}",
            name = productName ?: "Unnamed Product",
            groupName = categoryGroupName ?: "General",
            category = categoryName ?: "",
            subCategory = subCategoryName ?: "",
            unit = unitName ?: "KG",
            packageSize = sizeStr,
            price = mrp,
            stock = stockAvailable ?: 0,
            supplierName = supplierName ?: "Supplier",
            imageUrl = imagePath,
            isApproved = approved,
            isRejected = rejected,
            negotiationStatus = negotiationStatus,
            lastStatus = statusVal,
            rejectRemarks = rejectRemarks,
            rawProductId = productId,
            rawPackageId = packageID,
            rawSupplierId = SupplierStore.currentSupplierId.value
        )
    }

    private fun Product.toData(): ProductRegistration {
        return ProductRegistration(
            id = id,
            name = name,
            groupName = groupName,
            category = category,
            subCategory = subCategory,
            unit = unit,
            packageSize = packageSize,
            price = price ?: 0.0,
            stock = stock,
            supplierName = supplierName,
            imageUrl = imageUrl,
            isApproved = isApproved,
            isRejected = isRejected,
            negotiationStatus = negotiationStatus
        )
    }
}

