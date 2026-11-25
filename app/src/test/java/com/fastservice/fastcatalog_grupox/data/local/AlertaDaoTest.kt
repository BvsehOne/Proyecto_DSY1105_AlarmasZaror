package com.fastservice.fastcatalog_grupox.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Prueba la base de datos SQLite REAL (Room) en la JVM gracias a Robolectric.
 * Cubre el CRUD completo: insertar, recuperar, actualizar y eliminar (IE 2.3.1).
 */
@RunWith(RobolectricTestRunner::class)
class AlertaDaoTest {

    private lateinit var bd: AppDatabase
    private lateinit var dao: AlertaDao

    @Before
    fun crearBd() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        bd = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = bd.alertaDao()
    }

    @After
    fun cerrarBd() {
        bd.close()
    }

    private fun entidad(tipo: String = "Robo") =
        AlertaEntity(tipo = tipo, fechaHora = "10:00 - 01/12", ubicacion = "Los Jazmines #425", descripcion = "Robo en la esquina")

    @Test
    fun insertar_y_recuperarPorId() = runTest {
        val id = dao.insertar(entidad())
        val leida = dao.obtenerPorId(id)
        assertNotNull(leida)
        assertEquals("Robo", leida!!.tipo)
        assertEquals("ACTIVA", leida.estado)
    }

    @Test
    fun observarAlertas_ordenaDelMasNuevoAlMasAntiguo() = runTest {
        dao.insertar(entidad("Primera"))
        dao.insertar(entidad("Segunda"))
        assertEquals(listOf("Segunda", "Primera"), dao.observarAlertas().first().map { it.tipo })
    }

    @Test
    fun actualizarEstado_modificaLaFila() = runTest {
        val id = dao.insertar(entidad())
        assertEquals(1, dao.actualizarEstado(id, "EN PROCESO"))
        assertEquals("EN PROCESO", dao.obtenerPorId(id)!!.estado)
        assertEquals(0, dao.actualizarEstado(999, "RESUELTA"))
    }

    @Test
    fun marcarSincronizada_yPendientes() = runTest {
        val id1 = dao.insertar(entidad("A"))
        dao.insertar(entidad("B"))
        assertEquals(2, dao.obtenerNoSincronizadas().size)

        dao.marcarSincronizada(id1, 77)
        val pendientes = dao.obtenerNoSincronizadas()
        assertEquals(listOf("B"), pendientes.map { it.tipo })
        assertEquals(77L, dao.obtenerPorId(id1)!!.remoteId)
        assertTrue(dao.obtenerPorId(id1)!!.sincronizada)
    }

    @Test
    fun eliminar_borraLaFila() = runTest {
        val id = dao.insertar(entidad())
        assertEquals(1, dao.eliminar(id))
        assertNull(dao.obtenerPorId(id))
        assertEquals(0, dao.eliminar(id))
    }

    @Test
    fun appDatabase_obtener_esSingleton() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        AppDatabase.reiniciar()
        val a = AppDatabase.obtener(context)
        val b = AppDatabase.obtener(context)
        assertSame(a, b)
        AppDatabase.reiniciar()
        AppDatabase.reiniciar() // segunda vez: no hay instancia, no falla
        assertEquals("alarmas_zaror.db", AppDatabase.NOMBRE_BD)
    }
}
