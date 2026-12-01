package cl.triskeledu.aprendoia.data.repository

import androidx.room.withTransaction
import cl.triskeledu.aprendoia.data.local.AppDatabase
import cl.triskeledu.aprendoia.data.local.QrContentEntity
import cl.triskeledu.aprendoia.data.local.QrDiscoveryEntity
import cl.triskeledu.aprendoia.domain.QrPayloadParser
import cl.triskeledu.aprendoia.domain.QrContentRules

sealed interface QrScanOutcome {
    data class Accepted(val pointId: Long, val earned: Int) : QrScanOutcome
    data class Rejected(val message: String) : QrScanOutcome
}

/** Toda la asignación de puntos ocurre en transacción atómica y separada de la UI. */
class QrRepository(private val db: AppDatabase, private val onChanged: (Long) -> Unit = {}) {
    private val dao = db.qrDao()
    val contents = dao.observeContents()
    fun discoveries(playerId: Long) = dao.observeDiscoveries(playerId)

    suspend fun seedDemoContents() {
        // Material audiovisual externo de demostración; los videos del alumno reemplazarán estos enlaces.
        val introTitle = "¿Qué es una red neuronal? (video de ejemplo)"
        val introUrl = "https://www.youtube.com/watch?v=aircAruvnKk"
        val trainingTitle = "¿Cómo aprenden las redes neuronales? (ejemplo)"
        val trainingUrl = "https://www.youtube.com/watch?v=IHZwWFHWa-w"
        dao.seedContents((1L..6L).map { id ->
            QrContentEntity(id, if (id % 2L == 1L) introTitle else trainingTitle,
                if (id % 2L == 1L) introUrl else trainingUrl,
                "demo-santiago-ia-%02d".format(java.util.Locale.US, id),
                topic = "Redes neuronales", author = "Recurso educativo externo")
        })
    }

    suspend fun scan(playerId: Long, rawQr: String, expectedPointId: Long? = null): QrScanOutcome {
        val payload = QrPayloadParser.parse(rawQr)
            ?: return QrScanOutcome.Rejected("Código no compatible. Escanea un QR de Aprendo IA.")
        if (expectedPointId != null && payload.pointId != expectedPointId) {
            return QrScanOutcome.Rejected("Este código pertenece a otro lugar del mapa.")
        }
        val outcome = db.withTransaction {
            val reference = dao.getContent(payload.pointId)
                ?: return@withTransaction QrScanOutcome.Rejected("Este código no corresponde a un punto registrado.")
            if (!reference.published) {
                return@withTransaction QrScanOutcome.Rejected("El contenido todavía no está publicado.")
            }
            if (!QrContentRules.matches(payload, reference.pointId, reference.videoTitle,
                reference.videoUrl, reference.code)) {
                return@withTransaction QrScanOutcome.Rejected("El contenido QR no coincide con el catálogo local.")
            }
            if (db.playerDao().findById(playerId) == null) {
                return@withTransaction QrScanOutcome.Rejected("El jugador ya no está disponible.")
            }
            // IGNORE devuelve -1 si ya existe el par jugador+punto.
            val inserted = dao.insertDiscovery(QrDiscoveryEntity(playerId, payload.pointId, System.currentTimeMillis()))
            if (inserted == -1L) {
                QrScanOutcome.Accepted(payload.pointId, 0)
            } else {
                check(dao.giveFirstScanReward(playerId) == 1) { "No se logró registrar el puntaje" }
                QrScanOutcome.Accepted(payload.pointId, 10)
            }
        }
        if (outcome is QrScanOutcome.Accepted) onChanged(playerId)
        return outcome
    }
}
