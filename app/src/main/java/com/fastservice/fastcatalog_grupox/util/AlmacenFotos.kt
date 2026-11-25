package com.fastservice.fastcatalog_grupox.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.File
import java.io.FileOutputStream

/**
 * Guarda las fotos de evidencia (cámara o galería) en el almacenamiento INTERNO de la app
 * (context.filesDir/evidencias). Ninguna otra app puede leerlas -> integración segura.
 * En SQLite solo se guarda la RUTA del archivo, no la imagen.
 */
class AlmacenFotos(private val context: Context) {

    companion object {
        const val CARPETA = "evidencias"
        const val LADO_MAXIMO = 640      // px: se reduce el tamaño para no saturar memoria ni red
        const val CALIDAD_JPG = 80

        /** Calcula el tamaño final manteniendo la proporción. */
        fun escalaProporcional(ancho: Int, alto: Int, ladoMaximo: Int = LADO_MAXIMO): Pair<Int, Int> {
            val mayor = maxOf(ancho, alto)
            if (mayor <= ladoMaximo) return ancho to alto
            val factor = ladoMaximo.toFloat() / mayor
            return maxOf(1, (ancho * factor).toInt()) to maxOf(1, (alto * factor).toInt())
        }
    }

    private fun carpeta(): File = File(context.filesDir, CARPETA).apply { if (!exists()) mkdirs() }

    /** Foto desde la cámara (TakePicturePreview entrega un Bitmap). */
    fun guardarBitmap(bitmap: Bitmap): String {
        val (ancho, alto) = escalaProporcional(bitmap.width, bitmap.height)
        val ajustado = if (ancho != bitmap.width || alto != bitmap.height) {
            Bitmap.createScaledBitmap(bitmap, ancho, alto, true)
        } else bitmap
        val archivo = File(carpeta(), "evidencia_${System.currentTimeMillis()}.jpg")
        FileOutputStream(archivo).use { salida ->
            ajustado.compress(Bitmap.CompressFormat.JPEG, CALIDAD_JPG, salida)
        }
        return archivo.absolutePath
    }

    /** Foto desde la galería (GetContent entrega un Uri). Devuelve null si no se pudo leer. */
    fun guardarDesdeUri(uri: Uri): String? {
        val bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            ?: return null
        return guardarBitmap(bitmap)
    }

    fun cargar(ruta: String?): Bitmap? {
        if (ruta.isNullOrBlank()) return null
        val archivo = File(ruta)
        return if (archivo.exists()) BitmapFactory.decodeFile(archivo.absolutePath) else null
    }

    /** Convierte la foto a texto Base64 para enviarla en el JSON hacia AWS. */
    fun aBase64(ruta: String): String? {
        val archivo = File(ruta)
        if (!archivo.exists()) return null
        return Base64.encodeToString(archivo.readBytes(), Base64.NO_WRAP)
    }

    fun eliminar(ruta: String?): Boolean = !ruta.isNullOrBlank() && File(ruta).delete()
}
