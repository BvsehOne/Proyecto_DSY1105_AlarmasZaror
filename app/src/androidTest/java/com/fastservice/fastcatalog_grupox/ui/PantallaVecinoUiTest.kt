package com.fastservice.fastcatalog_grupox.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fastservice.fastcatalog_grupox.modelo.Alerta
import com.fastservice.fastcatalog_grupox.ui.componentes.TarjetaAlerta
import com.fastservice.fastcatalog_grupox.ui.pantallas.AccionesVecino
import com.fastservice.fastcatalog_grupox.ui.pantallas.ContenidoVecino
import com.fastservice.fastcatalog_grupox.ui.theme.FastCatalog_GrupoXTheme
import com.fastservice.fastcatalog_grupox.viewmodel.AlertaUiState
import com.fastservice.fastcatalog_grupox.viewmodel.FormularioAlerta
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas instrumentadas de la capa visual (se ejecutan en el emulador):
 *   Android Studio -> clic derecho en esta clase -> Run
 *   o bien:  ./gradlew connectedDebugAndroidTest
 */
@RunWith(AndroidJUnit4::class)
class PantallaVecinoUiTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun formularioConErrores_muestraMensajesEnRojo() {
        val estado = AlertaUiState(
            formulario = FormularioAlerta(errorUbicacion = "La ubicación es obligatoria", errorDescripcion = "El detalle es obligatorio")
        )
        compose.setContent { FastCatalog_GrupoXTheme { ContenidoVecino(estado, AccionesVecino(), mostrarMapa = false) } }

        compose.onNodeWithText("La ubicación es obligatoria").assertIsDisplayed()
        compose.onNodeWithText("El detalle es obligatorio").assertIsDisplayed()
    }

    @Test
    fun escribirYEmitir_enviaEventosAlViewModel() {
        var textoUbicacion = ""
        var emitido = false
        val acciones = AccionesVecino(onUbicacion = { textoUbicacion = it }, onEmitir = { emitido = true })
        compose.setContent { FastCatalog_GrupoXTheme { ContenidoVecino(AlertaUiState(), acciones, mostrarMapa = false) } }

        compose.onNodeWithTag("campoUbicacion").performTextInput("Los Jazmines #425")
        compose.onNodeWithTag("botonEmitir").performClick()

        assertEquals("Los Jazmines #425", textoUbicacion)
        assertTrue(emitido)
    }

    @Test
    fun enviando_muestraLoaderEnVezDelBoton() {
        compose.setContent { FastCatalog_GrupoXTheme { ContenidoVecino(AlertaUiState(enviando = true), AccionesVecino(), mostrarMapa = false) } }
        compose.onNodeWithTag("cargando").assertIsDisplayed()
    }

    @Test
    fun tarjetaAlerta_botonAvanzaElEstado() {
        var avanzada: Alerta? = null
        val alerta = Alerta(id = 1, tipo = "Incendio", fechaHora = "10:00 - 01/12", ubicacion = "Pasaje 2", descripcion = "Humo")
        compose.setContent { FastCatalog_GrupoXTheme { TarjetaAlerta(alerta = alerta, onAvanzarEstado = { avanzada = it }) } }

        compose.onNodeWithText("Incendio").assertIsDisplayed()
        compose.onNodeWithText("🚨 En camino a asistir / En Proceso").performClick()
        assertEquals(1L, avanzada?.id)
    }
}
