package com.fastservice.alarmas.servicio

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fastservice.alarmas.dto.AlertaEntrada
import com.fastservice.alarmas.dto.AlertaRespuesta
import com.fastservice.alarmas.dto.EstadoServidor
import com.fastservice.alarmas.dto.EventoRespuesta
import com.fastservice.alarmas.modelo.AlertaRegistro
import com.fastservice.alarmas.modelo.EventoRegistro
import com.fastservice.alarmas.repositorio.AlertaRepository
import com.fastservice.alarmas.repositorio.EventoRepository
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.Base64
import javax.sql.DataSource

class RecursoNoEncontrado(val mensaje: String) : RuntimeException(mensaje)
class DatoInvalido(val mensaje: String) : RuntimeException(mensaje)

@Service
class AlertaService(private val repositorio: AlertaRepository) {

    companion object {
        val ESTADOS_VALIDOS = listOf("ACTIVA", "EN PROCESO", "RESUELTA")
    }

    fun listar(): List<AlertaRespuesta> = repositorio.findAllByOrderByIdDesc().map(AlertaRespuesta::desde)

    fun obtener(id: Long): AlertaRespuesta = AlertaRespuesta.desde(buscar(id))

    @Transactional
    fun crear(entrada: AlertaEntrada): AlertaRespuesta {
        val estado = normalizarEstado(entrada.estado ?: "ACTIVA")
        val guardada = repositorio.save(
            AlertaRegistro(
                idLocal = entrada.idLocal,
                tipo = entrada.tipo.trim(),
                fechaHora = entrada.fechaHora ?: "",
                ubicacion = entrada.ubicacion.trim(),
                descripcion = entrada.descripcion.trim(),
                estado = estado,
                latitud = entrada.latitud,
                longitud = entrada.longitud,
                dispositivo = entrada.dispositivo,
                fotoBase64 = entrada.fotoBase64?.takeIf { it.isNotBlank() }
            )
        )
        return AlertaRespuesta.desde(guardada)
    }

    @Transactional
    fun cambiarEstado(id: Long, nuevoEstado: String): AlertaRespuesta {
        val alerta = buscar(id)
        alerta.estado = normalizarEstado(nuevoEstado)
        alerta.actualizadoEn = Instant.now()
        return AlertaRespuesta.desde(repositorio.save(alerta))
    }

    @Transactional
    fun eliminar(id: Long) {
        repositorio.delete(buscar(id))
    }

    /** Devuelve los bytes JPG de la foto (para mostrarla en el panel web). */
    fun foto(id: Long): ByteArray {
        val base64 = buscar(id).fotoBase64 ?: throw RecursoNoEncontrado("La alerta $id no tiene foto")
        return try {
            Base64.getDecoder().decode(base64)
        } catch (e: IllegalArgumentException) {
            throw DatoInvalido("La foto de la alerta $id está dañada")
        }
    }

    fun contarActivas(): Long = repositorio.countByEstado("ACTIVA")

    fun contar(): Long = repositorio.count()

    private fun buscar(id: Long): AlertaRegistro =
        repositorio.findById(id).orElseThrow { RecursoNoEncontrado("No existe la alerta $id") }

    private fun normalizarEstado(texto: String): String {
        val estado = texto.trim().uppercase()
        if (estado !in ESTADOS_VALIDOS) throw DatoInvalido("Estado inválido: '$texto'. Use $ESTADOS_VALIDOS")
        return estado
    }
}

@Service
class EventoService(
    private val repositorio: EventoRepository,
    private val mapper: ObjectMapper
) {

    /**
     * Acepta CUALQUIER JSON. Si trae "tipo", "dispositivo" y "datos" los usa;
     * si no, guarda el JSON completo como datos.
     */
    @Transactional
    fun registrar(cuerpo: JsonNode): EventoRespuesta {
        val tipo = cuerpo.path("tipo").asText("").ifBlank { "EVENTO" }.take(60)
        val dispositivo = cuerpo.path("dispositivo").asText("").ifBlank { "desconocido" }.take(120)
        val datos = if (cuerpo.has("datos")) cuerpo.get("datos") else cuerpo
        val guardado = repositorio.save(
            EventoRegistro(tipo = tipo, dispositivo = dispositivo, datosJson = mapper.writeValueAsString(datos))
        )
        return aRespuesta(guardado)
    }

    fun ultimos(limite: Int): List<EventoRespuesta> {
        val tamano = limite.coerceIn(1, 500)
        return repositorio.findAllByOrderByIdDesc(PageRequest.of(0, tamano)).map(::aRespuesta)
    }

    fun contar(): Long = repositorio.count()

    private fun aRespuesta(e: EventoRegistro) =
        EventoRespuesta(id = e.id, tipo = e.tipo, dispositivo = e.dispositivo, datos = mapper.readTree(e.datosJson), recibidoEn = e.recibidoEn)
}

@Service
class EstadoService(
    private val alertas: AlertaService,
    private val eventos: EventoService,
    private val dataSource: DataSource
) {
    fun estado(): EstadoServidor {
        val conexion = dataSource.connection
        val motor = try {
            conexion.metaData.databaseProductName
        } finally {
            conexion.close()
        }
        return EstadoServidor(
            estado = "OK",
            baseDatos = motor,
            totalAlertas = alertas.contar(),
            alertasActivas = alertas.contarActivas(),
            totalEventos = eventos.contar(),
            horaServidor = Instant.now()
        )
    }
}
