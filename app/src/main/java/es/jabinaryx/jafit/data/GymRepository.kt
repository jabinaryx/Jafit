package es.jabinaryx.jafit.data

import es.jabinaryx.jafit.data.local.EjercicioRealizado
import es.jabinaryx.jafit.data.local.EjercicioRutina
import es.jabinaryx.jafit.data.local.Entreno
import es.jabinaryx.jafit.data.local.GymDao
import es.jabinaryx.jafit.data.local.Nota
import es.jabinaryx.jafit.data.local.Rutina

class GymRepository(private val dao: GymDao) {
    val entrenos = dao.listarEntrenos();
    val notas = dao.listarNotas()

    fun ejercicios(entrenoId: Long) = dao.listarEjercicios(entrenoId);

    suspend fun guardar(entreno: Entreno) = dao.insertarEntreno(entreno);

    suspend fun guardar(ejercicio: EjercicioRealizado) = dao.insertarEjercicio(ejercicio.copy(orden = dao.siguienteOrden(ejercicio.entrenoId)))

    suspend fun actualizar(entreno: Entreno) = dao.actualizarEntreno(entreno);

    suspend fun borrar(entreno: Entreno) = dao.borrarEntreno(entreno);

    suspend fun actualizar(ejercicio: EjercicioRealizado) = dao.actualizarEjercicio(ejercicio);

    suspend fun borrar(ejercicio: EjercicioRealizado) = dao.borrarEjercicio(ejercicio);

    suspend fun ultimaVez(nombre: String, entrenoId: Long) = dao.ultimaVez(nombre, entrenoId);

    val rutinas = dao.listarRutinas()

    fun ejerciciosRutina(rutinaId: Long) = dao.listarEjerciciosRutina(rutinaId)

    suspend fun guardar(rutina: Rutina) = dao.insertarRutina(rutina)

    suspend fun guardar(e: EjercicioRutina) = dao.insertarEjercicioRutina(e.copy(orden = dao.siguienteOrdenRutina(e.rutinaId)))

    suspend fun borrar(rutina: Rutina) = dao.borrarRutina(rutina)

    suspend fun borrar(e: EjercicioRutina) = dao.borrarEjercicioRutina(e)

    suspend fun empezar(rutina: Rutina, fecha: String) = dao.empezarRutina(rutina, fecha)

    suspend fun actualizar(rutina: Rutina) = dao.actualizarRutina(rutina)

    suspend fun actualizar(ejercicio: EjercicioRutina) = dao.actualizarEjercicioRutina(ejercicio)

    suspend fun guardar(nota: Nota) = dao.insertarNota(nota)
    suspend fun actualizar(nota: Nota) = dao.actualizarNota(nota)

    suspend fun borrar(nota: Nota) = dao.borrarNota(nota)

    suspend fun reordenar(lista: List<EjercicioRealizado>) = dao.actualizarEjercicios(lista)

    suspend fun reordenarRutina(lista: List<EjercicioRutina>) = dao.actualizarEjerciciosRutina(lista)

    suspend fun progreso(nombre: String) = dao.progreso(nombre)
}