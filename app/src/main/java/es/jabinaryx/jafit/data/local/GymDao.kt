package es.jabinaryx.jafit.data.local

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GymDao {
    @Query("SELECT * FROM Entreno ORDER BY fecha DESC")
    fun listarEntrenos(): Flow<List<Entreno>>

    @Query("SELECT * FROM EjercicioRealizado WHERE entrenoId = :entrenoId ORDER BY id")
    fun listarEjercicios(entrenoId: Long): Flow<List<EjercicioRealizado>>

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
}