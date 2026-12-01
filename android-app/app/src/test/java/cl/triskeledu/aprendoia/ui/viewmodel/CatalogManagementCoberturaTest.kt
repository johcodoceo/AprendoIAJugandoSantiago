
package cl.triskeledu.aprendoia.ui.viewmodel

import cl.triskeledu.aprendoia.data.repository.CatalogManagementRepository
import cl.triskeledu.aprendoia.domain.PlaceDraft
import cl.triskeledu.aprendoia.domain.CapsuleDraft
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogManagementCoberturaTest {

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    private val repository = mockk<CatalogManagementRepository>()

    private fun viewModel() =
        CatalogManagementViewModel(repository)

    @Test
    fun creadorContenidoNoPuedeEliminarLugares() = runTest {
        val vm = viewModel()

        vm.deletePlace(
            ActiveSession.ContentCreator,
            1000L
        )

        advanceUntilIdle()

        coVerify(exactly = 0) {
            repository.deletePlace(any())
        }
    }

    @Test
    fun administradorPuedeEliminarLugar() = runTest {
        coJustRun { repository.deletePlace(1000L) }

        val vm = viewModel()
        vm.deletePlace(ActiveSession.Administrator, 1000L)
        advanceUntilIdle()

        assertEquals("Lugar eliminado.", vm.message.value)

        coVerify(exactly = 1) {
            repository.deletePlace(1000L)
        }
    }

    @Test
    fun errorDelRepositorioSeMuestraEnPantalla() = runTest {
        coEvery {
            repository.deletePlace(1000L)
        } throws IllegalStateException("Lugar con historial")

        val vm = viewModel()
        vm.deletePlace(ActiveSession.Administrator, 1000L)
        advanceUntilIdle()

        assertEquals("Lugar con historial", vm.message.value)

        vm.clearMessage()
        assertNull(vm.message.value)
    }

    @Test
    fun formularioInvalidoNoSeGuarda() = runTest {
        val vm = viewModel()
        var errores: Map<String, String>? = null

        val draft = PlaceDraft(
            "A",
            "Corto",
            "99",
            "180",
            false
        )

        vm.savePlace(
            ActiveSession.Administrator,
            null,
            draft,
            { errores = it },
            { fail("No debe guardar datos inválidos") }
        )

        advanceUntilIdle()

        assertNotNull(errores)
        assertTrue(errores!!.isNotEmpty())
        assertFalse(vm.busy.value)

        coVerify(exactly = 0) {
            repository.savePlace(null, any())
        }
    }

    @Test
    fun creadorContenidoPuedeGuardarCapsula() = runTest {
        coJustRun { repository.saveCapsule(any()) }

        val draft = CapsuleDraft(
            1000L,
            "Introducción a redes neuronales",
            "https://www.youtube.com/watch?v=aircAruvnKk",
            "Inteligencia artificial",
            "Equipo educativo"
        )

        val vm = viewModel()
        var guardado = false

        vm.saveCapsule(
            ActiveSession.ContentCreator,
            draft,
            { fail("No debería fallar la validación") },
            { guardado = true }
        )

        advanceUntilIdle()

        assertTrue(guardado)
        assertFalse(vm.busy.value)

        coVerify(exactly = 1) {
            repository.saveCapsule(draft)
        }
    }
}
