package com.example.ucp2_ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2_ternakku.data.remote.model.HewanDto
import com.example.ucp2_ternakku.data.repository.AuthRepository
import com.example.ucp2_ternakku.data.repository.HewanRepository
import com.example.ucp2_ternakku.data.repository.Resource
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CatalogUiState {
    data object Loading : CatalogUiState
    data class Success(
        val items: List<HewanDto>,
        val totalCount: Int,
        val availableCount: Int,
        val soldCount: Int
    ) : CatalogUiState
    data class Error(val message: String) : CatalogUiState
}

sealed interface CatalogEvent {
    data object LoggedOut : CatalogEvent
    data class SessionExpired(val message: String) : CatalogEvent
    data class ShowMessage(val message: String) : CatalogEvent
}

class CatalogViewModel(
    private val hewanRepository: HewanRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _rawState = MutableStateFlow<RawCatalogState>(RawCatalogState.Loading)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedStatus = MutableStateFlow<String?>(null)
    val selectedStatus: StateFlow<String?> = _selectedStatus.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    val username: StateFlow<String> = authRepository.usernameFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ""
        ).let { flow ->
            combine(flow) { values -> values[0].orEmpty() }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ""
            )
        }

    val uiState: StateFlow<CatalogUiState> = combine(
        _rawState,
        _searchQuery,
        _selectedStatus
    ) { raw, query, statusFilter ->
        when (raw) {
            is RawCatalogState.Loading -> CatalogUiState.Loading
            is RawCatalogState.Error -> CatalogUiState.Error(raw.message)
            is RawCatalogState.Loaded -> {
                val trimmedQuery = query.trim().lowercase()
                val filtered = raw.items.filter { hewan ->
                    val matchesStatus = statusFilter == null ||
                        hewan.status.equals(statusFilter, ignoreCase = true)
                    val matchesQuery = trimmedQuery.isEmpty() ||
                        hewan.nama.lowercase().contains(trimmedQuery) ||
                        hewan.jenis.lowercase().contains(trimmedQuery) ||
                        hewan.status.lowercase().contains(trimmedQuery) ||
                        hewan.id.toString() == trimmedQuery
                    matchesStatus && matchesQuery
                }
                val available = raw.items.count {
                    it.status.equals(HewanDto.STATUS_TERSEDIA, ignoreCase = true)
                }
                val sold = raw.items.count {
                    it.status.equals(HewanDto.STATUS_TERJUAL, ignoreCase = true)
                }
                CatalogUiState.Success(
                    items = filtered,
                    totalCount = raw.items.size,
                    availableCount = available,
                    soldCount = sold
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CatalogUiState.Loading
    )

    private val _events = MutableSharedFlow<CatalogEvent>()
    val events: SharedFlow<CatalogEvent> = _events.asSharedFlow()

    init {
        loadCatalog(isRefresh = false)
    }

    fun loadCatalog(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) {
                _isRefreshing.value = true
            } else if (_rawState.value !is RawCatalogState.Loaded) {
                _rawState.value = RawCatalogState.Loading
            }

            when (val result = hewanRepository.getAllHewan()) {
                is Resource.Success -> {
                    _rawState.value = RawCatalogState.Loaded(result.data)
                }
                is Resource.Error -> {
                    if (result.isUnauthorized) {
                        _events.emit(CatalogEvent.SessionExpired(result.message))
                    } else if (isRefresh && _rawState.value is RawCatalogState.Loaded) {
                        _events.emit(CatalogEvent.ShowMessage(result.message))
                    } else {
                        _rawState.value = RawCatalogState.Error(result.message)
                    }
                }
            }
            _isRefreshing.value = false
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onStatusFilterChange(status: String?) {
        _selectedStatus.value = status
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedStatus.value = null
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _events.emit(CatalogEvent.LoggedOut)
        }
    }

    private sealed interface RawCatalogState {
        data object Loading : RawCatalogState
        data class Loaded(val items: List<HewanDto>) : RawCatalogState
        data class Error(val message: String) : RawCatalogState
    }
}
