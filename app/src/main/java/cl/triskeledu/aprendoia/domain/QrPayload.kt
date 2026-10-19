package cl.triskeledu.aprendoia.domain

import org.json.JSONObject

/** Contrato académico para los códigos de práctica, NO un protocolo criptográfico. */
data class QrPayload(
    val pointId: Long,
    val videoTitle: String,
    val videoUrl: String,
    val code: String
)

object QrPayloadParser {
    /** Se limita tamaño/estructura para no confiar en QR arbitrarios. */
    fun parse(raw: String): QrPayload? {
        if (raw.length > 2048) return null
        return try {
            val obj = JSONObject(raw)
            if (obj.optString("type") != "aprendo_ia_qr" || obj.optInt("version") != 1) return null
            val pointId = obj.getLong("pointId")
            val title = obj.getString("videoTitle")
            val url = obj.getString("videoUrl")
            val code = obj.getString("code")
            if (pointId <= 0 || title.isBlank() || title.length > 140 || code.length !in 8..100 ||
                !url.startsWith("https://") || url.length > 500) return null
            QrPayload(pointId, title, url, code)
        } catch (_: Exception) {
            null
        }
    }
}
