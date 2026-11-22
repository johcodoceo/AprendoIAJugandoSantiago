
package cl.triskeledu.aprendoia.data.repository

import cl.triskeledu.aprendoia.data.local.*
import io.mockk.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class PreferencesRepositoryCoberturaTest {

    private val dao = mockk<PreferencesDao>(relaxed = true)
    private val repo = PreferencesRepository(dao)

    @Test
    fun jugadorSinPreferenciasUsaValorInicial() = runTest {
        every {
            dao.observePlayer(7L)
        } returns flowOf(null)

        val resultado = repo.observe("player:7").first()

        assertTrue(resultado)
    }

    @Test
    fun administradorRecuperaPreferenciaGuardada() = runTest {
        every {
            dao.observeStaff("admin")
        } returns flowOf(
            StaffPreferencesEntity("admin", false)
        )

        assertFalse(repo.observe("admin").first())
    }

    @Test
    fun guardaPreferenciasDeJugador() = runTest {
        repo.setNotifications("player:7", false)

        coVerify(exactly = 1) {
            dao.savePlayer(match {
                it.playerId == 7L &&
                        !it.notificationsEnabled
            })
        }
    }


    @Test
    fun guardaPreferenciasDeAdministrador() = runTest {

        repo.setNotifications("admin", true)

        coVerify(exactly = 1) {
            dao.saveStaff(
                eq(StaffPreferencesEntity("admin", true))
            )
        }
    }


    @Test
    fun rechazaPropietarioInvalido() = runTest {
        var rechazado = false

        try {
            repo.setNotifications("invitado", true)
        } catch (_: IllegalArgumentException) {
            rechazado = true
        }

        assertTrue(rechazado)

        coVerify(exactly = 0) {
            dao.savePlayer(any())
        }
        coVerify(exactly = 0) {
            dao.saveStaff(any())
        }
    }

    @Test
    fun rechazaJugadorConIdInvalido() = runTest {
        var rechazado = false

        try {
            repo.setNotifications("player:0", true)
        } catch (_: IllegalArgumentException) {
            rechazado = true
        }

        assertTrue(rechazado)
    }
}

class MapPointRepositoryCoberturaTest {

    private val dao = mockk<MapPointDao>(relaxed = true)

    private fun repo(): MapPointRepository {
        every { dao.observeAll() } returns flowOf(emptyList())
        return MapPointRepository(dao)
    }

    @Test
    fun insertaSeisLugaresIniciales() = runTest {
        repo().seedDefaults()

        coVerify(exactly = 1) {
            dao.insertDefaults(match {
                it.size == 6 &&
                        it.map { punto -> punto.id } ==
                        (1L..6L).toList()
            })
        }
    }

    @Test
    fun contieneLugaresDeSantiago() = runTest {
        repo().seedDefaults()

        coVerify(exactly = 1) {
            dao.insertDefaults(match { puntos ->
                puntos.any {
                    it.title == "Plaza de Armas"
                } &&
                        puntos.any {
                            it.title == "Cerro Santa Lucía"
                        } &&
                        puntos.any {
                            it.title == "Parque Forestal"
                        }
            })
        }
    }

    @Test
    fun lugaresInicialesTienenCoordenadasValidas() = runTest {
        repo().seedDefaults()

        coVerify(exactly = 1) {
            dao.insertDefaults(match { puntos ->
                puntos.all {
                    it.latitude in -34.5..-32.5 &&
                            it.longitude in -71.5..-69.0
                }
            })
        }
    }
}
