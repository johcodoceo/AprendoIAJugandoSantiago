package cl.triskeledu.aprendoia.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val MainBlue = Color(0xFF1769E8)
val DarkBlue = Color(0xFF103B73)
val OffWhite = Color(0xFFF5F8FC)

private val colorScheme = lightColorScheme(
    primary = MainBlue,
    onPrimary = Color.White,
    secondary = Color(0xFF7C3AED),
    background = OffWhite,
    surface = Color.White,
    onSurface = Color(0xFF13243D),
    onBackground = Color(0xFF13243D)
)

@Composable
fun AprendoIaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colorScheme, typography = Typography(), content = content)
}
