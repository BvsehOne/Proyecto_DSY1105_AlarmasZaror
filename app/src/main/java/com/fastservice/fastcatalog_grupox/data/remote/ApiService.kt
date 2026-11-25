package com.fastservice.fastcatalog_grupox.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Endpoints del microservicio Spring Boot desplegado en AWS EC2 (ver carpeta /backend). */
interface ApiService {

    @GET("api/alertas")
    suspend fun obtenerAlertas(): List<AlertaDto>

    @POST("api/alertas")
    suspend fun registrarAlerta(@Body alerta: AlertaDto): AlertaDto

    @PUT("api/alertas/{id}/estado")
    suspend fun actualizarEstado(@Path("id") id: Long, @Body cuerpo: CambioEstadoDto): AlertaDto

    /** Endpoint genérico: recibe cualquier dato en formato JSON. */
    @POST("api/eventos")
    suspend fun registrarEvento(@Body evento: EventoDto): EventoDto
}
