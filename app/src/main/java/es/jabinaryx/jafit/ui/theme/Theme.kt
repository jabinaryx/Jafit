package es.jabinaryx.jafit.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

private val Neon = Color(0xFF7CF51A)
private val Negro = Color(0xFF0C0C0F)
private val Superficie = Color(0xFF17171B)
private val Elevada = Color(0xFF222228)
private val Blanco = Color(0xFFF4F4F5)
private val Gris = Color(0xFFA1A1AA)

private val Colores = darkColorScheme(
    primary = Neon, onPrimary = Negro,
    primaryContainer = Neon, onPrimaryContainer = Negro,
    secondaryContainer = Color(0xFF24400F), onSecondaryContainer = Neon,
    background = Negro, onBackground = Blanco,
    surface = Negro, onSurface = Blanco,
    surfaceVariant = Elevada, onSurfaceVariant = Gris,
    surfaceContainer = Superficie,
    surfaceContainerHigh = Superficie,
    surfaceContainerHighest = Elevada,
    outline = Color(0xFF52525B)
)

private val base = Typography()
private val Tipografia = base.copy(
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)
)

@Composable
fun JafitTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colores, typography = Tipografia, content = content)
}