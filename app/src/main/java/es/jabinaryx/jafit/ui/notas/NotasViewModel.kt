package es.jabinaryx.jafit.ui.notas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import es.jabinaryx.jafit.GymApplication
import es.jabinaryx.jafit.data.GymRepository
import es.jabinaryx.jafit.data.local.Nota
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotasViewModel(private val repo: GymRepository) : ViewModel() {
    val notas = repo.notas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun crear(texto: String) {
        viewModelScope.launch {
            repo.guardar(Nota(texto = texto, fecha = LocalDate.now().toString()))
        }
    }
    fun editar(n: Nota) { viewModelScope.launch { repo.actualizar(n) } }
    fun borrar(n: Nota) { viewModelScope.launch { repo.borrar(n) } }

    companion object {
        val Factory = viewModelFactory {
            initializer { NotasViewModel((this[APPLICATION_KEY] as GymApplication).repository) }
        }
    }
}