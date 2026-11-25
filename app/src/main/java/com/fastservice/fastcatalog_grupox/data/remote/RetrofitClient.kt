package com.fastservice.fastcatalog_grupox.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Crea el cliente Retrofit hacia el backend.
 * La URL viene de BuildConfig.API_BASE_URL (gradle.properties -> zaror.apiBaseUrl):
 *  - Emulador + backend local: http://10.0.2.2:8080/
 *  - AWS EC2:                  http://<IP_PUBLICA>:8080/
 */
object RetrofitClient {

    const val TIEMPO_ESPERA_SEGUNDOS = 8L

    /** Retrofit exige que la URL base termine en "/". */
    fun normalizarUrl(baseUrl: String): String {
        val limpia = baseUrl.trim()
        return if (limpia.endsWith("/")) limpia else "$limpia/"
    }

    fun crear(baseUrl: String): ApiService {
        val log = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        val cliente = OkHttpClient.Builder()
            .addInterceptor(log)
            .connectTimeout(TIEMPO_ESPERA_SEGUNDOS, TimeUnit.SECONDS)
            .readTimeout(TIEMPO_ESPERA_SEGUNDOS, TimeUnit.SECONDS)
            .writeTimeout(TIEMPO_ESPERA_SEGUNDOS, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(normalizarUrl(baseUrl))
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
