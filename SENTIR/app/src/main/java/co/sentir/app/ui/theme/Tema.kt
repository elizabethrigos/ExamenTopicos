package co.sentir.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Paleta tomada de las pantallas del diseño. */
object Sentir {
    val Azul = Color(0xFF233F80)        // encabezado y botones principales
    val AzulOscuro = Color(0xFF153359)  // títulos
    val Fondo = Color(0xFFDBEAF4)       // fondo de las pantallas
    val Tarjeta = Color(0xFFFFFFFF)
    val AzulSuave = Color(0xFFEDF4FA)   // cajas de información, ícono, pestaña activa
    val Gris = Color(0xFF6E8096)        // textos secundarios
    val Borde = Color(0xFFE3EAF2)
    val TextoHeader = Color(0xFFD5DEEE)

    val Verde = Color(0xFF218559)
    val VerdeSuave = Color(0xFFE5F3EB)
    val Ambar = Color(0xFF986708)
    val AmbarSuave = Color(0xFFFFF1D6)
    val Rojo = Color(0xFFB84C4C)
    val RojoSuave = Color(0xFFFBE5E5)
}

private val esquema = lightColorScheme(
    primary = Sentir.Azul,
    onPrimary = Color.White,
    secondary = Sentir.AzulOscuro,
    background = Sentir.Fondo,
    onBackground = Sentir.AzulOscuro,
    surface = Sentir.Tarjeta,
    onSurface = Sentir.AzulOscuro,
    error = Sentir.Rojo
)

private val tipografia = Typography(
    headlineMedium = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White),
    titleLarge = TextStyle(fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Sentir.AzulOscuro),
    bodyLarge = TextStyle(fontSize = 15.sp, color = Sentir.AzulOscuro),
    bodyMedium = TextStyle(fontSize = 14.sp, color = Sentir.AzulOscuro),
    bodySmall = TextStyle(fontSize = 13.sp, color = Sentir.Gris),
    labelLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
)

@Composable
fun SentirTema(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = esquema, typography = tipografia, content = content)
}
