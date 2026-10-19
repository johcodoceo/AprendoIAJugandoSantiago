package cl.triskeledu.aprendoia.ui.screen

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.triskeledu.aprendoia.domain.CollectionEntry
import cl.triskeledu.aprendoia.ui.components.PlayerBottomNavigation
import cl.triskeledu.aprendoia.ui.components.PlayerTab
import cl.triskeledu.aprendoia.ui.viewmodel.LearningUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class CollectionFilter { ALL, WATCHED, TOURIST }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionScreen(
    playerName: String,
    state: LearningUiState,
    onHome: () -> Unit,
    onMap: () -> Unit,
    onScanner: () -> Unit,
    onHistory: () -> Unit,
    onProgress: () -> Unit,
    onProfile: () -> Unit,
    onVideo: (Long) -> Unit,
    onPoint: (Long) -> Unit,
    onSelfie: (Long) -> Unit
) {
    var filterName by rememberSaveable { mutableStateOf(CollectionFilter.ALL.name) }
    val filter = CollectionFilter.valueOf(filterName)
    val journey = state.journey
    val shown = journey.collection.filter { item -> when (filter) {
        CollectionFilter.ALL -> true
        CollectionFilter.WATCHED -> item.watchedAt != null
        CollectionFilter.TOURIST -> item.touristSpot
    } }
    Scaffold(
        topBar = { TopAppBar(title = { Text("Mis descubrimientos") },
            navigationIcon = { IconButton(onClick = onHome) { Icon(Icons.Default.ArrowBack, "Volver") } },
            actions = { IconButton(onClick = onHistory) { Icon(Icons.Default.History, "Ver historial") } }
        ) },
        bottomBar = { PlayerBottomNavigation(PlayerTab.COLLECTION, onHome, onMap, onScanner, {}, onProfile) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (state.loading) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("Colección de $playerName", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text("Tus lugares descubiertos y las cápsulas que desbloqueaste.",
                        style = MaterialTheme.typography.bodyMedium)
                }
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                            CollectionMetric(journey.collection.size.toString(), "QR encontrados")
                            CollectionMetric(journey.seenCount.toString(), "Videos vistos")
                            CollectionMetric(journey.touristCount.toString(), "Turísticos")
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(filter == CollectionFilter.ALL, onClick = { filterName = CollectionFilter.ALL.name }, label = { Text("Todos") })
                        FilterChip(filter == CollectionFilter.WATCHED, onClick = { filterName = CollectionFilter.WATCHED.name }, label = { Text("Vistos") })
                        FilterChip(filter == CollectionFilter.TOURIST, onClick = { filterName = CollectionFilter.TOURIST.name }, label = { Text("Turísticos") })
                    }
                }
                if (!state.loading && shown.isEmpty()) {
                    item {
                        Column(Modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.primary)
                            Text(if (journey.collection.isEmpty()) "Todavía no has descubierto ningún QR" else "No hay elementos en este filtro",
                                fontWeight = FontWeight.SemiBold)
                            Text(if (journey.collection.isEmpty()) "Escanea uno de los QR de prueba para comenzar tu colección."
                                 else "Puedes elegir otro filtro para ver el resto de tus descubrimientos.")
                            Button(onClick = onScanner) { Text("Escanear QR") }
                        }
                    }
                }
                items(shown, key = { it.pointId }) { item ->
                    DiscoveryCard(item, onVideo = { onVideo(item.pointId) },
                        onPoint = { onPoint(item.pointId) }, onSelfie = { onSelfie(item.pointId) })
                }
                item {
                    TextButton(onClick = onProgress, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null)
                        Text("  Ver puntaje y progreso")
                    }
                    TextButton(onClick = onHistory, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.History, contentDescription = null)
                        Text("  Ver mi historial de actividades")
                    }
                }
            }
        }
    }
}

@Composable
private fun CollectionMetric(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun DiscoveryCard(item: CollectionEntry, onVideo: () -> Unit, onPoint: () -> Unit, onSelfie: () -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth().animateContentSize()) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                // Miniatura local ilustrativa, no fotografía real ni QR físico.
                Box(Modifier.size(74.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(36.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(item.placeName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(item.videoTitle, style = MaterialTheme.typography.bodyMedium)
                    Text("Descubierto: ${dateTime(item.discoveredAt)}", style = MaterialTheme.typography.labelSmall)
                }
            }
            Text("Tema: ${item.topic}", style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("+10 puntos por QR", color = Color(0xFF147D40), fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelMedium)
                if (item.watchedAt != null) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Text("Video visto", style = MaterialTheme.typography.labelMedium)
                }
            }
            if (item.touristSpot) {
                Text(if (item.selfieAt != null) "Selfie validada · +100 puntos" else "Selfie turística pendiente (+100 puntos)",
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                OutlinedButton(onClick = onSelfie, modifier = Modifier.fillMaxWidth()) {
                    Text(if (item.selfieAt == null) "Tomar selfie turística" else "Ver selfie turística")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onVideo, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.PlayCircle, contentDescription = null)
                    Text("  Ver video")
                }
                OutlinedButton(onClick = onPoint, modifier = Modifier.weight(1f)) { Text("Ver lugar") }
            }
        }
    }
}

internal fun dateTime(timestamp: Long): String =
    SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale("es", "CL")).format(Date(timestamp))
