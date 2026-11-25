package com.fastservice.fastcatalog_grupox.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * DAO = operaciones SQL sobre la tabla alertas_local (CRUD).
 * Las funciones "suspend" se ejecutan fuera del hilo principal (corrutinas).
 * observarAlertas() devuelve un Flow: cada vez que la tabla cambia, emite la lista nueva
 * y la UI se recompone sola.
 */
@Dao
interface AlertaDao {

    // READ (reactivo)
    @Query("SELECT * FROM alertas_local ORDER BY id DESC")
    fun observarAlertas(): Flow<List<AlertaEntity>>

    // READ (uno)
    @Query("SELECT * FROM alertas_local WHERE id = :id")
    suspend fun obtenerPorId(id: Long): AlertaEntity?

    // READ (pendientes de subir a AWS)
    @Query("SELECT * FROM alertas_local WHERE sincronizada = 0 ORDER BY id ASC")
    suspend fun obtenerNoSincronizadas(): List<AlertaEntity>

    // CREATE: devuelve el id autogenerado
    @Insert
    suspend fun insertar(alerta: AlertaEntity): Long

    // UPDATE
    @Query("UPDATE alertas_local SET estado = :estado WHERE id = :id")
    suspend fun actualizarEstado(id: Long, estado: String): Int

    @Query("UPDATE alertas_local SET sincronizada = 1, remoteId = :remoteId WHERE id = :id")
    suspend fun marcarSincronizada(id: Long, remoteId: Long?): Int

    // DELETE
    @Query("DELETE FROM alertas_local WHERE id = :id")
    suspend fun eliminar(id: Long): Int
}
