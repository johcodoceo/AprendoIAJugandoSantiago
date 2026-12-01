package cl.triskeledu.aprendoia.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import cl.triskeledu.aprendoia.data.local.AppDatabase
import cl.triskeledu.aprendoia.data.remote.*
import cl.triskeledu.aprendoia.platform.SelfiePhotoValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MultipartBody
import retrofit2.HttpException
import java.io.ByteArrayOutputStream

interface SelfieRemoteGateway {
    suspend fun upload(playerId: Long, pointId: Long, uri: String): EvidenciaRemota
    suspend fun sync(playerId: Long): RemoteProgressRepository.SyncResult
    suspend fun photo(playerId: Long, id: String): ByteArray
    suspend fun delete(playerId: Long, id: String)
}

/** Room mantiene QR y videos offline; reenviar es seguro por clave única en servidor. */
class RemoteProgressRepository(private val db: AppDatabase, context: Context,
    private val progress: ProgresoApi = RedCliente.progreso, private val selfies: SelfiesApi = RedCliente.selfies) : SelfieRemoteGateway {
    private val access = PlayerRemoteAccess(context)
    private val decoder = SelfiePhotoValidator(context, db.qrDao())
    private suspend fun auth(playerId: Long): String {
        checkNotNull(db.playerDao().findById(playerId)) { "Jugador no disponible" }
        return access.header(playerId)
    }
    data class SyncResult(val progress: ProgresoRemoto, val evidence: List<EvidenciaRemota>, val skipped: Int)
    override suspend fun sync(playerId: Long): SyncResult = withContext(Dispatchers.IO) {
        val header = auth(playerId)
        var skipped = 0
        val discoveries = db.qrDao().observeDiscoveries(playerId).first()
        val watches = db.videoWatchDao().observeForPlayer(playerId).first()
        val known = mutableSetOf<Long>()
        for (item in discoveries) {
            val content = db.qrDao().getContent(item.pointId)
            if (content == null) { skipped++; continue }
            try { progress.qr(header, EventoSolicitud(item.pointId, content.code)); known.add(item.pointId) }
            catch (e: HttpException) { if (e.code() == 422) skipped++ else throw e }
        }
        for (item in watches) {
            val content = db.qrDao().getContent(item.pointId)
            if (content == null || item.pointId !in known) { skipped++; continue }
            try { progress.video(header, EventoSolicitud(item.pointId, content.code)) }
            catch (e: HttpException) { if (e.code() in listOf(409,422)) skipped++ else throw e }
        }
        SyncResult(progress.progreso(header), selfies.listar(header), skipped)
    }
    override suspend fun upload(playerId: Long, pointId: Long, uri: String): EvidenciaRemota = withContext(Dispatchers.IO) {
        val header = auth(playerId)
        val content = checkNotNull(db.qrDao().getContent(pointId)) { "QR no disponible" }
        // Registrar primero la condición QR ya comprobada por Room.
        progress.qr(header, EventoSolicitud(pointId, content.code))
        val bitmap = checkNotNull(decoder.loadOrientedBitmap(Uri.parse(uri))) { "Imagen no legible" }
        val bytes = try {
            ByteArrayOutputStream().use { out ->
                check(bitmap.compress(Bitmap.CompressFormat.JPEG, 94, out))
                out.toByteArray().also { require(it.size <= 8 * 1024 * 1024) { "Foto mayor a 8 MB" } }
            }
        } finally { bitmap.recycle() }
        val body = bytes.toRequestBody("image/jpeg".toMediaType())
        val photo = MultipartBody.Part.createFormData("photo", "selfie.jpg", body)
        val response = selfies.subir(header, pointId.toString().toRequestBody("text/plain".toMediaType()), photo)
        check(response.awarded && !response.deleted && response.pointId == pointId && response.id.isNotBlank()) { "El servidor no confirmó la recompensa" }
        response
    }
    override suspend fun photo(playerId: Long, id: String): ByteArray = withContext(Dispatchers.IO) {
        selfies.foto(auth(playerId), id).use { body ->
            require(body.contentLength() <= 8L * 1024 * 1024)
            body.byteStream().use { input ->
                val out = ByteArrayOutputStream(); val buffer = ByteArray(8192)
                while (true) { val n = input.read(buffer); if (n < 0) break; require(out.size() + n <= 8 * 1024 * 1024); out.write(buffer, 0, n) }
                out.toByteArray()
            }
        }
    }
    override suspend fun delete(playerId: Long, id: String) = withContext(Dispatchers.IO) { selfies.eliminar(auth(playerId), id) }
}
