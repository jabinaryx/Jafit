package es.jabinaryx.jafit.ui.lista

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import es.jabinaryx.jafit.data.local.Entreno
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val formato = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("es-ES"))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaScreen(onAbrir: (Entreno) -> Unit, viewModel: ListaViewModel = viewModel(factory = ListaViewModel.Factory)) {
    val entrenos by viewModel.entrenos.collectAsStateWithLifecycle()
    var mostrarDialogo by rememberSaveable { mutableStateOf(false) }
    var nombre by rememberSaveable { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mis entrenos") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { mostrarDialogo = true }) { Text("+") }
        }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = padding) {
            items(entrenos, key = { it.id }) { entreno ->
                ListItem(
                    modifier = Modifier.clickable{ onAbrir(entreno) },
                    headlineContent = { Text(entreno.nombre) },
                    supportingContent = { Text(LocalDate.parse(entreno.fecha).format(formato)) }
                )
            }
        }
    }

    if (mostrarDialogo) {
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text("Nuevo entreno") },
            text = {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre (Torso A)") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    enabled = nombre.isNotBlank(),
                    onClick = {
                        viewModel.crear(nombre)
                        nombre = ""
                        mostrarDialogo = false
                    }
                ) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogo = false }) { Text("Cancelar") }
            }
        )
    }
}