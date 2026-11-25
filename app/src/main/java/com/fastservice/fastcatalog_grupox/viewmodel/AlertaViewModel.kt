package com.fastservice.fastcatalog_grupox.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fastservice.fastcatalog_grupox.modelo.Alerta
import com.fastservice.fastcatalog_grupox.modelo.EstadoAlerta
import com.fastservice.fastcatalog_grupox.modelo.Rol
import com.fastservice.fastcatalog_grupox.modelo.TipoIncidente
import com.fastservice.fastcatalog_grupox.repositorio.RepositorioAlarma
import com.fastservice.fastcatalog_grupox.util.FormatoUtil
import com.fastservice.fastcatalog_grupox.validacion.ValidadorAlerta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * VIEWMODEL (MVVM): contiene la lógica de la pantalla y el estado (StateFlow).
 *  - La UI llama funciones (eventos):  onUbicacionChange(), emitirAlerta(), ...
 *  - El ViewModel actualiza _estado y la UI se redibuja sola (flujo unidireccional).
 *  - Sobrevive a la rotación de pantalla.
 */
class AlertaViewModel(
    private val repositorio: RepositorioAlarma,
    private val reloj: () -> String = { FormatoUtil.horaActual() }
) : ViewModel() {

    private val _estado = MutableStateFlow(AlertaUiState(fallas = repositorio.obtenerFallas()))
    val estado: StateFlow<AlertaUiState> = _estado.asStateFlow()

    init {
        // Room -> Flow -> StateFlow: la lista se actualiza sola al insertar/editar/borrar.
        viewModelScope.launch {
            repositorio.alertas.collect { lista ->
                _estado.update { it.copy(alertas = lista) }
            }
        }
        viewModelScope.launch { repositorio.registrarEvento("APP_ABIERTA") }
    }

    // ------------------------- Navegación / rol -------------------------
    fun cambiarRol(nuevoRol: Rol) {
        if (_estado.value.rol == nuevoRol) return
        _estado.update { it.copy(rol = nuevoRol) }
        viewModelScope.launch { repositorio.registrarEvento("ROL_CAMBIADO", mapOf("rol" to nuevoRol.etiqueta)) }
    }

    // ------------------------- Formulario -------------------------
    fun onTipoChange(tipo: TipoIncidente) {
        _estado.update { it.copy(formulario = it.formulario.copy(tipo = tipo)) }
    }

    /** Validación en tiempo real: si el campo ya tenía error, se re-evalúa al escribir. */
    fun onUbicacionChange(texto: String) {
        _estado.update {
            val f = it.formulario
            val error = if (f.errorUbicacion != null) ValidadorAlerta.validarUbicacion(texto) else null
            it.copy(formulario = f.copy(ubicacion = texto, errorUbicacion = error))
        }
    }

    fun onDescripcionChange(texto: String) {
        _estado.update {
            val f = it.formulario
            val error = if (f.errorDescripcion != null) ValidadorAlerta.validarDescripcion(texto) else null
            it.copy(formulario = f.copy(descripcion = texto, errorDescripcion = error))
        }
    }

    fun onUbicacionSeleccionada(texto: String, latitud: Double? = null, longitud: Double? = null) {
        _estado.update {
            it.copy(
                formulario = it.formulario.copy(
                    ubicacion = texto,
                    latitud = latitud ?: it.formulario.latitud,
                    longitud = longitud ?: it.formulario.longitud,
                    errorUbicacion = null
                )
            )
        }
        if (latitud != null && longitud != null) {
            viewModelScope.launch {
                repositorio.registrarEvento("GPS_OBTENIDO", mapOf("latitud" to latitud, "longitud" to longitud))
            }
        }
    }

    fun onFotoCapturada(ruta: String?) {
        _estado.update { it.copy(formulario = it.formulario.copy(fotoRuta = ruta)) }
        if (ruta != null) {
            viewModelScope.launch { repositorio.registrarEvento("FOTO_ADJUNTADA", mapOf("ruta" to ruta)) }
        }
    }

    /** Valida todos los campos y muestra los errores. Devuelve true si el formulario es válido. */
    fun validarFormulario(): Boolean {
        val f = _estado.value.formulario
        val resultado = ValidadorAlerta.validar(f.ubicacion, f.descripcion)
        _estado.update {
            it.copy(
                formulario = it.formulario.copy(
                    errorUbicacion = resultado.errorUbicacion,
                    errorDescripcion = resultado.errorDescripcion
                )
            )
        }
        return resultado.esValido
    }

    /** CREATE: valida, guarda en Room y envía a AWS. */
    fun emitirAlerta() {
        if (_estado.value.enviando) return
        if (!validarFormulario()) {
            _estado.update { it.copy(mensaje = "Revisa los campos marcados en rojo") }
            return
        }
        val f = _estado.value.formulario
        val nueva = Alerta(
            tipo = f.tipo.etiqueta,
            fechaHora = reloj(),
            ubicacion = f.ubicacion.trim(),
            descripcion = f.descripcion.trim(),
            estado = EstadoAlerta.ACTIVA,
            fotoRuta = f.fotoRuta,
            latitud = f.latitud,
            longitud = f.longitud
        )
        _estado.update { it.copy(enviando = true) }
        viewModelScope.launch {
            repositorio.registrarAlerta(nueva)
            _estado.update {
                it.copy(
                    enviando = false,
                    formulario = FormularioAlerta(tipo = f.tipo),
                    mensaje = "Alerta ${f.tipo.etiqueta} emitida con éxito",
                    mostrarExito = true
                )
            }
        }
    }

    // ------------------------- Acciones sobre alertas -------------------------
    /** UPDATE: avanza ACTIVA -> EN PROCESO -> RESUELTA. */
    fun avanzarEstado(alerta: Alerta) {
        val siguiente = alerta.estado.siguiente() ?: return
        viewModelScope.launch {
            repositorio.cambiarEstado(alerta.id, siguiente)
            _estado.update { it.copy(mensaje = "Alerta #${alerta.id} ahora está ${siguiente.texto}") }
        }
    }

    /** DELETE */
    fun eliminarAlerta(alerta: Alerta) {
        viewModelScope.launch {
            val ok = repositorio.eliminarAlerta(alerta.id)
            _estado.update { it.copy(mensaje = if (ok) "Alerta #${alerta.id} eliminada" else "No se pudo eliminar") }
        }
    }

    fun sincronizar() {
        viewModelScope.launch {
            val subidas = repositorio.sincronizarPendientes()
            _estado.update {
                it.copy(mensaje = if (subidas > 0) "$subidas alerta(s) enviadas a AWS" else "Sin alertas pendientes o servidor no disponible")
            }
        }
    }

    fun buscarAlerta(id: Long): Alerta? = _estado.value.alertas.firstOrNull { it.id == id }

    fun consumirMensaje() {
        _estado.update { it.copy(mensaje = null) }
    }

    fun ocultarExito() {
        _estado.update { it.copy(mostrarExito = false) }
    }

    /** Fábrica: permite crear el ViewModel pasándole el repositorio (inyección manual). */
    class Fabrica(private val repositorio: RepositorioAlarma) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(AlertaViewModel::class.java)) {
                "ViewModel desconocido: ${modelClass.name}"
            }
            return AlertaViewModel(repositorio) as T
        }
    }
}
