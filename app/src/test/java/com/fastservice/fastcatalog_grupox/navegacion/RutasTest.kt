package com.fastservice.fastcatalog_grupox.navegacion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RutasTest {

    @Test
    fun rutasPrincipales_coincidenConLosRoles() {
        assertEquals(listOf("vecino", "directiva", "encargado"), Rutas.principales)
        assertEquals("vecino", Rutas.VECINO)
        assertEquals("directiva", Rutas.DIRECTIVA)
        assertEquals("encargado", Rutas.ENCARGADO)
    }

    @Test
    fun detalle_construyeRutaConArgumento() {
        assertEquals("detalle/{idAlerta}", Rutas.DETALLE)
        assertEquals("detalle/15", Rutas.detalle(15))
    }

    @Test
    fun esPrincipal_distingueRutas() {
        assertTrue(Rutas.esPrincipal("vecino"))
        assertFalse(Rutas.esPrincipal("detalle/{idAlerta}"))
        assertFalse(Rutas.esPrincipal(null))
    }
}
