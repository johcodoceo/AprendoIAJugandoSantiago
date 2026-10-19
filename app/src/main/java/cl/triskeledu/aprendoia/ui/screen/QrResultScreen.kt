package cl.triskeledu.aprendoia.ui.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.triskeledu.aprendoia.data.local.QrContentEntity

@Composable
fun QrResultScreen(
    placeName: String,
    touristSpot: Boolean,
    content: QrContentEntity?,
    earned: Int,
    onGoMap: () -> Unit,
    onSeeVideo: () -> Unit,
    selfieCompleted: Boolean,
    onSelfie: () -> Unit
) {
    val anim by animateFloatAsState(targetValue = 1f, animationSpec = tween(700), label = "QR validado")
    Scaffold { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
            .padding(22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            androidx.compose.material3.Icon(Icons.Default.CheckCircle, null,
                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(8.dp))
            Text(if (earned > 0) "¡QR encontrado!" else "¡Este QR ya lo conoces!",
                style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(placeName, style = MaterialTheme.typography.titleMedium)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    androidx.compose.material3.Icon(Icons.Default.EmojiEvents, null,
                        tint = MaterialTheme.colorScheme.primary)
                    Text(if (earned > 0) "+10 puntos" else "+0 puntos",
                        style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(progress = { anim }, modifier = Modifier.fillMaxWidth())
                    Text(if (earned > 0) "El descubrimiento y los puntos se guardaron en SQLite."
                         else "Ya registraste este punto. No se suman puntos duplicados.")
                }
            }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Cápsula descubierta", fontWeight = FontWeight.SemiBold)
                    Text(content?.videoTitle ?: "Video en preparación")
                    Text(content?.videoUrl ?: "Sin URL", style = MaterialTheme.typography.bodySmall)
                    Text("Ahora puedes reproducir el video sin salir de la aplicación.",
                        style = MaterialTheme.typography.labelSmall)
                }
            }
            if (touristSpot) {
                Text(if (selfieCompleted) "Ya recibiste los 100 puntos de esta selfie turística."
                     else "¡Hito turístico! Puedes ganar 100 puntos adicionales con una selfie válida.")
                Button(onClick = onSelfie, modifier = Modifier.fillMaxWidth()) {
                    Text(if (selfieCompleted) "Ver mi selfie turística" else "Tomar selfie (+100 puntos)")
                }
            }
            Button(enabled = content != null,
                onClick = onSeeVideo, modifier = Modifier.fillMaxWidth()
            ) {
                androidx.compose.material3.Icon(Icons.Default.PlayCircle, null)
                Text("  Ver video en la aplicación")
            }
            OutlinedButton(onClick = onGoMap, modifier = Modifier.fillMaxWidth()) { Text("Volver al mapa") }
        }
    }
}
