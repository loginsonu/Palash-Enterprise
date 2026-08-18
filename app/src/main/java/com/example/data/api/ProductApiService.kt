package com.example.data.api

import com.example.data.api.model.SupplierOrderPaymentDto
import com.example.data.api.model.SupplierProductDto
import com.example.data.api.model.SupplierTimelineResponseDto
import com.example.data.api.model.UpdateInvoiceRequestDto
import com.example.data.api.model.UpdateInvoiceResponseDto
import com.example.data.api.model.UpdateProfileRequestDto
import com.example.data.api.model.UpdateProfileResponseDto
import com.example.data.api.model.UpdateStockRequestDto
import com.example.data.api.model.UpdateStockResponseDto
import com.example.data.api.model.UpdateSupplierOrderRequestDto
import com.example.data.api.model.UpdateSupplierOrderResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface ProductApiService {
    @Headers("accept: */*")
    @GET("api/SupplierProductStatus/GetSupplierProductStatus")
    suspend fun getSupplierProductStatus(
        @Query("supplierId") supplierId: Int
    ): Response<List<SupplierProductDto>>

    @Headers("accept: */*", "Content-Type: application/json")
    @POST("api/SupplierProductStatus/UpdateStock")
    suspend fun updateStock(
        @Body request: UpdateStockRequestDto
    ): Response<UpdateStockResponseDto>

    @Headers("accept: */*", "Content-Type: application/json")
    @POST("api/SupplierProductStatus/UpdateSupplierProfile")
    suspend fun updateSupplierProfile(
        @Body request: UpdateProfileRequestDto
    ): Response<UpdateProfileResponseDto>

    @Headers("accept: */*")
    @GET("api/SupplierProductStatus/GetSupplierTimeline")
    suspend fun getSupplierTimeline(
        @Query("supplierId") supplierId: Int,
        @Query("productId") productId: Int,
        @Query("packageId") packageId: Int
    ): Response<SupplierTimelineResponseDto>

    @Headers("accept: */*")
    @GET("api/SupplierOrderPayment/GetSupplierOrderPayment")
    suspend fun getSupplierOrderPayment(
        @Query("Supplier") supplierId: Int
    ): Response<List<SupplierOrderPaymentDto>>

    @Headers("accept: */*", "Content-Type: application/json")
    @POST("api/SupplierProductStatus/UpdateInvoice")
    suspend fun updateInvoice(
        @Body request: UpdateInvoiceRequestDto
    ): Response<UpdateInvoiceResponseDto>

    @Headers("accept: */*", "Content-Type: application/json")
    @POST("api/SupplierProductStatus/UpdateSupplierOrder")
    suspend fun updateSupplierOrder(
        @Body request: UpdateSupplierOrderRequestDto
    ): Response<UpdateSupplierOrderResponseDto>
}

