package com.example.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Product
import com.example.domain.model.PurchaseOrder
import com.example.domain.model.SupplierProfile
import com.example.domain.model.TimelineItem
import com.example.domain.usecase.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

data class DashboardScreenState(
    val products: List<Product> = emptyList(),
    val purchaseOrders: List<PurchaseOrder> = emptyList(),
    val supplierProfile: SupplierProfile = SupplierProfile("", "", "", "", "", "", "", "", ""),
    val isLoading: Boolean = false
)

class DashboardViewModel(
    private val getProductsUseCase: GetProductsUseCase,
    private val refreshProductsUseCase: RefreshProductsUseCase,
    private val addProductUseCase: AddProductUseCase,
    private val getPurchaseOrdersUseCase: GetPurchaseOrdersUseCase,
    private val refreshPurchaseOrdersUseCase: RefreshPurchaseOrdersUseCase,
    private val getSupplierProfileUseCase: GetSupplierProfileUseCase,
    private val uploadChallanUseCase: UploadChallanUseCase,
    private val generateBillUseCase: GenerateBillUseCase,
    private val updateSupplierProfileUseCase: UpdateSupplierProfileUseCase,
    private val getSupplierTimelineUseCase: GetSupplierTimelineUseCase,
    private val updateStockUseCase: UpdateStockUseCase
) : ViewModel() {

    init {
      //  refreshProducts()
    }

    fun refreshProducts(supplierId: Int? = null) {
        viewModelScope.launch {
            refreshProductsUseCase(supplierId)
        }
    }

    fun refreshPurchaseOrders(supplierId: Int? = null) {
        viewModelScope.launch {
            refreshPurchaseOrdersUseCase(supplierId)
        }
    }

    val screenState: StateFlow<DashboardScreenState> = combine(
        getProductsUseCase(),
        getPurchaseOrdersUseCase(),
        getSupplierProfileUseCase()
    ) { products, purchaseOrders, supplierProfile ->
        DashboardScreenState(
            products = products,
            purchaseOrders = purchaseOrders,
            supplierProfile = supplierProfile
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardScreenState()
    )

    private val _errorFlow = MutableSharedFlow<String>()
    val errorFlow: SharedFlow<String> = _errorFlow.asSharedFlow()

    private val _successFlow = MutableSharedFlow<String>()
    val successFlow: SharedFlow<String> = _successFlow.asSharedFlow()

    private val _generatingBillOrderId = MutableStateFlow<String?>(null)
    val generatingBillOrderId: StateFlow<String?> = _generatingBillOrderId.asStateFlow()

    fun addProduct(name: String, category: String, priceStr: String, stockStr: String, supplierName: String) {
        viewModelScope.launch {
            val price = priceStr.toDoubleOrNull() ?: 0.0
            val stock = stockStr.toIntOrNull() ?: 0
            val newProduct = Product(
                id = "PROD-${System.currentTimeMillis() % 10000}",
                name = name,
                category = category,
                price = price,
                stock = stock,
                supplierName = supplierName,
                isApproved = false
            )
            addProductUseCase(newProduct).onSuccess {
                _successFlow.emit("Product submitted successfully for approval!")
            }.onFailure {
                _errorFlow.emit(it.message ?: "Failed to submit product")
            }
        }
    }

    fun uploadChallan(orderId: String, fileName: String, pmName: String, smName: String) {
        viewModelScope.launch {
            uploadChallanUseCase(orderId, fileName, pmName, smName).onSuccess {
                _successFlow.emit("Delivery Challan uploaded successfully!")
            }.onFailure {
                _errorFlow.emit(it.message ?: "Failed to upload challan")
            }
        }
    }

    fun generateBill(orderId: String, invoiceNo: String? = null, onResult: ((Result<String>) -> Unit)? = null) {
        viewModelScope.launch {
            _generatingBillOrderId.value = orderId
            val finalInvoiceNo = if (invoiceNo.isNullOrBlank()) {
                "INV${System.currentTimeMillis()}"
            } else {
                invoiceNo.trim()
            }
            val result = generateBillUseCase(orderId, finalInvoiceNo)
            result.onSuccess { msg ->
                refreshPurchaseOrdersUseCase()
                _successFlow.emit(if (msg.isNotBlank()) msg else "Invoice number updated successfully.")
            }.onFailure { err ->
                _errorFlow.emit(err.message ?: "Failed to update invoice number")
            }
            _generatingBillOrderId.value = null
            onResult?.invoke(result)
        }
    }

    fun updateProfile(profile: SupplierProfile) {
        viewModelScope.launch {
            updateSupplierProfileUseCase(profile).onSuccess {
                _successFlow.emit("Supplier profile updated successfully!")
            }.onFailure {
                _errorFlow.emit(it.message ?: "Failed to update profile")
            }
        }
    }

    fun getSupplierTimeline(
        supplierId: Int,
        productId: Int,
        packageId: Int,
        onResult: (Result<List<TimelineItem>>) -> Unit
    ) {
        viewModelScope.launch {
            val result = getSupplierTimelineUseCase(supplierId, productId, packageId)
            onResult(result)
        }
    }

    fun updateStock(
        supplierId: Int,
        productId: Int,
        packSize: Int,
        stockAvailable: Int,
        stockUpdateBy: String,
        onResult: (Result<String>) -> Unit
    ) {
        viewModelScope.launch {
            val result = updateStockUseCase(
                supplierId = supplierId,
                productId = productId,
                packSize = packSize,
                stockAvailable = stockAvailable,
                stockUpdateBy = stockUpdateBy
            )
            onResult(result)
        }
    }
}

class DashboardViewModelFactory(
    private val getProductsUseCase: GetProductsUseCase,
    private val refreshProductsUseCase: RefreshProductsUseCase,
    private val addProductUseCase: AddProductUseCase,
    private val getPurchaseOrdersUseCase: GetPurchaseOrdersUseCase,
    private val refreshPurchaseOrdersUseCase: RefreshPurchaseOrdersUseCase,
    private val getSupplierProfileUseCase: GetSupplierProfileUseCase,
    private val uploadChallanUseCase: UploadChallanUseCase,
    private val generateBillUseCase: GenerateBillUseCase,
    private val updateSupplierProfileUseCase: UpdateSupplierProfileUseCase,
    private val getSupplierTimelineUseCase: GetSupplierTimelineUseCase,
    private val updateStockUseCase: UpdateStockUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(
                getProductsUseCase,
                refreshProductsUseCase,
                addProductUseCase,
                getPurchaseOrdersUseCase,
                refreshPurchaseOrdersUseCase,
                getSupplierProfileUseCase,
                uploadChallanUseCase,
                generateBillUseCase,
                updateSupplierProfileUseCase,
                getSupplierTimelineUseCase,
                updateStockUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
