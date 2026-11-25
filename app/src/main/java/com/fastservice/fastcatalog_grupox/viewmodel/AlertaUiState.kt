package com.fastservice.fastcatalog_grupox.viewmodel

import com.fastservice.fastcatalog_grupox.modelo.Alerta
import com.fastservice.fastcatalog_grupox.modelo.EstadoAlerta
import com.fastservice.fastcatalog_grupox.modelo.FallaSistema
import com.fastservice.fastcatalog_grupox.modelo.Rol
import com.fastservice.fastcatalog_grupox.modelo.TipoIncidente

/** Estado del formulario de emergencia (lo que el usuario está escribiendo). */
data class FormularioAlerta(
    val tipo: TipoIncidente = TipoIncidente.ROBO,
    val ubicacion: String = "",
    val descripcion: String = "",
    val fotoRuta: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val errorUbicacion: String? = null,
    val errorDescripcion: String? = null
) {
    val tieneErrores: Boolean get() = errorUbicacion != null || errorDescripcion != null
    val gpsActivo: Boolean get() = latitud != null && longitud != null
}

/**
 * Estado completo de la pantalla. La UI solo "lee" este objeto (StateFlow) y lo dibuja.
 * Cualquier cambio crea una copia nueva -> Compose detecta el cambio y recompone.
 */
data class AlertaUiState(
    val rol: Rol = Rol.VECINO,
    val alertas: List<Alerta> = emptyList(),
    val fallas: List<FallaSistema> = emptyList(),
    val formulario: FormularioAlerta = FormularioAlerta(),
    val enviando: Boolean = false,
    val mensaje: String? = null,
    val mostrarExito: Boolean = false
) {
    val totalActivas: Int get() = alertas.count { it.estado == EstadoAlerta.ACTIVA }
    val totalPendientesSync: Int get() = alertas.count { !it.sincronizada }
    val hayEmergenciasActivas: Boolean get() = totalActivas > 0
}
