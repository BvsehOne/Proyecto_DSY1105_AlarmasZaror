package com.fastservice.fastcatalog_grupox.data

import com.fastservice.fastcatalog_grupox.data.local.AlertaEntity
import com.fastservice.fastcatalog_grupox.data.remote.AlertaDto
import com.fastservice.fastcatalog_grupox.modelo.Alerta
import com.fastservice.fastcatalog_grupox.modelo.EstadoAlerta

/**
 * Conversores entre capas:
 *  Entity (Room/SQLite)  <->  Modelo (app)  ->  DTO (JSON para la API en AWS)
 * Así cada capa puede cambiar sin romper las otras.
 */
fun AlertaEntity.aModelo(): Alerta = Alerta(
    id = id,
    tipo = tipo,
    fechaHora = fechaHora,
    ubicacion = ubicacion,
    descripcion = descripcion,
    estado = EstadoAlerta.desdeTexto(estado),
    fotoRuta = fotoRuta,
    latitud = latitud,
    longitud = longitud,
    sincronizada = sincronizada,
    remoteId = remoteId
)

fun Alerta.aEntity(): AlertaEntity = AlertaEntity(
    id = id,
    tipo = tipo,
    fechaHora = fechaHora,
    ubicacion = ubicacion,
    descripcion = descripcion,
    estado = estado.texto,
    fotoRuta = fotoRuta,
    latitud = latitud,
    longitud = longitud,
    sincronizada = sincronizada,
    remoteId = remoteId
)

fun Alerta.aDto(dispositivo: String, fotoBase64: String?): AlertaDto = AlertaDto(
    id = remoteId,
    idLocal = id,
    tipo = tipo,
    fechaHora = fechaHora,
    ubicacion = ubicacion,
    descripcion = descripcion,
    estado = estado.texto,
    latitud = latitud,
    longitud = longitud,
    dispositivo = dispositivo,
    fotoBase64 = fotoBase64
)
