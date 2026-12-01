package cl.triskeledu.aprendoia.data.repository

import cl.triskeledu.aprendoia.data.local.AppDatabase
import cl.triskeledu.aprendoia.domain.DiscoveredQr
import cl.triskeledu.aprendoia.domain.JourneyCapsule
import cl.triskeledu.aprendoia.domain.JourneyPlace
import cl.triskeledu.aprendoia.domain.LearningJourney
import cl.triskeledu.aprendoia.domain.LearningJourneyBuilder
import cl.triskeledu.aprendoia.domain.WatchedCapsule
import cl.triskeledu.aprendoia.domain.ValidatedSelfie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Une solo los registros del jugador solicitado, observados directamente desde Room. */
class LearningRepository(private val db: AppDatabase) {
    fun observe(playerId: Long): Flow<LearningJourney> = combine(
        db.qrDao().observeDiscoveries(playerId),
        db.videoWatchDao().observeForPlayer(playerId),
        db.mapPointDao().observeAll(),
        db.qrDao().observeContents(),
        db.selfieRewardDao().observePlayerRewards(playerId)
    ) { discoveries, watches, places, contents, selfies ->
        LearningJourneyBuilder.build(
            discoveries.map { DiscoveredQr(it.pointId, it.scannedAtMillis) },
            watches.map { WatchedCapsule(it.pointId, it.watchedAtMillis) },
            places.map { JourneyPlace(it.id, it.title, it.touristSpot) },
            contents.map { JourneyCapsule(it.pointId, it.videoTitle, it.topic) },
            selfies.map { ValidatedSelfie(it.pointId, it.awardedAtMillis, it.photoUri) }
        )
    }
}
