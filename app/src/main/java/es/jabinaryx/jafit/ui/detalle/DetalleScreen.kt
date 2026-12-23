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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleScreen(entrenoId: Long, titulo: String, onVolver: () -> Unit) {
    val viewModel: DetalleViewModel = viewModel(
        key = "detalle-$entrenoId",
        factory = DetalleViewModel.factory(entrenoId)
    )
    val ejercicios by viewModel.ejercicios.collectAsStateWithLifecycle()
    var mostrarDialogo by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titulo) },
                navigationIcon = { TextButton(onClick = onVolver) { Text("Atrás") } }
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
                    trailingContent = { Text(if (e.subirPeso) "Subir" else "Mantener") }
                )
            }
        }
    }

    if (mostrarDialogo) {
        DialogoEjercicio(
            onCerrar = { mostrarDialogo = false },
            onGuardar = { nombre, peso, series, repes, subir ->
                viewModel.agregar(nombre, peso, series, repes, subir)
                mostrarDialogo = false
            }
        )
    }
}

@Composable
private fun DialogoEjercicio(
    onCerrar: () -> Unit,
    onGuardar: (String, Double, Int, String, Boolean) -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var peso by rememberSaveable { mutableStateOf("") }
    var series by rememberSaveable { mutableStateOf("") }
    var repes by rememberSaveable { mutableStateOf("") }
    var subir by rememberSaveable { mutableStateOf(false) }

    val pesoNumero = peso.replace(',', '.').toDoubleOrNull()
    val seriesNumero = series.toIntOrNull()

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Nuevo ejercicio") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(nombre, { nombre = it }, label = { Text("Ejercicio") })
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