
package es.jabinaryx.jafit.ui.lista

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import es.jabinaryx.jafit.GymApplication
import es.jabinaryx.jafit.data.GymRepository
import es.jabinaryx.jafit.data.local.Entreno
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ListaViewModel(private val repository: GymRepository) : ViewModel() {

    val entrenos = repository.entrenos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _entrenoCreado = MutableStateFlow(false)
    val entrenoCreado = _entrenoCreado.asStateFlow()

    fun crear(nombre: String) {
        viewModelScope.launch {
            repository.guardar(
                Entreno(
                    fecha = LocalDate.now().toString(),
                    nombre = nombre.trim()
                )
            )
            _entrenoCreado.value = true
        }
    }

    fun consumirAvisoCreacion() {
        _entrenoCreado.value = false
    }

    fun editar(entreno: Entreno) {
        viewModelScope.launch {
            repository.actualizar(entreno)
        }
    }

    fun borrar(entreno: Entreno) {
        viewModelScope.launch {
            repository.borrar(entreno)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as GymApplication
                ListaViewModel(app.repository)
            }
        }
    }
}
