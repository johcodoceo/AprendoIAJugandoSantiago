package cl.triskeledu.aprendoia.ui.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.triskeledu.aprendoia.data.local.PlayerEntity
import cl.triskeledu.aprendoia.ui.components.PlayerBottomNavigation
import cl.triskeledu.aprendoia.ui.components.PlayerTab
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications

@Composable
fun DashboardScreen(
    player: PlayerEntity,
    onLogout: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenCollection: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenNotifications: () -> Unit,
    unreadNotifications: Int
) {
    val progress by animateFloatAsState(targetValue = (player.score / 10_000f).coerceIn(0f, 1f),
        animationSpec = tween(900), label = "Progreso jugador")
    Scaffold(bottomBar = {
        PlayerBottomNavigation(PlayerTab.HOME, {}, onOpenMap, onOpenScanner, onOpenCollection, onOpenProfile)
    }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("¡Hola, ${player.name}! 👋", fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Sigue explorando Santiago", style = MaterialTheme.typography.bodyMedium)
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Row(modifier = Modifier.background(Brush.horizontalGradient(listOf(Color(0xFF1769E8), Color(0xFF8134C7))))
                    .fillMaxWidth().padding(22.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Icon(Icons.Default.EmojiEvents, null, tint = Color.White)
                    Column {
                        Text("${player.score} puntos", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Puntaje acumulado", color = Color.White.copy(alpha = .9f))
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricCard(player.qrFound.toString(), "QR", Modifier.weight(1f))
                MetricCard(player.videosSeen.toString(), "Videos", Modifier.weight(1f))
                MetricCard(player.placesVisited.toString(), "Lugares", Modifier.weight(1f))
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    MetricCard(player.selfiesCompleted.toString(), "Selfies (+100)", Modifier.weight(1f))
                    MetricCard((player.selfiesCompleted * 100).toString(), "Puntos selfies", Modifier.weight(1f))
                }
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Tu progreso", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(11.dp),
                        trackColor = Color(0xFFDBE6F7))
                    Text("${player.score} de 10.000 puntos · ${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall)
                }
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("¡Tu próxima aventura te espera!", fontWeight = FontWeight.Bold)
                    Text("Explora Santiago, escanea un QR de práctica y descubre videos educativos de Inteligencia Artificial.")
                    Text("Cada QR válido aporta 10 puntos una sola vez por jugador.", style = MaterialTheme.typography.bodySmall)
                }
            }
            Button(onClick = onOpenMap, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.LocationOn, null)
                Text("  Explorar mapa de Santiago")
            }
            Button(onClick = onOpenScanner, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.QrCodeScanner, null)
                Text("  Abrir escáner QR")
            }
            Button(onClick = onOpenCollection, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.CollectionsBookmark, null)
                Text("  Mis descubrimientos")
            }
            Button(onClick = onOpenProgress, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null)
                Text("  Ver puntaje y progreso")
            }
            TextButton(onClick = onOpenHistory, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.History, null)
                Text("  Ver historial")
            }
            Button(onClick = onOpenNotifications, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Notifications, null)
                Text("  Notificaciones ($unreadNotifications sin leer)")
            }
            Button(onClick = onOpenProfile, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Person, null)
                Text("  Mi perfil y configuración")
            }
            TextButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Logout, null)
                Spacer(Modifier.padding(4.dp))
                Text("Cambiar de jugador")
            }
        }
    }
}

@Composable
private fun MetricCard(value: String, title: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 17.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(value, modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Text(title, modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodySmall,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}
