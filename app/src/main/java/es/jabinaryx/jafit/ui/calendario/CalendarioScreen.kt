package es.jabinaryx.jafit.ui.calendario

import android.content.Context
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import es.jabinaryx.jafit.data.local.Entreno
import es.jabinaryx.jafit.ui.lista.ListaViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.core.content.edit

private val tituloMes = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("es-ES"))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarioScreen(
    onAbrir: (Entreno) -> Unit,
    viewModel: ListaViewModel = viewModel(factory = ListaViewModel.Factory)
) {
    val entrenos by viewModel.entrenos.collectAsStateWithLifecycle()
    var mesTexto by rememberSaveable { mutableStateOf(YearMonth.now().toString()) }
    var elegido by rememberSaveable { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val ajustes = remember { context.getSharedPreferences("ajustes", Context.MODE_PRIVATE) }
    var objetivo by remember { mutableIntStateOf(ajustes.getInt("objetivo", 15)) }
    var cambiando by remember { mutableStateOf(false) }

    val mes = YearMonth.parse(mesTexto)
    val porDia = entrenos.groupBy { it.fecha }
    val diasEntrenados = porDia.keys.count { it.startsWith(mesTexto) }
    val huecos = mes.atDay(1).dayOfWeek.value - 1   // la semana empieza en lunes
    val celdas = List<Int?>(huecos) { null } + (1..mes.lengthOfMonth()).toList()
    val verde = MaterialTheme.colorScheme.primary

    fun cambiarMes(paso: Long) {
        mesTexto = mes.plusMonths(paso).toString()
        elegido = null
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Calendario", color = verde) }) }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { cambiarMes(-1) }) { Text("‹") }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(mes.format(tituloMes), style = MaterialTheme.typography.titleLarge)
                }
                TextButton(onClick = { cambiarMes(1) }) { Text("›") }
            }

            Row {
                listOf("L", "M", "X", "J", "V", "S", "D").forEach {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            celdas.chunked(7).forEach { semana ->
                Row {
                    for (i in 0..6) {
                        val dia = semana.getOrNull(i)
                        Box(Modifier.weight(1f).aspectRatio(1f).padding(4.dp)) {
                            if (dia != null) {
                                val fecha = mes.atDay(dia).toString()
                                val entrenado = fecha in porDia
                                val hoy = fecha == LocalDate.now().toString()
                                Box(
                                    Modifier.fillMaxSize().clip(CircleShape)
                                        .background(if (entrenado) verde else Color.Transparent)
                                        .border(1.dp, if (hoy) verde else Color.Transparent, CircleShape)
                                        .clickable(enabled = entrenado) { elegido = fecha },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "$dia",
                                        color = if (entrenado) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(Modifier.padding(vertical = 16.dp)) {
                Text(
                    "$diasEntrenados de $objetivo días",
                    style = MaterialTheme.typography.titleLarge
                )
                LinearProgressIndicator(
                    progress = { (diasEntrenados.toFloat() / objetivo).coerceAtMost(1f) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).height(10.dp),
                    gapSize = 0.dp,
                    drawStopIndicator = {}
                )
                val faltan = objetivo - diasEntrenados
                val terminado = mes.isBefore(YearMonth.now())
                Text(
                    when {
                        faltan <= 0 -> "¡Objetivo cumplido!"
                        terminado -> "Objetivo no cumplido por $faltan días"
                        faltan == 1 -> "Te falta 1 día"
                        else -> "Te faltan $faltan días"
                    },
                    color = if (faltan <= 0) verde else MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = { cambiando = true }) { Text("Cambiar objetivo") }
            }

            porDia[elegido].orEmpty().forEach { entreno ->
                Card(
                    onClick = { onAbrir(entreno) },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Text(entreno.nombre, Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
    if (cambiando) {
        var texto by remember { mutableStateOf(objetivo.toString()) }
        val numero = texto.toIntOrNull()?.takeIf { it in 1..30 }

        AlertDialog(
            onDismissRequest = { cambiando = false },
            title = { Text("Objetivo mensual", color = verde) },
            text = {
                OutlinedTextField(
                    texto, { texto = it }, label = { Text("Días (1 a 30)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            },
            confirmButton = {
                TextButton(
                    enabled = numero != null,
                    onClick = {
                        objetivo = numero!!
                        ajustes.edit { putInt("objetivo", objetivo) }
                        cambiando = false
                    }
                ) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { cambiando = false }) { Text("Cancelar") } }
        )
    }
}