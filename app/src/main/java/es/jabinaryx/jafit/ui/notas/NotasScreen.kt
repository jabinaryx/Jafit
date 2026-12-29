package es.jabinaryx.jafit.ui.notas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import es.jabinaryx.jafit.data.local.Nota
import es.jabinaryx.jafit.ui.componentes.ConfirmarBorrado
import es.jabinaryx.jafit.ui.componentes.MenuFila

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotasScreen(viewModel: NotasViewModel = viewModel(factory = NotasViewModel.Factory)) {
    val notas by viewModel.notas.collectAsStateWithLifecycle()
    var creando by remember { mutableStateOf(false) }
    var editando by remember { mutableStateOf<Nota?>(null) }
    var borrando by remember { mutableStateOf<Nota?>(null) }
    val verde = MaterialTheme.colorScheme.primary

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis notas", color = verde) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { creando = true }) {
                Text("+")
            }
        }
    ) { padding ->

        if (notas.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay notas guardadas",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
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
                items(notas, key = { it.id }) { n ->
                    Card(
                        onClick = { editando = n },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        ListItem(
                            colors = ListItemDefaults.colors(
                                containerColor = Color.Transparent
                            ),
                            supportingContent = {
                                Text(
                                    n.fecha,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            trailingContent = {
                                MenuFila(
                                    onEditar = { editando = n },
                                    onBorrar = { borrando = n }
                                )
                            }
                        ) {
                            Text(
                                n.texto,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (creando) {
        DialogoNota("Nueva nota", "", { creando = false }) {
            viewModel.crear(it)
            creando = false
        }
    }

    editando?.let { n ->
        DialogoNota("Editar nota", n.texto, { editando = null }) {
            viewModel.editar(n.copy(texto = it))
            editando = null
        }
    }

    borrando?.let { n ->
        ConfirmarBorrado(
            "esta nota",
            { viewModel.borrar(n) },
            { borrando = null }
        )
    }
}

@Composable
private fun DialogoNota(
    titulo: String,
    inicial: String,
    onCerrar: () -> Unit,
    onGuardar: (String) -> Unit
) {
    var texto by remember { mutableStateOf(inicial) }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Text(titulo, color = MaterialTheme.colorScheme.primary)
        },
        text = {
            OutlinedTextField(
                texto,
                { texto = it },
                minLines = 4,
                maxLines = 10
            )
        },
        confirmButton = {
            TextButton(
                enabled = texto.isNotBlank(),
                onClick = { onGuardar(texto.trim()) }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) {
                Text("Cancelar")
            }
        }
    )
}