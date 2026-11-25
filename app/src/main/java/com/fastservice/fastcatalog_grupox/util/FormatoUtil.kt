package com.fastservice.fastcatalog_grupox.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Funciones de formato reutilizadas por el ViewModel y la UI. */
object FormatoUtil {

    /** Coordenadas de referencia: Sede Social Población Zaror, Cerrillos. */
    const val LAT_ZAROR = -33.5042
    const val LNG_ZAROR = -70.7185

    fun horaActual(fecha: Date = Date()): String =
        SimpleDateFormat("HH:mm - dd/MM", Locale.getDefault()).format(fecha)

    fun coordenada(valor: Double): String = String.format(Locale.US, "%.4f", valor)

    fun textoUbicacionGps(lat: Double, lng: Double): String =
        "Población Zaror, Cerrillos (GPS: ${coordenada(lat)}, ${coordenada(lng)})"

    fun textoUbicacionMapa(lat: Double, lng: Double): String =
        "Población Zaror, Cerrillos (Lat: ${coordenada(lat)}, Lng: ${coordenada(lng)})"

    /** Marcadores separados para alertas sin coordenadas (para que no queden encimados). */
    fun posicionMarcador(indice: Int, lat: Double?, lng: Double?): Pair<Double, Double> =
        if (lat != null && lng != null) lat to lng
        else (LAT_ZAROR + indice * 0.0012) to (LNG_ZAROR + indice * 0.0012)
}
