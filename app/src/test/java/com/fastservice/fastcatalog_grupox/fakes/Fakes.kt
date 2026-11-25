package com.fastservice.fastcatalog_grupox.fakes

import com.fastservice.fastcatalog_grupox.data.local.AlertaDao
import com.fastservice.fastcatalog_grupox.data.local.AlertaEntity
import com.fastservice.fastcatalog_grupox.data.remote.AlertaDto
import com.fastservice.fastcatalog_grupox.data.remote.ApiService
import com.fastservice.fastcatalog_grupox.data.remote.CambioEstadoDto
import com.fastservice.fastcatalog_grupox.data.remote.EventoDto
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.Dispatchers
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.io.IOException

/** DAO falso en memoria: se comporta como Room pero sin Android. */
class FakeAlertaDao : AlertaDao {
    val tabla = MutableStateFlow<List<AlertaEntity>>(emptyList())
    private var siguienteId = 1L

    /** Si se asigna, insertar() espera a que se complete (para probar "enviando"). */
    var compuertaInsertar: CompletableDeferred<Unit>? = null

    override fun observarAlertas(): Flow<List<AlertaEntity>> = tabla

    override suspend fun obtenerPorId(id: Long): AlertaEntity? = tabla.value.firstOrNull { it.id == id }

    override suspend fun obtenerNoSincronizadas(): List<AlertaEntity> =
        tabla.value.filter { !it.sincronizada }.sortedBy { it.id }

    override suspend fun insertar(alerta: AlertaEntity): Long {
        compuertaInsertar?.await()
        val id = siguienteId++
        tabla.value = (listOf(alerta.copy(id = id)) + tabla.value)
        return id
    }

    override suspend fun actualizarEstado(id: Long, estado: String): Int = actualizar(id) { it.copy(estado = estado) }

    override suspend fun marcarSincronizada(id: Long, remoteId: Long?): Int =
        actualizar(id) { it.copy(sincronizada = true, remoteId = remoteId) }

    override suspend fun eliminar(id: Long): Int {
        val antes = tabla.value.size
        tabla.value = tabla.value.filterNot { it.id == id }
        return antes - tabla.value.size
    }

    private fun actualizar(id: Long, cambio: (AlertaEntity) -> AlertaEntity): Int {
        var filas = 0
        tabla.value = tabla.value.map { if (it.id == id) { filas++; cambio(it) } else it }
        return filas
    }
}

/** API falsa: registra lo que recibe y puede simular que el servidor está caído. */
class FakeApiService(var servidorCaido: Boolean = false) : ApiService {
    val alertasRecibidas = mutableListOf<AlertaDto>()
    val eventosRecibidos = mutableListOf<EventoDto>()
    val cambiosEstado = mutableListOf<Pair<Long, String>>()
    var excepcion: Throwable = IOException("Servidor no disponible")
    private var siguienteId = 100L

    private fun verificar() {
        if (servidorCaido) throw excepcion
    }

    override suspend fun obtenerAlertas(): List<AlertaDto> {
        verificar()
        return alertasRecibidas.toList()
    }

    override suspend fun registrarAlerta(alerta: AlertaDto): AlertaDto {
        verificar()
        val guardada = alerta.copy(id = siguienteId++)
        alertasRecibidas += guardada
        return guardada
    }

    override suspend fun actualizarEstado(id: Long, cuerpo: CambioEstadoDto): AlertaDto {
        verificar()
        cambiosEstado += id to cuerpo.estado
        return AlertaDto(id = id, estado = cuerpo.estado)
    }

    override suspend fun registrarEvento(evento: EventoDto): EventoDto {
        verificar()
        eventosRecibidos += evento
        return evento.copy(id = eventosRecibidos.size.toLong())
    }
}

/** Regla JUnit: reemplaza Dispatchers.Main (que no existe en la JVM) por un dispatcher de pruebas. */
@OptIn(ExperimentalCoroutinesApi::class)
class ReglaDispatcherPrincipal(
    val dispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(dispatcher)
    override fun finished(description: Description) = Dispatchers.resetMain()
}
