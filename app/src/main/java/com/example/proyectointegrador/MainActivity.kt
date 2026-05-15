package com.example.proyectointegrador

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.proyectointegrador.core.Routes
import com.example.proyectointegrador.ui.nav.AppNavHost
import com.example.proyectointegrador.ui.theme.ProyectoIntegradorTheme
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as ProyectoIntegradorApp
        val startDestination = runBlocking {
            if (app.container.authRepository.isLoggedIn()) Routes.REPORT_LIST else Routes.LOGIN
        }

        setContent {
            ProyectoIntegradorTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavHost(startDestination = startDestination)
                }
            }
        }
    }
}
