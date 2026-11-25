package com.fastservice.alarmas

import com.fastservice.alarmas.repositorio.AlertaRepository
import com.fastservice.alarmas.repositorio.EventoRepository
import com.fastservice.alarmas.servicio.AlertaService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import java.util.Base64

/**
 * Pruebas de integración del backend (Spring Boot + H2 en memoria).
 * Simulan exactamente las peticiones que hace la app Android con Retrofit.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegracionTest {

    @Autowired lateinit var mvc: MockMvc
    @Autowired lateinit var alertas: AlertaRepository
    @Autowired lateinit var eventos: EventoRepository

    @BeforeEach
    fun limpiar() {
        alertas.deleteAll()
        eventos.deleteAll()
    }

    private val fotoBase64 = Base64.getEncoder().encodeToString(byteArrayOf(1, 2, 3, 4))

    private fun crearAlerta(extra: String = ""): Long {
        val json = """{"idLocal":1,"tipo":"Incendio","fechaHora":"21:00 - 25/11","ubicacion":"Pasaje 4",
            "descripcion":"Fuego en basural","latitud":-33.5,"longitud":-70.7,"dispositivo":"Pixel 8"$extra}"""
        val resultado = mvc.post("/api/alertas") {
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andExpect { status { isCreated() } }.andReturn()
        return Regex("\"id\":(\\d+)").find(resultado.response.contentAsString)!!.groupValues[1].toLong()
    }

    // ------------------------- Alertas -------------------------
    @Test
    fun crearAlerta_devuelve201_yQuedaEnLaBD() {
        val id = crearAlerta(""","fotoBase64":"$fotoBase64"""")
        mvc.get("/api/alertas/$id").andExpect {
            status { isOk() }
            jsonPath("$.tipo") { value("Incendio") }
            jsonPath("$.estado") { value("ACTIVA") }
            jsonPath("$.tieneFoto") { value(true) }
            jsonPath("$.dispositivo") { value("Pixel 8") }
        }
        assertEquals(1L, alertas.count())
    }

    @Test
    fun crearAlerta_conEstadoYFotoVacia() {
        val id = crearAlerta(""","estado":"en proceso","fotoBase64":"  """")
        mvc.get("/api/alertas/$id").andExpect {
            jsonPath("$.estado") { value("EN PROCESO") }
            jsonPath("$.tieneFoto") { value(false) }
        }
    }

    @Test
    fun crearAlerta_sinFechaNiFoto_usaValoresPorDefecto() {
        mvc.post("/api/alertas") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"tipo":"Robo","ubicacion":"Los Jazmines","descripcion":"Robo en la esquina"}"""
        }.andExpect {
            status { isCreated() }
            jsonPath("$.fechaHora") { value("") }
            jsonPath("$.tieneFoto") { value(false) }
        }
    }

    @Test
    fun crearAlerta_invalida_devuelve400ConDetalles() {
        mvc.post("/api/alertas") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"tipo":"","ubicacion":"","descripcion":""}"""
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.error") { value("Validación fallida") }
            jsonPath("$.detalles.length()") { value(3) }
        }
    }

    @Test
    fun crearAlerta_conEstadoInexistente_devuelve400() {
        mvc.post("/api/alertas") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"tipo":"Robo","ubicacion":"Pasaje","descripcion":"Detalle largo","estado":"CERRADA"}"""
        }.andExpect { status { isBadRequest() } }
    }

    @Test
    fun jsonMalformado_devuelve400() {
        mvc.post("/api/alertas") {
            contentType = MediaType.APPLICATION_JSON
            content = "{esto no es json"
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.error") { value("JSON inválido o vacío") }
        }
    }

    @Test
    fun listarAlertas_ordenaDeLaMasNueva() {
        crearAlerta()
        val segunda = crearAlerta()
        mvc.get("/api/alertas").andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(2) }
            jsonPath("$[0].id") { value(segunda) }
        }
    }

    @Test
    fun cambiarEstado_actualiza_o_rechaza() {
        val id = crearAlerta()
        mvc.put("/api/alertas/$id/estado") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"estado":"RESUELTA"}"""
        }.andExpect {
            status { isOk() }
            jsonPath("$.estado") { value("RESUELTA") }
        }
        mvc.put("/api/alertas/$id/estado") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"estado":"VOLANDO"}"""
        }.andExpect { status { isBadRequest() } }
        mvc.put("/api/alertas/$id/estado") {
            contentType = MediaType.APPLICATION_JSON
            content = """{}"""
        }.andExpect { status { isBadRequest() } }
    }

    @Test
    fun alertaInexistente_devuelve404() {
        mvc.get("/api/alertas/99999").andExpect {
            status { isNotFound() }
            jsonPath("$.estado") { value(404) }
        }
        mvc.put("/api/alertas/99999/estado") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"estado":"RESUELTA"}"""
        }.andExpect { status { isNotFound() } }
        mvc.delete("/api/alertas/99999").andExpect { status { isNotFound() } }
    }

    @Test
    fun eliminarAlerta_devuelve204() {
        val id = crearAlerta()
        mvc.delete("/api/alertas/$id").andExpect { status { isNoContent() } }
        assertEquals(0L, alertas.count())
    }

    @Test
    fun foto_seEntregaComoImagen_oErrores() {
        val conFoto = crearAlerta(""","fotoBase64":"$fotoBase64"""")
        mvc.get("/api/alertas/$conFoto/foto").andExpect {
            status { isOk() }
            content { contentType(MediaType.IMAGE_JPEG) }
            content { bytes(byteArrayOf(1, 2, 3, 4)) }
        }
        val sinFoto = crearAlerta()
        mvc.get("/api/alertas/$sinFoto/foto").andExpect { status { isNotFound() } }
        val fotoRota = crearAlerta(""","fotoBase64":"%%%no-es-base64%%%"""")
        mvc.get("/api/alertas/$fotoRota/foto").andExpect { status { isBadRequest() } }
    }

    // ------------------------- Eventos (cualquier dato) -------------------------
    @Test
    fun evento_conFormatoDeLaApp() {
        mvc.post("/api/eventos") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"tipo":"GPS_OBTENIDO","dispositivo":"Pixel 8","datos":{"latitud":-33.5,"longitud":-70.7}}"""
        }.andExpect {
            status { isCreated() }
            jsonPath("$.tipo") { value("GPS_OBTENIDO") }
            jsonPath("$.datos.latitud") { value(-33.5) }
        }
    }

    @Test
    fun evento_conCualquierJson_seGuardaCompleto() {
        mvc.post("/api/eventos") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"temperatura": 21, "sensor": "patio", "lista": [1,2,3]}"""
        }.andExpect {
            status { isCreated() }
            jsonPath("$.tipo") { value("EVENTO") }
            jsonPath("$.dispositivo") { value("desconocido") }
            jsonPath("$.datos.sensor") { value("patio") }
        }
        mvc.post("/api/eventos") {
            contentType = MediaType.APPLICATION_JSON
            content = """[1, 2, 3]"""
        }.andExpect {
            status { isCreated() }
            jsonPath("$.datos.length()") { value(3) }
        }
    }

    @Test
    fun listarEventos_conLimite() {
        repeat(3) { i ->
            mvc.post("/api/eventos") {
                contentType = MediaType.APPLICATION_JSON
                content = """{"tipo":"E$i","datos":{}}"""
            }
        }
        mvc.get("/api/eventos?limite=2").andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(2) }
            jsonPath("$[0].tipo") { value("E2") }
        }
        mvc.get("/api/eventos?limite=0").andExpect { jsonPath("$.length()") { value(1) } }
        mvc.get("/api/eventos").andExpect { jsonPath("$.length()") { value(3) } }
    }

    // ------------------------- Estado del servidor y panel -------------------------
    @Test
    fun estado_informaContadoresYMotor() {
        crearAlerta()
        mvc.post("/api/eventos") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"tipo":"APP_ABIERTA"}"""
        }
        mvc.get("/api/estado").andExpect {
            status { isOk() }
            jsonPath("$.estado") { value("OK") }
            jsonPath("$.baseDatos") { value("H2") }
            jsonPath("$.totalAlertas") { value(1) }
            jsonPath("$.alertasActivas") { value(1) }
            jsonPath("$.totalEventos") { value(1) }
        }
    }

    @Test
    fun panelWeb_seSirveEnLaRaiz() {
        mvc.get("/index.html").andExpect {
            status { isOk() }
            content { string(org.hamcrest.Matchers.containsString("Panel del profesor")) }
        }
    }

    @Test
    fun estadosValidos() {
        assertEquals(listOf("ACTIVA", "EN PROCESO", "RESUELTA"), AlertaService.ESTADOS_VALIDOS)
    }
}
