package com.fastservice.fastcatalog_grupox.navegacion

import com.fastservice.fastcatalog_grupox.modelo.Rol

/**
 * Rutas de navegación (NavHost). Se definen como constantes para no escribir
 * strings "a mano" en varias pantallas (evita errores de tipeo).
 */
object Rutas {
    val VECINO = Rol.VECINO.ruta
    val DIRECTIVA = Rol.DIRECTIVA.ruta
    val ENCARGADO = Rol.ENCARGADO.ruta

    const val ARG_ID = "idAlerta"
    const val DETALLE = "detalle/{$ARG_ID}"

    fun detalle(id: Long): String = "detalle/$id"

    /** Rutas que aparecen en la barra inferior. */
    val principales: List<String> get() = Rol.entries.map { it.ruta }

    fun esPrincipal(ruta: String?): Boolean = ruta != null && ruta in principales
}
