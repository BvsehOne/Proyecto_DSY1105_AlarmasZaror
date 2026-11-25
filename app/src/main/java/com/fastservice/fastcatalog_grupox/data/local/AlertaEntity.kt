package com.fastservice.fastcatalog_grupox.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabla SQLite "alertas_local" (Room). Cada propiedad es una columna.
 * Implementación inicial de Room por Marcelo Pincheira; ampliada para EP3.
 */
@Entity(tableName = "alertas_local")
data class AlertaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tipo: String,
    val fechaHora: String,
    val ubicacion: String,
    val descripcion: String,
    val estado: String = "ACTIVA",
    val fotoRuta: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val sincronizada: Boolean = false,
    val remoteId: Long? = null
)
