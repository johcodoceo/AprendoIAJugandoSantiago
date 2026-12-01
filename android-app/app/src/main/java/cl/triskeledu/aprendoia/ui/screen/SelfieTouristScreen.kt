package cl.triskeledu.aprendoia.ui.screen

import cl.triskeledu.aprendoia.ui.components.AppSecondaryButton as OutlinedButton
import cl.triskeledu.aprendoia.ui.components.AppPrimaryButton as Button
import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import cl.triskeledu.aprendoia.data.local.SelfieRewardEntity
import cl.triskeledu.aprendoia.data.repository.SelfieOutcome
import cl.triskeledu.aprendoia.platform.SelfiePhotoStore

/** CameraX integrada -> URI temporal privado -> ML Kit -> galería -> bono en Room. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelfieTouristScreen(
    pointName: String,
    reward: SelfieRewardEntity?,
    checking: Boolean,
    onBack: () -> Unit,
    onCaptured: (Uri, (SelfieOutcome) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val storage = remember(context) { SelfiePhotoStore(context) }
    var cameraVisible by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    var awardedNow by rememberSaveable { mutableStateOf(false) }

    fun validateSelected(uri: Uri) {
        message = "Comprobando fotografía…"
        onCaptured(uri) { result ->
            when (result) {
                is SelfieOutcome.Awarded -> {
                    awardedNow = true
                    message = if (result.earned > 0) "¡Selfie guardada en servidor! Se sumaron 100 puntos y la foto quedó en la galería." else "Evidencia anterior sincronizada sin sumar puntos otra vez."
                }
                is SelfieOutcome.Rejected -> message = result.message
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) validateSelected(uri)
        else message = "No se seleccionó ninguna fotografía."
    }
    fun takePhoto() {
        // La vista CameraX es parte de nuestra actividad; evita fallos de la app Cámara de Samsung.
        message = null
        cameraVisible = true
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
        if (results.values.all { it }) takePhoto()
        else message = "Para tomar y guardar una selfie necesitas conceder los permisos solicitados."
    }
    fun requestCapture() {
        val requested = buildList {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED)
                add(Manifest.permission.CAMERA)
            if (Build.VERSION.SDK_INT <= 28 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED)
                add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
        if (requested.isEmpty()) takePhoto()
        else permissionLauncher.launch(requested.toTypedArray())
    }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Selfie turística") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver") } })
    }) { insets ->
        Column(
            Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(pointName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(if (reward != null || awardedNow) Icons.Default.CheckCircle else Icons.Default.CameraAlt,
                        contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(if (reward != null || awardedNow) "¡Bonificación obtenida!"
                         else "Gana 100 puntos con tu selfie", style = MaterialTheme.typography.titleLarge)
                    Text("La fotografía debe mostrar tu rostro y el código QR de este mismo lugar en una sola imagen.")
                    Text("La app verifica rostro y QR con ML Kit y envía la foto al servidor. Solo se otorgan puntos nuevos tras la confirmación.",
                        style = MaterialTheme.typography.bodySmall)
                    Text("La detección de un rostro no verifica la identidad. Al continuar autorizas el envío de esta foto al servidor de la actividad; utiliza solo imágenes propias o con consentimiento.",
                        style = MaterialTheme.typography.labelSmall)
                }
            }
            if (reward != null || awardedNow) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.EmojiEvents, null, tint = MaterialTheme.colorScheme.primary)
                        Text("+100 puntos", style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold)
                        Text("Esta recompensa solo se otorga una vez por jugador y lugar.")
                    }
                }
                if (reward != null) OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW).apply {
                                setDataAndType(Uri.parse(reward.photoUri), "image/jpeg")
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            })
                        } catch (_: ActivityNotFoundException) {
                            message = "No hay una aplicación disponible para abrir la foto."
                        } catch (_: SecurityException) {
                            message = "No se puede acceder a la imagen desde este dispositivo."
                        }
                    }
                ) { Text("Ver foto guardada") }
                if (reward != null) {
                    Text(if (reward.remoteId == null) "Foto anterior: pendiente de sincronización" else "Registro remoto: ${reward.remoteId}", style = MaterialTheme.typography.bodySmall)
                    if (reward.remoteId == null) Button(onClick = { validateSelected(Uri.parse(reward.photoUri)) }, enabled = !checking, modifier = Modifier.fillMaxWidth()) {
                        Text("Sincronizar foto anterior")
                    }
                }
            } else {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Consejos para una foto válida", fontWeight = FontWeight.Bold)
                        Text("1. Muestra el QR impreso o en otra pantalla, junto a tu rostro.")
                        Text("2. El QR debe verse grande (idealmente, ocupar un cuarto del ancho de la foto), completo y enfocado.")
                        Text("3. Sostén el QR junto a tu rostro, a la misma distancia de la cámara. Evita que tape la cara.")
                        Text("4. Si tu Samsung invierte la selfie como espejo, el sistema intentará leer ambas orientaciones.")
                        Text("5. Esta versión utiliza una cámara interna con CameraX para evitar abrir la app Cámara de Samsung. También puedes elegir una foto desde Galería.")
                        Text("6. Usa el QR de demostración incluido en el ZIP para hacer la prueba en casa.")
                    }
                }
                if (cameraVisible) {
                    SelfieCameraCapture(
                        onPhotoSaved = { uri ->
                            cameraVisible = false // Libera la cámara antes de iniciar ML Kit.
                            validateSelected(uri)
                        },
                        onError = { error -> message = error },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(onClick = { cameraVisible = false },
                        enabled = !checking, modifier = Modifier.fillMaxWidth()) {
                        Text("Cerrar cámara integrada")
                    }
                } else {
                    Button(onClick = ::requestCapture, enabled = !checking,
                        modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.CameraAlt, null)
                        Text("  Abrir cámara integrada")
                    }
                }
                OutlinedButton(
                    onClick = {
                        cameraVisible = false
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !checking,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Elegir fotografía de la galería")
                }
                if (checking) {
                    CircularProgressIndicator()
                    Text("Comprobando rostro y QR. No cierres esta pantalla…")
                }
            }
            AnimatedVisibility(message != null) {
                Card(Modifier.fillMaxWidth()) {
                    Text(message.orEmpty(), modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurface)
                }
            }
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Volver")
            }
        }
    }
}
