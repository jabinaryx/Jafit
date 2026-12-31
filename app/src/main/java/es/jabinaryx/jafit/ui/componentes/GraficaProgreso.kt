package es.jabinaryx.jafit.ui.componentes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import es.jabinaryx.jafit.data.local.PuntoPeso

@Composable
fun DialogoProgreso(nombre: String, cargar: suspend (String) -> List<PuntoPeso>, onCerrar: () -> Unit) {
    val puntos by produceState(emptyList<PuntoPeso>(), nombre) { value = cargar(nombre) }
    val verde = MaterialTheme.colorScheme.primary

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(nombre, color = verde) },
        text = {
            if (puntos.size < 2) {
                Text("Necesitas al menos 2 días con peso para ver la gráfica")
            } else {
                val min = puntos.minOf { it.peso }
                val max = puntos.maxOf { it.peso }
                Column {
                    Text("Máx: $max kg")
                    Canvas(Modifier.fillMaxWidth().height(180.dp).padding(8.dp)) {
                        val posiciones = puntos.mapIndexed { i, p ->
                            val x = size.width * i / (puntos.size - 1)
                            val altura = if (max == min) 0.5 else (p.peso - min) / (max - min)
                            Offset(x, size.height * (1 - altura.toFloat()))
                        }
                        val linea = Path().apply {
                            moveTo(posiciones[0].x, posiciones[0].y)
                            posiciones.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(linea, verde, style = Stroke(width = 3.dp.toPx()))
                        posiciones.forEach { drawCircle(verde, 5.dp.toPx(), it) }
                    }
                    Text("Mín: $min kg")
                    Text(
                        "${puntos.first().fecha} → ${puntos.last().fecha}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onCerrar) { Text("Cerrar") } }
    )
}