package cl.triskeledu.aprendoia.domain

/** Reglas de progreso independientes de Android y Compose: los datos vienen de Room. */
data class ProgressSummary(
    val score: Int,
    val goal: Int,
    val qrFound: Int,
    val videosSeen: Int,
    val selfieRewards: Int,
    val locationsFound: Int,
    val availableLocations: Int,
    val videoOpportunities: Int,
    val touristLocationsFound: Int,
    val pointsFromQr: Int,
    val pointsFromSelfies: Int,
    val otherPoints: Int,
    val hasScoreDiscrepancy: Boolean
) {
    val scoreFraction: Float get() = if (goal > 0) (score.toFloat() / goal).coerceIn(0f, 1f) else 0f
    val locationsFraction: Float get() = if (availableLocations > 0)
        (locationsFound.toFloat() / availableLocations).coerceIn(0f, 1f) else 0f
    val videosFraction: Float get() = if (videoOpportunities > 0)
        (videosSeen.toFloat() / videoOpportunities).coerceIn(0f, 1f) else 0f
    val remainingPoints: Int get() = (goal - score).coerceAtLeast(0)
    val scorePercent: Int get() = (scoreFraction * 100).toInt()
    val locationsPercent: Int get() = (locationsFraction * 100).toInt()
}

object ProgressCalculator {
    const val GOAL_POINTS = 10_000 // Máximo estimado por el caso, no límite de acumulación.
    const val QR_POINTS = 10
    const val TOURIST_SELFIE_POINTS = 100

    /**
     * Usa solo los registros del jugador en [collection]; [score] proviene de players.score.
     * La colección ya está restringida por jugador en LearningRepository.
     * Los IDs permiten calcular el denominador usando el catálogo LOCAL, sin suponer 30 lugares.
     */
    fun calculate(score: Int, collection: List<CollectionEntry>, availablePlaceIds: Set<Long>): ProgressSummary {
        val distinct = collection.distinctBy { it.pointId }
        val foundKnown = distinct.count { it.pointId in availablePlaceIds }
        val qrFound = distinct.size
        val watched = distinct.count { it.watchedAt != null }
        val validSelfies = distinct.count { it.touristSpot && it.selfieAt != null }
        val qrPoints = qrFound * QR_POINTS
        val selfiePoints = validSelfies * TOURIST_SELFIE_POINTS
        val safeScore = score.coerceAtLeast(0)
        val difference = safeScore - qrPoints - selfiePoints
        return ProgressSummary(
            score = safeScore,
            goal = GOAL_POINTS,
            qrFound = qrFound,
            videosSeen = watched,
            selfieRewards = validSelfies,
            locationsFound = foundKnown,
            availableLocations = availablePlaceIds.size,
            videoOpportunities = qrFound,
            touristLocationsFound = distinct.count { it.touristSpot },
            pointsFromQr = qrPoints,
            pointsFromSelfies = selfiePoints,
            otherPoints = difference.coerceAtLeast(0),
            hasScoreDiscrepancy = difference < 0
        )
    }
}
