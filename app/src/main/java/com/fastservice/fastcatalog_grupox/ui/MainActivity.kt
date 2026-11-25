package com.fastservice.fastcatalog_grupox.ui

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.fastservice.fastcatalog_grupox.di.ContenedorApp
import com.fastservice.fastcatalog_grupox.ui.theme.FastCatalog_GrupoXTheme
import com.fastservice.fastcatalog_grupox.util.NotificacionesManager
import com.fastservice.fastcatalog_grupox.viewmodel.AlertaViewModel

/**
 * Única Activity (arquitectura single-activity). Solo:
 *  1) crea el ViewModel con su repositorio (Room + Retrofit),
 *  2) prepara el canal de notificaciones y pide el permiso (Android 13+),
 *  3) dibuja la UI Compose.
 */
class MainActivity : ComponentActivity() {

    private val viewModel: AlertaViewModel by viewModels {
        AlertaViewModel.Fabrica(ContenedorApp.crearRepositorio(applicationContext))
    }

    private val permisoNotificaciones =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* opcional */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val notificaciones = NotificacionesManager(this).apply { crearCanalAlerta() }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificaciones.tienePermiso()) {
            permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            FastCatalog_GrupoXTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppZaror(viewModel = viewModel, notificaciones = notificaciones)
                }
            }
        }
    }
}
