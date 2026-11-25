package com.fastservice.fastcatalog_grupox.di

import android.content.Context
import android.os.Build
import com.fastservice.fastcatalog_grupox.BuildConfig
import com.fastservice.fastcatalog_grupox.data.local.AppDatabase
import com.fastservice.fastcatalog_grupox.data.remote.RetrofitClient
import com.fastservice.fastcatalog_grupox.repositorio.RepositorioAlarma
import com.fastservice.fastcatalog_grupox.util.AlmacenFotos

/**
 * Inyección de dependencias manual: arma el repositorio con
 * Room (SQLite local) + Retrofit (backend AWS) + almacenamiento de fotos.
 */
object ContenedorApp {

    fun nombreDispositivo(): String = "${Build.MANUFACTURER} ${Build.MODEL}".trim()

    fun crearRepositorio(context: Context, baseUrl: String = BuildConfig.API_BASE_URL): RepositorioAlarma {
        val bd = AppDatabase.obtener(context)
        val fotos = AlmacenFotos(context)
        return RepositorioAlarma(
            dao = bd.alertaDao(),
            api = RetrofitClient.crear(baseUrl),
            dispositivo = nombreDispositivo(),
            lectorFotoBase64 = { ruta -> fotos.aBase64(ruta) }
        )
    }
}
