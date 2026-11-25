package com.fastservice.fastcatalog_grupox.viewmodel

import androidx.lifecycle.ViewModel
import com.fastservice.fastcatalog_grupox.fakes.FakeAlertaDao
import com.fastservice.fastcatalog_grupox.fakes.FakeApiService
import com.fastservice.fastcatalog_grupox.fakes.ReglaDispatcherPrincipal
import com.fastservice.fastcatalog_grupox.modelo.Alerta
import com.fastservice.fastcatalog_grupox.modelo.EstadoAlerta
import com.fastservice.fastcatalog_grupox.modelo.Rol
import com.fastservice.fastcatalog_grupox.modelo.TipoIncidente
import com.fastservice.fastcatalog_grupox.repositorio.RepositorioAlarma
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Pruebas del ViewModel: gestión de estado con StateFlow y lógica de control (IE 2.2.2). */
@OptIn(ExperimentalCoroutinesApi::class)
class AlertaViewModelTest {

    @get:Rule
    val reglaMain = ReglaDispatcherPrincipal()

    private val dao = FakeAlertaDao()
    private val api = FakeApiService()
    private val repo = RepositorioAlarma(dao, api, dispositivo = "Test")

    private fun crearViewModel() = AlertaViewModel(repo, reloj = { "12:00 - 01/12" })

    private fun AlertaViewModel.llenarFormularioValido() {
        onUbicacionChange("Los Jazmines #425")
        onDescripcionChange("Robo en la esquina")
    }

    // ---------------- Estado inicial ----------------
    @Test
    fun estadoInicial_tieneRolVecino_fallasYListaVacia() {
        val vm = crearViewModel()
        val estado = vm.estado.value
        assertEquals(Rol.VECINO, estado.rol)
        assertEquals(2, estado.fallas.size)
        assertTrue(estado.alertas.isEmpty())
        assertFalse(estado.enviando)
        assertEquals("APP_ABIERTA", api.eventosRecibidos.first().tipo)
    }

    @Test
    fun relojPorDefecto_generaHoraConFormato() {
        val vm = AlertaViewModel(repo)
        vm.llenarFormularioValido()
        vm.emitirAlerta()
        assertTrue(vm.estado.value.alertas.single().fechaHora.matches(Regex("""\d{2}:\d{2} - \d{2}/\d{2}""")))
    }

    // ---------------- Rol ----------------
    @Test
    fun cambiarRol_actualizaEstado_yRegistraEvento() {
        val vm = crearViewModel()
        vm.cambiarRol(Rol.DIRECTIVA)
        assertEquals(Rol.DIRECTIVA, vm.estado.value.rol)
        assertEquals("ROL_CAMBIADO", api.eventosRecibidos.last().tipo)
    }

    @Test
    fun cambiarRol_alMismoRol_noHaceNada() {
        val vm = crearViewModel()
        val eventosAntes = api.eventosRecibidos.size
        vm.cambiarRol(Rol.VECINO)
        assertEquals(eventosAntes, api.eventosRecibidos.size)
    }

    // ---------------- Formulario y validación ----------------
    @Test
    fun onTipoChange_cambiaElTipo() {
        val vm = crearViewModel()
        vm.onTipoChange(TipoIncidente.INCENDIO)
        assertEquals(TipoIncidente.INCENDIO, vm.estado.value.formulario.tipo)
    }

    @Test
    fun escribir_sinErrorPrevio_noMuestraErrores() {
        val vm = crearViewModel()
        vm.onUbicacionChange("ab")
        vm.onDescripcionChange("x")
        val f = vm.estado.value.formulario
        assertEquals("ab", f.ubicacion)
        assertNull("No se molesta al usuario antes de intentar enviar", f.errorUbicacion)
        assertNull(f.errorDescripcion)
        assertFalse(f.tieneErrores)
    }

    @Test
    fun validarFormulario_conDatosVacios_marcaErrores() {
        val vm = crearViewModel()
        assertFalse(vm.validarFormulario())
        val f = vm.estado.value.formulario
        assertNotNull(f.errorUbicacion)
        assertNotNull(f.errorDescripcion)
        assertTrue(f.tieneErrores)
    }

    @Test
    fun escribir_conErrorPrevio_revalidaEnTiempoReal() {
        val vm = crearViewModel()
        vm.validarFormulario()
        vm.onUbicacionChange("Los Jazmines #425")
        assertNull(vm.estado.value.formulario.errorUbicacion)
        assertNotNull(vm.estado.value.formulario.errorDescripcion)
        assertTrue(vm.estado.value.formulario.tieneErrores)
        vm.onDescripcionChange("Robo en la esquina")
        assertNull(vm.estado.value.formulario.errorDescripcion)
        assertTrue(vm.validarFormulario())
    }

