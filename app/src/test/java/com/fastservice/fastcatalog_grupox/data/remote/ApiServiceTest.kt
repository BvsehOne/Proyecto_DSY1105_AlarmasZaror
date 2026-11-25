package com.fastservice.fastcatalog_grupox.data.remote

import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Prueba Retrofit contra un servidor HTTP falso (MockWebServer):
 * verifica rutas, métodos y JSON igual que si fuera el backend en AWS.
 */
class ApiServiceTest {

    private lateinit var servidor: MockWebServer
    private lateinit var api: ApiService

    @Before
    fun preparar() {
        servidor = MockWebServer().apply { start() }
        // sin "/" final para probar normalizarUrl
        api = RetrofitClient.crear(servidor.url("/").toString().removeSuffix("/"))
    }

    @After
    fun cerrar() {
        servidor.shutdown()
    }

    private fun responder(json: String) = servidor.enqueue(MockResponse().setResponseCode(200).setHeader("Content-Type", "application/json").setBody(json))

    @Test
    fun normalizarUrl_agregaBarraSoloSiFalta() {
        assertEquals("http://1.2.3.4:8080/", RetrofitClient.normalizarUrl("http://1.2.3.4:8080"))
        assertEquals("http://1.2.3.4:8080/", RetrofitClient.normalizarUrl(" http://1.2.3.4:8080/ "))
    }

    @Test
    fun registrarAlerta_haceUnPOSTconJson() = runTest {
        responder("""{"id": 10, "tipo": "Incendio", "estado": "ACTIVA"}""")

        val respuesta = api.registrarAlerta(AlertaDto(tipo = "Incendio", ubicacion = "Pasaje 3", descripcion = "Fuego", dispositivo = "Pixel"))

        val peticion = servidor.takeRequest()
        assertEquals("POST", peticion.method)
        assertEquals("/api/alertas", peticion.path)
        val cuerpo = peticion.body.readUtf8()
        assertTrue(cuerpo.contains("\"tipo\":\"Incendio\""))
        assertTrue(cuerpo.contains("\"dispositivo\":\"Pixel\""))
        assertEquals(10L, respuesta.id)
    }

    @Test
    fun obtenerAlertas_haceUnGET() = runTest {
        responder("""[{"id": 1, "tipo": "Robo"}, {"id": 2, "tipo": "Médica"}]""")
        val lista = api.obtenerAlertas()
        assertEquals("GET", servidor.takeRequest().method)
        assertEquals(listOf("Robo", "Médica"), lista.map { it.tipo })
    }

    @Test
    fun actualizarEstado_haceUnPUTconId() = runTest {
        responder("""{"id": 5, "estado": "RESUELTA"}""")
        val r = api.actualizarEstado(5, CambioEstadoDto("RESUELTA"))
        val peticion = servidor.takeRequest()
        assertEquals("PUT", peticion.method)
        assertEquals("/api/alertas/5/estado", peticion.path)
        assertEquals("""{"estado":"RESUELTA"}""", peticion.body.readUtf8())
        assertEquals("RESUELTA", r.estado)
    }

    @Test
    fun registrarEvento_enviaCualquierDato() = runTest {
        responder("""{"id": 3, "tipo": "GPS_OBTENIDO", "dispositivo": "Pixel", "datos": {"latitud": -33.5}}""")
        val r = api.registrarEvento(EventoDto("GPS_OBTENIDO", "Pixel", mapOf("latitud" to -33.5)))
        val peticion = servidor.takeRequest()
        assertEquals("/api/eventos", peticion.path)
        assertTrue(peticion.body.readUtf8().contains("\"latitud\":-33.5"))
        assertEquals(3L, r.id)
        assertEquals(-33.5, r.datos["latitud"])
    }

    @Test
    fun dtos_valoresPorDefecto() {
        val dto = AlertaDto()
        assertEquals("ACTIVA", dto.estado)
        assertEquals(null, dto.id)
        assertEquals(emptyMap<String, Any?>(), EventoDto("X", "Y").datos)
        assertEquals("RESUELTA", CambioEstadoDto("RESUELTA").estado)
    }
}
