package cl.triskeledu.aprendoia.platform

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Rect
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import cl.triskeledu.aprendoia.data.local.QrContentEntity
import cl.triskeledu.aprendoia.data.local.QrDao
import cl.triskeledu.aprendoia.domain.QrContentRules
import cl.triskeledu.aprendoia.domain.QrPayloadParser
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface PhotoCheck {
    data object Verified : PhotoCheck
    data class Invalid(val reason: String) : PhotoCheck
}

/**
 * Busca rostro y QR del MISMO lugar en UNA fotografía.
 * Si la foto completa no revela el QR, prueba recortes solapados y espejo
 * (frecuente en selfies de cámara frontal), sin aceptar códigos ajenos.
 */
class SelfiePhotoValidator(private val context: Context, private val qrDao: QrDao) {
    private enum class QrResult { MATCH, OTHER, NONE }

    suspend fun verify(uri: Uri, pointId: Long): PhotoCheck = withContext(Dispatchers.IO) {
        val catalog = qrDao.getContent(pointId)
            ?: return@withContext PhotoCheck.Invalid("Este punto no tiene un QR registrado.")
        // Evita decodificar fotos de alta resolución (50/200 MP) sin límite de memoria.
        val bitmap = loadOrientedBitmap(uri)
            ?: return@withContext PhotoCheck.Invalid("No fue posible leer la fotografía.")
        val fullImage = InputImage.fromBitmap(bitmap, 0)
        val faces = FaceDetection.getClient(
            FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
                .build()
        )
        val codes = BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .build()
        )
        try {
            // Ambos controles se realizan sobre la misma fotografía, independientemente.
            val faceFound = faces.process(fullImage).await().isNotEmpty()
            val originalResult = matchingQr(codes.process(fullImage).await(), catalog)
            val qrResult = if (originalResult == QrResult.MATCH) originalResult else {
                // El recorte concentra más píxeles en el QR pequeño, mientras la
                // transformación espejo corrige algunas cámaras frontales.
                seekQrInRegions(bitmap, originalResult) { image ->
                    matchingQr(codes.process(image).await(), catalog)
                }
            }
            when {
                faceFound && qrResult == QrResult.MATCH -> PhotoCheck.Verified
                !faceFound && qrResult == QrResult.MATCH -> PhotoCheck.Invalid(
                    "El QR del lugar se reconoció, pero no se detectó un rostro. " +
                            "Muestra tu cara completa, de frente y con buena iluminación."
                )
                !faceFound -> PhotoCheck.Invalid(
                    "No se reconoció un rostro. Asegúrate de mostrar tu cara y el QR " +
                            "en la misma fotografía, con iluminación uniforme."
                )
                qrResult == QrResult.OTHER -> PhotoCheck.Invalid(
                    "Se reconoció tu rostro y un QR, pero el código no corresponde " +
                            "a este lugar o fue modificado. Usa el QR publicado desde Admin."
                )
                else -> PhotoCheck.Invalid(
                    "Se reconoció tu rostro, pero el QR no se pudo leer. " +
                            "Acerca el código, mantenlo bien enfocado y evita reflejos. " +
                            "Prueba con un QR impreso grande o con la cámara trasera."
                )
            }
        } finally {
            faces.close()
            codes.close()
            bitmap.recycle()
        }
    }

    private fun matchingQr(codes: List<Barcode>, expected: QrContentEntity): QrResult {
        var other = false
        for (barcode in codes) {
            val raw = barcode.rawValue ?: continue
            val payload = QrPayloadParser.parse(raw)
            if (payload != null && QrContentRules.matches(
                    payload, expected.pointId, expected.videoTitle,
                    expected.videoUrl, expected.code
                )
            ) return QrResult.MATCH
            other = true
        }
        return if (other) QrResult.OTHER else QrResult.NONE
    }

    /** Máximo 8 recortes/variantes extra. No guarda ni envía imágenes a servidores. */
    private suspend fun seekQrInRegions(
        bitmap: Bitmap,
        initial: QrResult,
        analyze: suspend (InputImage) -> QrResult
    ): QrResult {
        // Reutiliza el bitmap ya escalado; evita cargar varias copias de la foto grande.
        var result = initial
        run {
            val w = bitmap.width
            val h = bitmap.height
            // Las bandas solapadas dejan margen para códigos cerca del centro.
            val areas = listOf(
                Rect(0, 0, (w * .65f).toInt(), h),
                Rect((w * .35f).toInt(), 0, w, h),
                Rect(0, 0, w, (h * .65f).toInt()),
                Rect(0, (h * .35f).toInt(), w, h),
                Rect((w * .15f).toInt(), (h * .15f).toInt(),
                    (w * .85f).toInt(), (h * .85f).toInt())
            )
            for (region in areas) {
                val cropped = Bitmap.createBitmap(bitmap, region.left, region.top, region.width(), region.height())
                try {
                    val value = analyze(InputImage.fromBitmap(cropped, 0))
                    if (value == QrResult.MATCH) return value
                    if (value == QrResult.OTHER) result = value
                } finally {
                    if (cropped !== bitmap) cropped.recycle()
                }
            }
            // Fotografía en espejo: inversión horizontal del contenido del QR.
            val mirror = Matrix().apply { setScale(-1f, 1f) }
            val mirrored = Bitmap.createBitmap(bitmap, 0, 0, w, h, mirror, true)
            try {
                val mirrorResult = analyze(InputImage.fromBitmap(mirrored, 0))
                if (mirrorResult == QrResult.MATCH) return mirrorResult
                if (mirrorResult == QrResult.OTHER) result = mirrorResult
                for (side in listOf(Rect(0, 0, (w * .65f).toInt(), h),
                    Rect((w * .35f).toInt(), 0, w, h))) {
                    val cropped = Bitmap.createBitmap(
                        mirrored, side.left, side.top, side.width(), side.height()
                    )
                    try {
                        val value = analyze(InputImage.fromBitmap(cropped, 0))
                        if (value == QrResult.MATCH) return value
                        if (value == QrResult.OTHER) result = value
                    } finally {
                        if (cropped !== mirrored) cropped.recycle()
                    }
                }
            } finally {
                if (mirrored !== bitmap) mirrored.recycle()
            }
        }
        return result
    }

    /** Decodifica imagen acotada para reducir el riesgo de OOM con cámaras de 50/200 MP. */
    private fun loadOrientedBitmap(uri: Uri): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sampleSize = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sampleSize > 4096) {
            sampleSize *= 2
        }
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: return null
        val exif = context.contentResolver.openInputStream(uri)?.use { stream ->
            ExifInterface(stream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
            )
        } ?: ExifInterface.ORIENTATION_NORMAL
        val transform = Matrix()
        when (exif) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> transform.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> transform.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> transform.setScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                transform.setRotate(90f)
                transform.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> transform.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                transform.setRotate(270f)
                transform.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> transform.setRotate(270f)
        }
        if (transform.isIdentity) return decoded
        val corrected = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, transform, true)
        if (corrected !== decoded) decoded.recycle()
        return corrected
    }
}
