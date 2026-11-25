package com.fastservice.fastcatalog_grupox.util

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Recurso nativo (notificaciones) y gestión del permiso POST_NOTIFICATIONS (IE 2.4.1). */
@RunWith(RobolectricTestRunner::class)
class NotificacionesManagerTest {

    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val manager = NotificacionesManager(app)
    private val sistema = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    @Test
    fun crearCanalAlerta_registraCanalDeAltaPrioridad() {
        manager.crearCanalAlerta()
        val canal = sistema.getNotificationChannel(NotificacionesManager.ID_CANAL)
        assertNotNull(canal)
        assertEquals(NotificationManager.IMPORTANCE_HIGH, canal.importance)
        assertEquals(NotificacionesManager.NOMBRE_CANAL, canal.name)
    }

    @Test
    fun android13_sinPermiso_noMuestraNotificacion() {
        shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertFalse(manager.tienePermiso())
        assertFalse(manager.notificarAlerta("Alerta", "Detalle"))
        assertEquals(0, shadowOf(sistema).allNotifications.size)
    }

    @Test
    fun android13_conPermiso_muestraNotificacion() {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertTrue(manager.tienePermiso())
        assertTrue(manager.notificarAlerta("🚨 Alerta", "Robo en Los Jazmines"))
        assertEquals(1, shadowOf(sistema).allNotifications.size)
    }

    @Test
    @Config(sdk = [24])
    fun android7_noNecesitaCanalNiPermiso() {
        manager.crearCanalAlerta() // en API 24 no existen canales: no debe fallar
        assertTrue(manager.tienePermiso())
        assertTrue(manager.notificarAlerta("Alerta", "Detalle"))
    }
}
