package com.fastservice.fastcatalog_grupox.validacion

/**
 * Reglas de validación del formulario de alerta, separadas de la UI y del ViewModel.
 * Cada función devuelve el mensaje de error o null si el campo es válido.
 *
 * Para la defensa: agregar una validación nueva = agregar una condición aquí
 * + un test en ValidadorAlertaTest.
 */
object ValidadorAlerta {

    const val MIN_UBICACION = 4
    const val MIN_DESCRIPCION = 5
    const val MAX_DESCRIPCION = 200

    fun validarUbicacion(ubicacion: String): String? {
        val limpio = ubicacion.trim()
        return when {
            limpio.isEmpty() -> "La ubicación es obligatoria"
            limpio.length < MIN_UBICACION -> "Ingresa una dirección válida (mínimo $MIN_UBICACION caracteres)"
            limpio.none { it.isLetterOrDigit() } -> "La ubicación debe contener letras o números"
            else -> null
        }
    }

    fun validarDescripcion(descripcion: String): String? {
        val limpio = descripcion.trim()
        return when {
            limpio.isEmpty() -> "El detalle es obligatorio"
            limpio.length < MIN_DESCRIPCION -> "El detalle debe tener al menos $MIN_DESCRIPCION caracteres"
            limpio.length > MAX_DESCRIPCION -> "Máximo $MAX_DESCRIPCION caracteres (${limpio.length}/$MAX_DESCRIPCION)"
            else -> null
        }
    }

    fun validar(ubicacion: String, descripcion: String): ResultadoValidacion =
        ResultadoValidacion(
            errorUbicacion = validarUbicacion(ubicacion),
            errorDescripcion = validarDescripcion(descripcion)
        )
}

data class ResultadoValidacion(
    val errorUbicacion: String?,
    val errorDescripcion: String?
) {
    val esValido: Boolean get() = errorUbicacion == null && errorDescripcion == null
}
