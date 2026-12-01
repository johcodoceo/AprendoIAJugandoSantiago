
package cl.triskeledu.aprendoia.ui.viewmodel

import cl.triskeledu.aprendoia.data.local.QrContentEntity
import cl.triskeledu.aprendoia.data.repository.QrRepository
import cl.triskeledu.aprendoia.data.repository.QrScanOutcome
import cl.triskeledu.aprendoia.data.repository.VideoRepository
import cl.triskeledu.aprendoia.data.repository.WatchOutcome
import io.mockk.*
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QrViewModelCoberturaTest {

    @get:Rule val dispatcherRule = MainDispatcherRule()

    private val repository = mockk<QrRepository>()

    private fun crearViewModel(): QrViewModel {
        every { repository.contents } returns
                flowOf(emptyList<QrContentEntity>())
        return QrViewModel(repository)
    }

    @Test
    fun escaneoExitosoEntregaDiezPuntos() = runTest {
        val esperado = QrScanOutcome.Accepted(1L, 10)
        coEvery {
            repository.scan(7L, "contenido", 1L)
        } returns esperado

        val vm = crearViewModel()
        var resultado: QrScanOutcome? = null

        vm.scan(7L, "contenido", 1L) {
            resultado = it
        }
        advanceUntilIdle()

        assertEquals(esperado, resultado)
        assertFalse(vm.processing.value)

        coVerify(exactly = 1) {
            repository.scan(7L, "contenido", 1L)
        }
    }

    @Test
    fun errorDelRepositorioNoCierraAplicacion() = runTest {
        coEvery {
            repository.scan(any(), any(), any())
        } throws IllegalStateException("Fallo de lectura")

        val vm = crearViewModel()
        var resultado: QrScanOutcome? = null

        vm.scan(7L, "contenido", 1L) {
            resultado = it
        }
        advanceUntilIdle()

        assertTrue(resultado is QrScanOutcome.Rejected)
        assertFalse(vm.processing.value)
    }

    @Test
    fun noPermiteDosEscaneosSimultaneos() = runTest {
        val pendiente = CompletableDeferred<QrScanOutcome>()

        coEvery {
            repository.scan(any(), any(), any())
        } coAnswers { pendiente.await() }

        val vm = crearViewModel()

        vm.scan(7L, "contenido", 1L) {}
        runCurrent()

        assertTrue(vm.processing.value)

        vm.scan(7L, "contenido", 1L) {}

        coVerify(exactly = 1) {
            repository.scan(any(), any(), any())
        }

        pendiente.complete(QrScanOutcome.Accepted(1L, 10))
        advanceUntilIdle()

        assertFalse(vm.processing.value)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class VideoViewModelCoberturaTest {

    @get:Rule val dispatcherRule = MainDispatcherRule()

    private val repository = mockk<VideoRepository>()

    @Test
    fun registraVideoCompletado() = runTest {
        coEvery {
            repository.markWatched(7L, 1L)
        } returns WatchOutcome.Registered

        val vm = VideoViewModel(repository)
        var resultado: WatchOutcome? = null

        vm.markWatched(7L, 1L) {
            resultado = it
        }
        advanceUntilIdle()

        assertEquals(WatchOutcome.Registered, resultado)
        assertFalse(vm.saving.value)

        coVerify(exactly = 1) {
            repository.markWatched(7L, 1L)
        }
    }

    @Test
    fun devuelveErrorCuandoFallaElRegistro() = runTest {
        coEvery {
            repository.markWatched(any(), any())
        } throws IllegalStateException("Error Room")

        val vm = VideoViewModel(repository)
        var resultado: WatchOutcome? = null

        vm.markWatched(7L, 1L) {
            resultado = it
        }
        advanceUntilIdle()

        assertTrue(resultado is WatchOutcome.Rejected)
        assertFalse(vm.saving.value)
    }

    @Test
    fun impideGuardarDosVecesSimultaneamente() = runTest {
        val pendiente = CompletableDeferred<WatchOutcome>()

        coEvery {
            repository.markWatched(any(), any())
        } coAnswers { pendiente.await() }

        val vm = VideoViewModel(repository)

        vm.markWatched(7L, 1L) {}
        runCurrent()

        assertTrue(vm.saving.value)

        vm.markWatched(7L, 1L) {}

        coVerify(exactly = 1) {
            repository.markWatched(7L, 1L)
        }

        pendiente.complete(WatchOutcome.Registered)
        advanceUntilIdle()

        assertFalse(vm.saving.value)
    }
}
