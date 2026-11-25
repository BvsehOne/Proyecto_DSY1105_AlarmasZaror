package com.fastservice.fastcatalog_grupox.repositorio

import com.fastservice.fastcatalog_grupox.fakes.FakeAlertaDao
import com.fastservice.fastcatalog_grupox.fakes.FakeApiService
import com.fastservice.fastcatalog_grupox.modelo.Alerta
import com.fastservice.fastcatalog_grupox.modelo.EstadoAlerta
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Pruebas del Repository: persistencia local (insertar/actualizar/recuperar/borrar) + sincronización AWS. */
class RepositorioAlarmaTest {

    private val dao = FakeAlertaDao()
    private val api = FakeApiService()
    private val repo = RepositorioAlarma(dao, api, dispositivo = "Emulador", lectorFotoBase64 = { "FOTO_BASE64" })

    private fun nueva(foto: String? = null) = Alerta(
        tipo = "Robo / Asalto", fechaHora = "20:00 - 25/11", ubicacion = "Los Jazmines #425",
        descripcion = "Robo en la esquina", fotoRuta = foto, latitud = -33.5, longitud = -70.7
    )

    @Test
    fun registrarAlerta_guardaLocal_yLaEnviaAWS() = runTest {
        val id = repo.registrarAlerta(nueva())

        val guardada = repo.obtenerAlerta(id)!!
        assertEquals("Robo / Asalto", guardada.tipo)
        assertTrue("Debe quedar marcada como sincronizada", guardada.sincronizada)
        assertEquals(100L, guardada.remoteId)
        assertEquals("Emulador", api.alertasRecibidas.single().dispositivo)
        assertNull("Sin foto no se envía base64", api.alertasRecibidas.single().fotoBase64)
        assertEquals("ALERTA_CREADA", api.eventosRecibidos.single().tipo)
        assertEquals(true, api.eventosRecibidos.single().datos["sincronizada"])
    }

    @Test
    fun registrarAlerta_conFoto_enviaLaFotoEnBase64() = runTest {
        repo.registrarAlerta(nueva(foto = "/evidencias/1.jpg"))
        assertEquals("FOTO_BASE64", api.alertasRecibidas.single().fotoBase64)
    }

    @Test
    fun registrarAlerta_siFallaLeerLaFoto_igualSeEnvia() = runTest {
        val repoFotoRota = RepositorioAlarma(dao, api, lectorFotoBase64 = { throw IllegalStateException("archivo dañado") })
        repoFotoRota.registrarAlerta(nueva(foto = "/evidencias/x.jpg"))
        assertNull(api.alertasRecibidas.single().fotoBase64)
        assertEquals("desconocido", api.alertasRecibidas.single().dispositivo)
    }

    @Test
    fun registrarAlerta_sinInternet_quedaPendienteEnSQLite() = runTest {
        api.servidorCaido = true
        val id = repo.registrarAlerta(nueva())

        val guardada = repo.obtenerAlerta(id)!!
        assertFalse(guardada.sincronizada)
        assertNull(guardada.remoteId)
    }

    @Test
    fun registrarAlerta_sinApiConfigurada_funcionaOffline() = runTest {
        val offline = RepositorioAlarma(dao, api = null)
        val id = offline.registrarAlerta(nueva())
        assertFalse(offline.obtenerAlerta(id)!!.sincronizada)
        assertFalse(offline.registrarEvento("PRUEBA"))
    }

    @Test
    fun alertas_flowEntregaModelosOrdenados() = runTest {
        repo.registrarAlerta(nueva())
        repo.registrarAlerta(nueva().copy(tipo = "Incendio"))
        val lista = repo.alertas.first()
        assertEquals(listOf("Incendio", "Robo / Asalto"), lista.map { it.tipo })
    }

    @Test
    fun obtenerAlerta_inexistente_devuelveNull() = runTest {
        assertNull(repo.obtenerAlerta(999))
    }

