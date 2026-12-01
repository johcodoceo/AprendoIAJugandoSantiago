package cl.triskeledu.aprendoia.domain

/** Modelos independientes de Android, Room y Compose: fáciles de probar. */
data class DiscoveredQr(val pointId: Long, val timestamp: Long)
data class WatchedCapsule(val pointId: Long, val timestamp: Long)
data class ValidatedSelfie(val pointId: Long, val timestamp: Long, val photoUri: String)
data class JourneyPlace(val id: Long, val name: String, val touristSpot: Boolean)
data class JourneyCapsule(val pointId: Long, val title: String, val topic: String)

data class CollectionEntry(
    val pointId: Long,
    val placeName: String,
    val videoTitle: String,
    val topic: String,
    val touristSpot: Boolean,
    val discoveredAt: Long,
    val watchedAt: Long?,
    val selfieAt: Long? = null,
    val selfieUri: String? = null
)

enum class ActivityKind { QR_DISCOVERED, VIDEO_WATCHED, SELFIE_REWARDED }

data class JourneyEvent(
    val id: String,
    val pointId: Long,
    val placeName: String,
    val videoTitle: String,
    val timestamp: Long,
    val kind: ActivityKind,
    val pointsEarned: Int
)

data class LearningJourney(
    val collection: List<CollectionEntry> = emptyList(),
    val history: List<JourneyEvent> = emptyList()
) {
    val seenCount: Int get() = collection.count { it.watchedAt != null }
    val touristCount: Int get() = collection.count { it.touristSpot }
}

/** Timeline derivada de las tablas persistidas; nunca inventa eventos ni recompensas. */
object LearningJourneyBuilder {
    fun build(
        discoveries: List<DiscoveredQr>,
        watches: List<WatchedCapsule>,
        places: List<JourneyPlace>,
        capsules: List<JourneyCapsule>,
        selfies: List<ValidatedSelfie> = emptyList()
    ): LearningJourney {
        val placeById = places.associateBy { it.id }
        val capsuleById = capsules.associateBy { it.pointId }
        // En la BD las claves compuestas impiden duplicados: se mantiene esa regla ante datos inesperados.
        val firstDiscoveries = discoveries.distinctBy { it.pointId }
        val firstWatches = watches.distinctBy { it.pointId }
        val watchedByPoint = firstWatches.associateBy { it.pointId }
        val selfieByPoint = selfies.distinctBy { it.pointId }.associateBy { it.pointId }
        val entries = firstDiscoveries.map { discovery ->
            val place = placeById[discovery.pointId]
            val capsule = capsuleById[discovery.pointId]
            CollectionEntry(
                pointId = discovery.pointId,
                placeName = place?.name ?: "Lugar #${discovery.pointId}",
                videoTitle = capsule?.title ?: "Cápsula no disponible",
                topic = capsule?.topic ?: "Inteligencia Artificial",
                touristSpot = place?.touristSpot == true,
                discoveredAt = discovery.timestamp,
                watchedAt = watchedByPoint[discovery.pointId]?.timestamp,
                selfieAt = selfieByPoint[discovery.pointId]?.timestamp,
                selfieUri = selfieByPoint[discovery.pointId]?.photoUri
            )
        }.sortedWith(compareByDescending<CollectionEntry> { it.discoveredAt }.thenBy { it.pointId })
        val byPoint = entries.associateBy { it.pointId }
        val events = buildList {
            entries.forEach { entry ->
                add(JourneyEvent(
                    id = "qr-${entry.pointId}", pointId = entry.pointId,
                    placeName = entry.placeName, videoTitle = entry.videoTitle,
                    timestamp = entry.discoveredAt, kind = ActivityKind.QR_DISCOVERED,
                    pointsEarned = 10
                ))
            }
            selfies.distinctBy { it.pointId }.forEach { selfie ->
                val entry = byPoint[selfie.pointId] ?: return@forEach
                if (!entry.touristSpot) return@forEach
                add(JourneyEvent(
                    id = "selfie-${selfie.pointId}", pointId = selfie.pointId,
                    placeName = entry.placeName, videoTitle = entry.videoTitle,
                    timestamp = selfie.timestamp, kind = ActivityKind.SELFIE_REWARDED,
                    pointsEarned = 100
                ))
            }
            // No mostrar visualizaciones huérfanas: el video solo se puede ver después de descubrir el QR.
            firstWatches.forEach { watch ->
                val entry = byPoint[watch.pointId] ?: return@forEach
                add(JourneyEvent(
                    id = "video-${watch.pointId}", pointId = watch.pointId,
                    placeName = entry.placeName, videoTitle = entry.videoTitle,
                    timestamp = watch.timestamp, kind = ActivityKind.VIDEO_WATCHED,
                    pointsEarned = 0
                ))
            }
        }.sortedWith(compareByDescending<JourneyEvent> { it.timestamp }.thenBy { it.id })
        return LearningJourney(entries, events)
    }
}
