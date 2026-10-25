package cl.triskeledu.aprendoia.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerValidatorTest {
    @Test fun validPlayer() {
        assertTrue(PlayerValidator.registration(PlayerDraft("Ana", "Ana_01", "clave123", 0, "ana@correo.cl", "+56912345678")).isValid)
    }
    @Test fun rejectsShortPassword() {
        assertNotNull(PlayerValidator.registration(PlayerDraft("Ana", "ana", "123", 0, "ana@correo.cl", "+56912345678")).password)
    }
    @Test fun rejectsReservedAlias() {
        assertFalse(PlayerValidator.registration(PlayerDraft("Ana", "Admin", "clave123", 0, "ana@correo.cl", "+56912345678")).isValid)
        assertFalse(PlayerValidator.registration(PlayerDraft("Ana", "GenCont", "clave123", 0, "ana@correo.cl", "+56912345678")).isValid)
    }
    @Test fun rejectsInvalidAlias() {
        assertNotNull(PlayerValidator.editing(PlayerEdit("Ana", "hola mundo", 0)).alias)
    }
    @Test fun editingDoesNotRequirePassword() {
        assertTrue(PlayerValidator.editing(PlayerEdit("Ana", "ana2026", 2)).isValid)
    }
}
