package com.fastservice.alarmas.dto

import com.fasterxml.jackson.databind.JsonNode
import com.fastservice.alarmas.modelo.AlertaRegistro
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.Instant

/** JSON que envía la app al crear una alerta (mismos nombres que AlertaDto en Android). */
data class AlertaEntrada(
    val idLocal: Long? = null,
    @field:NotBlank(message = "El tipo es obligatorio")
    @field:Size(max = 60)
    val tipo: String = "",
    val fechaHora: String? = null,
    @field:NotBlank(message = "La ubicación es obligatoria")
    @field:Size(max = 300)
    val ubicacion: String = "",
    @field:NotBlank(message = "La descripción es obligatoria")
    @field:Size(max = 500)
    val descripcion: String = "",
    val estado: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val dispositivo: String? = null,
    val fotoBase64: String? = null
)

data class CambioEstado(
    @field:NotBlank(message = "El estado es obligatorio")
    val estado: String = ""
)

/** Respuesta: no incluye la foto (pesa mucho); se pide aparte en /api/alertas/{id}/foto. */
data class AlertaRespuesta(
    val id: Long?,
    val idLocal: Long?,
    val tipo: String,
    val fechaHora: String,
    val ubicacion: String,
    val descripcion: String,
    val estado: String,
    val latitud: Double?,
    val longitud: Double?,
    val dispositivo: String?,
    val tieneFoto: Boolean,
    val creadoEn: Instant,
    val actualizadoEn: Instant
) {
    companion object {
        fun desde(a: AlertaRegistro) = AlertaRespuesta(
            id = a.id, idLocal = a.idLocal, tipo = a.tipo, fechaHora = a.fechaHora,
            ubicacion = a.ubicacion, descripcion = a.descripcion, estado = a.estado,
            latitud = a.latitud, longitud = a.longitud, dispositivo = a.dispositivo,
            tieneFoto = a.fotoBase64 != null, creadoEn = a.creadoEn, actualizadoEn = a.actualizadoEn
        )
    }
}

data class EventoRespuesta(
    val id: Long?,
    val tipo: String,
    val dispositivo: String,
    val datos: JsonNode,
    val recibidoEn: Instant
)

data class EstadoServidor(
    val estado: String,
    val baseDatos: String,
    val totalAlertas: Long,
    val alertasActivas: Long,
    val totalEventos: Long,
    val horaServidor: Instant
)

data class ErrorRespuesta(val estado: Int, val error: String, val detalles: List<String> = emptyList())
