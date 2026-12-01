package cl.triskeledu.aprendoia.domain

import org.junit.Assert.*
import org.junit.Test

class RetoValidatorTest {
    @Test fun aceptaDatosValidos() {
        assertTrue(RetoValidator.validar("IA", "Aprender jugando", "Plaza de Armas").valido)
    }
    @Test fun rechazaVacios() {
        val error = RetoValidator.validar(" ", "", " ")
        assertNotNull(error.titulo)
        assertNotNull(error.descripcion)
        assertNotNull(error.lugar)
        assertFalse(error.valido)
    }
    @Test fun rechazaLongitudesExcesivas() {
        val error = RetoValidator.validar("a".repeat(81), "b".repeat(241), "c".repeat(81))
        assertNotNull(error.titulo)
        assertNotNull(error.descripcion)
        assertNotNull(error.lugar)
    }
    @Test fun permiteLongitudLimite() {
        assertTrue(RetoValidator.validar("a".repeat(80), "b".repeat(240), "c".repeat(80)).valido)
    }
    @Test fun validaTrasRecortarEspacios() {
        assertTrue(RetoValidator.validar(" reto ", " texto ", " Santiago ").valido)
    }
}
