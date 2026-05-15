package com.example.proyectointegrador.ui.reports.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.proyectointegrador.core.appContainer
import com.example.proyectointegrador.data.location.LocationProvider
import com.example.proyectointegrador.data.repository.ReportRepository
import com.example.proyectointegrador.domain.model.LatLng
import com.example.proyectointegrador.domain.model.Reporte
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class CreateReportUiState(
    val titulo: String = "",
    val descripcion: String = "",
    val photoPath: String? = null,
    val location: LatLng? = null,
    val loadingLocation: Boolean = false,
    val submitting: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
) {
    val canSubmit: Boolean
        get() = titulo.isNotBlank() &&
                descripcion.isNotBlank() &&
                photoPath != null &&
                location != null &&
                !submitting
}

class CreateReportViewModel(
    private val reportRepository: ReportRepository,
    private val locationProvider: LocationProvider
) : ViewModel() {

    private val _state = MutableStateFlow(CreateReportUiState())
    val state: StateFlow<CreateReportUiState> = _state.asStateFlow()

    fun onTituloChange(value: String) = _state.update { it.copy(titulo = value, error = null) }
    fun onDescripcionChange(value: String) = _state.update { it.copy(descripcion = value, error = null) }

    fun onPhotoCaptured(path: String) {
        _state.update { it.copy(photoPath = path, error = null) }
    }

    fun fetchLocation() {
        if (_state.value.loadingLocation) return
        _state.update { it.copy(loadingLocation = true, error = null) }
        viewModelScope.launch {
            val result = runCatching { locationProvider.currentLocation() }
            _state.update {
                it.copy(
                    loadingLocation = false,
                    location = result.getOrNull(),
                    error = if (result.getOrNull() == null) {
                        "No se pudo obtener la ubicación. Verifica el permiso y el GPS."
                    } else null
                )
            }
        }
    }

    fun submit() {
        val current = _state.value
        if (!current.canSubmit) return
        _state.update { it.copy(submitting = true, error = null) }
        viewModelScope.launch {
            val reporte = Reporte(
                id = "",
                titulo = current.titulo.trim(),
                descripcion = current.descripcion.trim(),
                latitud = current.location!!.lat,
                longitud = current.location.lng,
                fotoUrl = current.photoPath.orEmpty(),
                fecha = isoNow()
            )
            reportRepository.create(reporte).fold(
                onSuccess = {
                    _state.update { it.copy(submitting = false, success = true) }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            submitting = false,
                            error = error.message ?: "No se pudo crear el reporte"
                        )
                    }
                }
            )
        }
    }

    private fun isoNow(): String {
        val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        format.timeZone = TimeZone.getTimeZone("UTC")
        return format.format(Date())
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                CreateReportViewModel(container.reportRepository, container.locationProvider)
            }
        }
    }
}
