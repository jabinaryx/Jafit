package es.jabinaryx.jafit.ui.detalle

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import es.jabinaryx.jafit.data.local.EjercicioRealizado
import es.jabinaryx.jafit.data.local.UltimaVez
import es.jabinaryx.jafit.ui.componentes.ConfirmarBorrado
import es.jabinaryx.jafit.ui.componentes.MenuFila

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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titulo) },
                navigationIcon = { TextButton(onClick = onVolver) { Text("Volver") } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { mostrarDialogo = true }) { Text("+") }
        }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = padding) {
            items(ejercicios, key = { it.id }) { e ->
                ListItem(
                    headlineContent = { Text(e.nombre) },
                    supportingContent = { Text("${e.peso} kg · ${e.series} series · ${e.repes}") },
                    trailingContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(if (e.subirPeso) "Subir" else "Mantener")
                            MenuFila(onEditar = { editando = e }, onBorrar = { borrando = e })
                        }
                    }
                )
            }
        }
    }

    if (mostrarDialogo) {
        DialogoEjercicio(
            buscarUltima = viewModel::ultimaVez,
            onCerrar = { mostrarDialogo = false },
            onGuardar = { nombre, peso, series, repes, subir ->
                viewModel.agregar(nombre, peso, series, repes, subir)
                mostrarDialogo = false
            },

        )
    }
    editando?.let { original ->
        DialogoEjercicio(
            inicial = original,
            buscarUltima = viewModel::ultimaVez,
            onCerrar = { editando = null },
            onGuardar = { nombre, peso, series, repes, subir ->
                viewModel.editar(
                    original.copy(
                        nombre = nombre, peso = peso, series = series,
                        repes = repes, subirPeso = subir
                    )
                )
                editando = null
            }
        )
    }
    borrando?.let { e ->
        ConfirmarBorrado(e.nombre, { viewModel.borrar(e) }, { borrando = null })
    }
}

@Composable
private fun DialogoEjercicio(
    buscarUltima: suspend (String) -> UltimaVez?,
    inicial: EjercicioRealizado? = null,
    onCerrar: () -> Unit,
    onGuardar: (String, Double, Int, String, Boolean) -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf(inicial?.nombre ?: "") }
    var peso by rememberSaveable { mutableStateOf(inicial?.peso?.toString() ?: "") }
    var series by rememberSaveable { mutableStateOf(inicial?.series?.toString() ?: "") }
    var repes by rememberSaveable { mutableStateOf(inicial?.repes ?: "") }
    var subir by rememberSaveable { mutableStateOf(inicial?.subirPeso ?: false) }

    val pesoNumero = peso.replace(',', '.').toDoubleOrNull()
    val seriesNumero = series.toIntOrNull()

    val ultima by produceState<UltimaVez?>(null, nombre) {
        value = null
        if (nombre.isNotBlank()) value = buscarUltima(nombre.trim())
    }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(if (inicial == null) "Nuevo ejercicio" else "Editar ejercicio") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(nombre, { nombre = it }, label = { Text("Ejercicio") })

                ultima?.let { u ->
                    val e = u.ejercicio
                    val decision = if (e.subirPeso) "Subir" else "Mantener"
                    Text("Última vez (${u.fecha}): ${e.peso} kg · ${e.series} series · ${e.repes} → $decision")
                    TextButton(onClick = {
                        peso = e.peso.toString()
                        series = e.series.toString()
                        repes = e.repes
                    }) { Text("Copiar datos") }
                }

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
            }
        },
        confirmButton = {
            TextButton(
                enabled = nombre.isNotBlank() && pesoNumero != null && seriesNumero != null,
                onClick = {
                    onGuardar(nombre.trim(), pesoNumero!!, seriesNumero!!, repes.trim(), subir)
                }
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}