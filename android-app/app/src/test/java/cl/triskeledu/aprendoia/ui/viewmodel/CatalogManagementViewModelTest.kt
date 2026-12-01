
package cl.triskeledu.aprendoia.ui.viewmodel

import cl.triskeledu.aprendoia.data.repository.CatalogManagementRepository
import cl.triskeledu.aprendoia.domain.CapsuleDraft
import cl.triskeledu.aprendoia.domain.PlaceDraft
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogManagementViewModelTest {

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    private val repository = mockk<CatalogManagementRepository>()

    private val lugar = PlaceDraft(
        title = "Plaza de Armas",
        description = "Lugar historico de Santiago de Chile",
        latitude = "-33.45",
        longitude = "-70.66",
        touristSpot = true
    )

    private val capsula = CapsuleDraft(
        pointId = 1000L,
        title = "Historia de Santiago",
        url = "https://youtu.be/dQw4w9WgXcQ",
        topic = "Historia",
        author = "Equipo Aprendo IA"
    )

    @Test
    fun usuarioSinPermisosNoPuedeGuardarLugar() = runTest {
        val vm = CatalogManagementViewModel(repository)

        vm.savePlace(
            ActiveSession.ContentCreator, null, lugar,
            onErrors = { fail("No corresponde validar") },
            onSaved = { fail("No debe guardar") }
        )

        assertEquals(
            "Solo Admin puede modificar lugares.",
            vm.message.value
        )

        coVerify(exactly = 0) {
            repository.savePlace(any(), any())
        }
    }

    @Test
    fun lugarInvalidoNoLlegaAlRepositorio() = runTest {
        val vm = CatalogManagementViewModel(repository)
        var errores = emptyMap<String, String>()

        vm.savePlace(
            ActiveSession.Administrator,
            null,
            lugar.copy(
                title = "A",
                latitude = "999"
            ),
            onErrors = { errores = it },
            onSaved = { fail("No debe guardar") }
        )

        assertTrue(errores.containsKey("title"))
        assertTrue(errores.containsKey("latitude"))

        coVerify(exactly = 0) {
            repository.savePlace(any(), any())
        }
    }

    @Test
    fun administradorPuedeGuardarLugarValido() = runTest {
        coEvery {
            repository.savePlace(null, lugar)
        } returns 1000L

        val vm = CatalogManagementViewModel(repository)
        var guardado = false

        vm.savePlace(
            ActiveSession.Administrator,
            null,
            lugar,
            onErrors = { fail("Lugar valido") },
            onSaved = { guardado = true }
        )

        advanceUntilIdle()

        assertTrue(guardado)
        assertFalse(vm.busy.value)
        assertEquals("Lugar guardado.", vm.message.value)

        coVerify(exactly = 1) {
            repository.savePlace(null, lugar)
        }
    }

    @Test
    fun errorRepositorioSeMuestraAlGuardarLugar() = runTest {
        coEvery {
            repository.savePlace(null, lugar)
        } throws IllegalStateException("Error de base de datos")

        val vm = CatalogManagementViewModel(repository)
        var guardado = false

        vm.savePlace(
            ActiveSession.Administrator,
            null,
            lugar,
            onErrors = {},
            onSaved = { guardado = true }
        )

        advanceUntilIdle()

        assertFalse(guardado)
        assertFalse(vm.busy.value)
        assertEquals(
            "Error de base de datos",
            vm.message.value
        )
    }

    @Test
    fun soloAdministradorPuedeEliminarLugar() = runTest {
        coJustRun {
            repository.deletePlace(1000L)
        }

        val vm = CatalogManagementViewModel(repository)

        vm.deletePlace(
            ActiveSession.ContentCreator, 1000L
        )

        coVerify(exactly = 0) {
            repository.deletePlace(any())
        }

        vm.deletePlace(
            ActiveSession.Administrator, 1000L
        )

        advanceUntilIdle()

        assertEquals("Lugar eliminado.", vm.message.value)

        coVerify(exactly = 1) {
            repository.deletePlace(1000L)
        }
    }

    @Test
    fun creadorDeContenidoPuedeGuardarCapsula() = runTest {
        coJustRun {
            repository.saveCapsule(capsula)
        }

        val vm = CatalogManagementViewModel(repository)
        var guardado = false

        vm.saveCapsule(
            ActiveSession.ContentCreator,
            capsula,
            onErrors = { fail("Capsula valida") },
            onSaved = { guardado = true }
        )

        advanceUntilIdle()

        assertTrue(guardado)
        assertFalse(vm.busy.value)
        assertEquals(
            "Borrador guardado. Admin debe publicarlo.",
            vm.message.value
        )

        coVerify(exactly = 1) {
            repository.saveCapsule(capsula)
        }
    }

    @Test
    fun capsulaInvalidaNoSeGuarda() = runTest {
        val vm = CatalogManagementViewModel(repository)
        var errores = emptyMap<String, String>()

        vm.saveCapsule(
            ActiveSession.Administrator,
            capsula.copy(
                pointId = 0,
                title = "A",
                url = "http://sitio-inseguro.com"
            ),
            onErrors = { errores = it },
            onSaved = { fail("No debe guardar") }
        )

        assertTrue(errores.containsKey("pointId"))
        assertTrue(errores.containsKey("title"))
        assertTrue(errores.containsKey("url"))

        coVerify(exactly = 0) {
            repository.saveCapsule(any())
        }
    }

    @Test
    fun soloAdministradorPuedePublicar() = runTest {
        coJustRun {
            repository.publish(1000L, true)
        }

        val vm = CatalogManagementViewModel(repository)

        vm.publish(
            ActiveSession.ContentCreator, 1000L, true
        )

        coVerify(exactly = 0) {
            repository.publish(any(), any())
        }

        vm.publish(
            ActiveSession.Administrator, 1000L, true
        )

        advanceUntilIdle()

        assertEquals(
            "Cápsula publicada: su QR está disponible.",
            vm.message.value
        )

        coVerify(exactly = 1) {
            repository.publish(1000L, true)
        }
    }

    @Test
    fun administradorPuedeRetirarPublicacion() = runTest {
        coJustRun {
            repository.publish(1000L, false)
        }

        val vm = CatalogManagementViewModel(repository)

        vm.publish(
            ActiveSession.Administrator, 1000L, false
        )

        advanceUntilIdle()

        assertEquals(
            "Cápsula retirada: su QR ya no desbloquea contenido.",
            vm.message.value
        )

        coVerify(exactly = 1) {
            repository.publish(1000L, false)
        }
    }

    @Test
    fun soloAdministradorPuedeEliminarCapsula() = runTest {
        coJustRun {
            repository.deleteCapsule(1000L)
        }

        val vm = CatalogManagementViewModel(repository)

        vm.deleteCapsule(
            ActiveSession.ContentCreator, 1000L
        )

        coVerify(exactly = 0) {
            repository.deleteCapsule(any())
        }

        vm.deleteCapsule(
            ActiveSession.Administrator, 1000L
        )

        advanceUntilIdle()

        assertEquals(
            "Cápsula eliminada.",
            vm.message.value
        )

        coVerify(exactly = 1) {
            repository.deleteCapsule(1000L)
        }
    }

    @Test
    fun impideOperacionDuplicadaMientrasEstaOcupado() = runTest {
        val pendiente = CompletableDeferred<Unit>()

        coEvery {
            repository.deletePlace(1000L)
        } coAnswers {
            pendiente.await()
        }

        val vm = CatalogManagementViewModel(repository)

        vm.deletePlace(
            ActiveSession.Administrator, 1000L
        )

        runCurrent()
        assertTrue(vm.busy.value)

        vm.deletePlace(
            ActiveSession.Administrator, 1000L
        )

        pendiente.complete(Unit)
        advanceUntilIdle()

        assertFalse(vm.busy.value)

        coVerify(exactly = 1) {
            repository.deletePlace(1000L)
        }
    }

    @Test
    fun limpiarMensajeEliminaAvisoAnterior() = runTest {
        val vm = CatalogManagementViewModel(repository)

        vm.savePlace(
            ActiveSession.ContentCreator,
            null,
            lugar,
            onErrors = {},
            onSaved = {}
        )

        assertNotNull(vm.message.value)

        vm.clearMessage()

        assertNull(vm.message.value)
    }
}
