package com.fastservice.fastcatalog_grupox.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File

/** Recurso nativo (almacenamiento + imágenes): guardar, cargar, escalar y convertir fotos. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AlmacenFotosTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val almacen = AlmacenFotos(context)

    private fun bitmap(ancho: Int, alto: Int) =
        Bitmap.createBitmap(ancho, alto, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.RED) }

    @Test
    fun escalaProporcional_reduceSoloImagenesGrandes() {
        assertEquals(320 to 240, AlmacenFotos.escalaProporcional(320, 240))
        assertEquals(640 to 320, AlmacenFotos.escalaProporcional(1280, 640))
        assertEquals(320 to 640, AlmacenFotos.escalaProporcional(640, 1280))
        assertEquals(0 to 0, AlmacenFotos.escalaProporcional(0, 0))
        assertEquals(640 to 1, AlmacenFotos.escalaProporcional(6400, 1))
    }

    @Test
    fun guardarBitmap_pequeno_creaArchivoJpgEnCarpetaInterna() {
        val ruta = almacen.guardarBitmap(bitmap(100, 80))
        val archivo = File(ruta)
        assertTrue(archivo.exists())
        assertTrue(ruta.contains(AlmacenFotos.CARPETA))
        assertTrue(ruta.endsWith(".jpg"))
        assertTrue(archivo.absolutePath.startsWith(context.filesDir.absolutePath))
    }

    @Test
    fun guardarBitmap_grande_seRedimensiona() {
        val ruta = almacen.guardarBitmap(bitmap(1600, 1200))
        val cargada = almacen.cargar(ruta)
        assertNotNull(cargada)
        assertEquals(AlmacenFotos.LADO_MAXIMO, maxOf(cargada!!.width, cargada.height))
    }

    @Test
    fun cargar_casosSinImagen_devuelveNull() {
        assertNull(almacen.cargar(null))
        assertNull(almacen.cargar(""))
        assertNull(almacen.cargar("/no/existe.jpg"))
    }

    @Test
    fun guardarDesdeUri_imagenValida() {
        val bytes = ByteArrayOutputStream().also { bitmap(50, 50).compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
        val uri = Uri.parse("content://galeria/imagen/1")
        shadowOf(context.contentResolver).registerInputStream(uri, ByteArrayInputStream(bytes))

        val ruta = almacen.guardarDesdeUri(uri)
        assertNotNull(ruta)
        assertTrue(File(ruta!!).exists())
    }

    @Test
    fun guardarDesdeUri_archivoQueNoEsImagen_devuelveNull() {
        val uri = Uri.parse("content://galeria/texto/2")
        shadowOf(context.contentResolver).registerInputStream(uri, ByteArrayInputStream("no soy una imagen".toByteArray()))
        assertNull(almacen.guardarDesdeUri(uri))
    }

    @Test
    fun aBase64_conviertePara_enviarAAWS() {
        val ruta = almacen.guardarBitmap(bitmap(10, 10))
        val base64 = almacen.aBase64(ruta)
        assertNotNull(base64)
        assertTrue(base64!!.isNotBlank())
        assertFalse(base64.contains("\n"))
        assertNull(almacen.aBase64("/no/existe.jpg"))
    }

    @Test
    fun eliminar_borraElArchivo() {
        val ruta = almacen.guardarBitmap(bitmap(10, 10))
        assertTrue(almacen.eliminar(ruta))
        assertFalse(File(ruta).exists())
        assertFalse(almacen.eliminar(null))
        assertFalse(almacen.eliminar(" "))
    }
}
