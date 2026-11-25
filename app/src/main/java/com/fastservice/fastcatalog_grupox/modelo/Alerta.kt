package com.fastservice.fastcatalog_grupox.modelo

/**
 * MODEL (MVVM): representa una alerta comunitaria tal como la usa la app.
 * No depende de Android (ni de Room ni de Retrofit), por eso se prueba fácil en la JVM.
 */
data class Alerta(
    val id: Long = 0,                     // id local (Room / SQLite)
    val tipo: String,                     // Robo / Asalto, Incendio, Médica, Sospecha
    val fechaHora: String,                // "HH:mm - dd/MM"
    val ubicacion: String,                // dirección o coordenadas
    val descripcion: String,              // detalle del incidente
    val estado: EstadoAlerta = EstadoAlerta.ACTIVA,
    val fotoRuta: String? = null,         // ruta del archivo JPG guardado en el almacenamiento interno
    val latitud: Double? = null,
    val longitud: Double? = null,
    val sincronizada: Boolean = false,    // true cuando el backend en AWS confirmó la recepción
    val remoteId: Long? = null            // id que asignó la base de datos MySQL en AWS
) {
    val tieneFoto: Boolean get() = !fotoRuta.isNullOrBlank()
    val tieneCoordenadas: Boolean get() = latitud != null && longitud != null
}

/** Fallas de componentes físicos de la alarma (vista del Encargado). */
data class FallaSistema(
    val id: Int,
    val componente: String,
    val descripcion: String,
    val estado: String = "PENDIENTE"
)
