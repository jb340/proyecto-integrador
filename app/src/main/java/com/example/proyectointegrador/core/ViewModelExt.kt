package com.example.proyectointegrador.core

import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.CreationExtras.Key
import androidx.lifecycle.ViewModelProvider
import com.example.proyectointegrador.ProyectoIntegradorApp
import com.example.proyectointegrador.di.AppContainer

private val APPLICATION_KEY: Key<android.app.Application> = ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY

fun CreationExtras.appContainer(): AppContainer {
    val app = this[APPLICATION_KEY] as ProyectoIntegradorApp
    return app.container
}
