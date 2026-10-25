package cl.triskeledu.aprendoia.ui.screen

import cl.triskeledu.aprendoia.ui.components.AppSecondaryButton as OutlinedButton
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.triskeledu.aprendoia.data.local.QrContentEntity
import cl.triskeledu.aprendoia.ui.components.AdventureButton
import cl.triskeledu.aprendoia.ui.theme.RewardGold
import kotlin.math.cos
import kotlin.math.sin

/** Pantalla de resultado: celebración únicamente si se obtuvieron puntos NUEVOS. */
@Composable
fun QrResultScreen(
    placeName: String, touristSpot: Boolean, content: QrContentEntity?, earned: Int,
    onGoMap: () -> Unit, onSeeVideo: () -> Unit, selfieCompleted: Boolean, onSelfie: () -> Unit
) {
    val rewardScale = remember(earned, placeName) { Animatable(if (earned > 0) .55f else 1f) }
    val confetti = remember(earned, placeName) { Animatable(0f) }
    LaunchedEffect(earned, placeName) {
        if (earned > 0) {
            rewardScale.animateTo(1.12f, animationSpec = tween(620, easing = FastOutSlowInEasing))
            rewardScale.animateTo(1f, animationSpec = tween(260))
            confetti.animateTo(1f, animationSpec = tween(1050))
        }
    }
    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Box(Modifier.fillMaxWidth().height(205.dp), contentAlignment = Alignment.Center) {
                if (earned > 0) {
                    Canvas(Modifier.fillMaxSize()) {
                        val palette = listOf(Color(0xFFFFBA2D), Color(0xFF118FA5), Color(0xFF23C58D), Color(0xFF2989FF))
                        val center = Offset(size.width / 2, size.height / 2)
                        repeat(32) { i ->
                            val angle = i * 6.2831853f / 32f
                            val radius = size.minDimension * (.1f + confetti.value * .55f)
                            val point = Offset(center.x + cos(angle) * radius, center.y + sin(angle) * radius)
                            drawCircle(palette[i % palette.size].copy(alpha = 1f - confetti.value * .45f),
                                radius = if (i % 3 == 0) 7f else 4f, center = point)
                        }
                    }
                }
                Box(Modifier.size(136.dp).scale(rewardScale.value)
                    .background(Brush.linearGradient(listOf(Color(0xFFFFE394), RewardGold)), RoundedCornerShape(35.dp)),
                    contentAlignment = Alignment.Center) {
                    Icon(if (earned > 0) Icons.Default.EmojiEvents else Icons.Default.CheckCircle,
                        contentDescription = "Recompensa obtenida", modifier = Modifier.size(83.dp),
                        tint = Color(0xFF7A4A06))
                }
            }
            Text(if (earned > 0) "¡RECOMPENSA DESBLOQUEADA!" else "¡Este QR ya lo conoces!",
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center)
            Text(placeName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.fillMaxWidth().background(Brush.horizontalGradient(
                    listOf(Color(0xFF174D9A), Color(0xFF168DA8))))
                    .padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (earned > 0) "+$earned PUNTOS" else "+0 PUNTOS", fontSize = 38.sp,
                        fontWeight = FontWeight.Black, color = Color.White)
                    Text(if (earned > 0) "¡Sigue explorando para ganar más!" else "Los QR repetidos no dan puntos adicionales.",
                        color = Color.White.copy(alpha = .9f), textAlign = TextAlign.Center)
                }
            }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Cápsula descubierta", fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium)
                    Text(content?.videoTitle ?: "Video en preparación")
                    Text("Aprende en minutos y completa tu colección.", style = MaterialTheme.typography.bodySmall)
                }
            }
            if (touristSpot) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("BONO TURÍSTICO ✨", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                        Text(if (selfieCompleted) "¡Tu selfie ya obtuvo 100 puntos!"
                            else "¡Toma una selfie con tu rostro y el QR para ganar 100 puntos extra!")
                        AdventureButton(if (selfieCompleted) "Ver mi selfie" else "Selfie: ganar +100", onSelfie,
                            Modifier.fillMaxWidth())
                    }
                }
            }
            AdventureButton("Ver video educativo", onSeeVideo, Modifier.fillMaxWidth(), enabled = content != null)
            OutlinedButton(onClick = onGoMap, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Text("Volver al mapa")
            }
        }
    }
}
