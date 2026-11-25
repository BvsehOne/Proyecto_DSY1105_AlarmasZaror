package com.fastservice.fastcatalog_grupox.data

import com.fastservice.fastcatalog_grupox.data.local.AlertaEntity
import com.fastservice.fastcatalog_grupox.modelo.Alerta
import com.fastservice.fastcatalog_grupox.modelo.EstadoAlerta
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AlertaMapperTest {

    private val alerta = Alerta(
        id = 7, tipo = "Médica", fechaHora = "09:15 - 02/12", ubicacion = "Pasaje Los Aromos 12",
        descripcion = "Vecino desmayado", estado = EstadoAlerta.EN_PROCESO, fotoRuta = "/f.jpg",
        latitud = -33.5, longitud = -70.7, sincronizada = true, remoteId = 55
    )

    @Test
    fun modelo_aEntity_y_deVuelta_conservaTodo() {
        val entidad = alerta.aEntity()
        assertEquals("EN PROCESO", entidad.estado)
        assertEquals(alerta, entidad.aModelo())
    }

    @Test
    fun entity_conEstadoDesconocido_quedaActiva() {
        val entidad = AlertaEntity(tipo = "Robo", fechaHora = "x", ubicacion = "y", descripcion = "z", estado = "???")
        val modelo = entidad.aModelo()
        assertEquals(EstadoAlerta.ACTIVA, modelo.estado)
        assertNull(modelo.fotoRuta)
        assertEquals(0L, modelo.id)
    }

    @Test
    fun modelo_aDto_incluyeDispositivoYFoto() {
        val dto = alerta.aDto(dispositivo = "Pixel 8", fotoBase64 = "QUJD")
        assertEquals(55L, dto.id)
        assertEquals(7L, dto.idLocal)
        assertEquals("Médica", dto.tipo)
        assertEquals("EN PROCESO", dto.estado)
        assertEquals("Pixel 8", dto.dispositivo)
        assertEquals("QUJD", dto.fotoBase64)
        assertEquals(-33.5, dto.latitud!!, 0.0)
        assertEquals("Pasaje Los Aromos 12", dto.ubicacion)
        assertEquals("Vecino desmayado", dto.descripcion)
        assertEquals("09:15 - 02/12", dto.fechaHora)
        assertEquals(-70.7, dto.longitud!!, 0.0)
    }
}
