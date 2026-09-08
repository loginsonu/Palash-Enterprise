package com.example.domain.model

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


