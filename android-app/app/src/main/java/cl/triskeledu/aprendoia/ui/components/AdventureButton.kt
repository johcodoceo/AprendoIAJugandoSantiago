package cl.triskeledu.aprendoia.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale

/** Acciones destacadas con acentos de color relacionados con su función. */
@Composable
fun AdventureButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val label = text.lowercase(Locale.ROOT)
    val accent = when {
        label.contains("selfie") || label.contains("100") -> Color(0xFFCC4178) // rosa premio
        label.contains("qr") || label.contains("escan") -> Color(0xFF008B97) // turquesa escáner
        label.contains("video") || label.contains("cápsula") -> Color(0xFF7048C7) // violeta aprendizaje
        else -> Color(0xFF3258E8) // azul principal
    }
    val icon = when {
        label.contains("selfie") || label.contains("100") -> Icons.Default.EmojiEvents
        label.contains("qr") || label.contains("escan") -> Icons.Default.QrCodeScanner
        label.contains("video") || label.contains("cápsula") -> Icons.Default.AutoAwesome
        else -> Icons.Default.ArrowForward
    }
    AppPrimaryButton(onClick = onClick, enabled = enabled, modifier = modifier.height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = accent, contentColor = Color.White,
            disabledContainerColor = Color(0xFFD5DDEB), disabledContentColor = Color(0xFF5A708C))) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(text, fontWeight = FontWeight.Bold)
            Icon(icon, contentDescription = null)
        }
    }
}
