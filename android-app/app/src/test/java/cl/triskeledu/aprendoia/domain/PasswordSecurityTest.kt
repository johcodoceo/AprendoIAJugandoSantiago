
package cl.triskeledu.aprendoia.domain

import org.junit.Assert.*
import org.junit.Test

class PasswordSecurityTest {

    @Test
    fun generaSalConFormatoValido() {
        val salt = PasswordCodec.newSalt()

        assertEquals(32, salt.length)
        assertTrue(salt.matches(Regex("[0-9a-f]{32}")))
    }

    @Test
    fun verificaContrasenaCorrecta() {
        val salt = "sal-de-prueba"
        val hash = PasswordCodec.hash(salt, "clave123")

        assertTrue(PasswordCodec.verify(salt, "clave123", hash))
        assertFalse(PasswordCodec.verify(salt, "incorrecta", hash))
    }

    @Test
    fun salesDistintasProducenHashesDistintos() {
        val primero = PasswordCodec.hash("salA", "clave123")
        val segundo = PasswordCodec.hash("salB", "clave123")

        assertNotEquals(primero, segundo)
    }

    @Test
    fun cambioDeClaveAceptaDatosValidos() {
        val resultado = PasswordChangeValidator.validate(
            PasswordChangeInput(
                "clave123", "nuevaClave456", "nuevaClave456"
            )
        )

        assertTrue(resultado.isValid)
    }

    @Test
    fun cambioDeClaveRechazaContrasenaCorta() {
        val resultado = PasswordChangeValidator.validate(
            PasswordChangeInput("clave123", "123", "123")
        )

        assertNotNull(resultado.newPassword)
        assertFalse(resultado.isValid)
    }

    @Test
    fun cambioDeClaveRechazaContrasenaRepetida() {
        val resultado = PasswordChangeValidator.validate(
            PasswordChangeInput("clave123", "clave123", "clave123")
        )

        assertNotNull(resultado.newPassword)
    }

    @Test
    fun cambioDeClaveRechazaConfirmacionIncorrecta() {
        val resultado = PasswordChangeValidator.validate(
            PasswordChangeInput("clave123", "nuevaClave", "otraClave")
        )

        assertNotNull(resultado.confirmation)
    }

    @Test
    fun cambioDeClaveRequiereContrasenaActual() {
        val resultado = PasswordChangeValidator.validate(
            PasswordChangeInput("", "nuevaClave", "nuevaClave")
        )

        assertNotNull(resultado.current)
    }
}
