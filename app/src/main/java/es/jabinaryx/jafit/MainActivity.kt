package es.jabinaryx.jafit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import es.jabinaryx.jafit.ui.detalle.DetalleScreen
import es.jabinaryx.jafit.ui.lista.ListaScreen
import es.jabinaryx.jafit.ui.theme.JafitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JafitTheme {
                var abiertoId by rememberSaveable() { mutableStateOf<Long?>(null) }
                var titulo by rememberSaveable { mutableStateOf("") }

                val id = abiertoId
                if (id == null) {
                    ListaScreen(onAbrir = { titulo = it.nombre; abiertoId = it.id })
                } else {
                    BackHandler() { abiertoId = null }
                    DetalleScreen(entrenoId = id, titulo = titulo, onVolver = { abiertoId = null })

                }
            }
        }
    }
}