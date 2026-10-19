package cl.triskeledu.aprendoia.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun WelcomeScreen(onStart: () -> Unit, onRegister: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(160); visible = true }

    Box(
        modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF123D78), Color(0xFF2574C9), Color(0xFF091F44)))
        )
    ) {
        CityHorizon(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(170.dp))
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(750)) + slideInVertically(tween(750)) { it / 5 },
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 44.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier.size(88.dp).background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(25.dp)),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Default.School, null, Modifier.size(55.dp), tint = Color.White) }
                    Spacer(Modifier.height(18.dp))
                    Text("Aprendo IA", fontSize = 35.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Jugando en Santiago", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = Color.White, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    Text("Descubre, aprende y gana puntos explorando códigos QR en la ciudad.", color = Color.White.copy(alpha = 0.88f), textAlign = TextAlign.Center)
                }
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    WelcomeFeature(Icons.Default.School, "Aprende con videos cortos")
                    WelcomeFeature(Icons.Default.LocationOn, "Recorre lugares icónicos de Santiago")
                    WelcomeFeature(Icons.Default.AutoAwesome, "Gana puntos y supera desafíos")
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = onStart,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF127BFF)),
                        contentPadding = PaddingValues(8.dp)
                    ) { Text("Comenzar", fontSize = 17.sp, fontWeight = FontWeight.Bold) }
                    OutlinedButton(
                        onClick = onRegister,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                    ) { Text("Crear un jugador nuevo", color = Color(0xFF103B73)) }
                    Icon(Icons.Default.QrCodeScanner, null, tint = Color.White.copy(alpha = 0.7f))
                }
            }
        }
    }
}

@Composable
private fun WelcomeFeature(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    androidx.compose.foundation.layout.Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(24.dp))
        Text(label, color = Color.White, fontSize = 15.sp)
    }
}

@Composable
private fun CityHorizon(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val proportions = listOf(.45f, .8f, .6f, .93f, .48f, .75f, .65f, .4f, .8f, .58f, .7f, .5f)
        val buildingWidth = size.width / proportions.size
        proportions.forEachIndexed { index, fraction ->
            val height = size.height * fraction
            drawRect(
                color = Color(0xFF061831).copy(alpha = .68f),
                topLeft = Offset(index * buildingWidth, size.height - height),
                size = Size(buildingWidth * .90f, height)
            )
        }
    }
}
