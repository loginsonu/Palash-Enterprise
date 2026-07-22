package com.example.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.User
import com.example.domain.model.UserRole
import com.example.domain.usecase.LoginUseCase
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
            }
            result.onFailure { exception ->
                _screenState.update { it.copy(loginUiState = LoginUiState.Error(exception.message ?: "Authentication failed")) }
            }
        }
    }

    fun resetState() {
        _screenState.update { it.copy(loginUiState = LoginUiState.Idle) }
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
