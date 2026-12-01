package cl.triskeledu.aprendoia.domain

import org.junit.Assert.*
import org.junit.Test

class ProgressCalculatorTest {
    private fun entry(id: Long, watched: Boolean = false, selfie: Boolean = false, tourist: Boolean = false) =
        CollectionEntry(id, "Lugar $id", "Video $id", "IA", tourist, 100L,
            if (watched) 200L else null, if (selfie) 300L else null)

    @Test fun initialProgressIsZero() {
        val p = ProgressCalculator.calculate(0, emptyList(), setOf(1L, 2L, 3L))
        assertEquals(0, p.qrFound)
        assertEquals(0, p.locationsPercent)
        assertEquals(0, p.scorePercent)
        assertEquals(3, p.availableLocations)
        assertEquals(10000, p.remainingPoints)
    }

    @Test fun qrAndSelfieAreCountedOncePerPoint() {
        val p = ProgressCalculator.calculate(120, listOf(entry(1, watched = true, selfie = true, tourist = true),
            entry(1, watched = true, selfie = true, tourist = true), entry(2)), setOf(1, 2, 3, 4))
        assertEquals(2, p.qrFound)
        assertEquals(1, p.videosSeen)
        assertEquals(1, p.selfieRewards)
        assertEquals(20, p.pointsFromQr)
        assertEquals(100, p.pointsFromSelfies)
        assertEquals(0, p.otherPoints)
        assertEquals(50, p.locationsPercent)
    }

    @Test fun progressIsClampedButEarnedScoreRemains() {
        val p = ProgressCalculator.calculate(10800, listOf(entry(1)), setOf(1))
        assertEquals(10800, p.score)
        assertEquals(1f, p.scoreFraction, 0.0001f)
        assertEquals(100, p.scorePercent)
        assertEquals(0, p.remainingPoints)
    }

    @Test fun emptyCatalogHasNoDivisionByZero() {
        val p = ProgressCalculator.calculate(10, listOf(entry(42)), emptySet())
        assertEquals(0f, p.locationsFraction, 0.0001f)
        assertEquals(0, p.locationsFound)
        assertEquals(1, p.qrFound)
    }

    @Test fun selfieOnlyCountsForTouristPlaces() {
        val p = ProgressCalculator.calculate(10, listOf(entry(1, selfie = true, tourist = false)), setOf(1))
        assertEquals(0, p.selfieRewards)
        assertEquals(0, p.pointsFromSelfies)
    }

    @Test fun inconsistentBalanceDoesNotInventNegativeOtherPoints() {
        val p = ProgressCalculator.calculate(20, listOf(entry(1, selfie = true, tourist = true)), setOf(1))
        assertEquals(0, p.otherPoints)
        assertTrue(p.hasScoreDiscrepancy)
    }

    @Test fun collectionUsesCurrentPlayerOnly() {
        val p1 = ProgressCalculator.calculate(10, listOf(entry(1)), setOf(1, 2))
        val p2 = ProgressCalculator.calculate(110, listOf(entry(2, selfie = true, tourist = true)), setOf(1, 2))
        assertEquals(1, p1.qrFound)
        assertEquals(0, p1.selfieRewards)
        assertEquals(1, p2.selfieRewards)
        assertEquals(110, p2.score)
    }
}
