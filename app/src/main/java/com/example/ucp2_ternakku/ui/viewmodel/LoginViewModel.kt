package com.example.ucp2_ternakku.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2_ternakku.data.remote.model.UserDto
import com.example.ucp2_ternakku.data.repository.AuthRepository
import com.example.ucp2_ternakku.data.repository.Resource
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface LoginUiState {
    data object Idle : LoginUiState
    data object Loading : LoginUiState
    data class Success(val user: UserDto) : LoginUiState
    data class Error(val message: String) : LoginUiState
}

data class LoginFormState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null
)

sealed interface LoginEvent {
    data object NavigateToCatalog : LoginEvent
}

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _formState = MutableStateFlow(LoginFormState())
    val formState: StateFlow<LoginFormState> = _formState.asStateFlow()

    private val _events = MutableSharedFlow<LoginEvent>()
    val events: SharedFlow<LoginEvent> = _events.asSharedFlow()

    fun onEmailChange(value: String) {
        _formState.update { it.copy(email = value, emailError = null) }
        if (_uiState.value is LoginUiState.Error) {
            _uiState.value = LoginUiState.Idle
        }
    }

    fun onPasswordChange(value: String) {
        _formState.update { it.copy(password = value, passwordError = null) }
        if (_uiState.value is LoginUiState.Error) {
            _uiState.value = LoginUiState.Idle
        }
    }

    fun login() {
        val current = _formState.value
        val trimmedEmail = current.email.trim()

        val emailError = when {
            trimmedEmail.isBlank() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> "Format email tidak valid"
            else -> null
        }

        val passwordError = when {
            current.password.isBlank() -> "Password wajib diisi"
            current.password.length < 6 -> "Password minimal 6 karakter"
            else -> null
        }

        if (emailError != null || passwordError != null) {
            _formState.update {
                it.copy(emailError = emailError, passwordError = passwordError)
            }
            return
        }

        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            when (val result = authRepository.login(trimmedEmail, current.password)) {
                is Resource.Success -> {
                    _uiState.value = LoginUiState.Success(result.data)
                    _events.emit(LoginEvent.NavigateToCatalog)
                }
                is Resource.Error -> {
                    _uiState.value = LoginUiState.Error(result.message)
                }
            }
        }
    }
}
