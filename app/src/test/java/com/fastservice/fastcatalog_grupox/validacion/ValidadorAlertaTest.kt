package com.fastservice.fastcatalog_grupox.validacion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas de cada regla de validación del formulario (IE 2.1.1). */
class ValidadorAlertaTest {

    // ---------- Ubicación ----------
    @Test
    fun ubicacion_vacia_esObligatoria() {
        assertEquals("La ubicación es obligatoria", ValidadorAlerta.validarUbicacion("   "))
    }

    @Test
    fun ubicacion_muyCorta_muestraMinimo() {
        val error = ValidadorAlerta.validarUbicacion("Ab1")
        assertNotNull(error)
        assertTrue(error!!.contains("mínimo ${ValidadorAlerta.MIN_UBICACION}"))
    }

    @Test
    fun ubicacion_soloSimbolos_esInvalida() {
        assertEquals("La ubicación debe contener letras o números", ValidadorAlerta.validarUbicacion("#### --"))
    }

    @Test
    fun ubicacion_correcta_noTieneError() {
        assertNull(ValidadorAlerta.validarUbicacion("Los Jazmines #425"))
    }

    // ---------- Descripción ----------
    @Test
    fun descripcion_vacia_esObligatoria() {
        assertEquals("El detalle es obligatorio", ValidadorAlerta.validarDescripcion(""))
    }

    @Test
    fun descripcion_muyCorta_muestraMinimo() {
        assertEquals("El detalle debe tener al menos 5 caracteres", ValidadorAlerta.validarDescripcion("Robo"))
    }

    @Test
    fun descripcion_muyLarga_muestraContador() {
        val texto = "a".repeat(ValidadorAlerta.MAX_DESCRIPCION + 1)
        assertEquals("Máximo 200 caracteres (201/200)", ValidadorAlerta.validarDescripcion(texto))
    }

    @Test
    fun descripcion_enElLimite_esValida() {
        assertNull(ValidadorAlerta.validarDescripcion("a".repeat(ValidadorAlerta.MAX_DESCRIPCION)))
        assertNull(ValidadorAlerta.validarDescripcion("Robo en la esquina"))
    }

    // ---------- Formulario completo ----------
    @Test
    fun validar_conDatosVacios_retornaAmbosErrores() {
        val r = ValidadorAlerta.validar("", "")
        assertFalse(r.esValido)
        assertNotNull(r.errorUbicacion)
        assertNotNull(r.errorDescripcion)
    }

    @Test
    fun validar_soloUbicacionMala_esInvalido() {
        val r = ValidadorAlerta.validar("", "Robo en la esquina")
        assertFalse(r.esValido)
        assertNull(r.errorDescripcion)
    }

    @Test
    fun validar_soloDescripcionMala_esInvalido() {
        val r = ValidadorAlerta.validar("Los Jazmines #425", "x")
        assertFalse(r.esValido)
        assertNull(r.errorUbicacion)
    }

    @Test
    fun validar_conDatosCorrectos_esValido() {
        val r = ValidadorAlerta.validar("Los Jazmines #425", "Robo en la esquina")
        assertTrue(r.esValido)
        assertEquals(ResultadoValidacion(null, null), r)
    }
}