    @Test
    fun soloErrorEnDescripcion_igualTieneErrores() {
        val vm = crearViewModel()
        vm.onUbicacionChange("Los Jazmines #425")
        vm.validarFormulario()
        assertNull(vm.estado.value.formulario.errorUbicacion)
        assertTrue(vm.estado.value.formulario.tieneErrores)
    }

    @Test
    fun onUbicacionSeleccionada_conCoordenadas_activaGps() {
        val vm = crearViewModel()
        vm.validarFormulario()
        vm.onUbicacionSeleccionada("GPS", -33.5, -70.7)
        val f = vm.estado.value.formulario
        assertEquals("GPS", f.ubicacion)
        assertTrue(f.gpsActivo)
        assertNull(f.errorUbicacion)
        assertEquals("GPS_OBTENIDO", api.eventosRecibidos.last().tipo)
    }

    @Test
    fun onUbicacionSeleccionada_sinCoordenadas_mantieneLasAnteriores() {
        val vm = crearViewModel()
        vm.onUbicacionSeleccionada("Primero", -33.5, -70.7)
        val eventos = api.eventosRecibidos.size
        vm.onUbicacionSeleccionada("Escrita a mano")
        val f = vm.estado.value.formulario
        assertEquals(-33.5, f.latitud!!, 0.0)
        assertEquals("Escrita a mano", f.ubicacion)
        assertEquals("Sin coordenadas no se registra evento GPS", eventos, api.eventosRecibidos.size)
    }

    @Test
    fun onUbicacionSeleccionada_soloLatitud_noActivaGps() {
        val vm = crearViewModel()
        vm.onUbicacionSeleccionada("Parcial", -33.5, null)
        assertFalse(vm.estado.value.formulario.gpsActivo)
        vm.onUbicacionSeleccionada("Parcial", null, -70.7)
        assertTrue(vm.estado.value.formulario.gpsActivo)
    }

    @Test
    fun formulario_gpsActivo_requiereAmbas() {
        assertFalse(FormularioAlerta(latitud = null, longitud = -70.0).gpsActivo)
        assertFalse(FormularioAlerta(latitud = -33.0, longitud = null).gpsActivo)
        assertTrue(FormularioAlerta(latitud = -33.0, longitud = -70.0).gpsActivo)
    }

    @Test
    fun onFotoCapturada_guardaRuta_yPermiteQuitarla() {
        val vm = crearViewModel()
        vm.onFotoCapturada("/evidencias/1.jpg")
        assertEquals("/evidencias/1.jpg", vm.estado.value.formulario.fotoRuta)
        assertEquals("FOTO_ADJUNTADA", api.eventosRecibidos.last().tipo)
        val eventos = api.eventosRecibidos.size
        vm.onFotoCapturada(null)
        assertNull(vm.estado.value.formulario.fotoRuta)
        assertEquals(eventos, api.eventosRecibidos.size)
    }

    // ---------------- Emitir (INSERT) ----------------
    @Test
    fun emitirAlerta_invalida_noGuarda_yMuestraMensaje() {
        val vm = crearViewModel()
        vm.emitirAlerta()
        assertTrue(vm.estado.value.alertas.isEmpty())
        assertEquals("Revisa los campos marcados en rojo", vm.estado.value.mensaje)
    }

    @Test
    fun emitirAlerta_valida_guardaEnRoom_limpiaFormulario_yMuestraExito() {
        val vm = crearViewModel()
        vm.onTipoChange(TipoIncidente.MEDICA)
        vm.llenarFormularioValido()
        vm.onUbicacionSeleccionada("Los Jazmines #425", -33.5, -70.7)
        vm.onFotoCapturada("/evidencias/1.jpg")

        vm.emitirAlerta()

        val estado = vm.estado.value
        val alerta = estado.alertas.single()
        assertEquals("Médica", alerta.tipo)
        assertEquals("12:00 - 01/12", alerta.fechaHora)
        assertEquals(EstadoAlerta.ACTIVA, alerta.estado)
        assertEquals("/evidencias/1.jpg", alerta.fotoRuta)
        assertTrue(alerta.sincronizada)
        assertTrue(estado.mostrarExito)
        assertFalse(estado.enviando)
        assertEquals("", estado.formulario.ubicacion)
        assertEquals("Se conserva el último tipo elegido", TipoIncidente.MEDICA, estado.formulario.tipo)
        assertEquals("Alerta Médica emitida con éxito", estado.mensaje)
    }

