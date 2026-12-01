package cl.triskeledu.aprendoia.ui.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.Image
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import cl.triskeledu.aprendoia.R
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.triskeledu.aprendoia.data.local.PlayerEntity
import cl.triskeledu.aprendoia.ui.components.AdventureButton
import cl.triskeledu.aprendoia.ui.components.AppSecondaryButton
import cl.triskeledu.aprendoia.ui.components.PlacePhoto
import cl.triskeledu.aprendoia.ui.components.PlayerBottomNavigation
import cl.triskeledu.aprendoia.ui.components.PlayerTab
import cl.triskeledu.aprendoia.ui.theme.RewardGold

/** Inicio renovado: resumen breve, descubrimiento visual y acciones prioritarias. */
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
    onOpenRetosOnline: () -> Unit,
    unreadNotifications: Int
) {
    val displayScore = remember { mutableIntStateOf(0) }
    LaunchedEffect(player.score) { displayScore.intValue = player.score }
    val animatedScore by animateIntAsState(displayScore.intValue, animationSpec = tween(750), label = "Contador de puntos")
    val progress by animateFloatAsState(
        targetValue = (player.score / 10000f).coerceIn(0f, 1f),
        animationSpec = tween(850), label = "Progreso del jugador"
    )
    Scaffold(bottomBar = {
        PlayerBottomNavigation(PlayerTab.HOME, {}, onOpenMap, onOpenScanner, onOpenCollection, onOpenProfile)
    }) { inner ->
        Column(
            Modifier.fillMaxSize().padding(inner).verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("¡Hola, ${player.name}!", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface)
                    Text("Tu aventura por Santiago continúa ✨", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Default.AutoAwesome, contentDescription = null,
                    modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.secondary)
            }
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
                Column(Modifier.fillMaxWidth().background(Brush.linearGradient(
                    listOf(Color(0xFF3438A8), Color(0xFF2E74EB), Color(0xFF008C98))))
                    .padding(21.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null,
                            modifier = Modifier.size(39.dp), tint = RewardGold)
                        Column {
                            Text("MIS RECOMPENSAS", color = Color.White.copy(alpha = .86f),
                                style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            Text("$animatedScore puntos", fontSize = 31.sp,
                                fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }
                    }
                    LinearProgressIndicator(progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(9.dp),
                        color = RewardGold, trackColor = Color.White.copy(alpha = .28f))
                    Text("${player.score} de 10.000 puntos · ${(progress * 100).toInt()}% de la meta",
                        color = Color.White, style = MaterialTheme.typography.labelMedium)
                }
            }
            Text("Tus logros", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                AchievementCard("${player.qrFound}", "QR encontrados", Color(0xFFE3ECFF), Modifier.weight(1f))
                AchievementCard("${player.videosSeen}", "Videos vistos", Color(0xFFD8F6F1), Modifier.weight(1f))
                AchievementCard("${player.placesVisited}", "Lugares", Color(0xFFFFE8BA), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                AchievementCard("${player.selfiesCompleted}", "Selfies válidas", Color(0xFFF0E4FF), Modifier.weight(1f))
                AchievementCard("+${player.selfiesCompleted * 100}", "Puntos por selfies", Color(0xFFFFDFDB), Modifier.weight(1f))
            }
            Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Box(Modifier.fillMaxWidth().height(190.dp), contentAlignment = Alignment.BottomStart) {
                        Image(painter = painterResource(R.drawable.santiago_portada),
                            contentDescription = "Portada panorámica de Santiago",
                            modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
                            listOf(Color.Transparent, Color(0xCD102650)))))
                        Column(Modifier.padding(16.dp)) {
                            Text("SANTIAGO TE ESPERA", color = Color(0xFFFFD977),
                                fontWeight = FontWeight.Black, style = MaterialTheme.typography.labelLarge)
                            Text("¡Tu próxima aventura comienza aquí!", color = Color.White,
                                fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    Text("Explora lugares, aprende inteligencia artificial y desbloquea premios.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text("¿Qué quieres hacer hoy?", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold)
            AdventureButton("Explorar lugares de Santiago", onOpenMap, Modifier.fillMaxWidth())
            AdventureButton("Escanear QR y ganar puntos", onOpenScanner, Modifier.fillMaxWidth())
            AppSecondaryButton(onClick = onOpenRetosOnline, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Cloud, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Retos en línea y clima de Santiago")
            }
            AppSecondaryButton(onClick = onOpenCollection, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.CollectionsBookmark, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Mis descubrimientos")
            }
            AppSecondaryButton(onClick = onOpenProgress, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Ver puntaje y progreso")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppSecondaryButton(onClick = onOpenHistory, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.History, contentDescription = null)
                    Text(" Historial")
                }
                AppSecondaryButton(onClick = onOpenNotifications, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Notifications, contentDescription = null)
                    Text(" Avisos ($unreadNotifications)")
                }
            }
            TextButton(onClick = onOpenProfile, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Person, contentDescription = null)
                Text(" Mi perfil y configuración")
            }
            TextButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Logout, contentDescription = null)
                Text(" Cambiar jugador")
            }
        }
    }
}

@Composable
private fun AchievementCard(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = color)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 15.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, fontWeight = FontWeight.Black, fontSize = 22.sp,
                color = Color(0xFF183A64), textAlign = TextAlign.Center)
            Text(label, style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF385573), textAlign = TextAlign.Center)
        }
    }
}
