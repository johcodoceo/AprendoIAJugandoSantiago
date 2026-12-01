
package cl.triskeledu.aprendoia.ui.viewmodel

import cl.triskeledu.aprendoia.data.repository.LearningRepository
import cl.triskeledu.aprendoia.domain.CollectionEntry
import cl.triskeledu.aprendoia.domain.LearningJourney
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LearningViewModelTest {

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    private val repository = mockk<LearningRepository>()

    private fun observar(
        scope: TestScope,
        vm: LearningViewModel
    ) {
        scope.backgroundScope.launch(
            UnconfinedTestDispatcher(scope.testScheduler)
        ) {
            vm.state.collect()
        }
    }

    private fun recorrido(id: Long): LearningJourney {
        return LearningJourney(
            collection = listOf(
                CollectionEntry(
                    pointId = id,
                    placeName = "Lugar $id",
                    videoTitle = "Video educativo $id",
                    topic = "Inteligencia Artificial",
                    touristSpot = true,
                    discoveredAt = 100L,
                    watchedAt = null
                )
            )
        )
    }

    @Test
    fun estadoInicialSinJugador() = runTest {
        val vm = LearningViewModel(repository)

        observar(this, vm)
        advanceUntilIdle()

        assertNull(vm.state.value.playerId)
        assertFalse(vm.state.value.loading)
        assertTrue(vm.state.value.journey.collection.isEmpty())

        verify(exactly = 0) {
            repository.observe(any())
        }
    }

    @Test
    fun cargaHistorialDelJugadorSeleccionado() = runTest {
        val journey = recorrido(1L)

        every {
            repository.observe(1L)
        } returns MutableStateFlow(journey)

        val vm = LearningViewModel(repository)
        observar(this, vm)

        vm.setPlayer(1L)
        advanceUntilIdle()

        assertEquals(1L, vm.state.value.playerId)
        assertFalse(vm.state.value.loading)
        assertEquals(journey, vm.state.value.journey)

        verify(exactly = 1) {
            repository.observe(1L)
        }
    }

    @Test
    fun muestraCargaMientrasEsperaDatos() = runTest {
        val flujo = MutableSharedFlow<LearningJourney>()

        every {
            repository.observe(3L)
        } returns flujo

        val vm = LearningViewModel(repository)
        observar(this, vm)

        vm.setPlayer(3L)
        advanceUntilIdle()

        assertEquals(3L, vm.state.value.playerId)
        assertTrue(vm.state.value.loading)

        flujo.emit(recorrido(3L))
        advanceUntilIdle()

        assertFalse(vm.state.value.loading)
        assertEquals(
            3L,
            vm.state.value.journey.collection.first().pointId
        )
    }

    @Test
    fun cambiarJugadorNoMezclaHistoriales() = runTest {
        val primerRecorrido = recorrido(1L)
        val segundoRecorrido = recorrido(2L)

        val flujoPrimero = MutableStateFlow(primerRecorrido)
        val flujoSegundo = MutableStateFlow(segundoRecorrido)

        every {
            repository.observe(1L)
        } returns flujoPrimero

        every {
            repository.observe(2L)
        } returns flujoSegundo

        val vm = LearningViewModel(repository)
        observar(this, vm)

        vm.setPlayer(1L)
        advanceUntilIdle()

        assertEquals(primerRecorrido, vm.state.value.journey)

        vm.setPlayer(2L)
        advanceUntilIdle()

        assertEquals(2L, vm.state.value.playerId)
        assertEquals(segundoRecorrido, vm.state.value.journey)

        // Un cambio posterior del jugador anterior
        // no debe modificar el historial actual.
        flujoPrimero.value = recorrido(99L)
        advanceUntilIdle()

        assertEquals(2L, vm.state.value.playerId)
        assertEquals(segundoRecorrido, vm.state.value.journey)
    }

    @Test
    fun cerrarSesionLimpiaHistorial() = runTest {
        every {
            repository.observe(1L)
        } returns MutableStateFlow(recorrido(1L))

        val vm = LearningViewModel(repository)
        observar(this, vm)

        vm.setPlayer(1L)
        advanceUntilIdle()

        assertFalse(vm.state.value.journey.collection.isEmpty())

        vm.setPlayer(null)
        advanceUntilIdle()

        assertNull(vm.state.value.playerId)
        assertFalse(vm.state.value.loading)
        assertTrue(vm.state.value.journey.collection.isEmpty())
        assertTrue(vm.state.value.journey.history.isEmpty())
    }

    @Test
    fun seleccionarMismoJugadorNoDuplicaObservacion() = runTest {
        every {
            repository.observe(1L)
        } returns MutableStateFlow(recorrido(1L))

        val vm = LearningViewModel(repository)
        observar(this, vm)

        vm.setPlayer(1L)
        advanceUntilIdle()

        vm.setPlayer(1L)
        advanceUntilIdle()

        verify(exactly = 1) {
            repository.observe(1L)
        }
    }
}
