package cl.triskeledu.aprendoia.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationRoutesTest {
    @Test fun allowKnownGeneralScreens() {
        assertTrue(NotificationRoutes.validate("MAP", null))
        assertTrue(NotificationRoutes.validate("PROGRESS", null))
    }

    @Test fun pointRoutesNeedPositiveId() {
        assertTrue(NotificationRoutes.validate("DETAIL", 2))
        assertTrue(NotificationRoutes.validate("VIDEO", 6))
        assertFalse(NotificationRoutes.validate("VIDEO", null))
        assertFalse(NotificationRoutes.validate("DETAIL", -1))
    }

    @Test fun invalidDestinationsAndExtraArgumentsAreRejected() {
        assertFalse(NotificationRoutes.validate("http://example.com", null))
        assertFalse(NotificationRoutes.validate("MAP", 5))
        assertFalse(NotificationRoutes.validate("../profile", null))
    }
}
