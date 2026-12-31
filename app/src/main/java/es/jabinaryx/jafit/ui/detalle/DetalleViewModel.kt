package es.jabinaryx.jafit.ui.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import es.jabinaryx.jafit.GymApplication
import es.jabinaryx.jafit.data.GymRepository
import es.jabinaryx.jafit.data.local.EjercicioRealizado
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetalleViewModel(
    private val repository: GymRepository,
    private val entrenoId: Long
) : ViewModel() {

    val ejercicios = repository.ejercicios(entrenoId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun agregar(nombre: String, peso: Double, series: Int, repes: String, subirPeso: Boolean, incremento: Double?) {
        viewModelScope.launch {
            repository.guardar(
                EjercicioRealizado(
                    entrenoId = entrenoId, nombre = nombre, peso = peso,
                    series = series, repes = repes, subirPeso = subirPeso,
                    incremento = incremento
                )
            )
        }
    }

    fun reordenar(lista: List<EjercicioRealizado>) {
        viewModelScope.launch { repository.reordenar(lista.mapIndexed { i, e -> e.copy(orden = i) }) }
    }
    fun editar(ejercicio: EjercicioRealizado) {
        viewModelScope.launch { repository.actualizar(ejercicio) }
    }

    fun borrar(ejercicio: EjercicioRealizado) {
        viewModelScope.launch { repository.borrar(ejercicio) }
    }

    suspend fun ultimaVez(nombre: String) = repository.ultimaVez(nombre, entrenoId);

    suspend fun progreso(nombre: String) = repository.progreso(nombre)

    companion object {
        fun factory(entrenoId: Long) = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as GymApplication
                DetalleViewModel(app.repository, entrenoId)
            }
        }
    }
}