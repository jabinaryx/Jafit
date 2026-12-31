package es.jabinaryx.jafit.data.local

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GymDao {
    @Query("SELECT * FROM Entreno ORDER BY fecha DESC, id DESC")
    fun listarEntrenos(): Flow<List<Entreno>>

    @Query("SELECT * FROM EjercicioRealizado WHERE entrenoId = :entrenoId ORDER BY orden, id")
    fun listarEjercicios(entrenoId: Long): Flow<List<EjercicioRealizado>>

    @Query("""
    SELECT er.*, e.fecha 
        FROM EjercicioRealizado er
        JOIN Entreno e ON e.id = er.entrenoId
        JOIN Entreno actual ON actual.id = :entrenoId
    WHERE LOWER(TRIM(er.nombre)) = LOWER(TRIM(:nombre))
      AND (e.fecha < actual.fecha OR (e.fecha = actual.fecha AND e.id < actual.id))
    ORDER BY e.fecha DESC, e.id DESC, er.id DESC
    LIMIT 1
        """)
    suspend fun ultimaVez(nombre: String, entrenoId: Long): UltimaVez?

    @Query("SELECT * FROM Rutina ORDER BY nombre")
    fun listarRutinas(): Flow<List<Rutina>>

    @Query("SELECT * FROM EjercicioRutina WHERE rutinaId = :rutinaId ORDER BY orden, id")
    fun listarEjerciciosRutina(rutinaId: Long): Flow<List<EjercicioRutina>>

    @Query("SELECT * FROM EjercicioRutina WHERE rutinaId = :rutinaId ORDER BY orden, id")
    suspend fun ejerciciosDeRutina(rutinaId: Long): List<EjercicioRutina>

    @Insert suspend fun insertarRutina(rutina: Rutina): Long

    @Insert suspend fun insertarEjercicioRutina(ejercicio: EjercicioRutina): Long

    @Delete suspend fun borrarRutina(rutina: Rutina)

    @Delete suspend fun borrarEjercicioRutina(ejercicio: EjercicioRutina)

    @Transaction
    suspend fun empezarRutina(rutina: Rutina, fecha: String) {
        val entrenoId = insertarEntreno(Entreno(fecha = fecha, nombre = rutina.nombre))
        ejerciciosDeRutina(rutina.id).forEachIndexed { i, e ->
            val anterior = ultimaVez(e.nombre, entrenoId)?.ejercicio
            insertarEjercicio(
                anterior?.copy(
                    id = 0, entrenoId = entrenoId, nombre = e.nombre, orden = i,
                    peso = anterior.peso + (anterior.incremento ?: 0.0),
                    series = if (anterior.series == 0) 3 else anterior.series,
                    repes = anterior.repes.ifBlank { "10, 10, 10" },
                    subirPeso = false, incremento = null
                ) ?: EjercicioRealizado(
                    entrenoId = entrenoId, nombre = e.nombre, orden = i,
                    peso = 0.0, series = 3, repes = "10, 10, 10", subirPeso = false
                )
            )
        }
    }
    @Insert
    suspend fun insertarEntreno(entreno: Entreno): Long

    @Insert
    suspend fun insertarEjercicio(ejercicio: EjercicioRealizado): Long

    @Update
    suspend fun actualizarEntreno(entreno: Entreno)

    @Delete
    suspend fun borrarEntreno(entreno: Entreno)

    @Update
    suspend fun actualizarEjercicio(ejercicio: EjercicioRealizado)

    @Delete
    suspend fun borrarEjercicio(ejercicio: EjercicioRealizado)

    @Update
    suspend fun actualizarRutina(rutina: Rutina)

    @Update
    suspend fun actualizarEjercicioRutina(ejercicio: EjercicioRutina)

    @Query("SELECT * FROM Nota ORDER BY id DESC") fun listarNotas(): Flow<List<Nota>>

    @Insert suspend fun insertarNota(nota: Nota): Long

    @Update suspend fun actualizarNota(nota: Nota)

    @Delete suspend fun borrarNota(nota: Nota)

    @Query("SELECT COALESCE(MAX(orden), -1) + 1 FROM EjercicioRealizado WHERE entrenoId = :id")
    suspend fun siguienteOrden(id: Long): Int

    @Query("SELECT COALESCE(MAX(orden), -1) + 1 FROM EjercicioRutina WHERE rutinaId = :id")
    suspend fun siguienteOrdenRutina(id: Long): Int

    @Update suspend fun actualizarEjercicios(lista: List<EjercicioRealizado>)

    @Update suspend fun actualizarEjerciciosRutina(lista: List<EjercicioRutina>)

    @Query("""
    SELECT e.fecha AS fecha, MAX(er.peso) AS peso
    FROM EjercicioRealizado er
    JOIN Entreno e ON e.id = er.entrenoId
    WHERE LOWER(TRIM(er.nombre)) = LOWER(TRIM(:nombre)) AND er.peso > 0
    GROUP BY e.fecha
    ORDER BY e.fecha
""")
    suspend fun progreso(nombre: String): List<PuntoPeso>
}