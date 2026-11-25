package com.fastservice.fastcatalog_grupox.di

import android.content.Context
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import com.fastservice.fastcatalog_grupox.data.local.AppDatabase
import com.fastservice.fastcatalog_grupox.modelo.Alerta
import com.fastservice.fastcatalog_grupox.util.AlmacenFotos
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * Prueba de integración: Room real + Retrofit real + foto real,
 * todo armado por ContenedorApp como en la app (sin emulador).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ContenedorAppTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private lateinit var servidor: MockWebServer

    @Before
    fun preparar() {
        AppDatabase.reiniciar()
        servidor = MockWebServer().apply { start() }
    }

    @After
    fun cerrar() {
        servidor.shutdown()
        AppDatabase.reiniciar()
    }

    @Test
    fun nombreDispositivo_noEstaVacio() {
        assertTrue(ContenedorApp.nombreDispositivo().isNotBlank())
    }

    @Test
    fun crearRepositorio_conUrlPorDefecto() {
        // Usa BuildConfig.API_BASE_URL (no se hace ninguna llamada de red aquí)
        assertTrue(ContenedorApp.crearRepositorio(context).obtenerFallas().isNotEmpty())
    }

    @Test
    fun repositorio_guardaEnSQLite_yEnviaFotoBase64AlBackend() = runTest {
        servidor.enqueue(MockResponse().setHeader("Content-Type", "application/json").setBody("""{"id": 1}"""))
        servidor.enqueue(MockResponse().setHeader("Content-Type", "application/json").setBody("""{"id": 2, "tipo": "ALERTA_CREADA", "dispositivo": "x"}"""))

        val repo = ContenedorApp.crearRepositorio(context, servidor.url("/").toString())
        val ruta = AlmacenFotos(context).guardarBitmap(Bitmap.createBitmap(20, 20, Bitmap.Config.ARGB_8888))
        val id = repo.registrarAlerta(
            Alerta(tipo = "Incendio", fechaHora = "21:00 - 25/11", ubicacion = "Pasaje 4", descripcion = "Fuego en basural", fotoRuta = ruta)
        )

        val cuerpo = servidor.takeRequest().body.readUtf8()
        assertTrue("El JSON debe llevar la foto en Base64", cuerpo.contains("fotoBase64"))
        assertTrue(repo.obtenerAlerta(id)!!.sincronizada)
    }
}
