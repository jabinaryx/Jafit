package es.jabinaryx.jafit.ui.componentes


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import es.jabinaryx.jafit.data.local.EjercicioRealizado
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val es = Locale.forLanguageTag("es-ES")
private val mes = DateTimeFormatter.ofPattern("MMM", es)
private val diaSemana = DateTimeFormatter.ofPattern("EEEE", es)

private fun kg(valor: Double) = valor.toString().removeSuffix(".0")

@Composable
private fun colores() =
    CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)

@Composable
fun TarjetaEntreno(nombre: String, fecha: LocalDate, onClick: () -> Unit, menu: @Composable () -> Unit) {
    val verde = MaterialTheme.colorScheme.primary
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), colors = colores()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.width(56.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "${fecha.dayOfMonth}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = verde
                )
                Text(fecha.format(mes), color = verde)
                Text("${fecha.year}", color = verde)
            }
            Column(Modifier.weight(1f).padding(start = 30.dp)) {
                Text(nombre, style = MaterialTheme.typography.titleLarge)
                Text(fecha.format(diaSemana), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            menu()
        }
    }
}

@Composable
fun TarjetaEjercicio(e: EjercicioRealizado, menu: @Composable () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), colors = colores()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(e.nombre, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${e.series} series: ${e.repes}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val incremento = e.incremento?.let { " +${it.toString().removeSuffix(".0")} kg" } ?: ""
                Text(
                    if (e.subirPeso) "Subir peso$incremento" else "Mantener",
                    color = if (e.subirPeso) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                "${e.peso.toString().removeSuffix(".0")} kg",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.primary
            )
            menu()
        }
    }
}