    @Test
    fun cambiarEstado_actualizaLocal_yAvisaAWS() = runTest {
        val id = repo.registrarAlerta(nueva())
        assertTrue(repo.cambiarEstado(id, EstadoAlerta.EN_PROCESO))

        assertEquals(EstadoAlerta.EN_PROCESO, repo.obtenerAlerta(id)!!.estado)
        assertEquals(100L to "EN PROCESO", api.cambiosEstado.single())
        assertEquals("ESTADO_CAMBIADO", api.eventosRecibidos.last().tipo)
    }

    @Test
    fun cambiarEstado_deAlertaNoSincronizada_noLlamaALaApi() = runTest {
        api.servidorCaido = true
        val id = repo.registrarAlerta(nueva())
        api.servidorCaido = false

        assertTrue(repo.cambiarEstado(id, EstadoAlerta.RESUELTA))
        assertTrue(api.cambiosEstado.isEmpty())
    }

    @Test
    fun cambiarEstado_conServidorCaido_igualActualizaLocal() = runTest {
        val id = repo.registrarAlerta(nueva())
        api.servidorCaido = true
        assertTrue(repo.cambiarEstado(id, EstadoAlerta.RESUELTA))
        assertEquals(EstadoAlerta.RESUELTA, repo.obtenerAlerta(id)!!.estado)
    }

    @Test
    fun cambiarEstado_idInexistente_devuelveFalse() = runTest {
        assertFalse(repo.cambiarEstado(404, EstadoAlerta.RESUELTA))
    }

    @Test
    fun eliminarAlerta_borraYRegistraEvento() = runTest {
        val id = repo.registrarAlerta(nueva())
        assertTrue(repo.eliminarAlerta(id))
        assertNull(repo.obtenerAlerta(id))
        assertEquals("ALERTA_ELIMINADA", api.eventosRecibidos.last().tipo)
    }

    @Test
    fun eliminarAlerta_inexistente_devuelveFalse() = runTest {
        assertFalse(repo.eliminarAlerta(12345))
    }

    @Test
    fun sincronizarPendientes_subeSoloLasQueFaltan() = runTest {
        api.servidorCaido = true
        repo.registrarAlerta(nueva())
        repo.registrarAlerta(nueva())
        api.servidorCaido = false

        assertEquals(2, repo.sincronizarPendientes())
        assertEquals(0, repo.sincronizarPendientes())
        assertTrue(repo.alertas.first().all { it.sincronizada })
    }

    @Test
    fun sincronizarPendientes_conServidorCaido_devuelveCero() = runTest {
        api.servidorCaido = true
        repo.registrarAlerta(nueva())
        assertEquals(0, repo.sincronizarPendientes())
    }

    @Test
    fun registrarEvento_enviaCualquierDato() = runTest {
        assertTrue(repo.registrarEvento("PRUEBA", mapOf("numero" to 1, "texto" to "hola", "nulo" to null)))
        val evento = api.eventosRecibidos.single()
        assertEquals("PRUEBA", evento.tipo)
        assertEquals("Emulador", evento.dispositivo)
        assertEquals("hola", evento.datos["texto"])
    }

    @Test
    fun registrarEvento_conServidorCaido_devuelveFalse() = runTest {
        api.servidorCaido = true
        assertFalse(repo.registrarEvento("PRUEBA"))
    }

    @Test
    fun cancelacion_noSeOcultaComoErrorDeRed() = runTest {
        api.servidorCaido = true
        api.excepcion = CancellationException("cancelado")
        try {
            repo.registrarEvento("PRUEBA")
            fail("La cancelación debe propagarse")
        } catch (e: CancellationException) {
            assertEquals("cancelado", e.message)
        }
    }

    @Test
    fun obtenerFallas_devuelveComponentesDeLaAlarma() {
        val fallas = repo.obtenerFallas()
        assertEquals(2, fallas.size)
        assertEquals("Sirena Sector 2", fallas.first().componente)
    }
}
