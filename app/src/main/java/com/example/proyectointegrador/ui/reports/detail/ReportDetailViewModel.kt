package com.example.proyectointegrador.ui.reports.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.proyectointegrador.core.Routes
import com.example.proyectointegrador.core.UiState
import com.example.proyectointegrador.core.appContainer
import com.example.proyectointegrador.data.repository.ReportRepository
import com.example.proyectointegrador.domain.model.Reporte
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReportDetailViewModel(
    private val reportRepository: ReportRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val reportId: String = savedStateHandle.get<String>(Routes.REPORT_DETAIL_ARG).orEmpty()

    private val _state = MutableStateFlow<UiState<Reporte>>(UiState.Loading)
    val state: StateFlow<UiState<Reporte>> = _state.asStateFlow()

    init { load() }

    fun load() {
        if (reportId.isBlank()) {
            _state.value = UiState.Error("Reporte no encontrado")
            return
        }
        _state.value = UiState.Loading
        viewModelScope.launch {
            reportRepository.get(reportId).fold(
                onSuccess = { _state.value = UiState.Success(it) },
                onFailure = {
                    _state.value = UiState.Error(it.message ?: "No se pudo cargar el reporte")
                }
            )
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                ReportDetailViewModel(
                    appContainer().reportRepository,
                    createSavedStateHandle()
                )
            }
        }
    }
}
