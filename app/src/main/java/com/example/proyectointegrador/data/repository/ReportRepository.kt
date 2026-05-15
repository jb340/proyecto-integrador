package com.example.proyectointegrador.data.repository

import com.example.proyectointegrador.data.remote.ReportApi
import com.example.proyectointegrador.data.remote.dto.ReporteDto
import com.example.proyectointegrador.domain.model.Reporte

class ReportRepository(private val api: ReportApi) {

    suspend fun list(): Result<List<Reporte>> = runCatching {
        api.list().map { it.toDomain() }.sortedByDescending { it.fecha }
    }

    suspend fun get(id: String): Result<Reporte> = runCatching {
        api.get(id).toDomain()
    }

    suspend fun create(reporte: Reporte): Result<Reporte> = runCatching {
        api.create(reporte.toDto()).toDomain()
    }

    private fun ReporteDto.toDomain(): Reporte = Reporte(
        id = id.orEmpty(),
        titulo = titulo,
        descripcion = descripcion,
        latitud = latitud,
        longitud = longitud,
        fotoUrl = fotoUrl,
        fecha = fecha
    )

    private fun Reporte.toDto(): ReporteDto = ReporteDto(
        id = id.takeIf { it.isNotBlank() },
        titulo = titulo,
        descripcion = descripcion,
        latitud = latitud,
        longitud = longitud,
        fotoUrl = fotoUrl,
        fecha = fecha
    )
}
