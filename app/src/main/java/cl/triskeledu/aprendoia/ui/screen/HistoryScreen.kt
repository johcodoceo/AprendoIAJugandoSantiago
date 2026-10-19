package cl.triskeledu.aprendoia.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.triskeledu.aprendoia.domain.ActivityKind
import cl.triskeledu.aprendoia.domain.JourneyEvent
import cl.triskeledu.aprendoia.ui.components.PlayerBottomNavigation
import cl.triskeledu.aprendoia.ui.components.PlayerTab
import cl.triskeledu.aprendoia.ui.viewmodel.LearningUiState

private enum class HistoryFilter { ALL, QR, VIDEO, SELFIE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    state: LearningUiState,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onMap: () -> Unit,
    onScanner: () -> Unit,
    onCollection: () -> Unit,
    onProfile: () -> Unit,
    onOpenEvent: (JourneyEvent) -> Unit
) {
    var filterValue by rememberSaveable { mutableStateOf(HistoryFilter.ALL.name) }
    val filter = HistoryFilter.valueOf(filterValue)
    val events = state.journey.history.filter { event -> when (filter) {
        HistoryFilter.ALL -> true
        HistoryFilter.QR -> event.kind == ActivityKind.QR_DISCOVERED
        HistoryFilter.VIDEO -> event.kind == ActivityKind.VIDEO_WATCHED
        HistoryFilter.SELFIE -> event.kind == ActivityKind.SELFIE_REWARDED
    } }
    Scaffold(
        topBar = { TopAppBar(title = { Text("Historial de actividades") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver") } }) },
        bottomBar = { PlayerBottomNavigation(PlayerTab.COLLECTION, onHome, onMap, onScanner, onCollection, onProfile) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            LazyColumn(Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Text("Tu recorrido de aprendizaje", style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold)
                    Text("QR, videos y selfies ordenados del más reciente al más antiguo.",
                        style = MaterialTheme.typography.bodyMedium)
                }
                item {
                    Row(Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(filter == HistoryFilter.ALL, onClick = { filterValue = HistoryFilter.ALL.name }, label = { Text("Todos") })
                        FilterChip(filter == HistoryFilter.QR, onClick = { filterValue = HistoryFilter.QR.name }, label = { Text("QR") })
                        FilterChip(filter == HistoryFilter.VIDEO, onClick = { filterValue = HistoryFilter.VIDEO.name }, label = { Text("Videos") })
                        FilterChip(filter == HistoryFilter.SELFIE, onClick = { filterValue = HistoryFilter.SELFIE.name }, label = { Text("Selfies") })
                    }
                }
                if (events.isEmpty() && !state.loading) {
                    item {
                        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.History, null, Modifier.size(44.dp), tint = MaterialTheme.colorScheme.primary)
                            Text("No hay actividades para mostrar")
                            Text("Tus QR, videos y selfies aparecerán aquí.")
                        }
                    }
                }
                items(events, key = { it.id }) { event ->
                    EventCard(event, onOpenEvent = { onOpenEvent(event) })
                }
            }
        }
    }
}

@Composable
private fun EventCard(event: JourneyEvent, onOpenEvent: () -> Unit) {
    val qr = event.kind == ActivityKind.QR_DISCOVERED
    val selfie = event.kind == ActivityKind.SELFIE_REWARDED
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(15.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top) {
            Box(Modifier.size(46.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center) {
                Icon(if (qr) Icons.Default.QrCode else if (selfie) Icons.Default.CameraAlt else Icons.Default.PlayCircle,
                    contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(if (qr) "QR descubierto" else if (selfie) "Selfie turística" else "Video visto", fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall)
                Text(event.placeName, style = MaterialTheme.typography.bodyMedium)
                Text(event.videoTitle, style = MaterialTheme.typography.bodySmall)
                Text(dateTime(event.timestamp), style = MaterialTheme.typography.labelSmall)
                if (event.pointsEarned > 0) Text("+${event.pointsEarned} puntos", color = androidx.compose.ui.graphics.Color(0xFF147D40),
                    fontWeight = FontWeight.SemiBold)
                TextButton(onClick = onOpenEvent) { Text(if (qr) "Ver lugar" else if (selfie) "Ver selfie" else "Ver video") }
            }
        }
    }
}
