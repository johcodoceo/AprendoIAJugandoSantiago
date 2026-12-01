package cl.triskeledu.aprendoia.platform

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import java.io.File

/**
 * Primero captura la fotografía en un URI temporal FileProvider.
 * Solo tras superar ML Kit se copia a MediaStore y se publica en la galería.
 * Nunca se entrega IS_PENDING=1 a la aplicación de cámara externa.
 */
class SelfiePhotoStore(private val context: Context) {
    private val authority = "${context.packageName}.fileprovider"

    /** CameraX escribe directamente en File, sin abrir la Cámara externa de Samsung. */
    fun reserveImageFile(): File {
        val folder = File(context.cacheDir, "selfie_capturas")
        check(folder.exists() || folder.mkdirs()) { "No se pudo crear el directorio temporal." }
        return File.createTempFile("aprendoia_selfie_", ".jpg", folder)
    }

    fun contentUriFor(file: File): Uri = FileProvider.getUriForFile(context, authority, file)

    /** Conservado para compatibilidad con otras versiones de la app. */
    fun reserveImage(): Uri = contentUriFor(reserveImageFile())

    fun hasContent(uri: Uri): Boolean = runCatching {
        context.contentResolver.openInputStream(uri)?.use { input ->
            input.read() != -1
        } == true
    }.getOrDefault(false)

    /**
     * Copia una captura o selección de Photo Picker a la galería.
     * Retorna otro URI, que es el único que se guardará en SQLite.
     */
    fun publish(sourceUri: Uri): Uri {
        val mime = context.contentResolver.getType(sourceUri)?.takeIf { it.startsWith("image/") }
            ?: "image/jpeg"
        val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)
            ?.takeIf { it.matches(Regex("[a-zA-Z0-9]{2,6}")) } ?: "jpg"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "aprendo_ia_${System.currentTimeMillis()}.$ext")
            put(MediaStore.Images.Media.MIME_TYPE, mime)
            if (Build.VERSION.SDK_INT >= 29) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/AprendoIA")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val destination = checkNotNull(
            context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        ) { "No se pudo reservar espacio en la galería." }
        try {
            val input = checkNotNull(context.contentResolver.openInputStream(sourceUri)) {
                "No se pudo leer la imagen capturada o seleccionada."
            }
            input.use { stream ->
                val output = checkNotNull(context.contentResolver.openOutputStream(destination, "w")) {
                    "No se pudo escribir la foto en galería."
                }
                output.use { target ->
                    val bytes = stream.copyTo(target)
                    check(bytes > 0) { "La fotografía está vacía." }
                }
            }
            if (Build.VERSION.SDK_INT >= 29) {
                val ready = ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }
                check(context.contentResolver.update(destination, ready, null, null) == 1) {
                    "No se pudo publicar la foto en galería."
                }
            }
            return destination
        } catch (e: Exception) {
            discardPublished(destination)
            throw e
        }
    }

    /** Copia privada para mostrar una descarga autorizada, no en la galería pública. */
    fun cacheRemote(bytes: ByteArray): Uri {
        val folder = File(context.cacheDir, "selfie_capturas")
        folder.listFiles()?.filter { it.name.startsWith("remote_") && System.currentTimeMillis() - it.lastModified() > 3600000 }?.forEach { it.delete() }
        check(folder.exists() || folder.mkdirs())
        val file = File.createTempFile("remote_", ".jpg", folder)
        file.writeBytes(bytes)
        return contentUriFor(file)
    }

    /** Solo elimina archivos temporales de NUESTRA app; nunca una foto del usuario. */
    fun discardTemporary(uri: Uri) {
        if (uri.scheme != "content" || uri.authority != authority) return
        runCatching { context.contentResolver.delete(uri, null, null) }
            .onFailure { Log.w("SelfiePhotoStore", "No se pudo borrar temporal", it) }
    }

    /** Solo llamar con un URI que publish() acaba de crear. */
    fun discardPublished(uri: Uri) {
        runCatching { context.contentResolver.delete(uri, null, null) }
            .onFailure { Log.w("SelfiePhotoStore", "No se pudo borrar publicación inválida", it) }
    }
}
