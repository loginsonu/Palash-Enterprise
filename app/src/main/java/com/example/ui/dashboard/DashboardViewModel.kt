package com.example.ui.dashboard

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Product
import com.example.domain.model.PurchaseOrder
import com.example.domain.model.SupplierProfile
import com.example.domain.model.TimelineItem
import com.example.domain.usecase.*
import com.example.firebase.DashboardEventBus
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
    val isLoading: Boolean = false,
    val isRefreshingProducts: Boolean = false,
    val isRefreshingPurchaseOrders: Boolean = false
)

class DashboardViewModel(
    private val getProductsUseCase: GetProductsUseCase,
    private val refreshProductsUseCase: RefreshProductsUseCase,
    private val addProductUseCase: AddProductUseCase,
    private val getPurchaseOrdersUseCase: GetPurchaseOrdersUseCase,
    private val refreshPurchaseOrdersUseCase: RefreshPurchaseOrdersUseCase,
    private val getSupplierProfileUseCase: GetSupplierProfileUseCase,
    private val uploadChallanUseCase: UploadChallanUseCase,
    private val acceptOrderUseCase: AcceptOrderUseCase,
    private val dispatchOrderUseCase: DispatchOrderUseCase,
    private val generateBillUseCase: GenerateBillUseCase,
    private val updateSupplierProfileUseCase: UpdateSupplierProfileUseCase,
    private val getSupplierTimelineUseCase: GetSupplierTimelineUseCase,
    private val updateStockUseCase: UpdateStockUseCase
) : ViewModel() {
    private val _isLoading = MutableStateFlow(false)
    init {
      //  refreshProducts()
        viewModelScope.launch {

            DashboardEventBus.newOrderEvent.collect { orderNo ->

                Log.d(
                    "DashboardVM",
                    "New order received: $orderNo"
                )

                refreshProducts()

                refreshPurchaseOrders()
            }
        }
    }

    fun refreshProducts(supplierId: Int? = null) {
        viewModelScope.launch {
            _isLoading.value = true

            try {
                val result = refreshProductsUseCase(supplierId)

                result.onSuccess { products ->
                    // Products are already updated through your products Flow,
                    // assuming repository/use case updates the local data.
                }.onFailure { error ->
                    _errorFlow.emit(
                        error.message ?: "Failed to refresh products"
                    )
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun refreshPurchaseOrders(supplierId: Int? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result=refreshPurchaseOrdersUseCase(supplierId)
                result.onSuccess { products ->
                    // Products are already updated through your products Flow,
                    // assuming repository/use case updates the local data.
                }.onFailure { error ->
                    _errorFlow.emit(
                        error.message ?: "Failed to refresh products"
                    )
                }
            }finally {
                _isLoading.value = false
            }
        }
    }

    val screenState: StateFlow<DashboardScreenState> = combine(
        getProductsUseCase(),
        getPurchaseOrdersUseCase(),
        getSupplierProfileUseCase(),
        _isLoading
    ) { products, purchaseOrders, supplierProfile,isLoading  ->
        DashboardScreenState(
            products = products,
            purchaseOrders = purchaseOrders,
            supplierProfile = supplierProfile,
            isLoading = isLoading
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

    private val _acceptingOrderId = MutableStateFlow<String?>(null)
    val acceptingOrderId: StateFlow<String?> = _acceptingOrderId.asStateFlow()

    private val _dispatchingOrderId = MutableStateFlow<String?>(null)
    val dispatchingOrderId: StateFlow<String?> = _dispatchingOrderId.asStateFlow()

    private val _generatingBillOrderId = MutableStateFlow<String?>(null)
    val generatingBillOrderId: StateFlow<String?> = _generatingBillOrderId.asStateFlow()

    fun acceptOrder(orderId: String, onResult: ((Result<String>) -> Unit)? = null) {
        viewModelScope.launch {
            _acceptingOrderId.value = orderId
            val result = acceptOrderUseCase(orderId)
            result.onSuccess { msg ->
                refreshPurchaseOrdersUseCase()
                _successFlow.emit(if (msg.isNotBlank()) msg else "Order accepted successfully.")
            }.onFailure { err ->
                _errorFlow.emit(err.message ?: "Failed to accept order")
            }
            _acceptingOrderId.value = null
            onResult?.invoke(result)
        }
    }

    fun dispatchOrder(orderId: String, onResult: ((Result<String>) -> Unit)? = null) {
        viewModelScope.launch {
            _dispatchingOrderId.value = orderId
            val result = dispatchOrderUseCase(orderId)
            result.onSuccess { msg ->
                refreshPurchaseOrdersUseCase()
                _successFlow.emit(if (msg.isNotBlank()) msg else "Order dispatched successfully.")
            }.onFailure { err ->
                _errorFlow.emit(err.message ?: "Failed to dispatch order")
            }
            _dispatchingOrderId.value = null
            onResult?.invoke(result)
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
                _successFlow.emit(if (msg.isNotBlank()) msg else "Order bill generated successfully.")
            }.onFailure { err ->
                _errorFlow.emit(err.message ?: "Failed to update order invoice")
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
    private val acceptOrderUseCase: AcceptOrderUseCase,
    private val dispatchOrderUseCase: DispatchOrderUseCase,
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
                acceptOrderUseCase,
                dispatchOrderUseCase,
                generateBillUseCase,
                updateSupplierProfileUseCase,
                getSupplierTimelineUseCase,
                updateStockUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
