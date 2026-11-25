package com.fastservice.fastcatalog_grupox.modelo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModeloTest {

    private fun alerta(fotoRuta: String? = null, lat: Double? = null, lng: Double? = null) =
        Alerta(tipo = "Incendio", fechaHora = "10:00 - 01/12", ubicacion = "Pasaje 1", descripcion = "Humo negro", fotoRuta = fotoRuta, latitud = lat, longitud = lng)

    // ---------------- EstadoAlerta ----------------
    @Test
    fun estado_siguiente_recorreElCicloCompleto() {
        assertEquals(EstadoAlerta.EN_PROCESO, EstadoAlerta.ACTIVA.siguiente())
        assertEquals(EstadoAlerta.RESUELTA, EstadoAlerta.EN_PROCESO.siguiente())
        assertNull(EstadoAlerta.RESUELTA.siguiente())
    }

    @Test
    fun estado_desdeTexto_reconoceTextosValidosSinImportarMayusculas() {
        assertEquals(EstadoAlerta.ACTIVA, EstadoAlerta.desdeTexto("ACTIVA"))
        assertEquals(EstadoAlerta.EN_PROCESO, EstadoAlerta.desdeTexto("en proceso"))
        assertEquals(EstadoAlerta.RESUELTA, EstadoAlerta.desdeTexto("  Resuelta "))
    }

    @Test
    fun estado_desdeTexto_conValorDesconocidoONulo_devuelveActiva() {
        assertEquals(EstadoAlerta.ACTIVA, EstadoAlerta.desdeTexto("CERRADA"))
        assertEquals(EstadoAlerta.ACTIVA, EstadoAlerta.desdeTexto(null))
    }

    @Test
    fun estado_texto_esElQueSeGuardaEnLaBD() {
        assertEquals(listOf("ACTIVA", "EN PROCESO", "RESUELTA"), EstadoAlerta.entries.map { it.texto })
    }

    // ---------------- Rol y TipoIncidente ----------------
    @Test
    fun rol_desdeRuta_encuentraCadaRol() {
        Rol.entries.forEach { rol -> assertEquals(rol, Rol.desdeRuta(rol.ruta)) }
    }

    @Test
    fun rol_desdeRuta_desconocidaONula_devuelveVecino() {
        assertEquals(Rol.VECINO, Rol.desdeRuta("detalle/3"))
        assertEquals(Rol.VECINO, Rol.desdeRuta(null))
    }

    @Test
    fun rol_etiquetas() {
        assertEquals(listOf("Vecino/a", "Directiva", "Encargado"), Rol.entries.map { it.etiqueta })
    }

    @Test
    fun tipoIncidente_etiquetas() {
        assertEquals(listOf("Robo / Asalto", "Incendio", "Médica", "Sospecha"), TipoIncidente.entries.map { it.etiqueta })
    }

    // ---------------- Alerta ----------------
    @Test
    fun alerta_valoresPorDefecto() {
        val a = alerta()
        assertEquals(0L, a.id)
        assertEquals(EstadoAlerta.ACTIVA, a.estado)
        assertFalse(a.sincronizada)
        assertNull(a.remoteId)
    }

    @Test
    fun alerta_tieneFoto_segunRuta() {
        assertFalse(alerta(fotoRuta = null).tieneFoto)
        assertFalse(alerta(fotoRuta = "  ").tieneFoto)
        assertTrue(alerta(fotoRuta = "/data/foto.jpg").tieneFoto)
    }

    @Test
    fun alerta_tieneCoordenadas_requiereLatitudYLongitud() {
        assertTrue(alerta(lat = -33.5, lng = -70.7).tieneCoordenadas)
        assertFalse(alerta(lat = -33.5, lng = null).tieneCoordenadas)
        assertFalse(alerta(lat = null, lng = -70.7).tieneCoordenadas)
        assertFalse(alerta().tieneCoordenadas)
    }

    @Test
    fun alerta_copy_eIgualdad() {
        val a = alerta()
        val b = a.copy(estado = EstadoAlerta.RESUELTA)
        assertEquals(a, a.copy())
        assertEquals(a.hashCode(), a.copy().hashCode())
        assertFalse(a == b)
        assertTrue(a.toString().contains("Incendio"))
    }

    @Test
    fun fallaSistema_estadoPorDefectoPendiente() {
        val falla = FallaSistema(1, "Sirena", "Sin batería")
        assertEquals("PENDIENTE", falla.estado)
        assertEquals("Sirena", falla.componente)
        assertEquals("Sin batería", falla.descripcion)
        assertEquals(1, falla.id)
    }
}
