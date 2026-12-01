package cl.triskeledu.aprendoia.domain

import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogRulesTest {
    @Test fun placeAcceptsSantiagoCoordinates() {
        assertTrue(CatalogRules.placeErrors(PlaceDraft(
            "Centro Cultural IA", "Punto de aprendizaje en Santiago", "-33,4489", "-70,6693", true
        )).isEmpty())
    }
    @Test fun placeRejectsInvalidCoordinatesAndNames() {
        assertEquals(4, CatalogRules.placeErrors(PlaceDraft("A", "Muy corto", "99", "99", false)).size)
    }
    @Test fun capsuleRequiresAllowedHttpsVideo() {
        assertTrue(CatalogRules.capsuleErrors(CapsuleDraft(1000, "Aprender IA en un minuto",
            "https://www.youtube.com/watch?v=aircAruvnKk", "Redes neuronales", "GenCont")).isEmpty())
        assertTrue(CatalogRules.capsuleErrors(CapsuleDraft(1000, "Aprender IA en un minuto",
            "http://sitio.com/video.mp4", "Redes neuronales", "GenCont")).containsKey("url"))
    }
    @Test fun capsuleNeedsRegisteredPoint() {
        assertTrue(CatalogRules.capsuleErrors(CapsuleDraft(0, "Aprender IA en un minuto",
            "https://youtu.be/aircAruvnKk", "Redes neuronales", "GenCont")).containsKey("pointId"))
    }
}
