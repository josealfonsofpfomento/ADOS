package com.fpfomento.adosmontecastelo.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

// T3, parte 3 (extra): entidad, DAO y base de datos de Room para el historial de donaciones.
// Código generado con IA (Claude Code) y revisado por el autor.

/** Entidad `Donacion` del modelo de datos de la T1 (fecha en formato ISO yyyy-MM-dd). */
@Entity(tableName = "donaciones")
data class Donacion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val usuarioId: Long,
    val fecha: String,
)

@Dao
interface DonacionDao {
    @Insert
    suspend fun insertar(donacion: Donacion): Long

    @Query("SELECT * FROM donaciones WHERE usuarioId = :usuarioId ORDER BY fecha DESC")
    fun obtenerPorUsuario(usuarioId: Long): Flow<List<Donacion>>
}

@Database(entities = [Donacion::class], version = 1, exportSchema = false)
abstract class AdosDatabase : RoomDatabase() {
    abstract fun donacionDao(): DonacionDao

    companion object {
        @Volatile private var instancia: AdosDatabase? = null

        fun obtener(context: Context): AdosDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AdosDatabase::class.java,
                    "ados.db",
                ).build().also { instancia = it }
            }
    }
}
