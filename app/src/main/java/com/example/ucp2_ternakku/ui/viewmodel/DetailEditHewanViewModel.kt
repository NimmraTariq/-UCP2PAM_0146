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

sealed interface DetailHewanUiState {
    data object Loading : DetailHewanUiState
    data class Success(val hewan: HewanDto) : DetailHewanUiState
    data class Error(val message: String) : DetailHewanUiState
}

sealed interface DetailActionState {
    data object Idle : DetailActionState
    data object Saving : DetailActionState
    data object Deleting : DetailActionState
    data class Error(val message: String) : DetailActionState
}

sealed interface DetailHewanEvent {
    data class Updated(val message: String) : DetailHewanEvent
    data class Deleted(val message: String) : DetailHewanEvent
    data class SessionExpired(val message: String) : DetailHewanEvent
}

class DetailEditHewanViewModel(
    private val hewanId: Int,
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailHewanUiState>(DetailHewanUiState.Loading)
    val uiState: StateFlow<DetailHewanUiState> = _uiState.asStateFlow()

    private val _actionState = MutableStateFlow<DetailActionState>(DetailActionState.Idle)
    val actionState: StateFlow<DetailActionState> = _actionState.asStateFlow()

    private val _formState = MutableStateFlow(HewanFormState())
    val formState: StateFlow<HewanFormState> = _formState.asStateFlow()

    private val _isEditMode = MutableStateFlow(false)
    val isEditMode: StateFlow<Boolean> = _isEditMode.asStateFlow()

    private val _events = MutableSharedFlow<DetailHewanEvent>()
    val events: SharedFlow<DetailHewanEvent> = _events.asSharedFlow()

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {
            _uiState.value = DetailHewanUiState.Loading
            when (val result = hewanRepository.getHewanById(hewanId)) {
                is Resource.Success -> {
                    val hewan = result.data
                    _uiState.value = DetailHewanUiState.Success(hewan)
                    populateForm(hewan)
                }
                is Resource.Error -> {
                    if (result.isUnauthorized) {
                        _events.emit(DetailHewanEvent.SessionExpired(result.message))
                    } else {
                        _uiState.value = DetailHewanUiState.Error(result.message)
                    }
                }
            }
        }
    }

    private fun populateForm(hewan: HewanDto) {
        _formState.value = HewanFormState(
            nama = hewan.nama,
            jenis = hewan.jenis,
            tanggalLahir = hewan.tanggalLahir.orEmpty(),
            harga = hewan.harga.toString(),
            status = hewan.status
        )
    }

    fun enterEditMode() {
        val current = _uiState.value
        if (current is DetailHewanUiState.Success) {
            populateForm(current.hewan)
        }
        _actionState.value = DetailActionState.Idle
        _isEditMode.value = true
    }

    fun cancelEditMode() {
        val current = _uiState.value
        if (current is DetailHewanUiState.Success) {
            populateForm(current.hewan)
        }
        _actionState.value = DetailActionState.Idle
        _isEditMode.value = false
    }

    fun onNamaChange(value: String) {
        _formState.update { it.copy(nama = value, namaError = null) }
        clearActionError()
    }

    fun onJenisChange(value: String) {
        _formState.update { it.copy(jenis = value, jenisError = null) }
        clearActionError()
    }

    fun onTanggalLahirChange(value: String) {
        _formState.update { it.copy(tanggalLahir = value, tanggalLahirError = null) }
        clearActionError()
    }

    fun onHargaChange(value: String) {
        val digits = value.filter { it.isDigit() }
        _formState.update { it.copy(harga = digits, hargaError = null) }
        clearActionError()
    }

    fun onStatusChange(value: String) {
        _formState.update { it.copy(status = value) }
        clearActionError()
    }

    private fun clearActionError() {
        if (_actionState.value is DetailActionState.Error) {
            _actionState.value = DetailActionState.Idle
        }
    }

    fun updateHewan() {
        val (validated, request) = HewanFormValidator.validate(_formState.value)
        _formState.value = validated
        if (request == null) return

        viewModelScope.launch {
            _actionState.value = DetailActionState.Saving
            when (val result = hewanRepository.updateHewan(hewanId, request)) {
                is Resource.Success -> {
                    _uiState.value = DetailHewanUiState.Success(result.data)
                    populateForm(result.data)
                    _isEditMode.value = false
                    _actionState.value = DetailActionState.Idle
                    _events.emit(
                        DetailHewanEvent.Updated(result.message ?: "Data hewan berhasil diperbarui")
                    )
                }
                is Resource.Error -> {
                    _actionState.value = DetailActionState.Idle
                    if (result.isUnauthorized) {
                        _events.emit(DetailHewanEvent.SessionExpired(result.message))
                    } else {
                        _actionState.value = DetailActionState.Error(result.message)
                    }
                }
            }
        }
    }

    fun deleteHewan() {
        viewModelScope.launch {
            _actionState.value = DetailActionState.Deleting
            when (val result = hewanRepository.deleteHewan(hewanId)) {
                is Resource.Success -> {
                    _actionState.value = DetailActionState.Idle
                    _events.emit(
                        DetailHewanEvent.Deleted(result.message ?: "Data hewan berhasil dihapus")
                    )
                }
                is Resource.Error -> {
                    _actionState.value = DetailActionState.Idle
                    if (result.isUnauthorized) {
                        _events.emit(DetailHewanEvent.SessionExpired(result.message))
                    } else {
                        _actionState.value = DetailActionState.Error(result.message)
                    }
                }
            }
        }
    }
}
