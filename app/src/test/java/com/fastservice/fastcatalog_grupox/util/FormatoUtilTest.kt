package com.fastservice.fastcatalog_grupox.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class FormatoUtilTest {

    @Test
    fun horaActual_usaFormatoHoraYFecha() {
        val calendario = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 25, 18, 43, 0) }
        assertEquals("18:43 - 25/11", FormatoUtil.horaActual(calendario.time))
    }

    @Test
    fun horaActual_sinParametro_tieneFormatoCorrecto() {
        assertTrue(FormatoUtil.horaActual().matches(Regex("""\d{2}:\d{2} - \d{2}/\d{2}""")))
    }

    @Test
    fun coordenada_redondeaACuatroDecimalesConPunto() {
        assertEquals("-33.5042", FormatoUtil.coordenada(-33.50421987))
    }

    @Test
    fun textosDeUbicacion() {
        assertEquals("Población Zaror, Cerrillos (GPS: -33.5000, -70.7000)", FormatoUtil.textoUbicacionGps(-33.5, -70.7))
        assertEquals("Población Zaror, Cerrillos (Lat: -33.5000, Lng: -70.7000)", FormatoUtil.textoUbicacionMapa(-33.5, -70.7))
    }

    @Test
    fun posicionMarcador_conCoordenadasRealesLasRespeta() {
        assertEquals(-33.1 to -70.1, FormatoUtil.posicionMarcador(3, -33.1, -70.1))
    }

    @Test
    fun posicionMarcador_sinCoordenadas_desplazaDesdeLaSede() {
        val (lat, lng) = FormatoUtil.posicionMarcador(1, null, null)
        assertEquals(FormatoUtil.LAT_ZAROR + 0.0012, lat, 1e-9)
        assertEquals(FormatoUtil.LNG_ZAROR + 0.0012, lng, 1e-9)
        val (lat2, _) = FormatoUtil.posicionMarcador(2, -33.0, null)
        assertEquals(FormatoUtil.LAT_ZAROR + 0.0024, lat2, 1e-9)
    }
}
