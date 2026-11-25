package com.fastservice.fastcatalog_grupox.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/**
 * Recurso nativo: notificaciones del sistema.
 *  - Android 8+ (API 26) exige un canal de notificación.
 *  - Android 13+ (API 33) exige el permiso POST_NOTIFICATIONS en tiempo de ejecución.
 */
class NotificacionesManager(private val context: Context) {

    companion object {
        const val ID_CANAL = "CANAL_ALERTAS_ZAROR"
        const val NOMBRE_CANAL = "Alertas Urgentes Población Zaror"
    }

    fun crearCanalAlerta() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(ID_CANAL, NOMBRE_CANAL, NotificationManager.IMPORTANCE_HIGH)
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(canal)
        }
    }

    fun tienePermiso(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    /** Muestra la notificación solo si hay permiso. Devuelve true si se mostró. */
    @SuppressLint("MissingPermission") // el permiso se verifica en tienePermiso()
    fun notificarAlerta(titulo: String, detalle: String): Boolean {
        if (!tienePermiso()) return false
        crearCanalAlerta()
        val notificacion = NotificationCompat.Builder(context, ID_CANAL)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(titulo)
            .setContentText(detalle)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(System.currentTimeMillis().toInt(), notificacion)
            true
        } catch (e: SecurityException) {
            false
        }
    }
}
