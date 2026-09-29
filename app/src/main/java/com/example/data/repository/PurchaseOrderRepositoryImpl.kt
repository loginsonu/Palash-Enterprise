package com.example.data.repository

import com.example.data.api.ProductApiService
import com.example.data.api.RetrofitClient
import com.example.data.api.model.SupplierOrderPaymentDto
import com.example.data.api.model.UpdateInvoiceRequestDto
import com.example.data.api.model.UpdateInvoiceResponseDto
import com.example.data.api.model.UpdateProfileRequestDto
import com.example.data.api.model.UpdateProfileResponseDto
import com.example.data.api.model.UpdateSupplierOrderRequestDto
import com.example.data.api.model.UpdateSupplierOrderResponseDto
import com.example.data.local.UserSessionDataStore
import com.example.domain.model.PurchaseOrder as DomainPurchaseOrder
import com.example.domain.model.SupplierProfile as DomainSupplierProfile
import com.example.domain.repository.PurchaseOrderRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext

class PurchaseOrderRepositoryImpl(
    private val userSessionDataStore: UserSessionDataStore
) : PurchaseOrderRepository {
    private val scope = CoroutineScope(Dispatchers.Default)
    private val apiService: ProductApiService = RetrofitClient.productApiService

    private val _purchaseOrders = MutableStateFlow<List<DomainPurchaseOrder>>(emptyList())
    private val poFlow: StateFlow<List<DomainPurchaseOrder>> = _purchaseOrders.asStateFlow()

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

    override suspend fun refreshPurchaseOrders(supplierId: Int?): Result<List<DomainPurchaseOrder>> = withContext(Dispatchers.IO) {
        val targetId = supplierId ?: SupplierStore.currentSupplierId.value
        try {
            val response = apiService.getSupplierOrderPayment(targetId)
            if (response.isSuccessful && response.body() != null) {
                val dtoList = response.body()!!
                val mapped = dtoList.mapIndexed { index, dto -> dto.toDomain(index) }
                _purchaseOrders.value = mapped
                Result.success(mapped)
            } else {
                val errorMsg = "Failed to fetch purchase orders (Code ${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Network error fetching purchase orders"))
        }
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

    private suspend fun updateSupplierOrderStatus(
        flag: String,
        status: String,
        orderId: String,
        invoiceNo: String = "",
        supplierId: Int? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        val targetSupplierId = supplierId ?: SupplierStore.currentSupplierId.value
        try {
            val req = UpdateSupplierOrderRequestDto(
                flag = flag,
                status = status,
                supplierId = targetSupplierId,
                orderNo = orderId.trim(),
                invoiceNO = invoiceNo.trim()
            )
            val response = apiService.updateSupplierOrder(req)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                if (body.success == true) {
                    when (flag) {
                        "Accepeted" -> SupplierStore.acceptOrder(orderId)
                        "Dispatched" -> SupplierStore.dispatchOrder(orderId)
                        "InvoiceNO" -> SupplierStore.generateBill(orderId, invoiceNo)
                    }
                    refreshPurchaseOrders(targetSupplierId)
                    Result.success(body.message ?: "Order updated successfully")
                } else {
                    Result.failure(Exception(body.message ?: "Failed to update order"))
                }
            } else {
                val errorMsg = try {
                    val errStr = response.errorBody()?.string()
                    if (!errStr.isNullOrBlank() && errStr.contains("message")) {
                        val adapter = RetrofitClient.moshi.adapter(UpdateSupplierOrderResponseDto::class.java)
                        adapter.fromJson(errStr)?.message
                    } else null
                } catch (e: Exception) {
                    null
                } ?: "Error ${response.code()}: ${response.message()}"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Network error updating order"))
        }
    }

    override suspend fun acceptOrder(orderId: String, supplierId: Int?): Result<String> {
        return updateSupplierOrderStatus(
            flag = "Accepeted",
            status = "Accepeted",
            orderId = orderId,
            invoiceNo = "",
            supplierId = supplierId
        )
    }

    override suspend fun dispatchOrder(orderId: String, supplierId: Int?): Result<String> {
        return updateSupplierOrderStatus(
            flag = "Dispatched",
            status = "Dispatched",
            orderId = orderId,
            invoiceNo = "",
            supplierId = supplierId
        )
    }

    override suspend fun generateBill(orderId: String, invoiceNo: String, supplierId: Int?): Result<String> {
        return updateSupplierOrderStatus(
            flag = "InvoiceNO",
            status = "InvoiceNO",
            orderId = orderId,
            invoiceNo = invoiceNo,
            supplierId = supplierId
        )
    }

    override suspend fun updateProfile(
        updated: DomainSupplierProfile
    ): Result<Unit> = withContext(Dispatchers.IO) {

        try {

            val cleanMobile = updated.phone
                .replace("+91", "")
                .replace(" ", "")
                .trim()
                .ifEmpty {
                    updated.phone.trim()
                }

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

                    // 1. Update current in-memory profile
                    SupplierStore.updateProfile(
                        updated.toData()
                    )

                    // 2. Update profile in DataStore
                    userSessionDataStore.updateProfile(
                        email = updated.email,
                        address = updated.address,
                        phoneNumber = updated.phone,
                        bankName = updated.bankName,
                        bankAccount = updated.bankAccount,
                        bankIfsc = updated.bankIfsc
                    )

                    Result.success(Unit)

                } else {

                    Result.failure(
                        Exception(
                            body.message
                                ?: "Failed to update profile."
                        )
                    )
                }

            } else {

                val errorMsg = try {

                    val errStr =
                        response.errorBody()?.string()

                    if (
                        !errStr.isNullOrBlank() &&
                        errStr.contains("message")
                    ) {

                        val adapter =
                            RetrofitClient.moshi
                                .adapter(
                                    UpdateProfileResponseDto::class.java
                                )

                        adapter.fromJson(errStr)?.message

                    } else {
                        null
                    }

                } catch (e: Exception) {
                    null
                } ?: "Error ${response.code()}: ${response.message()}"

                Result.failure(
                    Exception(errorMsg)
                )
            }

        } catch (e: Exception) {

            Result.failure(
                Exception(
                    e.localizedMessage
                        ?: "Network error updating profile"
                )
            )
        }
    }

    private fun SupplierOrderPaymentDto.toDomain(index: Int): DomainPurchaseOrder {
        val orderId = orderNo?.takeIf { it.isNotBlank() } ?: "PO-${index + 1}"
        val itemsSummary = orderItems?.joinToString(", ") { "${it.orderquantity ?: 0} x ${it.productname ?: ""}" } ?: ""
        val mappedOrderItems = orderItems?.map { item ->
            com.example.domain.model.PurchaseOrderItem(
                name = item.productname ?: "",
                quantity = item.orderquantity ?: 0,
                unit = item.unit ?: "",
                pricePerUnit = item.pricePerUnit,
                receivedQty = item.receivedQty,
                orderItemStatus = item.orderItemstatus
            )
        } ?: emptyList()

        val mappedChallans = challans?.mapIndexed { chIndex, ch ->
            val chId = ch.challanNo?.takeIf { it.isNotBlank() } ?: "CH-${chIndex + 1}"
            val rawFileName = ch.fileName?.takeIf { it.isNotBlank() }
            val urlVal = ch.url?.takeIf { it.isNotBlank() }
            val inferredName = when {
                !rawFileName.isNullOrBlank() -> rawFileName
                !urlVal.isNullOrBlank() -> {
                    val cleanUrl = urlVal.trimEnd('/')
                    val lastSeg = cleanUrl.substringAfterLast('/')
                    if (lastSeg.isNotBlank() && lastSeg.contains(".")) lastSeg else "Challan_${chIndex + 1}"
                }
                else -> "Challan_${chIndex + 1}"
            }

            com.example.domain.model.DeliveryChallan(
                id = chId,
                fileName = inferredName,
                url = urlVal,
                signedByPurchaseManager = "",
                signedByStoreManager = "",
                date = ch.date ?: "",
                amount = ch.amount
            )
        } ?: emptyList()

        val currentStatus = status?.takeIf { it.isNotBlank() }?.trim() ?: "Pending"
        val invNo = invoiceNumber?.takeIf { it.isNotBlank() }?.trim()
        val invUrl = invoiceUrl?.takeIf { it.isNotBlank() }?.trim()
        val isBillGen = currentStatus.equals("Bill Generated", ignoreCase = true)
        val mappedPaymentStatus = paymentstatus?.takeIf { it.isNotBlank() }?.trim() ?: "N/A"

        return DomainPurchaseOrder(
            id = orderId,
            date = paymentDate?.takeIf { it.isNotBlank() } ?: "",
            items = itemsSummary,
            orderItems = mappedOrderItems,
            amount = amount ?: 0.0,
            status = currentStatus,
            invoiceNumber = invNo,
            invoiceUrl = invUrl,
            paymentStatus = mappedPaymentStatus,
            paymentDate = paymentDate?.takeIf { it.isNotBlank() },
            billGenerated = isBillGen,
            challans = mappedChallans
        )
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
            invoiceUrl = invoiceUrl,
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
            date = date,
            amount = amount
        )
    }

    private fun PurchaseOrderItem.toDomain(): com.example.domain.model.PurchaseOrderItem {
        return com.example.domain.model.PurchaseOrderItem(
            name = name,
            quantity = quantity,
            unit = unit,
            pricePerUnit = pricePerUnit,
            receivedQty = receivedQty,
            orderItemStatus = orderItemStatus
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
