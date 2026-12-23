package es.jabinaryx.jafit.data

import es.jabinaryx.jafit.data.local.EjercicioRealizado
import es.jabinaryx.jafit.data.local.Entreno
import es.jabinaryx.jafit.data.local.GymDao

class GymRepository(private val dao: GymDao) {
    val entrenos = dao.listarEntrenos();

    fun ejercicios(entrenoId: Long) = dao.listarEjercicios(entrenoId);

    suspend fun guardar(entreno: Entreno) = dao.insertarEntreno(entreno);

    suspend fun guardar(ejercicio: EjercicioRealizado) = dao.insertarEjercicio(ejercicio);

    suspend fun actualizar(entreno: Entreno) = dao.actualizarEntreno(entreno);

    suspend fun borrar(entreno: Entreno) = dao.borrarEntreno(entreno);

    suspend fun actualizar(ejercicio: EjercicioRealizado) = dao.actualizarEjercicio(ejercicio);

    suspend fun borrar(ejercicio: EjercicioRealizado) = dao.borrarEjercicio(ejercicio);
}