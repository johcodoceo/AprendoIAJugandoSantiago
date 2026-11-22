
package cl.triskeledu.aprendoia.ui.viewmodel

import cl.triskeledu.aprendoia.data.local.PlayerEntity
import cl.triskeledu.aprendoia.data.repository.DuplicateAliasException
import cl.triskeledu.aprendoia.data.repository.IncorrectCurrentPasswordException
import cl.triskeledu.aprendoia.data.repository.PlayerRepository
import cl.triskeledu.aprendoia.domain.FormErrors
import cl.triskeledu.aprendoia.domain.PasswordChangeErrors
import cl.triskeledu.aprendoia.domain.PasswordChangeInput
import cl.triskeledu.aprendoia.domain.PlayerEdit
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelCoberturaExtraTest {

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    private val repository = mockk<PlayerRepository>()

    private val edicion = PlayerEdit(
        name = "Camila Rojas",
        alias = "camila",
        avatarId = 1
    )

    private val nuevaClave = PasswordChangeInput(
        current = "clave123",
        newPassword = "nueva789",
        confirmation = "nueva789"
    )

    private fun crearViewModel(): AppViewModel {
        every {
            repository.players
        } returns MutableStateFlow(emptyList<PlayerEntity>())

        return AppViewModel(repository)
    }

    private fun TestScope.iniciarJugador(
        vm: AppViewModel
    ) {
        val jugador = mockk<PlayerEntity> {
            every { id } returns 7L
        }

        coEvery {
            repository.authenticatePlayer(
                "camila", "clave123"
            )
        } returns jugador

        vm.login(
            alias = "camila",
            password = "clave123",
            onError = { fail(it) },
            onSuccess = {}
        )

        advanceUntilIdle()

        assertEquals(
            ActiveSession.Player(7L),
            vm.session.value
        )
    }

    @Test
    fun editarJugadorValidoActualizaRepositorio() = runTest {
        coJustRun {
            repository.edit(7L, edicion)
        }

        val vm = crearViewModel()
        var guardado = false

        vm.updatePlayer(
            7L,
            edicion,
            onError = { fail("Error inesperado") },
            onSuccess = { guardado = true }
        )

        advanceUntilIdle()

        assertTrue(guardado)
        assertFalse(vm.busy.value)

        coVerify(exactly = 1) {
            repository.edit(7L, edicion)
        }
    }

    @Test
    fun edicionInvalidaNoLlegaRepositorio() = runTest {
        val vm = crearViewModel()
        var errores: FormErrors? = null

        vm.updatePlayer(
            7L,
            edicion.copy(name = "X"),
            onError = { errores = it },
            onSuccess = { fail("No debe guardar") }
        )

        advanceUntilIdle()

        assertNotNull(errores?.name)

        coVerify(exactly = 0) {
            repository.edit(any(), any())
        }
    }

    @Test
    fun aliasDuplicadoMuestraMensajeEspecifico() = runTest {
        coEvery {
            repository.edit(7L, edicion)
        } throws DuplicateAliasException()

        val vm = crearViewModel()
        var errores: FormErrors? = null

        vm.updatePlayer(
            7L,
            edicion,
            onError = { errores = it },
            onSuccess = { fail("No debe guardar") }
        )

        advanceUntilIdle()

        assertEquals(
            "Este alias ya existe.",
            errores?.alias
        )
        assertFalse(vm.busy.value)
    }

    @Test
    fun errorGeneralAlEditarSeInforma() = runTest {
        coEvery {
            repository.edit(7L, edicion)
        } throws IOException("Error de BD")

        val vm = crearViewModel()
        var errores: FormErrors? = null

        vm.updatePlayer(
            7L,
            edicion,
            onError = { errores = it },
            onSuccess = { fail("No debe guardar") }
        )

        advanceUntilIdle()

        assertEquals(
            "No fue posible editar el jugador.",
            errores?.general
        )
        assertFalse(vm.busy.value)
    }

    @Test
    fun perfilPropioRequiereSesionDeJugador() = runTest {
        val vm = crearViewModel()
        var errores: FormErrors? = null

        vm.updateOwnProfile(
            edicion,
            onError = { errores = it },
            onSuccess = { fail("No debe actualizar") }
        )

        assertEquals(
            "Debes iniciar sesión como jugador.",
            errores?.general
        )

        coVerify(exactly = 0) {
            repository.edit(any(), any())
        }
    }

    @Test
    fun perfilPropioUsaIdAutenticado() = runTest {
        coJustRun {
            repository.edit(7L, edicion)
        }

        val vm = crearViewModel()
        iniciarJugador(vm)

        var guardado = false

        vm.updateOwnProfile(
            edicion,
            onError = { fail("Error inesperado") },
            onSuccess = { guardado = true }
        )

        advanceUntilIdle()

        assertTrue(guardado)

        coVerify(exactly = 1) {
            repository.edit(7L, edicion)
        }
    }

    @Test
    fun cambiarClaveSinSesionEsRechazado() = runTest {
        val vm = crearViewModel()
        var errores: PasswordChangeErrors? = null

        vm.changeOwnPassword(
            nuevaClave,
            onError = { errores = it },
            onSuccess = { fail("No debe cambiar") }
        )

        assertEquals(
            "Sesión no disponible.",
            errores?.general
        )

        coVerify(exactly = 0) {
            repository.changePassword(
                any(), any(), any()
            )
        }
    }

    @Test
    fun claveInvalidaNoConsultaRepositorio() = runTest {
        val vm = crearViewModel()
        iniciarJugador(vm)

        var errores: PasswordChangeErrors? = null

        vm.changeOwnPassword(
            PasswordChangeInput(
                "clave123", "abc", "abc"
            ),
            onError = { errores = it },
            onSuccess = { fail("No debe guardar") }
        )

        assertNotNull(errores?.newPassword)

        coVerify(exactly = 0) {
            repository.changePassword(
                any(), any(), any()
            )
        }
    }

    @Test
    fun contrasenaActualIncorrectaMuestraError() = runTest {
        coEvery {
            repository.changePassword(
                7L, "clave123", "nueva789"
            )
        } throws IncorrectCurrentPasswordException()

        val vm = crearViewModel()
        iniciarJugador(vm)

        var errores: PasswordChangeErrors? = null

        vm.changeOwnPassword(
            nuevaClave,
            onError = { errores = it },
            onSuccess = { fail("No debe guardar") }
        )

        advanceUntilIdle()

        assertEquals(
            "La contraseña actual es incorrecta.",
            errores?.current
        )
        assertFalse(vm.busy.value)
    }

    @Test
    fun cambioDeClaveValidoSeCompleta() = runTest {
        coJustRun {
            repository.changePassword(
                7L, "clave123", "nueva789"
            )
        }

        val vm = crearViewModel()
        iniciarJugador(vm)

        var completado = false

        vm.changeOwnPassword(
            nuevaClave,
            onError = { fail("Error inesperado") },
            onSuccess = { completado = true }
        )

        advanceUntilIdle()

        assertTrue(completado)
        assertFalse(vm.busy.value)

        coVerify(exactly = 1) {
            repository.changePassword(
                7L, "clave123", "nueva789"
            )
        }
    }

    @Test
    fun errorGeneralAlCambiarClaveSeInforma() = runTest {
        coEvery {
            repository.changePassword(
                7L, "clave123", "nueva789"
            )
        } throws IOException("Sin conexión")

        val vm = crearViewModel()
        iniciarJugador(vm)

        var errores: PasswordChangeErrors? = null

        vm.changeOwnPassword(
            nuevaClave,
            onError = { errores = it },
            onSuccess = { fail("No debe guardar") }
        )

        advanceUntilIdle()

        assertEquals(
            "No se pudo cambiar la contraseña.",
            errores?.general
        )
        assertFalse(vm.busy.value)
    }

    @Test
    fun errorAlEliminarJugadorSeInforma() = runTest {
        coEvery {
            repository.delete(7L)
        } throws IOException("Error")

        val vm = crearViewModel()
        var mensaje: String? = null

        vm.deletePlayer(
            7L,
            onSuccess = { fail("No debe eliminar") },
            onError = { mensaje = it }
        )

        advanceUntilIdle()

        assertEquals(
            "No fue posible eliminar el perfil.",
            mensaje
        )
        assertFalse(vm.busy.value)
    }
}