    @Test
    fun emitirAlerta_mientrasEnvia_ignoraDobleToque() = runTest {
        val principal = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(principal)
        val compuerta = CompletableDeferred<Unit>()
        dao.compuertaInsertar = compuerta
        val vm = crearViewModel()
        vm.llenarFormularioValido()

        vm.emitirAlerta()
        assertTrue(vm.estado.value.enviando)
        vm.emitirAlerta() // segundo toque: se ignora
        compuerta.complete(Unit)
        advanceUntilIdle()

        assertEquals(1, vm.estado.value.alertas.size)
        assertFalse(vm.estado.value.enviando)
    }

    // ---------------- Actualizar / borrar / sincronizar ----------------
    @Test
    fun avanzarEstado_recorreActivaEnProcesoResuelta() {
        val vm = crearViewModel()
        vm.llenarFormularioValido()
        vm.emitirAlerta()

        vm.avanzarEstado(vm.estado.value.alertas.single())
        assertEquals(EstadoAlerta.EN_PROCESO, vm.estado.value.alertas.single().estado)
        assertTrue(vm.estado.value.mensaje!!.contains("EN PROCESO"))

        vm.avanzarEstado(vm.estado.value.alertas.single())
        assertEquals(EstadoAlerta.RESUELTA, vm.estado.value.alertas.single().estado)
    }

    @Test
    fun avanzarEstado_deAlertaResuelta_noHaceNada() {
        val vm = crearViewModel()
        vm.consumirMensaje()
        vm.avanzarEstado(Alerta(id = 1, tipo = "x", fechaHora = "", ubicacion = "", descripcion = "", estado = EstadoAlerta.RESUELTA))
        assertNull(vm.estado.value.mensaje)
    }

    @Test
    fun eliminarAlerta_existente_yInexistente() {
        val vm = crearViewModel()
        vm.llenarFormularioValido()
        vm.emitirAlerta()
        val alerta = vm.estado.value.alertas.single()

        vm.eliminarAlerta(alerta)
        assertTrue(vm.estado.value.alertas.isEmpty())
        assertEquals("Alerta #${alerta.id} eliminada", vm.estado.value.mensaje)

        vm.eliminarAlerta(alerta)
        assertEquals("No se pudo eliminar", vm.estado.value.mensaje)
    }

    @Test
    fun sincronizar_conPendientes_informaCuantasSubio() {
        api.servidorCaido = true
        val vm = crearViewModel()
        vm.llenarFormularioValido()
        vm.emitirAlerta()
        assertEquals(1, vm.estado.value.totalPendientesSync)

        api.servidorCaido = false
        vm.sincronizar()
        assertEquals("1 alerta(s) enviadas a AWS", vm.estado.value.mensaje)
        assertEquals(0, vm.estado.value.totalPendientesSync)
    }

    @Test
    fun sincronizar_sinPendientes_informaQueNoHayNada() {
        val vm = crearViewModel()
        vm.sincronizar()
        assertEquals("Sin alertas pendientes o servidor no disponible", vm.estado.value.mensaje)
    }

    @Test
    fun indicadores_derivadosDelEstado() {
        val vm = crearViewModel()
        assertFalse(vm.estado.value.hayEmergenciasActivas)
        vm.llenarFormularioValido()
        vm.emitirAlerta()
        assertEquals(1, vm.estado.value.totalActivas)
        assertTrue(vm.estado.value.hayEmergenciasActivas)
    }

    @Test
    fun buscarAlerta_porId() {
        val vm = crearViewModel()
        vm.llenarFormularioValido()
        vm.emitirAlerta()
        val id = vm.estado.value.alertas.single().id
        assertNotNull(vm.buscarAlerta(id))
        assertNull(vm.buscarAlerta(-1))
    }

    @Test
    fun consumirMensaje_y_ocultarExito_limpianElEstado() {
        val vm = crearViewModel()
        vm.llenarFormularioValido()
        vm.emitirAlerta()
        vm.consumirMensaje()
        vm.ocultarExito()
        assertNull(vm.estado.value.mensaje)
        assertFalse(vm.estado.value.mostrarExito)
    }

    // ---------------- Fábrica ----------------
    @Test
    fun fabrica_creaElViewModel() {
        val vm = AlertaViewModel.Fabrica(repo).create(AlertaViewModel::class.java)
        assertNotNull(vm)
    }

    @Test(expected = IllegalArgumentException::class)
    fun fabrica_conOtraClase_lanzaError() {
        AlertaViewModel.Fabrica(repo).create(OtroViewModel::class.java)
    }

    class OtroViewModel : ViewModel()
}
