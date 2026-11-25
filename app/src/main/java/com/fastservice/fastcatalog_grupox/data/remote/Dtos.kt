package com.fastservice.fastcatalog_grupox.data.remote

/**
 * DTO = objetos que viajan como JSON entre la app y el backend en AWS.
 * Gson los convierte automáticamente (converter-gson de Retrofit).
 */
data class AlertaDto(
    val id: Long? = null,
    val idLocal: Long? = null,
    val tipo: String = "",
    val fechaHora: String = "",
    val ubicacion: String = "",
    val descripcion: String = "",
    val estado: String = "ACTIVA",
    val latitud: Double? = null,
    val longitud: Double? = null,
    val dispositivo: String? = null,
    val fotoBase64: String? = null
)

data class CambioEstadoDto(val estado: String)

/**
 * Evento genérico de bitácora: "datos" acepta CUALQUIER información (mapa clave-valor).
 * El backend lo guarda tal cual en MySQL y el profesor lo ve en el dashboard en tiempo real.
 */
data class EventoDto(
    val tipo: String,
    val dispositivo: String,
    val datos: Map<String, Any?> = emptyMap(),
    val id: Long? = null
)
