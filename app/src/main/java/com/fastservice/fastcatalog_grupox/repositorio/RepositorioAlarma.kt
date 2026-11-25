package com.fastservice.fastcatalog_grupox.repositorio

import com.fastservice.fastcatalog_grupox.data.aDto
import com.fastservice.fastcatalog_grupox.data.aEntity
import com.fastservice.fastcatalog_grupox.data.aModelo
import com.fastservice.fastcatalog_grupox.data.local.AlertaDao
import com.fastservice.fastcatalog_grupox.data.remote.ApiService
import com.fastservice.fastcatalog_grupox.data.remote.CambioEstadoDto
import com.fastservice.fastcatalog_grupox.data.remote.EventoDto
import com.fastservice.fastcatalog_grupox.modelo.Alerta
import com.fastservice.fastcatalog_grupox.modelo.EstadoAlerta
import com.fastservice.fastcatalog_grupox.modelo.FallaSistema
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.coroutines.cancellation.CancellationException

/**
 * REPOSITORY (MVVM): única puerta de entrada a los datos.
 *  1) Guarda SIEMPRE primero en SQLite (Room) -> la app funciona sin internet (offline-first).
 *  2) Luego intenta enviar al backend en AWS (Retrofit). Si falla, queda "pendiente".
 *  3) Registra cada acción como evento en AWS para que el profesor la vea en tiempo real.
 *
 * Recibe sus dependencias por constructor (inyección de dependencias manual), así en las
 * pruebas se reemplazan por versiones falsas (fakes).
 */
class RepositorioAlarma(
    private val dao: AlertaDao,
    private val api: ApiService?,
    private val dispositivo: String = "desconocido",
    private val lectorFotoBase64: (String) -> String? = { null }
) {

    private val listaFallas = listOf(
        FallaSistema(1, "Sirena Sector 2", "Falla de batería de respaldo", "PENDIENTE"),
        FallaSistema(2, "Botonera Sede", "Falso contacto en botón principal", "EN REPARACIÓN")
    )

    /** Lista reactiva: Room emite un valor nuevo cada vez que cambia la tabla. */
    val alertas: Flow<List<Alerta>> = dao.observarAlertas().map { lista -> lista.map { it.aModelo() } }

    fun obtenerFallas(): List<FallaSistema> = listaFallas

    suspend fun obtenerAlerta(id: Long): Alerta? = dao.obtenerPorId(id)?.aModelo()

    /** INSERT local + envío a AWS. Devuelve el id local generado por SQLite. */
    suspend fun registrarAlerta(alerta: Alerta): Long {
        val idLocal = dao.insertar(alerta.aEntity().copy(id = 0, sincronizada = false, remoteId = null))
        val guardada = alerta.copy(id = idLocal)
        val enviada = enviarAlServidor(guardada)
        registrarEvento(
            "ALERTA_CREADA",
            mapOf(
                "idLocal" to idLocal,
                "tipo" to alerta.tipo,
                "ubicacion" to alerta.ubicacion,
                "conFoto" to alerta.tieneFoto,
                "conGps" to alerta.tieneCoordenadas,
                "sincronizada" to enviada
            )
        )
        return idLocal
    }

    /** UPDATE local del estado + aviso a AWS si la alerta ya existe allá. */
    suspend fun cambiarEstado(id: Long, nuevoEstado: EstadoAlerta): Boolean {
        val filas = dao.actualizarEstado(id, nuevoEstado.texto)
        if (filas == 0) return false
        val remoteId = dao.obtenerPorId(id)?.remoteId
        if (remoteId != null) {
            intentar { api?.actualizarEstado(remoteId, CambioEstadoDto(nuevoEstado.texto)) }
        }
        registrarEvento("ESTADO_CAMBIADO", mapOf("idLocal" to id, "estado" to nuevoEstado.texto))
        return true
    }

    /** DELETE local. */
    suspend fun eliminarAlerta(id: Long): Boolean {
        val eliminado = dao.eliminar(id) > 0
        if (eliminado) registrarEvento("ALERTA_ELIMINADA", mapOf("idLocal" to id))
        return eliminado
    }

    /** Reintenta subir a AWS todas las alertas que quedaron pendientes. Devuelve cuántas subió. */
    suspend fun sincronizarPendientes(): Int {
        var subidas = 0
        for (entidad in dao.obtenerNoSincronizadas()) {
            if (enviarAlServidor(entidad.aModelo())) subidas++
        }
        return subidas
    }

    /** Envía cualquier dato al endpoint genérico /api/eventos. Nunca lanza error a la UI. */
    suspend fun registrarEvento(tipo: String, datos: Map<String, Any?> = emptyMap()): Boolean {
        val respuesta = intentar { api?.registrarEvento(EventoDto(tipo = tipo, dispositivo = dispositivo, datos = datos)) }
        return respuesta != null
    }

    private suspend fun enviarAlServidor(alerta: Alerta): Boolean {
        val foto = alerta.fotoRuta?.let { ruta -> intentar { lectorFotoBase64(ruta) } }
        val respuesta = intentar { api?.registrarAlerta(alerta.aDto(dispositivo, foto)) } ?: return false
        dao.marcarSincronizada(alerta.id, respuesta.id)
        return true
    }

    /** Ejecuta una llamada de red: si falla (sin internet, servidor caído) devuelve null. */
    private suspend fun <T> intentar(bloque: suspend () -> T?): T? =
        try {
            bloque()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
}
