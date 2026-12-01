package cl.triskeledu.aprendoia.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogVisibilityTest {
    @Test fun `un borrador no aparece como desafio disponible`() {
        val visibles = CatalogVisibility.visiblePointIds(setOf(1, 2), emptySet())
        assertEquals(setOf(1L, 2L), visibles)
        assertFalse(3L in visibles)
    }

    @Test fun `un lugar descubierto sigue visible si admin lo retira`() {
        val visibles = CatalogVisibility.visiblePointIds(setOf(1), setOf(2))
        assertTrue(2L in visibles)
        assertEquals(2, visibles.size)
    }

    @Test fun `no duplica un lugar publicado y descubierto`() {
        val visibles = CatalogVisibility.visiblePointIds(setOf(1, 2), setOf(2))
        assertEquals(setOf(1L, 2L), visibles)
    }
}
