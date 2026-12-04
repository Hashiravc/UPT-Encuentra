package com.example.uptencuentra

import android.os.Bundle
import android.content.Intent
import androidx.compose.runtime.*
import com.example.uptencuentra.data.notifications.CentroNotificaciones
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.uptencuentra.navigation.AppNavigation
import com.example.uptencuentra.ui.theme.UPTEncuentraTheme
import com.example.uptencuentra.ui.viewmodel.SessionViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var destinoNotificacion by mutableStateOf<Pair<String, String>?>(null)
    private val sessionViewModel: SessionViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        leerNotificacion(intent)
        enableEdgeToEdge()
        setContent { UPTEncuentraTheme { AppNavigation(sessionViewModel, destinoNotificacion) { destinoNotificacion = null } } }
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        leerNotificacion(intent)
    }
    private fun leerNotificacion(intent: Intent) {
        val cuenta = intent.getStringExtra(CentroNotificaciones.CUENTA)
        val perdida = intent.getStringExtra(CentroNotificaciones.PERDIDA)
        if (!cuenta.isNullOrBlank() && !perdida.isNullOrBlank() &&
            runCatching { java.util.UUID.fromString(perdida) }.isSuccess) {
            destinoNotificacion = cuenta to perdida
            intent.removeExtra(CentroNotificaciones.CUENTA)
            intent.removeExtra(CentroNotificaciones.PERDIDA)
        }
    }
}
