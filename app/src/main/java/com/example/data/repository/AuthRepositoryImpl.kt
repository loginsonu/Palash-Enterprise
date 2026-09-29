package com.example.data.repository

import android.content.Context
import com.example.data.api.AuthApiService
import com.example.data.api.RetrofitClient
import com.example.data.api.model.FCMTokenGenerationRequest
import com.example.data.api.model.FcmTokenRegisterResponse
import com.example.data.api.model.LoginRequest
import com.example.data.api.model.LoginResponse
import com.example.data.local.UserSessionDataStore
import com.example.domain.model.User
import com.example.domain.model.UserRole
import com.example.domain.repository.AuthRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class AuthRepositoryImpl(
    private val context: Context,
    private val apiService: AuthApiService = RetrofitClient.authApiService
) : AuthRepository {
    private val userSessionDataStore = UserSessionDataStore(context)

    override suspend fun login(
        userRole: UserRole,
        username: String,
        password: String
    ): Result<User> = withContext(Dispatchers.IO) {
        val trimmedMobileNumber = username.trim()

        try {
            val response = apiService.login(
                LoginRequest(
                    mobileNumber = trimmedMobileNumber,
                    password = password
                )
            )

            if (response.isSuccessful) {
                val loginResponse = response.body()
                if (loginResponse != null && loginResponse.success) {
                    val supplier = loginResponse.supplier
                    val fullName = supplier?.name ?: "Supplier"
                    val email = supplier?.email ?: "supplier@palashagro.com"
                    val address = supplier?.address ?: "Jamshedpur"
                    val status = supplier?.status ?: "Active"
                    val mobileNumber = supplier?.mobileNumber ?: trimmedMobileNumber
                    val bankName = supplier?.bankName ?: ""
                    val bankAccount = supplier?.accountNo ?: ""
                    val bankIfsc = supplier?.ifscCode ?: ""

                    val user = User(
                        username = mobileNumber,
                        role = userRole,
                        fullName = fullName,
                        email = email,
                        address = address,
                        status = status,
                        id = supplier?.id,
                        phoneNumber = mobileNumber,
                        gstNumber = "GSTIN-27AABCP1234F1Z5",
                        bankName = bankName,
                        bankAccount = bankAccount,
                        bankIfsc = bankIfsc
                    )

                    userSessionDataStore.saveUser(user)

                    // Update SupplierStore supplierId and profile so profile & products reflect fetched API data
                    SupplierStore.setCurrentSupplierId(supplier?.id)
                    SupplierStore.updateProfile(
                        SupplierProfile(
                            companyName = fullName,
                            gstNumber = "GSTIN-27AABCP1234F1Z5",
                            contactPerson = fullName,
                            phone = mobileNumber,
                            email = email,
                            address = address,
                            bankName = bankName,
                            bankAccount = bankAccount,
                            bankIfsc = bankIfsc
                        )
                    )

                    Result.success(user)
                } else {
                    val errorMessage = loginResponse?.message ?: "Login failed"
                    Result.failure(Exception(errorMessage))
                }
            } else {
                val errorBodyString = response.errorBody()?.string()
                val parsedErrorMessage = parseErrorMessage(errorBodyString) ?: "Login failed with code ${response.code()}"
                Result.failure(Exception(parsedErrorMessage))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Failed to connect to login API server"))
        }
    }


    override suspend fun registerFCMToken(
        token: String,
        userId: Int,
        deviceName: String
    ): Result<FcmTokenRegisterResponse> = withContext(Dispatchers.IO) {

        try {
            val response = apiService.registerDevice(
                FCMTokenGenerationRequest(
                    supplierId = userId,
                    fcmToken = token,
                    deviceName = deviceName
                )
            )

            if (response.isSuccessful) {
                val response = response.body()
                if (response != null && response.success) {

                    val finalResponse = FcmTokenRegisterResponse(
                        success = true,
                        message = response.message
                    )
                    Result.success(finalResponse)
                } else {
                    val errorMessage = response?.message ?: "token registration failed at server"
                    Result.failure(Exception(errorMessage))
                }
            } else {
                val errorBodyString = response.errorBody()?.string()
                val parsedErrorMessage = parseErrorMessage(errorBodyString) ?: "token registration failed at server with code ${response.code()}"
                Result.failure(Exception(parsedErrorMessage))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Failed to connect API server"))
        }
    }

    override fun getCurrentUser(): Flow<User?> {
        return userSessionDataStore.currentUser
    }

    private fun parseErrorMessage(errorJson: String?): String? {
        if (errorJson.isNullOrBlank()) return null
        return try {
            val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
            val adapter = moshi.adapter(LoginResponse::class.java)
            val errResponse = adapter.fromJson(errorJson)
            errResponse?.message
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun getDemoCredentials(role: UserRole): Pair<String, String> {
        return Pair("8083115371", "9031788999")
    }
}
