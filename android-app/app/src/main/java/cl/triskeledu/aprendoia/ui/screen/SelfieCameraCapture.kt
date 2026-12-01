package cl.triskeledu.aprendoia.ui.screen

import android.net.Uri
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import cl.triskeledu.aprendoia.platform.SelfiePhotoStore
import java.io.File

/**
 * Captura integrada con CameraX. NO envía ACTION_IMAGE_CAPTURE ni inicia la app Cámara de Samsung.
 * El archivo temporal se valida con ML Kit y solo después se publica en la galería.
 */
@Composable
fun SelfieCameraCapture(
    onPhotoSaved: (Uri) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val store = remember(context) { SelfiePhotoStore(context) }
    val currentOnPhotoSaved by rememberUpdatedState(onPhotoSaved)
    val currentOnError by rememberUpdatedState(onError)
    val mainExecutor = remember(context) { ContextCompat.getMainExecutor(context) }
    val previewView = remember(context) {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    var lensFacing by rememberSaveable { mutableStateOf(CameraSelector.LENS_FACING_FRONT) }
    var captureUseCase by remember { mutableStateOf<ImageCapture?>(null) }
    var isCapturing by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(previewView, lifecycleOwner, lensFacing) {
        val future = ProcessCameraProvider.getInstance(context)
        var cameraProvider: ProcessCameraProvider? = null
        var disposed = false
        captureUseCase = null
        localError = null

        future.addListener({
            if (disposed) return@addListener
            try {
                val provider = future.get()
                cameraProvider = provider
                val selector = CameraSelector.Builder()
                    .requireLensFacing(lensFacing).build()
                check(provider.hasCamera(selector)) { "No existe una cámara con esa orientación." }
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                    .build()
                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
                captureUseCase = capture
            } catch (e: Exception) {
                localError = "No se pudo iniciar la cámara integrada: ${e.message ?: e.javaClass.simpleName}. " +
                    "Puedes seleccionar una foto desde la galería."
                currentOnError(localError.orEmpty())
            }
        }, mainExecutor)

        onDispose {
            disposed = true
            captureUseCase = null
            cameraProvider?.unbindAll()
        }
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            Modifier.fillMaxWidth().height(355.dp)
                .background(Color.Black, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(factory = { previewView }, modifier = Modifier.fillMaxWidth().height(355.dp))
            if (captureUseCase == null) {
                if (localError == null) CircularProgressIndicator()
                else Text("Cámara no disponible", color = Color.White, modifier = Modifier.padding(12.dp))
            }
        }
        Text("Ubica tu rostro y el QR del lugar dentro de la imagen, sin tapar el código.")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = {
                    lensFacing = if (lensFacing == CameraSelector.LENS_FACING_FRONT)
                        CameraSelector.LENS_FACING_BACK else CameraSelector.LENS_FACING_FRONT
                },
                enabled = !isCapturing,
                modifier = Modifier.weight(1f)
            ) { Text("Cambiar cámara") }
            Button(
                onClick = {
                    val capture = captureUseCase ?: return@Button
                    val file: File = try {
                        store.reserveImageFile()
                    } catch (e: Exception) {
                        currentOnError("No se pudo reservar la fotografía: ${e.message}")
                        return@Button
                    }
                    val uri = store.contentUriFor(file)
                    isCapturing = true
                    try {
                        val options = ImageCapture.OutputFileOptions.Builder(file).build()
                        capture.takePicture(options, mainExecutor,
                            object : ImageCapture.OnImageSavedCallback {
                                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                    isCapturing = false
                                    if (file.length() > 0L) currentOnPhotoSaved(uri)
                                    else {
                                        store.discardTemporary(uri)
                                        currentOnError("La imagen capturada está vacía. Vuelve a intentarlo.")
                                    }
                                }
                                override fun onError(exception: ImageCaptureException) {
                                    isCapturing = false
                                    store.discardTemporary(uri)
                                    currentOnError("No se pudo capturar la foto: ${exception.message ?: exception.imageCaptureError}.")
                                }
                            })
                    } catch (e: Exception) {
                        isCapturing = false
                        store.discardTemporary(uri)
                        currentOnError("No se pudo guardar la fotografía: ${e.message}")
                    }
                },
                enabled = captureUseCase != null && !isCapturing,
                modifier = Modifier.weight(1f)
            ) {
                Text(if (isCapturing) "Guardando…" else "Capturar foto")
            }
        }
        localError?.let { Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error) }
    }
}
