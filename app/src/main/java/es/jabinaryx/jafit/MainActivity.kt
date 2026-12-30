package es.jabinaryx.jafit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import es.jabinaryx.jafit.ui.calendario.CalendarioScreen
import es.jabinaryx.jafit.ui.detalle.DetalleScreen
import es.jabinaryx.jafit.ui.lista.ListaScreen
import es.jabinaryx.jafit.ui.notas.NotasScreen
import es.jabinaryx.jafit.ui.rutinas.RutinasScreen
import es.jabinaryx.jafit.ui.theme.JafitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent { JafitTheme { App() } }
    }
}

@Composable
private fun App() {
    var pestana by rememberSaveable { mutableIntStateOf(0) }
    var abiertoId by rememberSaveable { mutableStateOf<Long?>(null) }
    var titulo by rememberSaveable { mutableStateOf("") }

    val id = abiertoId
    if (id != null) {
        BackHandler { abiertoId = null }
        DetalleScreen(entrenoId = id, titulo = titulo, onVolver = { abiertoId = null })
        return
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                listOf(
                    "Entrenos" to R.drawable.ic_entrenos,
                    "Rutinas" to R.drawable.ic_rutinas,
                    "Calendario" to R.drawable.ic_calendario,
                    "Notas" to R.drawable.ic_notas
                ).forEachIndexed { i, (nombre, icono) ->
                    NavigationBarItem(
                        selected = pestana == i, onClick = { pestana = i },
                        icon = { Icon(painterResource(icono), contentDescription = null) },
                        label = { Text(nombre) }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).consumeWindowInsets(padding)) {
            when (pestana) {
                0 -> ListaScreen(onAbrir = { titulo = it.nombre; abiertoId = it.id })
                1 -> RutinasScreen(onEmpezado = { pestana = 0 })
                2 -> CalendarioScreen(onAbrir = { titulo = it.nombre; abiertoId = it.id })
                else -> NotasScreen()
            }
        }
    }
}