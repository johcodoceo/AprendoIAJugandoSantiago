package cl.triskeledu.aprendoia.ui.screen

import cl.triskeledu.aprendoia.ui.components.AppPrimaryButton as Button
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import cl.triskeledu.aprendoia.data.local.QrContentEntity
import cl.triskeledu.aprendoia.platform.QrImageStore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffQrScreen(content: QrContentEntity?, onBack: () -> Unit) {
    val context = LocalContext.current
    var status by remember { mutableStateOf<String?>(null) }
    val bitmap = remember(content) { content?.takeIf { it.published }?.let { QrImageStore.bitmap(it) } }
    fun save() {
        if (bitmap != null && content != null) {
            val saved = QrImageStore.saveToGallery(context, bitmap, content.pointId)
            status = if (saved) "Código QR guardado en la galería." else "No se pudo guardar el archivo."
        }
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) save() else status = "Se necesita permiso de almacenamiento en Android 8/9."
    }
    Scaffold(topBar = {
        TopAppBar(title = { Text("Código QR publicado") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver") } })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (bitmap == null) {
                Text("Esta cápsula aún no está publicada o ya no está disponible.")
            } else {
                Text(content?.videoTitle.orEmpty(), style = MaterialTheme.typography.titleLarge)
                Image(bitmap = bitmap.asImageBitmap(), contentDescription = "QR del video publicado",
                    modifier = Modifier.fillMaxWidth().heightIn(max = 330.dp))
                Text("Este QR solo es válido mientras coincida con el catálogo local del dispositivo.",
                    style = MaterialTheme.typography.bodySmall)
                Button(onClick = {
                    if (Build.VERSION.SDK_INT < 29 && ContextCompat.checkSelfPermission(context,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                        permission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    } else save()
                }, modifier = Modifier.fillMaxWidth()) { Text("Guardar PNG en galería") }
                status?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
                Text("Puedes mostrar esta imagen desde otro teléfono para probarla con el escáner.",
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
