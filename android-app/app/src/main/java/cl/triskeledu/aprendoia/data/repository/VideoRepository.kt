package cl.triskeledu.aprendoia.data.repository

import androidx.room.withTransaction
import cl.triskeledu.aprendoia.data.local.AppDatabase
import cl.triskeledu.aprendoia.data.local.VideoWatchEntity

sealed interface WatchOutcome {
    data object Registered : WatchOutcome
    data object AlreadyRegistered : WatchOutcome
    data class Rejected(val reason: String) : WatchOutcome
}

/** Las comprobaciones y la actualización estadística ocurren dentro de la misma transacción. */
class VideoRepository(private val db: AppDatabase, private val onChanged: (Long) -> Unit = {}) {
    fun watchesForPlayer(playerId: Long) = db.videoWatchDao().observeForPlayer(playerId)

    suspend fun markWatched(playerId: Long, pointId: Long): WatchOutcome {
        val outcome = db.withTransaction {
        if (db.playerDao().findById(playerId) == null) {
            return@withTransaction WatchOutcome.Rejected("El jugador no existe.")
        }
        if (db.qrDao().getContent(pointId)?.published != true) {
            return@withTransaction WatchOutcome.Rejected("El video no está disponible.")
        }
        if (!db.videoWatchDao().hasDiscovered(playerId, pointId)) {
            return@withTransaction WatchOutcome.Rejected("Debes descubrir primero el QR del lugar.")
        }
        val inserted = db.videoWatchDao().insertIfNew(
            VideoWatchEntity(playerId, pointId, System.currentTimeMillis())
        )
        if (inserted == -1L) {
            WatchOutcome.AlreadyRegistered
        } else {
            check(db.videoWatchDao().incrementWatchedVideos(playerId) == 1) {
                "No fue posible registrar la visualización."
            }
            WatchOutcome.Registered
        }
    }
        if (outcome == WatchOutcome.Registered || outcome == WatchOutcome.AlreadyRegistered) onChanged(playerId)
        return outcome
    }
}
