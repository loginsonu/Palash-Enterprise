package com.example.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Product
import com.example.domain.model.PurchaseOrder
import com.example.domain.model.SupplierProfile
import com.example.domain.usecase.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val getProductsUseCase: GetProductsUseCase,
    private val addProductUseCase: AddProductUseCase,
    private val getPurchaseOrdersUseCase: GetPurchaseOrdersUseCase,
    private val getSupplierProfileUseCase: GetSupplierProfileUseCase,
    private val uploadChallanUseCase: UploadChallanUseCase,
    private val generateBillUseCase: GenerateBillUseCase,
    private val updateSupplierProfileUseCase: UpdateSupplierProfileUseCase
) : ViewModel() {

    val products: StateFlow<List<Product>> = getProductsUseCase()
    val purchaseOrders: StateFlow<List<PurchaseOrder>> = getPurchaseOrdersUseCase()
    val supplierProfile: StateFlow<SupplierProfile> = getSupplierProfileUseCase()

    private val _errorFlow = MutableSharedFlow<String>()
    val errorFlow: SharedFlow<String> = _errorFlow.asSharedFlow()

    private val _successFlow = MutableSharedFlow<String>()
    val successFlow: SharedFlow<String> = _successFlow.asSharedFlow()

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

    fun generateBill(orderId: String, invoiceNo: String) {
        viewModelScope.launch {
            generateBillUseCase(orderId, invoiceNo).onSuccess {
                _successFlow.emit("Invoice submitted successfully! Awaiting payment processing.")
            }.onFailure {
                _errorFlow.emit(it.message ?: "Failed to submit invoice")
            }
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
}

class DashboardViewModelFactory(
    private val getProductsUseCase: GetProductsUseCase,
    private val addProductUseCase: AddProductUseCase,
    private val getPurchaseOrdersUseCase: GetPurchaseOrdersUseCase,
    private val getSupplierProfileUseCase: GetSupplierProfileUseCase,
    private val uploadChallanUseCase: UploadChallanUseCase,
    private val generateBillUseCase: GenerateBillUseCase,
    private val updateSupplierProfileUseCase: UpdateSupplierProfileUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(
                getProductsUseCase,
                addProductUseCase,
                getPurchaseOrdersUseCase,
                getSupplierProfileUseCase,
                uploadChallanUseCase,
                generateBillUseCase,
                updateSupplierProfileUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
