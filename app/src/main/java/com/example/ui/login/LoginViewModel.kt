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

class LoginViewModel(private val loginUseCase: LoginUseCase) : ViewModel() {

    private val _selectedRole = MutableStateFlow(UserRole.SUPPLIER)
    val selectedRole: StateFlow<UserRole> = _selectedRole.asStateFlow()

    private val _username = MutableStateFlow("")
    val username: StateFlow<String> = _username.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _isPasswordVisible = MutableStateFlow(false)
    val isPasswordVisible: StateFlow<Boolean> = _isPasswordVisible.asStateFlow()

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun updateRole(role: UserRole) {
        _selectedRole.value = role
        // Keep inputs clean or let them be, but we can clear errors
        clearError()
    }

    fun updateUsername(name: String) {
        _username.value = name
        clearError()
    }

    fun updatePassword(pass: String) {
        _password.value = pass
        clearError()
    }

    fun togglePasswordVisibility() {
        _isPasswordVisible.value = !_isPasswordVisible.value
    }

    fun autoFillDemoCredentials() {
        viewModelScope.launch {
            val creds = loginUseCase.getDemoCredentials(_selectedRole.value)
            _username.value = creds.first
            _password.value = creds.second
        }
    }

    fun clearError() {
        if (_uiState.value is LoginUiState.Error) {
            _uiState.value = LoginUiState.Idle
        }
    }

    fun login() {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            val result = loginUseCase(
                userRole = _selectedRole.value,
                username = _username.value,
                password = _password.value
            )
            result.onSuccess { user ->
                _uiState.value = LoginUiState.Success(user)
            }
            result.onFailure { exception ->
                _uiState.value = LoginUiState.Error(exception.message ?: "Authentication failed")
            }
        }
    }

    fun resetState() {
        _uiState.value = LoginUiState.Idle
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
