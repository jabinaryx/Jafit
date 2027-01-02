package es.jabinaryx.jafit.ui.rutinas

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import es.jabinaryx.jafit.data.local.EjercicioRutina
import es.jabinaryx.jafit.data.local.Rutina
import es.jabinaryx.jafit.ui.componentes.ConfirmarBorrado
import es.jabinaryx.jafit.ui.componentes.MenuFila
import es.jabinaryx.jafit.ui.lista.DialogoNombre
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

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
    var editando by remember { mutableStateOf<Rutina?>(null) }
    var editandoEjercicio by remember { mutableStateOf<EjercicioRutina?>(null) }
    val actual = abierta
    val margen = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp)

    BackHandler(enabled = actual != null) { abierta = null }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        actual?.nombre ?: "Mis rutinas",
                        color = if (actual == null) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface
                    )
                },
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
                if (rutinas.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No hay rutinas guardadas",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = margen,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(rutinas, key = { it.id }) { r ->
                            Card(onClick = { abierta = r }) {
                                ListItem(
                                    trailingContent = {
                                        MenuFila(
                                            onEditar = { editando = r },
                                            onBorrar = { borrando = r }
                                        )
                                    }
                                ) {
                                    Text(
                                        r.nombre,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                val ejercicios by remember(actual.id) { viewModel.ejercicios(actual.id) }
                    .collectAsStateWithLifecycle(emptyList())
                var lista by remember(actual.id) { mutableStateOf(emptyList<EjercicioRutina>()) }
                LaunchedEffect(ejercicios) { lista = ejercicios }
                val estadoLista = rememberLazyListState()
                val arrastre = rememberReorderableLazyListState(estadoLista) { de, a ->
                    estadoLista.requestScrollToItem(
                        estadoLista.firstVisibleItemIndex,
                        estadoLista.firstVisibleItemScrollOffset
                    )
                    lista = lista.toMutableList().apply { add(a.index, removeAt(de.index)) }
                }

                Button(
                    onClick = { viewModel.empezar(actual, onEmpezado) },
                    enabled = ejercicios.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) { Text("Empezar hoy") }
                if (lista.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No hay ejercicios guardados en esta rutina",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        state = estadoLista,
                        contentPadding = margen,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(lista, key = { it.id }) { e ->
                            ReorderableItem(arrastre, key = e.id) { arrastrando ->
                                val borde = if (arrastrando) MaterialTheme.colorScheme.primary
                                else Color.Transparent
                                Card(
                                    Modifier
                                        .longPressDraggableHandle(onDragStopped = {
                                            viewModel.reordenar(
                                                lista
                                            )
                                        })
                                        .border(2.dp, borde, CardDefaults.shape)
                                ) {
                                    ListItem(
                                        trailingContent = {
                                            MenuFila(
                                                onEditar = { editandoEjercicio = e },
                                                onBorrar = { viewModel.borrar(e) }
                                            )
                                        }
                                    ) { Text(e.nombre) }
                                }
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
        editando?.let { r ->
            DialogoNombre("Editar rutina", r.nombre, onCerrar = { editando = null }) {
                viewModel.editar(r.copy(nombre = it))
                editando = null
            }
        }
        editandoEjercicio?.let { e ->
            DialogoNombre("Editar ejercicio", e.nombre, onCerrar = { editandoEjercicio = null }) {
                viewModel.editar(e.copy(nombre = it))
                editandoEjercicio = null
            }
        }
    }
}