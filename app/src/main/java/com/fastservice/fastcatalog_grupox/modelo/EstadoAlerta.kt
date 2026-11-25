package com.fastservice.fastcatalog_grupox.modelo

/**
 * Ciclo de vida de una alerta: ACTIVA -> EN PROCESO -> RESUELTA.
 * [texto] es lo que se guarda en SQLite y se envía a la API.
 */
enum class EstadoAlerta(val texto: String) {
    ACTIVA("ACTIVA"),
    EN_PROCESO("EN PROCESO"),
    RESUELTA("RESUELTA");

    /** Siguiente estado permitido, o null si la alerta ya está cerrada. */
    fun siguiente(): EstadoAlerta? = when (this) {
        ACTIVA -> EN_PROCESO
        EN_PROCESO -> RESUELTA
        RESUELTA -> null
    }

    companion object {
        /** Convierte el texto guardado en la BD al enum. Si es desconocido, se asume ACTIVA. */
        fun desdeTexto(texto: String?): EstadoAlerta =
            entries.firstOrNull { it.texto.equals(texto?.trim(), ignoreCase = true) } ?: ACTIVA
    }
}
