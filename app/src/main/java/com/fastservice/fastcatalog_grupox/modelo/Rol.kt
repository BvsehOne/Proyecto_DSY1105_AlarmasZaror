package com.fastservice.fastcatalog_grupox.modelo

/** Perfiles de usuario. Cada uno corresponde a una pantalla (ruta de navegación). */
enum class Rol(val etiqueta: String, val ruta: String) {
    VECINO("Vecino/a", "vecino"),
    DIRECTIVA("Directiva", "directiva"),
    ENCARGADO("Encargado", "encargado");

    companion object {
        fun desdeRuta(ruta: String?): Rol = entries.firstOrNull { it.ruta == ruta } ?: VECINO
    }
}

/** Tipos de incidente que puede elegir el vecino en el formulario. */
enum class TipoIncidente(val etiqueta: String) {
    ROBO("Robo / Asalto"),
    INCENDIO("Incendio"),
    MEDICA("Médica"),
    SOSPECHA("Sospecha")
}
