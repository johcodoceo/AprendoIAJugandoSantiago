
package cl.triskeledu.aprendoia.ui.viewmodel

import cl.triskeledu.aprendoia.data.local.NotificationEntity
import cl.triskeledu.aprendoia.data.local.PlayerEntity
import cl.triskeledu.aprendoia.data.repository.*
import cl.triskeledu.aprendoia.domain.*
import cl.triskeledu.aprendoia.platform.LocalNotificationPublisher
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelsAdicionalesTest {

    @get:Rule val dispatcherRule = MainDispatcherRule()

    private val repo = mockk<PlayerRepository>()

    private fun vm(): AppViewModel {
        every { repo.players } returns
                flowOf(emptyList<PlayerEntity>())
        return AppViewModel(repo)
    }

    private fun jugador() = PlayerDraft(
        "Ana", "ana_01", "clave123", 0,
        "ana@correo.cl", "+56912345678"
    )

    private fun iniciarJugador(vm: AppViewModel) {
        val player = mockk<PlayerEntity>()
        every { player.id } returns 7L
        coEvery {
            repo.authenticatePlayer("ana", "clave123")
        } returns player

        vm.login("ana", "clave123", {}, {})
    }

    @Test
    fun registroInvalidoNoLlamaRepositorio() = runTest {
        val vm = vm()
        var errores: FormErrors? = null

        vm.register(
            PlayerDraft("A", "!", "123", 9),
            { errores = it },
            { fail("Registro inválido") }
        )

        assertNotNull(errores)
        assertFalse(errores!!.isValid)
        coVerify(exactly = 0) { repo.add(any()) }
    }

    @Test
    fun registroExitosoGuardaJugador() = runTest {
        coJustRun { repo.add(any()) }

        val vm = vm()
        var guardado = false

        vm.register(
            jugador(),
            { fail("Validación inesperada") },
            { guardado = true }
        )
        advanceUntilIdle()

        assertTrue(guardado)
        assertFalse(vm.busy.value)
        coVerify(exactly = 1) { repo.add(any()) }
    }

    @Test
    fun registroDetectaAliasDuplicado() = runTest {
        coEvery {
            repo.add(any())
        } throws DuplicateAliasException()

        val vm = vm()
        var error: FormErrors? = null

        vm.register(jugador(), { error = it }, {})
        advanceUntilIdle()

        assertNotNull(error?.alias)
        assertFalse(vm.busy.value)
    }

    @Test
    fun loginAdministrativoYLogout() {
        val vm = vm()

        vm.login("ADMIN", "123", { fail(it) }, {})
        assertEquals(
            ActiveSession.Administrator,
            vm.session.value
        )

        vm.logout()
        assertNull(vm.session.value)

        vm.login("GenCont", "123", { fail(it) }, {})
        assertEquals(
            ActiveSession.ContentCreator,
            vm.session.value
        )
    }

    @Test
    fun loginRechazaContrasenaVacia() {
        val vm = vm()
        var error: String? = null

        vm.login("ana", "", { error = it }, {})

        assertEquals("Ingresa la contraseña.", error)
        coVerify(exactly = 0) {
            repo.authenticatePlayer(any(), any())
        }
    }

    @Test
    fun eliminarJugadorCierraSesionPropia() = runTest {
        coJustRun { repo.delete(7L) }

        val vm = vm()
        iniciarJugador(vm)
        advanceUntilIdle()

        assertEquals(ActiveSession.Player(7L), vm.session.value)

        var eliminado = false
        vm.deletePlayer(7L, { eliminado = true }, {})
        advanceUntilIdle()

        assertTrue(eliminado)
        assertNull(vm.session.value)
        coVerify(exactly = 1) { repo.delete(7L) }
    }

    @Test
    fun cambiarClaveDetectaClaveActualIncorrecta() = runTest {
        coEvery {
            repo.changePassword(7L, "clave123", "nuevaClave8")
        } throws IncorrectCurrentPasswordException()

        val vm = vm()
        iniciarJugador(vm)
        advanceUntilIdle()

        var error: PasswordChangeErrors? = null

        vm.changeOwnPassword(
            PasswordChangeInput(
                "clave123", "nuevaClave8", "nuevaClave8"
            ),
            { error = it },
            { fail("No debe informar éxito") }
        )
        advanceUntilIdle()

        assertNotNull(error?.current)
        assertFalse(vm.busy.value)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelCoberturaExtraTest {

    @get:Rule val dispatcherRule = MainDispatcherRule()

    private val repo = mockk<PreferencesRepository>()

    @Test
    fun identificaPropietarioSegunSesion() {
        assertEquals(
            "player:7",
            profileOwner(ActiveSession.Player(7L))
        )
        assertEquals(
            "admin",
            profileOwner(ActiveSession.Administrator)
        )
        assertEquals(
            "gencont",
            profileOwner(ActiveSession.ContentCreator)
        )
        assertNull(profileOwner(null))
    }

    @Test
    fun cargaPreferenciasDeJugador() = runTest {
        every {
            repo.observe("player:7")
        } returns flowOf(false)

        val vm = ProfileViewModel(repo)
        vm.setSession(ActiveSession.Player(7L))
        advanceUntilIdle()

        assertEquals("player:7", vm.state.value.owner)
        assertFalse(vm.state.value.loading)
        assertFalse(vm.state.value.notificationsEnabled)
    }

    @Test
    fun guardaPreferenciasCorrectamente() = runTest {
        every {
            repo.observe("admin")
        } returns flowOf(true)
        coJustRun {
            repo.setNotifications("admin", false)
        }

        val vm = ProfileViewModel(repo)
        vm.setSession(ActiveSession.Administrator)
        advanceUntilIdle()

        vm.setNotifications(false)
        advanceUntilIdle()

        assertFalse(vm.state.value.notificationsEnabled)
        assertFalse(vm.state.value.saving)
        assertNull(vm.state.value.error)

        coVerify(exactly = 1) {
            repo.setNotifications("admin", false)
        }
    }

    @Test
    fun errorAlGuardarPreferenciasSeMuestra() = runTest {
        every {
            repo.observe("admin")
        } returns flowOf(true)
        coEvery {
            repo.setNotifications("admin", false)
        } throws IOException("Error Room")

        val vm = ProfileViewModel(repo)
        vm.setSession(ActiveSession.Administrator)
        advanceUntilIdle()

        vm.setNotifications(false)
        advanceUntilIdle()

        assertNotNull(vm.state.value.error)
        assertFalse(vm.state.value.saving)
    }

    @Test
    fun cambioDeCuentaLimpiaPreferenciasAnteriores() = runTest {
        every {
            repo.observe("admin")
        } returns flowOf(true)
        every {
            repo.observe("player:7")
        } returns flowOf(false)

        val vm = ProfileViewModel(repo)

        vm.setSession(ActiveSession.Administrator)
        advanceUntilIdle()
        assertTrue(vm.state.value.notificationsEnabled)

        vm.setSession(ActiveSession.Player(7L))
        advanceUntilIdle()

        assertEquals("player:7", vm.state.value.owner)
        assertFalse(vm.state.value.notificationsEnabled)

        vm.setSession(null)
        advanceUntilIdle()

        assertNull(vm.state.value.owner)
        assertFalse(vm.state.value.loading)
    }

    @Test
    fun noGuardaSiNoExisteSesion() = runTest {
        val vm = ProfileViewModel(repo)

        vm.setNotifications(false)
        advanceUntilIdle()

        coVerify(exactly = 0) {
            repo.setNotifications(any(), any())
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationsViewModelCoberturaExtraTest {

    @get:Rule val dispatcherRule = MainDispatcherRule()

    private val repo = mockk<NotificationsRepository>(
        relaxed = true
    )
    private val publisher = mockk<LocalNotificationPublisher>(
        relaxed = true
    )

    private fun prepararSesion(owner: String) {
        coEvery { repo.welcome(owner) } returns null
        every { repo.observe(owner) } returns
                flowOf(emptyList<NotificationEntity>())
    }

    @Test
    fun iniciaNotificacionesDeAdministrador() = runTest {
        prepararSesion("admin")

        val vm = NotificationsViewModel(repo, publisher)
        vm.setSession(ActiveSession.Administrator)
        advanceUntilIdle()

        assertEquals("admin", vm.state.value.owner)
        assertFalse(vm.state.value.loading)
        assertNull(vm.state.value.error)
        coVerify(exactly = 1) { repo.welcome("admin") }
    }

    @Test
    fun errorDeCargaNoCierraAplicacion() = runTest {
        coEvery {
            repo.welcome("admin")
        } throws IOException("Sin datos")

        val vm = NotificationsViewModel(repo, publisher)
        vm.setSession(ActiveSession.Administrator)
        advanceUntilIdle()

        assertNotNull(vm.state.value.error)
        assertFalse(vm.state.value.loading)
    }

    @Test
    fun contabilizaNotificacionesNoLeidas() {
        val noLeida = mockk<NotificationEntity>()
        val leida = mockk<NotificationEntity>()

        every { noLeida.isRead } returns false
        every { leida.isRead } returns true

        val state = NotificationsUiState(
            items = listOf(noLeida, leida)
        )

        assertEquals(1, state.unread)
    }

    @Test
    fun creaNotificacionDePrueba() = runTest {
        prepararSesion("admin")
        coEvery {
            repo.create(
                "admin", any(), any(), "TEST",
                NotificationDestination.MAP, null
            )
        } returns 42L
        coEvery { repo.get(42L, "admin") } returns null

        val vm = NotificationsViewModel(repo, publisher)
        vm.setSession(ActiveSession.Administrator)
        advanceUntilIdle()

        vm.test()
        advanceUntilIdle()

        coVerify(exactly = 1) {
            repo.create(
                "admin", any(), any(), "TEST",
                NotificationDestination.MAP, null
            )
        }
    }

    @Test
    fun registraAvisoDeQrDescubierto() = runTest {
        prepararSesion("player:7")
        coEvery {
            repo.create(
                "player:7", any(), any(), "QR",
                NotificationDestination.DETAIL, 2L
            )
        } returns 43L
        coEvery { repo.get(43L, "player:7") } returns null

        val vm = NotificationsViewModel(repo, publisher)
        vm.setSession(ActiveSession.Player(7L))
        advanceUntilIdle()

        vm.qrDiscovered(7L, 2L, "Plaza de Armas")
        advanceUntilIdle()

        coVerify(exactly = 1) {
            repo.create(
                "player:7", any(), any(), "QR",
                NotificationDestination.DETAIL, 2L
            )
        }
    }

    @Test
    fun impideNotificacionesDeOtraCuenta() = runTest {
        prepararSesion("admin")

        val vm = NotificationsViewModel(repo, publisher)
        vm.setSession(ActiveSession.Administrator)
        advanceUntilIdle()

        vm.qrDiscovered(7L, 2L, "Plaza de Armas")
        advanceUntilIdle()

        coVerify(exactly = 0) {
            repo.create(any(), any(), any(), any(), any(), any())
        }
    }

    @Test
    fun permiteMarcarAvisosLeidos() = runTest {
        prepararSesion("admin")

        val vm = NotificationsViewModel(repo, publisher)
        vm.setSession(ActiveSession.Administrator)
        advanceUntilIdle()

        vm.markRead(12L)
        vm.markAllRead()
        vm.deleteRead()
        advanceUntilIdle()

        coVerify(exactly = 1) {
            repo.markRead(12L, "admin")
        }
        coVerify(exactly = 1) {
            repo.markAllRead("admin")
        }
        coVerify(exactly = 1) {
            repo.clearRead("admin")
        }
    }

    @Test
    fun rechazaAbrirAvisoDeOtraSesion() = runTest {
        prepararSesion("admin")

        val vm = NotificationsViewModel(repo, publisher)
        vm.setSession(ActiveSession.Administrator)
        advanceUntilIdle()

        val resultado = vm.resolveSystemTap(
            42L, "player:7"
        )

        assertNull(resultado)
        coVerify(exactly = 0) {
            repo.get(42L, "player:7")
        }
    }

    @Test
    fun errorAlCrearAvisoSeMuestra() = runTest {
        prepararSesion("admin")
        coEvery {
            repo.create(
                "admin", any(), any(), "TEST",
                NotificationDestination.MAP, null
            )
        } throws IOException("No disponible")

        val vm = NotificationsViewModel(repo, publisher)
        vm.setSession(ActiveSession.Administrator)
        advanceUntilIdle()

        vm.test()
        advanceUntilIdle()

        assertNotNull(vm.state.value.error)
    }
}
