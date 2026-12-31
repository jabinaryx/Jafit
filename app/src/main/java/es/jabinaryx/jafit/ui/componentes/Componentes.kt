package es.jabinaryx.jafit.ui.componentes

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.*
import androidx.compose.runtime.*

@Composable
fun MenuFila(onEditar: () -> Unit, onBorrar: () -> Unit, onProgreso: (() -> Unit)? = null) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { abierto = true }) { Text("⋮") }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            DropdownMenuItem(text = { Text("Editar") }, onClick = { abierto = false; onEditar() })
            DropdownMenuItem(text = { Text("Borrar") }, onClick = { abierto = false; onBorrar() })
            if (onProgreso != null) {
                DropdownMenuItem(text = { Text("Ver progreso") }, onClick = { abierto = false; onProgreso() })
            }
        }
    }
}

@Composable
fun ConfirmarBorrado(nombre: String, onConfirmar: () -> Unit, onCerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("¿Borrar $nombre?", color = MaterialTheme.colorScheme.primary) },
        text = { Text("Vas a borrar este entreno, no se puede deshacer") },
        confirmButton = { TextButton(onClick = { onConfirmar(); onCerrar() }) { Text("Borrar") } },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}