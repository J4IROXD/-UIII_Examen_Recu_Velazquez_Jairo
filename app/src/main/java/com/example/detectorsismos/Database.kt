package com.example.detectorsismos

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

// ===================== MODELO: BASE DE DATOS LOCAL (ROOM) =====================

// ENTIDAD: representa una tabla. Cada objeto Registro es una fila de la tabla "registros".
@Entity(tableName = "registros")
data class Registro(
    @PrimaryKey(autoGenerate = true) val id: Int = 0, // Llave primaria, se genera sola
    val fecha: String,   // Ej. "31/12/2026 14:00:00"
    val fuerzaG: Float   // Fuerza G registrada en m/s²
)

// DAO (Data Access Object): aquí se escriben las operaciones sobre la tabla.
@Dao
interface RegistroDao {

    // Inserta un registro. "suspend" = se ejecuta dentro de una corrutina (no bloquea la pantalla)
    @Insert
    suspend fun insertar(registro: Registro)

    // Obtiene todos los registros, del más nuevo al más viejo.
    // Regresa un Flow: cada vez que la tabla cambia, la lista se actualiza sola en la pantalla.
    @Query("SELECT * FROM registros ORDER BY id DESC")
    fun obtenerTodos(): Flow<List<Registro>>
}

// BASE DE DATOS: une las entidades con sus DAOs.
@Database(entities = [Registro::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    abstract fun registroDao(): RegistroDao

    companion object {
        private var instancia: AppDatabase? = null

        // Crea la base de datos solo una vez (patrón Singleton) y después reutiliza la misma
        fun obtener(context: Context): AppDatabase {
            if (instancia == null) {
                instancia = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sismos.db" // Nombre del archivo de la base de datos
                ).build()
            }
            return instancia!!
        }
    }
}
