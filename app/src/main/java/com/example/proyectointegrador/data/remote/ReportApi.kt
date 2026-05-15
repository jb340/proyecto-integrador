package com.example.proyectointegrador.data.remote

import com.example.proyectointegrador.data.remote.dto.ReporteDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class ReportApi(private val client: HttpClient) {

    suspend fun list(): List<ReporteDto> =
        client.get("${ApiConstants.BASE_URL}${ApiConstants.ENDPOINT_REPORTES}").body()

    suspend fun get(id: String): ReporteDto =
        client.get("${ApiConstants.BASE_URL}${ApiConstants.ENDPOINT_REPORTES}/$id").body()

    suspend fun create(reporte: ReporteDto): ReporteDto =
        client.post("${ApiConstants.BASE_URL}${ApiConstants.ENDPOINT_REPORTES}") {
            contentType(ContentType.Application.Json)
            setBody(reporte.copy(id = null))
        }.body()
}
