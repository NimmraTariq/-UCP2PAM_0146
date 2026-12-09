package com.example.ucp2_ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2_ternakku.data.remote.model.HewanDto
import com.example.ucp2_ternakku.data.repository.HewanRepository
import com.example.ucp2_ternakku.data.repository.Resource
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AddHewanUiState {
    data object Idle : AddHewanUiState
    data object Loading : AddHewanUiState
    data class Success(val hewan: HewanDto) : AddHewanUiState
    data class Error(val message: String) : AddHewanUiState
}

sealed interface AddHewanEvent {
    data class Created(val message: String) : AddHewanEvent
    data class SessionExpired(val message: String) : AddHewanEvent
}

class AddHewanViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AddHewanUiState>(AddHewanUiState.Idle)
    val uiState: StateFlow<AddHewanUiState> = _uiState.asStateFlow()

    private val _formState = MutableStateFlow(HewanFormState())
    val formState: StateFlow<HewanFormState> = _formState.asStateFlow()

    private val _events = MutableSharedFlow<AddHewanEvent>()
    val events: SharedFlow<AddHewanEvent> = _events.asSharedFlow()

    fun onNamaChange(value: String) {
        _formState.update { it.copy(nama = value, namaError = null) }
        clearErrorState()
    }

    fun onJenisChange(value: String) {
        _formState.update { it.copy(jenis = value, jenisError = null) }
        clearErrorState()
    }

    fun onTanggalLahirChange(value: String) {
        _formState.update { it.copy(tanggalLahir = value, tanggalLahirError = null) }
        clearErrorState()
    }

    fun onHargaChange(value: String) {
        val filtered = value.filter { it.isDigit() }
        _formState.update { it.copy(harga = filtered, hargaError = null) }
        clearErrorState()
    }

    fun onStatusChange(value: String) {
        _formState.update { it.copy(status = value) }
        clearErrorState()
    }

    private fun clearErrorState() {
        if (_uiState.value is AddHewanUiState.Error) {
            _uiState.value = AddHewanUiState.Idle
        }
    }

    fun submit() {
        val (validated, request) = HewanFormValidator.validate(_formState.value)
        _formState.value = validated
        if (request == null) return

        viewModelScope.launch {
            _uiState.value = AddHewanUiState.Loading
            when (val result = hewanRepository.createHewan(request)) {
                is Resource.Success -> {
                    _uiState.value = AddHewanUiState.Success(result.data)
                    _events.emit(
                        AddHewanEvent.Created(
                            result.message ?: "Data hewan berhasil ditambahkan!"
                        )
                    )
                }
                is Resource.Error -> {
                    if (result.isUnauthorized) {
                        _events.emit(AddHewanEvent.SessionExpired(result.message))
                    } else {
                        _uiState.value = AddHewanUiState.Error(result.message)
                    }
                }
            }
        }
    }
}
