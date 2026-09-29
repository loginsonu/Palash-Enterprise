package com.example.ui.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.User
import com.example.domain.model.UserRole
import com.example.domain.usecase.LoginUseCase
import com.example.firebase.FcmTokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface LoginUiState {
    object Idle : LoginUiState
    object Loading : LoginUiState

    data class Success(val user: User) : LoginUiState
    data class Error(val message: String) : LoginUiState
}

data class LoginScreenState(
    val selectedRole: UserRole = UserRole.SUPPLIER,
    val username: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val loginUiState: LoginUiState = LoginUiState.Idle
)

class LoginViewModel(private val loginUseCase: LoginUseCase) : ViewModel() {

    private val _screenState = MutableStateFlow(LoginScreenState())
    val screenState: StateFlow<LoginScreenState> = _screenState.asStateFlow()

    init {
       // observeCurrentUser()
    }

//    private fun observeCurrentUser() {
//        _screenState.update { it.copy(loginUiState = LoginUiState.LoadingSession) }
//        viewModelScope.launch {
//            loginUseCase.getCurrentUser().collect { user ->
//
//                user?.let { finUser->
//
//                    SupplierStore.setCurrentSupplierId(finUser.id)
//                    SupplierStore.updateProfile(
//                        SupplierProfile(
//                            companyName = finUser.fullName,
//                            gstNumber = "GSTIN-27AABCP1234F1Z5",
//                            contactPerson = finUser.fullName,
//                            phone = finUser.phoneNumber,
//                            email = finUser.email,
//                            address = finUser.address,
//                            bankName = finUser.bankName,
//                            bankAccount = finUser.bankAccount,
//                            bankIfsc = finUser.bankIfsc
//                        )
//                    )
//                    _screenState.update { it.copy(
//                        loginUiState = LoginUiState.Success(finUser)
//                    ) }
//                }
//
//
//            }
//        }
//    }

    fun updateRole(role: UserRole) {
        _screenState.update { it.copy(selectedRole = role) }
        clearError()
    }

    fun updateUsername(name: String) {
        _screenState.update { it.copy(username = name) }
        clearError()
    }

    fun updatePassword(pass: String) {
        _screenState.update { it.copy(password = pass) }
        clearError()
    }

    fun togglePasswordVisibility() {
        _screenState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun autoFillDemoCredentials() {
        viewModelScope.launch {
            val creds = loginUseCase.getDemoCredentials(_screenState.value.selectedRole)
            _screenState.update { it.copy(username = creds.first, password = creds.second) }
        }
    }

    fun clearError() {
        if (_screenState.value.loginUiState is LoginUiState.Error) {
            _screenState.update { it.copy(loginUiState = LoginUiState.Idle) }
        }
    }

    fun login() {
        viewModelScope.launch {
            _screenState.update { it.copy(loginUiState = LoginUiState.Loading) }
            val result = loginUseCase(
                userRole = _screenState.value.selectedRole,
                username = _screenState.value.username,
                password = _screenState.value.password
            )
            result.onSuccess { user ->
                _screenState.update { it.copy(loginUiState = LoginUiState.Success(user)) }

                 registerFcmToken(user.id?:0)
            }
            result.onFailure { exception ->
                _screenState.update { it.copy(loginUiState = LoginUiState.Error(exception.message ?: "Authentication failed")) }
            }
        }
    }

    fun resetState() {
        _screenState.update { it.copy(loginUiState = LoginUiState.Idle) }
    }

    private fun registerFcmToken(
        userId: Int
    ) {

        FcmTokenManager.getToken(

            onSuccess = { token ->

                viewModelScope.launch {

                    val result =
                        loginUseCase.registerFCMToken(
                            token = token,
                            userId = userId,
                        )

                    result.onSuccess {

                        Log.d(
                            "FCM",
                            "FCM token registered successfully"
                        )
                    }

                    result.onFailure { exception ->

                        Log.e(
                            "FCM",
                            "FCM token registration failed",
                            exception
                        )
                    }
                }
            },

            onFailure = { exception ->

                Log.e(
                    "FCM",
                    "Failed to get FCM token",
                    exception
                )
            }
        )
    }
}




// Factory for providing LoginViewModel with dependencies directly
class LoginViewModelFactory(private val loginUseCase: LoginUseCase) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginViewModel(loginUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
