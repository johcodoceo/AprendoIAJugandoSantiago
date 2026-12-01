package cl.triskeledu.aprendoia.ui.screen

import cl.triskeledu.aprendoia.ui.components.AppSecondaryButton as OutlinedButton
import cl.triskeledu.aprendoia.ui.components.AppPrimaryButton as Button
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.IconButton
import cl.triskeledu.aprendoia.ui.components.SantiagoPhotos
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.triskeledu.aprendoia.data.local.MapPointEntity
import cl.triskeledu.aprendoia.ui.components.PlacePhoto
import cl.triskeledu.aprendoia.ui.components.AdventureButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapPointDetailScreen(
    point: MapPointEntity?, discovered: Boolean, canScan: Boolean, canViewVideo: Boolean,
    onBack: () -> Unit, onSeeMap: () -> Unit, onScan: () -> Unit, onViewVideo: () -> Unit,
    canSelfie: Boolean, selfieCompleted: Boolean, onSelfie: () -> Unit
) {
    Scaffold(topBar = {
        TopAppBar(title = { Text("Detalle del punto") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver") } })
    }) { insets ->
        if (point == null) {
            Column(Modifier.fillMaxSize().padding(insets).padding(22.dp)) {
                Text("Este punto no existe o todavía está cargando.")
                Button(onClick = onSeeMap) { Text("Volver al mapa") }
            }
        } else {
            Column(
                Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PlacePhoto(point.title, Modifier.fillMaxWidth().height(210.dp))
                Text("${SantiagoPhotos.creditFor(point.title) ?: "Sin fotografía local para este lugar"}.",
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Icon(Icons.Default.LocationOn, null, tint = MaterialTheme.colorScheme.primary)
                Text(point.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(if (point.touristSpot) "Hito turístico" else "Punto cultural",
                    style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(point.description)
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("Estado del QR", fontWeight = FontWeight.SemiBold)
                        Text(if (discovered) "Completado para este jugador" else "Pendiente de descubrir")
                        Text("QR académico de demostración. No hay códigos físicos instalados aquí; prueba con los PNG incluidos en el proyecto.",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Recompensas previstas", fontWeight = FontWeight.SemiBold)
                        Text("• 10 puntos por primer escaneo de QR válido")
                        if (point.touristSpot) Text("• 100 puntos adicionales por selfie turística válida")
                        Text("Coordenadas: %.5f, %.5f".format(java.util.Locale.US, point.latitude, point.longitude),
                            style = MaterialTheme.typography.labelSmall)
                    }
                }
                if (canViewVideo) {
                    Button(onClick = onViewVideo, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.PlayCircle, contentDescription = null)
                        Text("  Ver cápsula educativa")
                    }
                } else if (canScan) {
                    Text("Descubre el QR de este lugar para desbloquear su video.",
                        style = MaterialTheme.typography.bodySmall)
                }
                if (canSelfie) {
                    Button(onClick = onSelfie, modifier = Modifier.fillMaxWidth()) {
                        Text(if (selfieCompleted) "Ver selfie guardada" else "Tomar selfie turística (+100 puntos)")
                    }
                }
                OutlinedButton(onClick = onSeeMap, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.LocationOn, null)
                    Text("  Ver en mapa")
                }
                AdventureButton("Ir al escáner QR", onClick = onScan, enabled = canScan, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
