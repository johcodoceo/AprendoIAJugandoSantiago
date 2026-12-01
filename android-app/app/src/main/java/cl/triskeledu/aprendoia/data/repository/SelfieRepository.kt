package cl.triskeledu.aprendoia.data.repository

import androidx.room.withTransaction
import cl.triskeledu.aprendoia.domain.SelfieRules
import cl.triskeledu.aprendoia.data.local.AppDatabase
import cl.triskeledu.aprendoia.data.local.SelfieRewardEntity

sealed interface SelfieOutcome {
    data class Awarded(val earned: Int) : SelfieOutcome
    data class Rejected(val message: String) : SelfieOutcome
}

/** Bonificación transaccional: no se suman puntos antes de insertar la clave compuesta. */
class SelfieRepository(private val db: AppDatabase, private val remote: SelfieRemoteGateway? = null) {
    private val dao = db.selfieRewardDao()
    fun rewardsForPlayer(playerId: Long) = dao.observePlayerRewards(playerId)

    suspend fun awardValidated(playerId: Long, pointId: Long, photoUri: String): SelfieOutcome {
        // Constructor sin remote reservado para pruebas de Room de la EP4.
        if (remote == null) return awardLocal(playerId, pointId, photoUri)
        if (db.playerDao().findById(playerId) == null) return SelfieOutcome.Rejected("El jugador no existe.")
        if (!SelfieRules.eligiblePlace(dao.isTouristSpot(pointId), dao.isQrDiscovered(playerId, pointId)))
            return SelfieOutcome.Rejected("Primero descubre el QR de un lugar turístico.")
        if (dao.find(playerId, pointId)?.remoteId != null) return SelfieOutcome.Rejected("Ya recibiste los 100 puntos de este lugar.")
        val evidence = try { remote.upload(playerId, pointId, photoUri) }
        catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (e: retrofit2.HttpException) {
            return SelfieOutcome.Rejected(when (e.code()) {
                422 -> "El servidor no reconoce el QR o no pudo leerlo en la foto. Revisa el catálogo y vuelve a intentar."
                410 -> "La evidencia fue eliminada del servidor; no se puede repetir el premio."
                413 -> "La fotografía supera el tamaño permitido."
                503 -> "Servicio de progreso no disponible. Reintenta la misma selfie; no se duplicarán puntos."
                else -> "El servidor rechazó la solicitud (HTTP ${e.code()}). No se sumaron puntos locales."
            })
        } catch (e: Exception) { return SelfieOutcome.Rejected("No se confirmó la foto en el servidor. Revisa la red y reintenta; no se duplicarán puntos.") }
        if (!evidence.awarded || evidence.deleted || evidence.pointId != pointId || evidence.id.isBlank())
            return SelfieOutcome.Rejected("El servidor no confirmó el almacenamiento y premio.")
        return db.withTransaction {
            val previous = dao.find(playerId, pointId)
            if (previous != null) {
                if (previous.remoteId != null) return@withTransaction SelfieOutcome.Rejected("La recompensa ya estaba sincronizada.")
                check(dao.linkRemote(playerId, pointId, evidence.id, photoUri) == 1)
                return@withTransaction SelfieOutcome.Awarded(0)
            }
            val inserted = dao.insertOnce(SelfieRewardEntity(playerId, pointId, photoUri, System.currentTimeMillis(), evidence.id))
            if (inserted == -1L) return@withTransaction SelfieOutcome.Rejected("La recompensa ya estaba registrada.")
            check(dao.addBonus(playerId) == 1)
            SelfieOutcome.Awarded(100)
        }
    }
    suspend fun syncProgress(playerId: Long) = checkNotNull(remote).sync(playerId)
    suspend fun remotePhoto(playerId: Long, id: String) = checkNotNull(remote).photo(playerId, id)
    suspend fun deleteRemote(playerId: Long, id: String) = checkNotNull(remote).delete(playerId, id)

    private suspend fun awardLocal(playerId: Long, pointId: Long, photoUri: String): SelfieOutcome = db.withTransaction {
        if (db.playerDao().findById(playerId) == null) {
            return@withTransaction SelfieOutcome.Rejected("El jugador no existe.")
        }
        val touristSpot = dao.isTouristSpot(pointId)
        val discovered = dao.isQrDiscovered(playerId, pointId)
        if (!SelfieRules.eligiblePlace(touristSpot, discovered)) {
            return@withTransaction SelfieOutcome.Rejected(
                if (!touristSpot) "Este lugar no admite selfie turística."
                else "Primero debes descubrir el QR de este lugar."
            )
        }
        if (dao.alreadyRewarded(playerId, pointId)) {
            return@withTransaction SelfieOutcome.Rejected("Ya recibiste los 100 puntos de este lugar.")
        }
        val insertId = dao.insertOnce(SelfieRewardEntity(playerId, pointId, photoUri, System.currentTimeMillis()))
        if (insertId == -1L) {
            return@withTransaction SelfieOutcome.Rejected("La bonificación ya estaba registrada.")
        }
        check(dao.addBonus(playerId) == 1) { "No se pudo guardar el puntaje." }
        SelfieOutcome.Awarded(100)
    }
}
