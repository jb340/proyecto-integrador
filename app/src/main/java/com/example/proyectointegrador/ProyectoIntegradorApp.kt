package com.example.proyectointegrador

import android.app.Application
import com.example.proyectointegrador.di.AppContainer

class ProyectoIntegradorApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
