package cl.triskeledu.aprendoia.ui.screen

import cl.triskeledu.aprendoia.ui.components.AppPrimaryButton as Button
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrScannerScreen(
    placeName: String?,
    processing: Boolean,
    onBack: () -> Unit,
    /** Al terminar, pasar mensaje de error o null si hubo éxito y ya se navegó. */
    onScan: (String, (String?) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var permissionDenied by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
        permissionDenied = !granted
    }
    LaunchedEffect(Unit) {
        if (!hasPermission && !permissionDenied) launcher.launch(Manifest.permission.CAMERA)
    }
    var scanLocked by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Escáner QR") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver") } }
        )
    }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Apunta al código QR del lugar", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold)
            Text(placeName?.let { "Lugar seleccionado: $it" }
                ?: "Puedes escanear cualquiera de los seis QR de práctica.",
                style = MaterialTheme.typography.bodyMedium)
            Card(Modifier.fillMaxWidth().weight(1f), shape = RoundedCornerShape(18.dp)) {
                Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
                    if (hasPermission) {
                        QrCameraPreview(onCameraError = { cameraError = it }, onDecoded = { value ->
                            if (!scanLocked && !processing) {
                                scanLocked = true
                                error = null
                                onScan(value) { message -> error = message }
                            }
                        })
                        Box(
                            Modifier.size(225.dp)
                                .border(3.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.QrCodeScanner, "Área de lectura QR",
                                tint = Color.White.copy(alpha = 0.65f))
                        }
                        if (scanLocked || processing) {
                            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .60f)),
                                contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    if (processing) CircularProgressIndicator(color = Color.White)
                                    Text(if (processing) "Validando QR…" else "Lectura realizada",
                                        color = Color.White)
                                }
                            }
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.QrCodeScanner, null, tint = Color.White)
                            Text("La cámara necesita permiso para leer códigos QR.", color = Color.White,
                                modifier = Modifier.padding(horizontal = 20.dp))
                            Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) {
                                Text("Dar permiso de cámara")
                            }
                        }
                    }
                }
            }
            cameraError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (error != null) {
                Card(Modifier.fillMaxWidth()) {
                    Text(error!!, Modifier.padding(14.dp), color = MaterialTheme.colorScheme.error)
                }
                Button(onClick = { scanLocked = false; error = null }, modifier = Modifier.fillMaxWidth()) {
                    Text("Reintentar escaneo")
                }
            } else {
                Text("El QR debe corresponder al catálogo del proyecto. Si el código ya fue descubierto, no entrega puntos nuevamente.",
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
