package com.example.proyectointegrador.di

import android.content.Context
import com.example.proyectointegrador.data.auth.AuthRepository
import com.example.proyectointegrador.data.auth.authDataStore
import com.example.proyectointegrador.data.location.LocationProvider
import com.example.proyectointegrador.data.remote.KtorClientFactory
import com.example.proyectointegrador.data.remote.ReportApi
import com.example.proyectointegrador.data.repository.ReportRepository
import io.ktor.client.HttpClient

class AppContainer(context: Context) {
    private val appContext: Context = context.applicationContext

    private val httpClient: HttpClient by lazy { KtorClientFactory.create() }
    private val reportApi: ReportApi by lazy { ReportApi(httpClient) }

    val authRepository: AuthRepository by lazy { AuthRepository(appContext.authDataStore) }
    val reportRepository: ReportRepository by lazy { ReportRepository(reportApi) }
    val locationProvider: LocationProvider by lazy { LocationProvider(appContext) }
}
