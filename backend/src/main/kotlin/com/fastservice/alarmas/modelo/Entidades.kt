package com.fastservice.alarmas.modelo

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Lob
import jakarta.persistence.Table
import java.time.Instant

/** Tabla "alertas" en MySQL: copia en la nube de las alertas emitidas desde la app. */
@Entity
@Table(name = "alertas")
class AlertaRegistro(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var idLocal: Long? = null,
    @Column(nullable = false, length = 60)
    var tipo: String = "",
    @Column(length = 40)
    var fechaHora: String = "",
    @Column(nullable = false, length = 300)
    var ubicacion: String = "",
    @Column(nullable = false, length = 500)
    var descripcion: String = "",
    @Column(nullable = false, length = 20)
    var estado: String = "ACTIVA",
    var latitud: Double? = null,
    var longitud: Double? = null,
    @Column(length = 120)
    var dispositivo: String? = null,
    @Lob
    var fotoBase64: String? = null,
    var creadoEn: Instant = Instant.now(),
    var actualizadoEn: Instant = Instant.now()
)

/**
 * Tabla "eventos": bitácora GENÉRICA. Guarda cualquier JSON que envíe la app
 * (cambio de rol, GPS, foto, alerta creada, etc.) en la columna datosJson.
 */
@Entity
@Table(name = "eventos")
class EventoRegistro(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(nullable = false, length = 60)
    var tipo: String = "EVENTO",
    @Column(length = 120)
    var dispositivo: String = "desconocido",
    @Lob
    var datosJson: String = "{}",
    var recibidoEn: Instant = Instant.now()
)
