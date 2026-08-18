package com.example.domain.repository

import com.example.domain.model.PurchaseOrder
import com.example.domain.model.SupplierProfile
import kotlinx.coroutines.flow.StateFlow

interface PurchaseOrderRepository {
    fun getPurchaseOrders(): StateFlow<List<PurchaseOrder>>
    suspend fun refreshPurchaseOrders(supplierId: Int? = null): Result<List<PurchaseOrder>>
    fun getSupplierProfile(): StateFlow<SupplierProfile>
    suspend fun uploadChallan(orderId: String, fileName: String, pmName: String, smName: String)
    suspend fun acceptOrder(orderId: String, supplierId: Int? = null): Result<String>
    suspend fun dispatchOrder(orderId: String, supplierId: Int? = null): Result<String>
    suspend fun generateBill(orderId: String, invoiceNo: String, supplierId: Int? = null): Result<String>
    suspend fun updateProfile(updated: SupplierProfile): Result<Unit>
}
