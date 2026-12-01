package cl.triskeledu.aprendoia.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningJourneyBuilderTest {
    private val places = listOf(
        JourneyPlace(1, "Plaza de Armas", true),
        JourneyPlace(2, "Parque Forestal", false)
    )
    private val videos = listOf(
        JourneyCapsule(1, "Introducción a la IA", "Fundamentos de IA"),
        JourneyCapsule(2, "Redes neuronales", "Aprendizaje automático")
    )

    @Test fun `sin escaneos no aparecen eventos`() {
        val journey = LearningJourneyBuilder.build(emptyList(), emptyList(), places, videos)
        assertTrue(journey.collection.isEmpty())
        assertTrue(journey.history.isEmpty())
    }

    @Test fun `descubrimientos y vistos se agrupan y ordenan correctamente`() {
        val journey = LearningJourneyBuilder.build(
            listOf(DiscoveredQr(1, 100), DiscoveredQr(2, 200)),
            listOf(WatchedCapsule(1, 300)), places, videos
        )
        assertEquals(listOf(2L, 1L), journey.collection.map { it.pointId })
        assertEquals(3, journey.history.size)
        assertEquals(listOf(300L, 200L, 100L), journey.history.map { it.timestamp })
        assertEquals(1, journey.seenCount)
        assertEquals(1, journey.touristCount)
        assertEquals(20, journey.history.sumOf { it.pointsEarned })
        assertTrue(journey.collection.first { it.pointId == 1L }.watchedAt != null)
        assertFalse(journey.collection.first { it.pointId == 2L }.touristSpot)
    }

    @Test fun `no permite duplicados ni eventos de videos sin QR`() {
        val journey = LearningJourneyBuilder.build(
            listOf(DiscoveredQr(1, 100), DiscoveredQr(1, 100)),
            listOf(WatchedCapsule(1, 200), WatchedCapsule(1, 200), WatchedCapsule(2, 900)),
            places, videos
        )
        assertEquals(1, journey.collection.size)
        assertEquals(2, journey.history.size)
        assertEquals(10, journey.history.sumOf { it.pointsEarned })
        assertEquals(1, journey.seenCount)
    }
}
