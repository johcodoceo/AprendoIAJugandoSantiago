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
class SelfieRepository(private val db: AppDatabase) {
    private val dao = db.selfieRewardDao()
    fun rewardsForPlayer(playerId: Long) = dao.observePlayerRewards(playerId)

    suspend fun awardValidated(playerId: Long, pointId: Long, photoUri: String): SelfieOutcome = db.withTransaction {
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
