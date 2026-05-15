package com.example.proyectointegrador.ui.reports.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.proyectointegrador.core.UiState
import com.example.proyectointegrador.core.appContainer
import com.example.proyectointegrador.data.auth.AuthRepository
import com.example.proyectointegrador.data.repository.ReportRepository
import com.example.proyectointegrador.domain.model.Reporte
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReportListViewModel(
    private val reportRepository: ReportRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Reporte>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Reporte>>> = _state.asStateFlow()

    private val _loggedOut = MutableStateFlow(false)
    val loggedOut: StateFlow<Boolean> = _loggedOut.asStateFlow()

    init { refresh() }

    fun refresh() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            reportRepository.list().fold(
                onSuccess = { _state.value = UiState.Success(it) },
                onFailure = {
                    _state.value = UiState.Error(it.message ?: "No se pudieron cargar los reportes")
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _loggedOut.value = true
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                ReportListViewModel(container.reportRepository, container.authRepository)
            }
        }
    }
}
