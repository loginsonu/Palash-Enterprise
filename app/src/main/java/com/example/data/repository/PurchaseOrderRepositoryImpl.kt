package com.example.data.repository

import com.example.data.api.ProductApiService
import com.example.data.api.RetrofitClient
import com.example.data.api.model.UpdateProfileRequestDto
import com.example.data.api.model.UpdateProfileResponseDto
import com.example.domain.model.PurchaseOrder as DomainPurchaseOrder
import com.example.domain.model.SupplierProfile as DomainSupplierProfile
import com.example.domain.repository.PurchaseOrderRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext

class PurchaseOrderRepositoryImpl : PurchaseOrderRepository {
    private val scope = CoroutineScope(Dispatchers.Default)
    private val apiService: ProductApiService = RetrofitClient.productApiService

    private val poFlow = SupplierStore.purchaseOrders.map { list ->
        list.map { it.toDomain() }
    }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    private val profileFlow = SupplierStore.profile.map {
        it.toDomain()
    }.stateIn(
        scope, SharingStarted.Eagerly, DomainSupplierProfile(
            "", "", "", "", "", "", "", "", ""
        )
    )

    override fun getPurchaseOrders(): StateFlow<List<DomainPurchaseOrder>> {
        return poFlow
    }

    override fun getSupplierProfile(): StateFlow<DomainSupplierProfile> {
        return profileFlow
    }

    override suspend fun uploadChallan(
        orderId: String,
        fileName: String,
        pmName: String,
        smName: String
    ) {
        SupplierStore.uploadChallan(orderId, fileName, pmName, smName)
    }

    override suspend fun generateBill(orderId: String, invoiceNo: String) {
        SupplierStore.generateBill(orderId, invoiceNo)
    }

    override suspend fun updateProfile(updated: DomainSupplierProfile): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cleanMobile = updated.phone.replace("+91", "").replace(" ", "").trim().ifEmpty { updated.phone.trim() }
            val req = UpdateProfileRequestDto(
                mobile = cleanMobile,
                email = updated.email,
                address = updated.address,
                bankName = updated.bankName,
                accountNo = updated.bankAccount,
                ifscCode = updated.bankIfsc
            )
            val response = apiService.updateSupplierProfile(req)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                if (body.success == true) {
                    SupplierStore.updateProfile(updated.toData())
                    Result.success(Unit)
                } else {
                    Result.failure(Exception(body.message ?: "Failed to update profile."))
                }
            } else {
                val errorMsg = try {
                    val errStr = response.errorBody()?.string()
                    if (!errStr.isNullOrBlank() && errStr.contains("message")) {
                        val adapter = RetrofitClient.moshi.adapter(UpdateProfileResponseDto::class.java)
                        adapter.fromJson(errStr)?.message
                    } else null
                } catch (e: Exception) {
                    null
                } ?: "Error ${response.code()}: ${response.message()}"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Network error updating profile"))
        }
    }

    private fun PurchaseOrder.toDomain(): DomainPurchaseOrder {
        return DomainPurchaseOrder(
            id = id,
            date = date,
            items = items,
            orderItems = orderItems.map { it.toDomain() },
            amount = amount,
            status = status,
            challanFileName = challanFileName,
            signedByPurchaseManager = signedByPurchaseManager,
            signedByStoreManager = signedByStoreManager,
            billGenerated = billGenerated,
            invoiceNumber = invoiceNumber,
            paymentStatus = paymentStatus,
            paymentTxnId = paymentTxnId,
            paymentDate = paymentDate,
            challans = challans.map { it.toDomain() }
        )
    }

    private fun DeliveryChallan.toDomain(): com.example.domain.model.DeliveryChallan {
        return com.example.domain.model.DeliveryChallan(
            id = id,
            fileName = fileName,
            signedByPurchaseManager = signedByPurchaseManager,
            signedByStoreManager = signedByStoreManager,
            date = date
        )
    }

    private fun PurchaseOrderItem.toDomain(): com.example.domain.model.PurchaseOrderItem {
        return com.example.domain.model.PurchaseOrderItem(
            name = name,
            quantity = quantity,
            unit = unit,
            pricePerUnit = pricePerUnit
        )
    }

    private fun SupplierProfile.toDomain(): DomainSupplierProfile {
        return DomainSupplierProfile(
            companyName = companyName,
            gstNumber = gstNumber,
            contactPerson = contactPerson,
            phone = phone,
            email = email,
            address = address,
            bankName = bankName,
            bankAccount = bankAccount,
            bankIfsc = bankIfsc
        )
    }

    private fun DomainSupplierProfile.toData(): SupplierProfile {
        return SupplierProfile(
            companyName = companyName,
            gstNumber = gstNumber,
            contactPerson = contactPerson,
            phone = phone,
            email = email,
            address = address,
            bankName = bankName,
            bankAccount = bankAccount,
            bankIfsc = bankIfsc
        )
    }
}
