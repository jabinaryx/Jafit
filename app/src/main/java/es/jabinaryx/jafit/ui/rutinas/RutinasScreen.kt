package es.jabinaryx.jafit.ui.rutinas

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import es.jabinaryx.jafit.data.local.Rutina
import es.jabinaryx.jafit.ui.componentes.ConfirmarBorrado
import es.jabinaryx.jafit.ui.lista.DialogoNombre

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RutinasScreen(
    onEmpezado: () -> Unit,
    viewModel: RutinasViewModel = viewModel(factory = RutinasViewModel.Factory)
) {
    val rutinas by viewModel.rutinas.collectAsStateWithLifecycle()
    var abierta by remember { mutableStateOf<Rutina?>(null) }
    var creando by remember { mutableStateOf(false) }
    var borrando by remember { mutableStateOf<Rutina?>(null) }
    val actual = abierta

    BackHandler(enabled = actual != null) { abierta = null }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(actual?.nombre ?: "Mis rutinas") },
                navigationIcon = {
                    if (actual != null) TextButton(onClick = { abierta = null }) { Text("Volver") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { creando = true }) { Text("+") }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (actual == null) {
                if (rutinas.isEmpty()) Text("No hay rutinas guardadas", Modifier.padding(16.dp))
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(rutinas, key = { it.id }) { r ->
                        Card(onClick = { abierta = r }) {
                            ListItem(
                                headlineContent = { Text(r.nombre, style = MaterialTheme.typography.titleLarge) },
                                trailingContent = {
                                    TextButton(onClick = { borrando = r }) { Text("Borrar") }
                                }
                            )
                        }
                    }
                }
            } else {
                val ejercicios by remember(actual.id) { viewModel.ejercicios(actual.id) }
                    .collectAsStateWithLifecycle(emptyList())
                Button(
                    onClick = { viewModel.empezar(actual, onEmpezado) },
                    enabled = ejercicios.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) { Text("Empezar hoy") }
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ejercicios, key = { it.id }) { e ->
                        Card {
                            ListItem(
                                headlineContent = { Text(e.nombre) },
                                trailingContent = {
                                    TextButton(onClick = { viewModel.borrar(e) }) { Text("Quitar") }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (creando) {
        val titulo = if (actual == null) "Nueva rutina" else "Nuevo ejercicio"
        DialogoNombre(titulo, "", onCerrar = { creando = false }) {
            if (actual == null) viewModel.crear(it) else viewModel.agregar(actual.id, it)
            creando = false
        }
    }
    borrando?.let { r ->
        ConfirmarBorrado(r.nombre, { viewModel.borrar(r) }, { borrando = null })
    }
}