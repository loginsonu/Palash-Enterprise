package com.example.di

import android.content.Context
import com.example.data.local.UserSessionDataStore
import com.example.data.repository.AuthRepositoryImpl
import com.example.data.repository.ProductRepositoryImpl
import com.example.data.repository.PurchaseOrderRepositoryImpl
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.ProductRepository
import com.example.domain.repository.PurchaseOrderRepository
import com.example.domain.usecase.*

interface AppContainer {
    val authRepository: AuthRepository
    val loginUseCase: LoginUseCase
    val productRepository: ProductRepository
    val purchaseOrderRepository: PurchaseOrderRepository
    val getProductsUseCase: GetProductsUseCase
    val refreshProductsUseCase: RefreshProductsUseCase
    val addProductUseCase: AddProductUseCase
    val getPurchaseOrdersUseCase: GetPurchaseOrdersUseCase
    val refreshPurchaseOrdersUseCase: RefreshPurchaseOrdersUseCase
    val getSupplierProfileUseCase: GetSupplierProfileUseCase
    val uploadChallanUseCase: UploadChallanUseCase
    val acceptOrderUseCase: AcceptOrderUseCase
    val dispatchOrderUseCase: DispatchOrderUseCase
    val generateBillUseCase: GenerateBillUseCase
    val updateSupplierProfileUseCase: UpdateSupplierProfileUseCase
    val getSupplierTimelineUseCase: GetSupplierTimelineUseCase
    val updateStockUseCase: UpdateStockUseCase
}

class AppContainerImpl(
    private val context: Context
) : AppContainer {
    override val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(context)
    }
    override val loginUseCase: LoginUseCase by lazy {
        LoginUseCase(authRepository)
    }
    override val productRepository: ProductRepository by lazy {
        ProductRepositoryImpl()
    }
    override val purchaseOrderRepository: PurchaseOrderRepository by lazy {
        PurchaseOrderRepositoryImpl(
            userSessionDataStore = UserSessionDataStore(context)
        )
    }
    override val getProductsUseCase: GetProductsUseCase by lazy {
        GetProductsUseCase(productRepository)
    }
    override val refreshProductsUseCase: RefreshProductsUseCase by lazy {
        RefreshProductsUseCase(productRepository)
    }
    override val addProductUseCase: AddProductUseCase by lazy {
        AddProductUseCase(productRepository)
    }
    override val getPurchaseOrdersUseCase: GetPurchaseOrdersUseCase by lazy {
        GetPurchaseOrdersUseCase(purchaseOrderRepository)
    }
    override val refreshPurchaseOrdersUseCase: RefreshPurchaseOrdersUseCase by lazy {
        RefreshPurchaseOrdersUseCase(purchaseOrderRepository)
    }
    override val getSupplierProfileUseCase: GetSupplierProfileUseCase by lazy {
        GetSupplierProfileUseCase(purchaseOrderRepository)
    }
    override val uploadChallanUseCase: UploadChallanUseCase by lazy {
        UploadChallanUseCase(purchaseOrderRepository)
    }
    override val acceptOrderUseCase: AcceptOrderUseCase by lazy {
        AcceptOrderUseCase(purchaseOrderRepository)
    }
    override val dispatchOrderUseCase: DispatchOrderUseCase by lazy {
        DispatchOrderUseCase(purchaseOrderRepository)
    }
    override val generateBillUseCase: GenerateBillUseCase by lazy {
        GenerateBillUseCase(purchaseOrderRepository)
    }
    override val updateSupplierProfileUseCase: UpdateSupplierProfileUseCase by lazy {
        UpdateSupplierProfileUseCase(purchaseOrderRepository)
    }
    override val getSupplierTimelineUseCase: GetSupplierTimelineUseCase by lazy {
        GetSupplierTimelineUseCase(productRepository)
    }
    override val updateStockUseCase: UpdateStockUseCase by lazy {
        UpdateStockUseCase(productRepository)
    }
}
