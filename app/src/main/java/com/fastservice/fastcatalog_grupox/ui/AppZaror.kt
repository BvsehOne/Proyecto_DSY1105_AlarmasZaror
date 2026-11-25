package com.fastservice.fastcatalog_grupox.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fastservice.fastcatalog_grupox.modelo.Rol
import com.fastservice.fastcatalog_grupox.navegacion.Rutas
import com.fastservice.fastcatalog_grupox.ui.pantallas.PantallaDetalle
import com.fastservice.fastcatalog_grupox.ui.pantallas.PantallaDirectiva
import com.fastservice.fastcatalog_grupox.ui.pantallas.PantallaEncargado
import com.fastservice.fastcatalog_grupox.ui.pantallas.PantallaVecino
import com.fastservice.fastcatalog_grupox.util.NotificacionesManager
import com.fastservice.fastcatalog_grupox.viewmodel.AlertaViewModel
import kotlinx.coroutines.delay

private fun iconoDeRol(rol: Rol): ImageVector = when (rol) {
    Rol.VECINO -> Icons.Default.Home
    Rol.DIRECTIVA -> Icons.Default.Person
    Rol.ENCARGADO -> Icons.Default.Build
}

/** Navega a una pantalla principal sin apilar copias (patrón recomendado para barra inferior). */
private fun NavHostController.irA(ruta: String) {
    navigate(ruta) {
        popUpTo(Rutas.VECINO) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * Contenedor principal: TopAppBar + NavHost (pantallas) + NavigationBar (barra inferior)
 * + Snackbar para mensajes. Observa el StateFlow del ViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppZaror(viewModel: AlertaViewModel, notificaciones: NotificacionesManager) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route
    val snackbar = remember { SnackbarHostState() }

    // Mensajes del ViewModel -> Snackbar
    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbar.showSnackbar(it)
            viewModel.consumirMensaje()
        }
    }
    // Alerta emitida -> notificación nativa + ocultar banner a los 3 s
    LaunchedEffect(estado.mostrarExito) {
        if (estado.mostrarExito) {
            notificaciones.notificarAlerta("🚨 Alerta emitida - Población Zaror", "La alerta quedó registrada y se avisó a la directiva")
            delay(3000)
            viewModel.ocultarExito()
        }
    }
    // Mantener el rol del ViewModel sincronizado con la pantalla visible
    LaunchedEffect(rutaActual) {
        if (Rutas.esPrincipal(rutaActual)) viewModel.cambiarRol(Rol.desdeRuta(rutaActual))
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Alarmas Zaror", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                        Text("Junta de Vecinos Cerrillos • 425 Viviendas", fontSize = 11.sp)
                    }
                },
                navigationIcon = {
                    if (!Rutas.esPrincipal(rutaActual) && rutaActual != null) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::sincronizar) {
                        BadgedBox(badge = {
                            if (estado.totalPendientesSync > 0) Badge { Text(estado.totalPendientesSync.toString()) }
                        }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Sincronizar con AWS")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                Rol.entries.forEach { rol ->
                    NavigationBarItem(
                        selected = rutaActual == rol.ruta,
                        onClick = { navController.irA(rol.ruta) },
                        icon = { Icon(iconoDeRol(rol), contentDescription = rol.etiqueta) },
                        label = { Text(rol.etiqueta) }
                    )
                }
            }
        }
    ) { relleno ->
        NavHost(
            navController = navController,
            startDestination = Rutas.VECINO,
            modifier = Modifier
                .fillMaxSize()
                .padding(relleno)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            // Animaciones de transición entre pantallas
            enterTransition = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 4 } },
            exitTransition = { fadeOut(tween(200)) },
            popEnterTransition = { fadeIn(tween(300)) },
            popExitTransition = { fadeOut(tween(200)) + slideOutHorizontally(tween(300)) { it / 4 } }
        ) {
            val verDetalle: (com.fastservice.fastcatalog_grupox.modelo.Alerta) -> Unit = { navController.navigate(Rutas.detalle(it.id)) }

            composable(Rutas.VECINO) {
                PantallaVecino(estado = estado, viewModel = viewModel, onVerDetalle = verDetalle)
            }
            composable(Rutas.DIRECTIVA) {
                PantallaDirectiva(
                    estado = estado,
                    onSincronizar = viewModel::sincronizar,
                    onAvanzar = viewModel::avanzarEstado,
                    onVerDetalle = verDetalle,
                    onIrA = { navController.irA(it.ruta) }
                )
            }
            composable(Rutas.ENCARGADO) {
                PantallaEncargado(
                    estado = estado,
                    onAvanzar = viewModel::avanzarEstado,
                    onVerDetalle = verDetalle,
                    onIrA = { navController.irA(it.ruta) }
                )
            }
            composable(
                route = Rutas.DETALLE,
                arguments = listOf(navArgument(Rutas.ARG_ID) { type = NavType.LongType })
            ) { entrada ->
                val id = entrada.arguments?.getLong(Rutas.ARG_ID) ?: -1L
                PantallaDetalle(
                    alerta = estado.alertas.firstOrNull { it.id == id },
                    onAvanzar = viewModel::avanzarEstado,
                    onEliminar = viewModel::eliminarAlerta,
                    onVolver = { navController.popBackStack() }
                )
            }
        }
    }
}
