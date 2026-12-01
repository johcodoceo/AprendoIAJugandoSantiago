package cl.triskeledu.aprendoia.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeoDistanceTest {
    @Test fun identicalPointsHaveZeroDistance() {
        assertEquals(0.0, GeoDistance.meters(-33.4372, -70.6506, -33.4372, -70.6506), 0.001)
    }

    @Test fun distanceBetweenPlazaAndMonedaIsInExpectedRange() {
        val meters = GeoDistance.meters(-33.4372, -70.6506, -33.4429, -70.6539)
        assertTrue(meters in 600.0..900.0)
    }

    @Test fun locationLabelIsInMetersUnderOneKilometer() {
        assertTrue(GeoDistance.label(405.0).contains("405 m"))
    }
}
