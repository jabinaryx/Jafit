package es.jabinaryx.jafit.ui.lista

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import es.jabinaryx.jafit.data.local.Entreno
import es.jabinaryx.jafit.ui.componentes.ConfirmarBorrado
import es.jabinaryx.jafit.ui.componentes.MenuFila
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import es.jabinaryx.jafit.ui.componentes.TarjetaEntreno

private val formato = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("es-ES"))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaScreen(
    onAbrir: (Entreno) -> Unit,
    viewModel: ListaViewModel = viewModel(factory = ListaViewModel.Factory)
) {
    val entrenos by viewModel.entrenos.collectAsStateWithLifecycle()
    val entrenoCreado by viewModel.entrenoCreado.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    LaunchedEffect(entrenoCreado) {
        if (entrenoCreado) {
            listState.animateScrollToItem(0)
            viewModel.consumirAvisoCreacion()
        }
    }
    var creando by remember { mutableStateOf(false) }
    var editando by remember { mutableStateOf<Entreno?>(null) }
    var borrando by remember { mutableStateOf<Entreno?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mis entrenos", color = MaterialTheme.colorScheme.primary) }) },

        floatingActionButton = {
            FloatingActionButton(onClick = { creando = true }) { Text("+") }
        }
    ) { padding ->
        if (entrenos.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay entrenos guardados",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = 8.dp,
                    end = 16.dp,
                    bottom = 88.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(entrenos, key = { it.id }) { entreno ->
                    TarjetaEntreno(
                        entreno.nombre,
                        LocalDate.parse(entreno.fecha),
                        { onAbrir(entreno) }
                    ) {
                        MenuFila(
                            onEditar = { editando = entreno },
                            onBorrar = { borrando = entreno }
                        )
                    }
                }
            }
        }
    }

    if (creando) {
        DialogoNombre("Nuevo entreno", "", onCerrar = {
            creando = false
        }) {
            viewModel.crear(it)
            creando = false
        }
    }
    editando?.let { entreno ->
        DialogoNombre("Editar entreno", entreno.nombre, onCerrar = { editando = null }) {
            viewModel.editar(entreno.copy(nombre = it))
            editando = null
        }
    }
    borrando?.let { entreno ->
        ConfirmarBorrado(entreno.nombre, { viewModel.borrar(entreno) }, { borrando = null })
    }
}

@Composable
fun DialogoNombre(
    titulo: String,
    inicial: String,
    onCerrar: () -> Unit,
    onGuardar: (String) -> Unit
) {
    var nombre by remember { mutableStateOf(inicial) }
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(titulo, color = MaterialTheme.colorScheme.primary) },
        text = {
            OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, singleLine = true)
        },
        confirmButton = {
            TextButton(enabled = nombre.isNotBlank(), onClick = { onGuardar(nombre.trim()) }) {
                Text("Guardar")
            }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}