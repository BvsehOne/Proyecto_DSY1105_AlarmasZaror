package com.fastservice.fastcatalog_grupox.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Base de datos SQLite de la app (archivo "alarmas_zaror.db" en el teléfono).
 * Patrón Singleton: una sola instancia para toda la app.
 */
@Database(entities = [AlertaEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun alertaDao(): AlertaDao

    companion object {
        const val NOMBRE_BD = "alarmas_zaror.db"

        @Volatile
        private var instancia: AppDatabase? = null

        fun obtener(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    NOMBRE_BD
                )
                    // La versión 1 nunca se usó en producción: si cambia el esquema se recrea.
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instancia = it }
            }

        /** Solo para pruebas: cierra y olvida la instancia única. */
        internal fun reiniciar() {
            instancia?.close()
            instancia = null
        }
    }
}
