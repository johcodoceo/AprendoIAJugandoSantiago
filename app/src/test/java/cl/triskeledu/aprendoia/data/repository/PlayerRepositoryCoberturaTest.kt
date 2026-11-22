
package cl.triskeledu.aprendoia.data.repository

import cl.triskeledu.aprendoia.data.local.PlayerDao
import cl.triskeledu.aprendoia.data.local.PlayerEntity
import cl.triskeledu.aprendoia.domain.PasswordCodec
import cl.triskeledu.aprendoia.domain.PlayerDraft
import cl.triskeledu.aprendoia.domain.PlayerEdit
import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class PlayerRepositoryCoberturaTest {

    private val dao = mockk<PlayerDao>(relaxed = true)

    private fun repository(): PlayerRepository {
        every { dao.observePlayers() } returns flowOf(emptyList())
        return PlayerRepository(dao)
    }

    private fun nuevoJugador() = PlayerDraft(
        " Ana ",
        " ANA ",
        "clave123",
        0,
        "ana@correo.cl",
        "+56912345678"
    )

    @Test
    fun registroNormalizaAliasYCifraContrasena() = runTest {
        coEvery { dao.findByAlias("ana") } returns null

        repository().add(nuevoJugador())

        val guardado = slot<PlayerEntity>()
        coVerify(exactly = 1) {
            dao.insert(capture(guardado))
        }

        assertEquals("Ana", guardado.captured.name)
        assertEquals("ana", guardado.captured.aliasKey)

        assertTrue(
            PasswordCodec.verify(
                guardado.captured.salt,
                "clave123",
                guardado.captured.passwordHash
            )
        )
    }

    @Test
    fun registroRechazaAliasDuplicado() = runTest {
        coEvery { dao.findByAlias("ana") } returns
                mockk<PlayerEntity>()

        var rechazado = false
        try {
            repository().add(nuevoJugador())
        } catch (_: DuplicateAliasException) {
            rechazado = true
        }

        assertTrue(rechazado)
        coVerify(exactly = 0) { dao.insert(any()) }
    }

    @Test
    fun autenticarRechazaUsuarioInexistente() = runTest {
        coEvery { dao.findByAlias("ana") } returns null

        assertNull(
            repository().authenticatePlayer(" ANA ", "clave123")
        )
    }

    @Test
    fun eliminarRechazaUsuarioInexistente() = runTest {
        coEvery { dao.findById(99L) } returns null

        var rechazado = false
        try {
            repository().delete(99L)
        } catch (_: PlayerNotFoundException) {
            rechazado = true
        }

        assertTrue(rechazado)
    }

    @Test
    fun editarRechazaUsuarioInexistente() = runTest {
        coEvery { dao.findById(99L) } returns null

        var rechazado = false
        try {
            repository().edit(
                99L,
                PlayerEdit("Ana", "ana2026", 0)
            )
        } catch (_: PlayerNotFoundException) {
            rechazado = true
        }

        assertTrue(rechazado)
    }
}
