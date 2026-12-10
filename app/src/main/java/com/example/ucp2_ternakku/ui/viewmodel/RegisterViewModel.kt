package com.example.ucp2_ternakku.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

sealed interface RegisterUiState {
    data object Idle : RegisterUiState
    data object Loading : RegisterUiState
    data class Success(val message: String) : RegisterUiState
    data class Error(val message: String) : RegisterUiState
}

data class RegisterFormState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val usernameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null
)

sealed interface RegisterEvent {
    data class Registered(val message: String) : RegisterEvent
}

class RegisterViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<RegisterUiState>(RegisterUiState.Idle)
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _formState = MutableStateFlow(RegisterFormState())
    val formState: StateFlow<RegisterFormState> = _formState.asStateFlow()

    private val _events = MutableSharedFlow<RegisterEvent>()
    val events: SharedFlow<RegisterEvent> = _events.asSharedFlow()

    fun onUsernameChange(value: String) {
        _formState.update { it.copy(username = value, usernameError = null) }
        resetErrorIfNeeded()
    }

    fun onEmailChange(value: String) {
        _formState.update { it.copy(email = value, emailError = null) }
        resetErrorIfNeeded()
    }

    fun onPasswordChange(value: String) {
        _formState.update { it.copy(password = value, passwordError = null) }
        resetErrorIfNeeded()
    }

    fun onConfirmPasswordChange(value: String) {
        _formState.update { it.copy(confirmPassword = value, confirmPasswordError = null) }
        resetErrorIfNeeded()
    }

    private fun resetErrorIfNeeded() {
        if (_uiState.value is RegisterUiState.Error) {
            _uiState.value = RegisterUiState.Idle
        }
    }

    fun register() {
        val current = _formState.value
        val trimmedUsername = current.username.trim()
        val trimmedEmail = current.email.trim()

        val usernameRegex = Regex("^[a-zA-Z0-9]+$")
        val usernameError = when {
            trimmedUsername.isBlank() -> "Username wajib diisi"
            trimmedUsername.length < 3 -> "Username minimal 3 karakter"
            trimmedUsername.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            !usernameRegex.matches(trimmedUsername) -> "Username tidak boleh mengandung simbol atau karakter khusus"
            else -> null
        }

        val emailError = when {
            trimmedEmail.isBlank() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> "Format email tidak valid"
            else -> null
        }

        val passwordError = when {
            current.password.isBlank() -> "Password wajib diisi"
            current.password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }

        val confirmError = when {
            current.confirmPassword.isBlank() -> "Konfirmasi password wajib diisi"
            current.confirmPassword != current.password -> "Konfirmasi password tidak cocok"
            else -> null
        }

        if (usernameError != null || emailError != null || passwordError != null || confirmError != null) {
            _formState.update {
                it.copy(
                    usernameError = usernameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.value = RegisterUiState.Loading
            when (val result = authRepository.register(trimmedUsername, trimmedEmail, current.password)) {
                is Resource.Success -> {
                    val msg = result.message ?: "Registrasi berhasil. Silakan login."
                    _uiState.value = RegisterUiState.Success(msg)
                    _events.emit(RegisterEvent.Registered(msg))
                }
                is Resource.Error -> {
                    _uiState.value = RegisterUiState.Error(result.message)
                }
            }
        }
    }
}
