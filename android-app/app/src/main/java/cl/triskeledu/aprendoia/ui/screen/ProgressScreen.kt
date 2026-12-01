package cl.triskeledu.aprendoia.ui.screen

import cl.triskeledu.aprendoia.ui.components.AppSecondaryButton as OutlinedButton
import cl.triskeledu.aprendoia.ui.components.AppPrimaryButton as Button
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.triskeledu.aprendoia.domain.ProgressCalculator
import cl.triskeledu.aprendoia.domain.ProgressSummary
import cl.triskeledu.aprendoia.ui.components.PlayerBottomNavigation
import cl.triskeledu.aprendoia.ui.components.PlayerTab
import cl.triskeledu.aprendoia.ui.viewmodel.LearningUiState
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

/** Pantalla 12. Muestra exclusivamente el estado del jugador autenticado. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    playerName: String,
    playerScore: Int,
    state: LearningUiState,
    availablePlaceIds: Set<Long>,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onMap: () -> Unit,
    onScanner: () -> Unit,
    onCollection: () -> Unit,
    onHistory: () -> Unit,
    onProfile: () -> Unit,
    remoteStatus: String? = null,
    remoteEvidence: List<cl.triskeledu.aprendoia.data.remote.EvidenciaRemota> = emptyList(),
    syncing: Boolean = false,
    onSync: () -> Unit = {},
    onRemotePhoto: (String, (android.net.Uri?) -> Unit) -> Unit = { _, done -> done(null) },
    onDeletePhoto: (String, (Boolean) -> Unit) -> Unit = { _, done -> done(false) },
    linkedPoints: Set<Long> = emptySet(),
    recovering: Boolean = false,
    onRecoverPhoto: (Long, String, (cl.triskeledu.aprendoia.data.repository.SelfieOutcome) -> Unit) -> Unit = { _, _, done ->
        done(cl.triskeledu.aprendoia.data.repository.SelfieOutcome.Rejected("Recuperación no disponible."))
    }
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var message by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    var pendingDelete by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    pendingDelete?.let { id ->
        androidx.compose.material3.AlertDialog(onDismissRequest = { pendingDelete = null },
            title = { Text("Eliminar evidencia del servidor") }, text = { Text("Se elimina la fotografía remota. Los puntos ya obtenidos y la copia local permanecen. Una evidencia eliminada no puede volver a premiarse.") },
            confirmButton = { androidx.compose.material3.TextButton(onClick = { pendingDelete = null; onDeletePhoto(id) { message = if (it) "Evidencia eliminada" else "No se pudo eliminar" } }) { Text("Eliminar") } },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { pendingDelete = null }) { Text("Cancelar") } })
    }
    val summary = remember(playerScore, state.journey.collection, availablePlaceIds) {
        ProgressCalculator.calculate(playerScore, state.journey.collection, availablePlaceIds)
    }
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Mi puntaje y progreso") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Volver") }
                })
        },
        bottomBar = { PlayerBottomNavigation(PlayerTab.HOME, onHome, onMap, onScanner, onCollection, onProfile) }
    ) { innerPadding ->
        if (state.loading) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text("¡Sigue avanzando, $playerName!", style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold)
                    Text("Tus estadísticas se actualizan con los registros guardados en el dispositivo.",
                        style = MaterialTheme.typography.bodyMedium)
                }
                item { ScoreCard(summary) }
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Progreso en el servidor", style = MaterialTheme.typography.titleMedium)
                            Text(remoteStatus ?: "Consulta el progreso remoto y sincroniza QR y videos. Las selfies anteriores se sincronizan individualmente.")
                            Button(onClick = onSync, enabled = !syncing, modifier = Modifier.fillMaxWidth()) { Text(if (syncing) "Sincronizando…" else "Sincronizar y consultar servidor") }
                            message?.let { Text(it) }
                            remoteEvidence.forEach { e ->
                                Text("Lugar ${e.pointId} · ${if (e.awarded) "confirmada" else "pendiente"} · ${e.createdAt}")
                                OutlinedButton(onClick = { onRemotePhoto(e.id) { uri ->
                                    if (uri == null) message = "No se pudo recuperar la foto."
                                    else try { context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                                        setDataAndType(uri, "image/jpeg"); addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }) } catch (_: Exception) { message = "No hay visor de fotografías disponible." }
                                } }, modifier = Modifier.fillMaxWidth()) { Text("Ver foto del servidor") }
                                if (e.pointId !in linkedPoints) OutlinedButton(onClick = { onRecoverPhoto(e.pointId, e.id) { result ->
                                    message = when (result) {
                                        is cl.triskeledu.aprendoia.data.repository.SelfieOutcome.Awarded -> "Evidencia y premio sincronizados."
                                        is cl.triskeledu.aprendoia.data.repository.SelfieOutcome.Rejected -> result.message
                                    }
                                } }, enabled = !recovering, modifier = Modifier.fillMaxWidth()) { Text("Recuperar / sincronizar premio") }
                                OutlinedButton(onClick = { pendingDelete = e.id }, enabled = !recovering, modifier = Modifier.fillMaxWidth()) { Text("Eliminar foto remota") }
                            }
                        }
                    }
                }
                item {
                    Text("Mis descubrimientos", style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProgressMetric("${summary.qrFound}", "QR encontrados", Icons.Default.QrCode2,
                            Modifier.weight(1f))
                        ProgressMetric("${summary.videosSeen}", "Videos vistos", Icons.Default.SmartDisplay,
                            Modifier.weight(1f))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProgressMetric("${summary.locationsFound}", "Lugares visitados*", Icons.Default.Map,
                            Modifier.weight(1f))
                        ProgressMetric("${summary.selfieRewards}", "Selfies premiadas", Icons.Default.PhotoCamera,
                            Modifier.weight(1f))
                    }
                }
                item { CompletionCard(summary) }
                item { PointsBreakdownCard(summary) }
                item {
                    Text("* Lugares visitados significa lugares descubiertos mediante QR; no verifica presencia física.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onCollection, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.CollectionsBookmark, contentDescription = null)
                            Text(" Colección")
                        }
                        OutlinedButton(onClick = onHistory, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.History, contentDescription = null)
                            Text(" Historial")
                        }
                    }
                }
                item {
                    OutlinedButton(onClick = onMap, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Map, contentDescription = null)
                        Text(" Explorar mapa de Santiago")
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreCard(summary: ProgressSummary) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Puntaje acumulado", style = MaterialTheme.typography.titleMedium)
            Box(Modifier.size(190.dp), contentAlignment = Alignment.Center) {
                val animated by animateFloatAsState(summary.scoreFraction, tween(1000), label = "Anillo de puntaje")
                val foreground = MaterialTheme.colorScheme.primary
                val background = MaterialTheme.colorScheme.surfaceVariant
                Canvas(Modifier.fillMaxSize().padding(10.dp)
                    .semantics { contentDescription = "${scorePercentLabel(summary.scoreFraction)} por ciento de la meta de puntos" }) {
                    val stroke = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(background, startAngle = -90f, sweepAngle = 360f, useCenter = false, style = stroke)
                    drawArc(foreground, startAngle = -90f, sweepAngle = 360f * animated,
                        useCenter = false, style = stroke)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(pretty(summary.score), fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text("${scorePercentLabel(summary.scoreFraction)}% de la meta", style = MaterialTheme.typography.labelMedium)
                }
            }
            Text("Meta de referencia: ${pretty(summary.goal)} puntos", style = MaterialTheme.typography.bodyMedium)
            Text(if (summary.remainingPoints == 0) "¡Alcanzaste la meta de referencia!"
                else "Te faltan ${pretty(summary.remainingPoints)} puntos para la meta.",
                color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center)
            Text("La meta limita solo el indicador visual; los puntos pueden superar los 10.000.",
                style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun ProgressMetric(value: String, label: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
                           modifier: Modifier = Modifier) {
    Card(modifier.animateContentSize()) {
        Column(Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp))
            Text(value, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun CompletionCard(summary: ProgressSummary) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Text("Progreso de aprendizaje", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold)
            AnimatedRatio(
                label = "Lugares descubiertos",
                ratio = summary.locationsFraction,
                counter = if (summary.availableLocations == 0) "Sin lugares disponibles"
                else "${summary.locationsFound} de ${summary.availableLocations} (${scorePercentLabel(summary.locationsFraction)}%)"
            )
            AnimatedRatio(
                label = "Videos vistos de los desbloqueados",
                ratio = summary.videosFraction,
                counter = "${summary.videosSeen} de ${summary.videoOpportunities}"
            )
            Text("Los porcentajes de lugares se calculan con los puntos actualmente registrados en SQLite.",
                style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun AnimatedRatio(label: String, ratio: Float, counter: String) {
    val animated by animateFloatAsState(ratio.coerceIn(0f, 1f), tween(850), label = "Barra $label")
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
        LinearProgressIndicator(
            progress = { animated }, modifier = Modifier.fillMaxWidth().height(10.dp),
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round
        )
        Text(counter, style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PointsBreakdownCard(summary: ProgressSummary) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("¿De dónde vienen mis puntos?", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold)
            PointsRow("Por QR encontrados (${summary.qrFound} × 10)", summary.pointsFromQr)
            PointsRow("Por selfies turísticas (${summary.selfieRewards} × 100)", summary.pointsFromSelfies)
            if (summary.otherPoints > 0) {
                PointsRow("Otros puntos registrados", summary.otherPoints)
            }
            if (summary.hasScoreDiscrepancy) {
                Text("Aviso: el puntaje guardado no coincide con las recompensas registradas. Revisa los datos del jugador.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error)
            }
            Text("Total en tu perfil: ${pretty(summary.score)} puntos", fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun PointsRow(label: String, value: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text("${pretty(value)} pts", fontWeight = FontWeight.SemiBold)
    }
}

private fun pretty(value: Int) = NumberFormat.getNumberInstance(Locale("es", "CL")).format(value)

/** No redondear 10/10.000 a «0%»: mostrar 0,1% al primer QR. */
private fun scorePercentLabel(fraction: Float): String {
    val percent = fraction.coerceIn(0f, 1f) * 100f
    val rounded = percent.roundToInt()
    return if (kotlin.math.abs(percent - rounded) < 0.0001f) "$rounded"
    else String.format(Locale("es", "CL"), "%.1f", percent)
}
