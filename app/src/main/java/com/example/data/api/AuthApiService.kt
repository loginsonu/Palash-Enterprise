package com.example.data.api

import com.example.data.api.model.LoginRequest
import com.example.data.api.model.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface AuthApiService {
    @Headers(
        "accept: */*",
        "Content-Type: application/json"
    )
    @POST("api/SupplierLogin/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
}
