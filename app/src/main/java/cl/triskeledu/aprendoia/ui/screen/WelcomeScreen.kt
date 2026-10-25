package cl.triskeledu.aprendoia.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.triskeledu.aprendoia.R
import cl.triskeledu.aprendoia.ui.components.AdventureButton
import cl.triskeledu.aprendoia.ui.components.AppSecondaryButton
import kotlinx.coroutines.delay

/** Portada real facilitada por el usuario, con contraste para leer sobre el paisaje. */
@Composable
fun WelcomeScreen(onStart: () -> Unit, onRegister: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(130); visible = true }
    Box(Modifier.fillMaxSize()) {
        Image(painter = painterResource(R.drawable.santiago_portada),
            contentDescription = "Vista de Santiago al atardecer",
            modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
            listOf(Color(0xE90D2047), Color(0x9C1E3568), Color(0xEE101E3E)))))
        AnimatedVisibility(visible = visible,
            enter = fadeIn(tween(780)) + slideInVertically(tween(780)) { it / 8 },
            modifier = Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 25.dp, vertical = 38.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(22.dp)) {
                Spacer(Modifier.height(22.dp))
                Box(Modifier.size(83.dp)
                    .clip(RoundedCornerShape(27.dp))
                    .background(Color.White.copy(alpha = .19f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.School, contentDescription = null,
                        tint = Color.White, modifier = Modifier.size(49.dp))
                }
                Text("EXPLORA · APRENDE · GANA", color = Color(0xFFFFD977),
                    fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp, fontSize = 12.sp)
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("Aprendo IA", fontSize = 38.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Text("Jugando en Santiago", fontSize = 24.sp, fontWeight = FontWeight.Bold,
                        color = Color.White, textAlign = TextAlign.Center)
                    Text("Descubre códigos QR, aprende IA y gana recompensas mientras recorres la ciudad.",
                        color = Color.White.copy(alpha = .95f), textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 12.dp))
                }
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(23.dp))
                    .background(Color(0xA3162B55)).padding(17.dp),
                    verticalArrangement = Arrangement.spacedBy(17.dp)) {
                    WelcomeFeature(Icons.Default.School, "Aprende con cápsulas de IA")
                    WelcomeFeature(Icons.Default.LocationOn, "Explora rincones de Santiago")
                    WelcomeFeature(Icons.Default.AutoAwesome, "Desbloquea desafíos y premios")
                }
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AdventureButton("Comenzar aventura", onClick = onStart, modifier = Modifier.fillMaxWidth())
                    AppSecondaryButton(onClick = onRegister, modifier = Modifier.fillMaxWidth().height(55.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White, contentColor = Color(0xFF2340B5))) {
                        Text("Crear un jugador nuevo", fontWeight = FontWeight.Bold)
                    }
                }
                Text("Santiago es tu tablero de aventuras", color = Color.White.copy(alpha = .84f),
                    style = androidx.compose.material3.MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun WelcomeFeature(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(35.dp).background(Color(0x584ECDE2), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(21.dp))
        }
        Text(label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
