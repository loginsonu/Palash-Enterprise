package com.example.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DeliveryChallan(
    val id: String,
    val fileName: String,
    val signedByPurchaseManager: String,
    val signedByStoreManager: String,
    val date: String
)

data class PurchaseOrderItem(
    val name: String,
    val quantity: Int,
    val unit: String,
    val pricePerUnit: Double? = null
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
    private val _purchaseOrders = MutableStateFlow<List<PurchaseOrder>>(
        listOf(
            PurchaseOrder(
                id = "PO-2026-881",
                date = "12 Jun 2026",
                items = "300 Bags Neem Cake Fertilizer, 50 Bottles Pest Control",
                orderItems = listOf(
                    PurchaseOrderItem("Neem Cake Fertilizer", 300, "Bags", 350.0),
                    PurchaseOrderItem("Pest Control Spray Liquid", 50, "Bottles", 300.0)
                ),
                amount = 120000.0,
                status = "Bill Generated",
                challanFileName = "challan_neem_signed.pdf",
                signedByPurchaseManager = "Vikrant Sharma",
                signedByStoreManager = "Sanjay Gupta",
                billGenerated = true,
                invoiceNumber = "INV-2026-045",
                paymentStatus = "Paid",
                paymentTxnId = "TXN748194012",
                paymentDate = "10 Jul 2026",
                challans = listOf(
                    DeliveryChallan(
                        id = "CH-001",
                        fileName = "challan_neem_batch1.pdf",
                        signedByPurchaseManager = "Vikrant Sharma",
                        signedByStoreManager = "Sanjay Gupta",
                        date = "15 Jun 2026"
                    ),
                    DeliveryChallan(
                        id = "CH-002",
                        fileName = "challan_neem_batch2.pdf",
                        signedByPurchaseManager = "Vikrant Sharma",
                        signedByStoreManager = "Sanjay Gupta",
                        date = "18 Jun 2026"
                    )
                )
            ),
            PurchaseOrder(
                id = "PO-2026-882",
                date = "28 Jun 2026",
                items = "400 Bags Zinc Sulphate Monohydrate, 20 Bags Copper Sulphate",
                orderItems = listOf(
                    PurchaseOrderItem("Zinc Sulphate Monohydrate", 400, "Bags", 450.0),
                    PurchaseOrderItem("Copper Sulphate Crystals", 20, "Bags", 750.0)
                ),
                amount = 195000.0,
                status = "Final Submitted",
                paymentStatus = "Awaiting Bill",
                challans = listOf(
                    DeliveryChallan(
                        id = "CH-101",
                        fileName = "challan_zinc_sulphate.pdf",
                        signedByPurchaseManager = "Vikrant Sharma",
                        signedByStoreManager = "Sanjay Gupta",
                        date = "30 Jun 2026"
                    ),
                    DeliveryChallan(
                        id = "CH-102",
                        fileName = "challan_copper_sulphate.pdf",
                        signedByPurchaseManager = "Vikrant Sharma",
                        signedByStoreManager = "Sanjay Gupta",
                        date = "02 Jul 2026"
                    )
                )
            ),
            PurchaseOrder(
                id = "PO-2026-883",
                date = "05 Jul 2026",
                items = "150 Bags Organic Vermicompost, 100 Bags Urea",
                orderItems = listOf(
                    PurchaseOrderItem("Organic Vermicompost", 150, "Bags", 300.0),
                    PurchaseOrderItem("Urea (Neem Coated)", 100, "Bags", 200.0)
                ),
                amount = 65000.0,
                status = "In Process",
                paymentStatus = "In Process",
                challans = listOf(
                    DeliveryChallan(
                        id = "CH-201",
                        fileName = "vermicompost_receipt.pdf",
                        signedByPurchaseManager = "Vikrant Sharma",
                        signedByStoreManager = "Sanjay Gupta",
                        date = "08 Jul 2026"
                    )
                )
            ),
            PurchaseOrder(
                id = "PO-2026-884",
                date = "18 Jul 2026",
                items = "250 Bags Diammonium Phosphate (DAP), 50 Bags Potash",
                orderItems = listOf(
                    PurchaseOrderItem("Diammonium Phosphate (DAP)", 250, "Bags", 1100.0),
                    PurchaseOrderItem("Muriate of Potash (MOP)", 50, "Bags", 700.0)
                ),
                amount = 310000.0,
                status = "Pending",
                paymentStatus = "N/A",
                challans = emptyList()
            )
        )
    )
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
