package cl.triskeledu.aprendoia.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SelfieRulesTest {
    @Test fun rejectsUndiscoveredQr() {
        assertFalse(SelfieRules.qualifies(true, false, true, true))
    }
    @Test fun rejectsNonTouristPoint() {
        assertFalse(SelfieRules.qualifies(false, true, true, true))
    }
    @Test fun rejectsPhotoWithoutFaceOrMatchingQr() {
        assertFalse(SelfieRules.qualifies(true, true, false, true))
        assertFalse(SelfieRules.qualifies(true, true, true, false))
    }
    @Test fun allowsValidatedTouristSelfie() {
        assertTrue(SelfieRules.qualifies(true, true, true, true))
    }
    @Test fun learningHistoryContainsSelfieOnce() {
        val journey = LearningJourneyBuilder.build(
            listOf(DiscoveredQr(1L, 100)), emptyList(), listOf(JourneyPlace(1L, "Plaza de Armas", true)),
            listOf(JourneyCapsule(1L, "Video demo", "IA")),
            listOf(ValidatedSelfie(1L, 200, "content://selfie"), ValidatedSelfie(1L, 300, "content://otro"))
        )
        assertTrue(journey.collection.single().selfieAt == 200L)
        assertTrue(journey.history.size == 2)
        assertTrue(journey.history.first().kind == ActivityKind.SELFIE_REWARDED)
        assertTrue(journey.history.first().pointsEarned == 100)
    }
}
