package cl.triskeledu.aprendoia.platform

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Build
import android.provider.MediaStore
import cl.triskeledu.aprendoia.data.local.QrContentEntity
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import org.json.JSONObject

/** Produce el JSON que ya reconoce el lector QR de las etapas anteriores. */
object QrImageStore {
    fun payload(content: QrContentEntity): String = JSONObject()
        .put("type", "aprendo_ia_qr")
        .put("version", 1)
        .put("pointId", content.pointId)
        .put("videoTitle", content.videoTitle)
        .put("videoUrl", content.videoUrl)
        .put("code", content.code).toString()

    fun bitmap(content: QrContentEntity, dimension: Int = 800): Bitmap {
        val matrix = QRCodeWriter().encode(
            payload(content), BarcodeFormat.QR_CODE, dimension, dimension,
            mapOf(EncodeHintType.CHARACTER_SET to "UTF-8", EncodeHintType.MARGIN to 2)
        )
        val pixels = IntArray(dimension * dimension)
        for (y in 0 until dimension) for (x in 0 until dimension) {
            pixels[y * dimension + x] = if (matrix.get(x, y)) Color.BLACK else Color.WHITE
        }
        return Bitmap.createBitmap(pixels, dimension, dimension, Bitmap.Config.ARGB_8888)
    }

    /** Se invoca al tocar Guardar. Android 10+ permite MediaStore sin permiso de almacenamiento. */
    fun saveToGallery(context: Context, image: Bitmap, pointId: Long): Boolean {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "AprendoIA_QR_${pointId}_${System.currentTimeMillis()}.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= 29) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/AprendoIA")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
        return try {
            resolver.openOutputStream(uri)?.use { output ->
                check(image.compress(Bitmap.CompressFormat.PNG, 100, output))
            } ?: error("No se pudo abrir la imagen.")
            if (Build.VERSION.SDK_INT >= 29) {
                resolver.update(uri, ContentValues().apply {
                    put(MediaStore.Images.Media.IS_PENDING, 0)
                }, null, null)
            }
            true
        } catch (_: Exception) {
            resolver.delete(uri, null, null)
            false
        }
    }
}
