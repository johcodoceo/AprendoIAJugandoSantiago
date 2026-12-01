package cl.triskeledu.aprendoia.ui.screen

import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/** Cámara integrada en Compose. Analiza QR, cierra todos los ImageProxy y libera la cámara al salir. */
@Composable
@OptIn(androidx.camera.core.ExperimentalGetImage::class)
fun QrCameraPreview(onDecoded: (String) -> Unit, onCameraError: (String) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    val decodedCallback = rememberUpdatedState(onDecoded)
    val errorCallback = rememberUpdatedState(onCameraError)
    val preview = remember(context) {
        PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
    }
    DisposableEffect(preview, lifecycle) {
        val cameraExecutor = Executors.newSingleThreadExecutor()
        val options = BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build()
        val scanner = BarcodeScanning.getClient(options)
        val future = ProcessCameraProvider.getInstance(context)
        var provider: ProcessCameraProvider? = null
        var analysis: ImageAnalysis? = null
        var disposed = false
        val busy = AtomicBoolean(false)
        val mainExecutor = ContextCompat.getMainExecutor(context)

        future.addListener({
            if (disposed) return@addListener
            try {
                val cameraProvider = future.get()
                provider = cameraProvider
                val cameraPreview = Preview.Builder().build().also {
                    it.setSurfaceProvider(preview.surfaceProvider)
                }
                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
                analysis = imageAnalysis
                imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                    val mediaImage = imageProxy.image
                    if (mediaImage == null || !busy.compareAndSet(false, true)) {
                        imageProxy.close()
                    } else {
                        try {
                            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                            scanner.process(image)
                                .addOnSuccessListener { barcodes ->
                                    barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue?.let {
                                        decodedCallback.value(it)
                                    }
                                }
                                .addOnCompleteListener {
                                    busy.set(false)
                                    imageProxy.close()
                                }
                        } catch (_: Exception) {
                            busy.set(false)
                            imageProxy.close()
                        }
                    }
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycle, CameraSelector.DEFAULT_BACK_CAMERA,
                    cameraPreview, imageAnalysis)
            } catch (_: Exception) {
                errorCallback.value("No se pudo iniciar la cámara. Configúrala en el AVD o prueba un teléfono físico.")
            }
        }, mainExecutor)

        onDispose {
            disposed = true
            analysis?.clearAnalyzer()
            provider?.unbindAll()
            scanner.close()
            cameraExecutor.shutdown()
        }
    }
    AndroidView(factory = { preview }, modifier = modifier.fillMaxSize())
}
