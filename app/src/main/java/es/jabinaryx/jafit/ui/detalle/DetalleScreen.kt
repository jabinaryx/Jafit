package es.jabinaryx.jafit.ui.detalle

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import es.jabinaryx.jafit.data.local.EjercicioRealizado
import es.jabinaryx.jafit.data.local.UltimaVez
import es.jabinaryx.jafit.ui.componentes.ConfirmarBorrado
import es.jabinaryx.jafit.ui.componentes.MenuFila
import es.jabinaryx.jafit.ui.componentes.TarjetaEjercicio
import sh.calvin.reorderable.ReorderableItem
import androidx.compose.ui.graphics.Color
import es.jabinaryx.jafit.ui.componentes.DialogoProgreso
import sh.calvin.reorderable.rememberReorderableLazyListState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleScreen(entrenoId: Long, titulo: String, onVolver: () -> Unit) {
    val viewModel: DetalleViewModel = viewModel(
        key = "detalle-$entrenoId",
        factory = DetalleViewModel.factory(entrenoId)
    )
    val ejercicios by viewModel.ejercicios.collectAsStateWithLifecycle()
    var mostrarDialogo by rememberSaveable { mutableStateOf(false) }
    var editando by remember { mutableStateOf<EjercicioRealizado?>(null) }
    var borrando by remember { mutableStateOf<EjercicioRealizado?>(null) }
    var viendo by remember { mutableStateOf<String?>(null) }

    var lista by remember { mutableStateOf(emptyList<EjercicioRealizado>()) }
    LaunchedEffect(ejercicios) { lista = ejercicios }
    val estadoLista = rememberLazyListState()
    val arrastre = rememberReorderableLazyListState(estadoLista) { de, a ->
        estadoLista.requestScrollToItem(
            estadoLista.firstVisibleItemIndex,
            estadoLista.firstVisibleItemScrollOffset
        )
        lista = lista.toMutableList().apply { add(a.index, removeAt(de.index)) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titulo, color = MaterialTheme.colorScheme.primary) },
                navigationIcon = { TextButton(onClick = onVolver) { Text("Volver") } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { mostrarDialogo = true }) { Text("+") }
        }
    ) { padding ->
        if (lista.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay ejercicios guardados en este entreno",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                state = estadoLista,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = 8.dp,
                    end = 16.dp,
                    bottom = 88.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(lista, key = { it.id }) { e ->
                    ReorderableItem(arrastre, key = e.id) { arrastrando ->
                        val borde =
                            if (arrastrando) MaterialTheme.colorScheme.primary else Color.Transparent
                        Box(
                            Modifier
                                .longPressDraggableHandle(onDragStopped = {
                                    viewModel.reordenar(
                                        lista
                                    )
                                })
                                .border(2.dp, borde, CardDefaults.shape)
                        ) {
                            TarjetaEjercicio(e) {
                                MenuFila(
                                    onEditar = { editando = e },
                                    onBorrar = { borrando = e },
                                    onProgreso = { viendo = e.nombre }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogo) {
        DialogoEjercicio(
            buscarUltima = viewModel::ultimaVez,
            onCerrar = { mostrarDialogo = false },
            onGuardar = { nombre, peso, series, repes, subir, incremento ->
                viewModel.agregar(nombre, peso, series, repes, subir, incremento)
                mostrarDialogo = false
            }
        )
    }
    editando?.let { original ->
        DialogoEjercicio(
            inicial = original,
            buscarUltima = viewModel::ultimaVez,
            onCerrar = { editando = null },
            onGuardar = { nombre, peso, series, repes, subir, incremento ->
                viewModel.editar(
                    original.copy(
                        nombre = nombre, peso = peso, series = series,
                        repes = repes, subirPeso = subir, incremento = incremento
                    )
                )
                editando = null
            }
        )
    }
    borrando?.let { e ->
        ConfirmarBorrado(e.nombre, { viewModel.borrar(e) }, { borrando = null })
    }

    viendo?.let { nombre ->
        DialogoProgreso(nombre, viewModel::progreso) { viendo = null }
    }
}

@Composable
private fun DialogoEjercicio(
    buscarUltima: suspend (String) -> UltimaVez?,
    inicial: EjercicioRealizado? = null,
    onCerrar: () -> Unit,
    onGuardar: (String, Double, Int, String, Boolean, Double?) -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf(inicial?.nombre ?: "") }
    var peso by rememberSaveable { mutableStateOf(inicial?.peso?.toString() ?: "") }
    var series by rememberSaveable { mutableStateOf(inicial?.series?.toString() ?: "") }
    var repes by rememberSaveable { mutableStateOf(inicial?.repes ?: "") }
    var subir by rememberSaveable { mutableStateOf(inicial?.subirPeso ?: false) }
    var incremento by rememberSaveable { mutableStateOf(inicial?.incremento?.toString() ?: "") }

    val pesoNumero = peso.replace(',', '.').toDoubleOrNull()
    val seriesNumero = series.toIntOrNull()

    val ultima by produceState<UltimaVez?>(null, nombre) {
        value = if (nombre.isBlank()) null else buscarUltima(nombre.trim())
    }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Text(
                if (inicial == null) "Nuevo ejercicio" else "Editar ejercicio",
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(nombre, { nombre = it }, label = { Text("Ejercicio") })

                val anterior = ultima?.ejercicio
                Text(
                    if (anterior == null) "Sin registro anterior"
                    else "Última vez: ${anterior.peso} kg · ${anterior.repes}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    peso, { peso = it }, label = { Text("Peso (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    series, { series = it }, label = { Text("Series") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(repes, { repes = it }, label = { Text("Repes (8, 8, 6)") })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = subir, onCheckedChange = { subir = it })
                    Text("Subir peso la próxima vez")
                }
                if (subir) {
                    OutlinedTextField(
                        incremento, { incremento = it }, label = { Text("Cuánto subir (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = nombre.isNotBlank() && pesoNumero != null && seriesNumero != null,
                onClick = {
                    onGuardar(
                        nombre.trim(), pesoNumero!!, seriesNumero!!, repes.trim().ifBlank { "10, 10, 10" }, subir,
                        if (subir) incremento.replace(',', '.').toDoubleOrNull() else null
                    )
                }
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}