package com.example.proyectointegrador.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReporteDto(
    @SerialName("id") val id: String? = null,
    @SerialName("titulo") val titulo: String = "",
    @SerialName("descripcion") val descripcion: String = "",
    @SerialName("latitud") val latitud: Double = 0.0,
    @SerialName("longitud") val longitud: Double = 0.0,
    @SerialName("fotoUrl") val fotoUrl: String = "",
    @SerialName("fecha") val fecha: String = ""
)
