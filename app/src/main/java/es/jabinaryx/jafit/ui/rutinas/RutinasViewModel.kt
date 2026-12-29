package es.jabinaryx.jafit.ui.rutinas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import es.jabinaryx.jafit.GymApplication
import es.jabinaryx.jafit.data.GymRepository
import es.jabinaryx.jafit.data.local.EjercicioRutina
import es.jabinaryx.jafit.data.local.Rutina
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RutinasViewModel(private val repo: GymRepository) : ViewModel() {
    val rutinas = repo.rutinas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun ejercicios(rutinaId: Long) = repo.ejerciciosRutina(rutinaId)

    fun crear(nombre: String) { viewModelScope.launch { repo.guardar(Rutina(nombre = nombre)) } }
    fun agregar(rutinaId: Long, nombre: String) {
        viewModelScope.launch { repo.guardar(EjercicioRutina(rutinaId = rutinaId, nombre = nombre)) }
    }
    fun borrar(r: Rutina) { viewModelScope.launch { repo.borrar(r) } }
    fun borrar(e: EjercicioRutina) { viewModelScope.launch { repo.borrar(e) } }

    fun editar(r: Rutina) { viewModelScope.launch { repo.actualizar(r) }}

    fun editar(e: EjercicioRutina) { viewModelScope.launch { repo.actualizar(e) }}
    fun empezar(r: Rutina, onListo: () -> Unit) {
        viewModelScope.launch {
            repo.empezar(r, LocalDate.now().toString())
            onListo()
        }
    }

    fun reordenar(lista: List<EjercicioRutina>) {
        viewModelScope.launch { repo.reordenarRutina(lista.mapIndexed { i, e -> e.copy(orden = i) }) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                RutinasViewModel((this[APPLICATION_KEY] as GymApplication).repository)
            }
        }
    }
}