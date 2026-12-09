package com.example.ucp2_ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ucp2_ternakku.di.AppContainer

class TernakViewModelFactory(
    private val container: AppContainer,
    private val hewanId: Int? = null
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(LoginViewModel::class.java) -> {
                LoginViewModel(container.authRepository) as T
            }
            modelClass.isAssignableFrom(RegisterViewModel::class.java) -> {
                RegisterViewModel(container.authRepository) as T
            }
            modelClass.isAssignableFrom(CatalogViewModel::class.java) -> {
                CatalogViewModel(container.hewanRepository, container.authRepository) as T
            }
            modelClass.isAssignableFrom(AddHewanViewModel::class.java) -> {
                AddHewanViewModel(container.hewanRepository) as T
            }
            modelClass.isAssignableFrom(DetailEditHewanViewModel::class.java) -> {
                val targetId = requireNotNull(hewanId) { "hewanId is required for DetailEditHewanViewModel" }
                DetailEditHewanViewModel(targetId, container.hewanRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
