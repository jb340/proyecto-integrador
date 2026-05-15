package com.example.proyectointegrador.domain.model

data class Reporte(
    val id: String,
    val titulo: String,
    val descripcion: String,
    val latitud: Double,
    val longitud: Double,
    val fotoUrl: String,
    val fecha: String
)
