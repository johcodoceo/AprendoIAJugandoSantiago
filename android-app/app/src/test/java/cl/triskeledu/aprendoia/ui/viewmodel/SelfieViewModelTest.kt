
package cl.triskeledu.aprendoia.ui.viewmodel

import android.net.Uri
import cl.triskeledu.aprendoia.data.local.SelfieRewardEntity
import cl.triskeledu.aprendoia.data.repository.SelfieOutcome
import cl.triskeledu.aprendoia.data.repository.SelfieRepository
import cl.triskeledu.aprendoia.platform.PhotoCheck
import cl.triskeledu.aprendoia.platform.SelfiePhotoStore
import cl.triskeledu.aprendoia.platform.SelfiePhotoValidator
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SelfieViewModelTest {

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    private val repository = mockk<SelfieRepository>()
    private val store = mockk<SelfiePhotoStore>(relaxed = true)
    private val validator = mockk<SelfiePhotoValidator>()

    private val original = mockk<Uri>(relaxed = true)
    private val publicada = mockk<Uri>(relaxed = true)

    private fun viewModel() =
        SelfieViewModel(repository, store, validator)

    @Test
    fun fotoInvalidaNoEntregaPuntos() = runTest {
        coEvery {
            validator.verify(original, 7L)
        } returns PhotoCheck.Invalid("Foto no válida")

        val vm = viewModel()
        var resultado: SelfieOutcome? = null

        vm.checkAndSave(1L, 7L, original) {
            resultado = it
        }

        advanceUntilIdle()

        assertTrue(resultado is SelfieOutcome.Rejected)
        assertEquals(
            "Foto no válida",
            (resultado as SelfieOutcome.Rejected).message
        )
        assertFalse(vm.checking.value)

        coVerify(exactly = 0) {
            store.publish(any())
        }
        coVerify(exactly = 0) {
            repository.awardValidated(any(), any(), any())
        }
        coVerify(exactly = 1) {
            store.discardTemporary(original)
        }
    }

    @Test
    fun fotoVerificadaEntregaBonificacion() = runTest {
        every {
            publicada.toString()
        } returns "content://galeria/foto1"

        coEvery {
            validator.verify(original, 7L)
        } returns PhotoCheck.Verified

        coEvery {
            store.publish(original)
        } returns publicada

        coEvery {
            repository.awardValidated(
                1L, 7L, "content://galeria/foto1"
            )
        } returns SelfieOutcome.Awarded(100)

        val vm = viewModel()
        var resultado: SelfieOutcome? = null

        vm.checkAndSave(1L, 7L, original) {
            resultado = it
        }

        advanceUntilIdle()

        assertTrue(resultado is SelfieOutcome.Awarded)
        assertEquals(
            100,
            (resultado as SelfieOutcome.Awarded).earned
        )
        assertFalse(vm.checking.value)

        coVerify(exactly = 1) {
            repository.awardValidated(
                1L, 7L, "content://galeria/foto1"
            )
        }
        coVerify(exactly = 1) {
            store.discardTemporary(original)
        }
        coVerify(exactly = 0) {
            store.discardPublished(any())
        }
    }

    @Test
    fun bonificacionRechazadaRevierteFotoPublicada() = runTest {
        every {
            publicada.toString()
        } returns "content://galeria/foto2"

        coEvery {
            validator.verify(original, 7L)
        } returns PhotoCheck.Verified

        coEvery {
            store.publish(original)
        } returns publicada

        coEvery {
            repository.awardValidated(
                1L, 7L, "content://galeria/foto2"
            )
        } returns SelfieOutcome.Rejected(
            "Ya recibiste los puntos"
        )

        val vm = viewModel()
        var resultado: SelfieOutcome? = null

        vm.checkAndSave(1L, 7L, original) {
            resultado = it
        }

        advanceUntilIdle()

        assertTrue(resultado is SelfieOutcome.Rejected)

        coVerify(exactly = 1) {
            store.discardPublished(publicada)
        }
        coVerify(exactly = 1) {
            store.discardTemporary(original)
        }

        assertFalse(vm.checking.value)
    }

    @Test
    fun impideProcesarDosFotosSimultaneamente() = runTest {
        val segundaFoto = mockk<Uri>(relaxed = true)
        val pendiente = CompletableDeferred<Unit>()

        every {
            publicada.toString()
        } returns "content://galeria/foto3"

        coEvery {
            validator.verify(original, 7L)
        } returns PhotoCheck.Verified

        coEvery {
            store.publish(original)
        } returns publicada

        coEvery {
            repository.awardValidated(
                1L, 7L, "content://galeria/foto3"
            )
        } coAnswers {
            pendiente.await()
            SelfieOutcome.Awarded(100)
        }

        val vm = viewModel()

        vm.checkAndSave(1L, 7L, original) {}

        runCurrent()
        assertTrue(vm.checking.value)

        var segundoResultado: SelfieOutcome? = null

        vm.checkAndSave(1L, 7L, segundaFoto) {
            segundoResultado = it
        }

        assertTrue(
            segundoResultado is SelfieOutcome.Rejected
        )

        coVerify(exactly = 1) {
            store.discardTemporary(segundaFoto)
        }

        pendiente.complete(Unit)
        advanceUntilIdle()

        assertFalse(vm.checking.value)

        coVerify(exactly = 1) {
            repository.awardValidated(
                1L, 7L, "content://galeria/foto3"
            )
        }
    }

    @Test
    fun cambiarJugadorNoMezclaRecompensas() = runTest {
        val recompensa = SelfieRewardEntity(
            playerId = 1L,
            pointId = 7L,
            photoUri = "content://galeria/foto1",
            awardedAtMillis = 1000L
        )

        every {
            repository.rewardsForPlayer(1L)
        } returns MutableStateFlow(listOf(recompensa))

        every {
            repository.rewardsForPlayer(2L)
        } returns MutableStateFlow(emptyList())

        val vm = viewModel()

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            vm.rewards.collect()
        }

        vm.setPlayer(1L)
        advanceUntilIdle()

        assertEquals(1, vm.rewards.value.size)
        assertEquals(
            7L,
            vm.rewards.value.first().pointId
        )

        vm.setPlayer(2L)
        advanceUntilIdle()

        assertTrue(vm.rewards.value.isEmpty())

        vm.setPlayer(null)
        advanceUntilIdle()

        assertTrue(vm.rewards.value.isEmpty())

        verify(exactly = 1) {
            repository.rewardsForPlayer(1L)
        }
        verify(exactly = 1) {
            repository.rewardsForPlayer(2L)
        }
    }

    @Test fun sincronizacionMuestraProgresoYEventosPendientes() = runTest {
        val vm = viewModel()
        vm.setPlayer(1L)
        val evidence = cl.triskeledu.aprendoia.data.remote.EvidenciaRemota("e1",7,"image/jpeg","2026-01-01",true,false)
        coEvery { repository.syncProgress(1L) } returns cl.triskeledu.aprendoia.data.repository.RemoteProgressRepository.SyncResult(
            cl.triskeledu.aprendoia.data.remote.ProgresoRemoto(110,1,1,1,emptyList()),listOf(evidence),2)
        vm.syncProgress(1L)
        vm.syncProgress(1L)
        advanceUntilIdle()
        assertFalse(vm.syncing.value)
        assertTrue(vm.remoteStatus.value!!.contains("110 puntos"))
        assertTrue(vm.remoteStatus.value!!.contains("2 eventos"))
        assertEquals(listOf(evidence),vm.remoteEvidence.value)
        coVerify(exactly=1) { repository.syncProgress(1L) }
        vm.setPlayer(2L)
        assertNull(vm.remoteStatus.value)
        assertTrue(vm.remoteEvidence.value.isEmpty())
    }

    @Test fun errorDeRedMantieneDatosLocales() = runTest {
        val vm = viewModel()
        vm.setPlayer(1L)
        coEvery { repository.syncProgress(1L) } throws java.io.IOException("sin red")
        vm.syncProgress(1L)
        advanceUntilIdle()
        assertFalse(vm.syncing.value)
        assertTrue(vm.remoteStatus.value!!.contains("Room"))
    }

    @Test fun fotoRemotaNoDisponibleYEliminacionFallida() = runTest {
        val vm = viewModel()
        vm.setPlayer(1L)
        coEvery { repository.remotePhoto(1L,"e1") } throws java.io.IOException("sin red")
        coEvery { repository.deleteRemote(1L,"e1") } throws java.io.IOException("sin red")
        coEvery { repository.syncProgress(1L) } throws java.io.IOException("sin red")
        var result: SelfieOutcome? = null
        var deleted: Boolean? = null
        vm.recoverRemotePhoto(1L,7L,"e1") { result = it }
        vm.deleteRemotePhoto(1L,"e1") { deleted = it }
        advanceUntilIdle()
        assertTrue(result is SelfieOutcome.Rejected)
        assertEquals(false,deleted)
    }
}
