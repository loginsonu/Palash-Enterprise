package com.example.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DeliveryChallan(
    val id: String,
    val fileName: String,
    val url: String? = null,
    val signedByPurchaseManager: String = "",
    val signedByStoreManager: String = "",
    val date: String,
    val amount: Double? = null
)

data class PurchaseOrderItem(
    val name: String,
    val quantity: Int,
    val unit: String,
    val pricePerUnit: Double? = null,
    val receivedQty: Int? = null,
    val orderItemStatus: String? = null
)

data class PurchaseOrder(
    val id: String,
    val date: String,
    val items: String,
    val orderItems: List<PurchaseOrderItem> = emptyList(),
    val amount: Double,
    val status: String, // "Pending Delivery", "Delivered - Awaiting Challan", "Challan Uploaded - Awaiting Bill", "Closed - Bill Generated"
    val challanFileName: String? = null,
    val signedByPurchaseManager: String? = null,
    val signedByStoreManager: String? = null,
    val billGenerated: Boolean = false,
    val invoiceNumber: String? = null,
    val invoiceUrl: String? = null,
    val paymentStatus: String = "N/A", // "N/A", "Awaiting Bill", "Processing", "Paid"
    val paymentTxnId: String? = null,
    val paymentDate: String? = null,
    val challans: List<DeliveryChallan> = emptyList()
)


data class SupplierProfile(
    val companyName: String,
    val gstNumber: String,
    val contactPerson: String,
    val phone: String,
    val email: String,
    val address: String,
    val bankName: String,
    val bankAccount: String,
    val bankIfsc: String
)

object SupplierStore {
    private val _purchaseOrders = MutableStateFlow<List<PurchaseOrder>>(emptyList())
    val purchaseOrders: StateFlow<List<PurchaseOrder>> = _purchaseOrders.asStateFlow()

    private val _currentSupplierId = MutableStateFlow<Int>(2)
    val currentSupplierId: StateFlow<Int> = _currentSupplierId.asStateFlow()

    fun setCurrentSupplierId(id: Int?) {
        if (id != null) {
            _currentSupplierId.value = id
        }
    }

    private val _profile = MutableStateFlow(
        SupplierProfile(
            companyName = "Palash Agro-Chemicals Pvt Ltd",
            gstNumber = "GSTIN-27AABCP1234F1Z5",
            contactPerson = "Rajesh Verma",
            phone = "9031788999",
            email = "supplier@palashagro.com",
            address = "Plot 45, Sector 4, GIDC Industrial Estate, Gujarat, India",
            bankName = "State Bank of India",
            bankAccount = "38291048102",
            bankIfsc = "SBIN0001234"
        )
    )
    val profile: StateFlow<SupplierProfile> = _profile.asStateFlow()

    fun uploadChallan(
        orderId: String,
        fileName: String,
        purchaseManager: String,
        storeManager: String
    ) {
        _purchaseOrders.value = _purchaseOrders.value.map { po ->
            if (po.id == orderId) {
                val newChallan = DeliveryChallan(
                    id = "CH-${po.challans.size + 1}",
                    fileName = fileName,
                    signedByPurchaseManager = purchaseManager,
                    signedByStoreManager = storeManager,
                    date = "Today"
                )
                po.copy(
                    status = "In Process",
                    challanFileName = fileName,
                    signedByPurchaseManager = purchaseManager,
                    signedByStoreManager = storeManager,
                    paymentStatus = "In Process",
                    challans = po.challans + newChallan
                )
            } else po
        }
    }

    fun acceptOrder(orderId: String) {
        _purchaseOrders.value = _purchaseOrders.value.map { po ->
            if (po.id == orderId) {
                po.copy(
                    status = "Accepted"
                )
            } else po
        }
    }

    fun dispatchOrder(orderId: String) {
        _purchaseOrders.value = _purchaseOrders.value.map { po ->
            if (po.id == orderId) {
                po.copy(
                    status = "Dispatched"
                )
            } else po
        }
    }

    fun generateBill(orderId: String, invoiceNo: String) {
        _purchaseOrders.value = _purchaseOrders.value.map { po ->
            if (po.id == orderId) {
                po.copy(
                    status = "Bill Generated",
                    billGenerated = true,
                    invoiceNumber = invoiceNo,
                    paymentStatus = "Processing"
                )
            } else po
        }
    }

    fun updateProfile(updated: SupplierProfile) {
        _profile.value = updated
    }
}
