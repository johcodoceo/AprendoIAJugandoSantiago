package cl.triskeledu.aprendoia.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Identidad de aventura urbana: índigo, océano, violeta, coral y oro. */
val MainBlue = Color(0xFF3258E8)
val DarkBlue = Color(0xFF152750)
val OffWhite = Color(0xFFF5F7FF)
val RewardGold = Color(0xFFFFC247)
val SuccessGreen = Color(0xFF148A68)
val PurpleAccent = Color(0xFF7048C7)
val TealAccent = Color(0xFF008B97)
val CoralAccent = Color(0xFFCC4178)

private val scheme = lightColorScheme(
    primary = MainBlue, onPrimary = Color.White,
    primaryContainer = Color(0xFFE7ECFF), onPrimaryContainer = DarkBlue,
    secondary = PurpleAccent, onSecondary = Color.White,
    secondaryContainer = Color(0xFFEEE7FF), onSecondaryContainer = DarkBlue,
    tertiary = TealAccent, onTertiary = Color.White,
    tertiaryContainer = Color(0xFFDCF7F7), onTertiaryContainer = Color(0xFF004F58),
    background = OffWhite, surface = Color.White, onBackground = DarkBlue,
    onSurface = DarkBlue, surfaceVariant = Color(0xFFEAF0FD),
    onSurfaceVariant = Color(0xFF52637E), outline = Color(0xFFACBBDC),
    error = Color(0xFFC43953)
)
private val shapes = Shapes(
    extraSmall = RoundedCornerShape(9.dp), small = RoundedCornerShape(13.dp),
    medium = RoundedCornerShape(19.dp), large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)
@Composable
fun AprendoIaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = Typography(), shapes = shapes, content = content)
}
