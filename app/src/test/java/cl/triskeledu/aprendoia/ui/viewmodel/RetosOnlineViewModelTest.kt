package cl.triskeledu.aprendoia.ui.viewmodel

import cl.triskeledu.aprendoia.data.remote.RetoRemoto
import cl.triskeledu.aprendoia.data.remote.RetoRequest
import cl.triskeledu.aprendoia.data.repository.ClimaRepository
import cl.triskeledu.aprendoia.data.repository.RetosOnlineRepository
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class RetosOnlineViewModelTest {
    @get:Rule val dispatcherRule = MainDispatcherRule()
    private val retos = mockk<RetosOnlineRepository>()
    private val clima = mockk<ClimaRepository>()
    private val item = RetoRemoto(1L, "IA", "Aprender", "Plaza", false)

    @Test fun cargarRetosExito() = runTest {
        coEvery { retos.listar() } returns listOf(item)
        val vm = RetosOnlineViewModel(retos, clima)
        vm.cargarRetos()
        advanceUntilIdle()
        assertFalse(vm.state.value.cargando)
        assertEquals(listOf(item), vm.state.value.retos)
        assertNull(vm.state.value.error)
        coVerify(exactly = 1) { retos.listar() }
    }
    @Test fun falloServidorMuestraError() = runTest {
        coEvery { retos.listar() } throws IOException("Sin conexión")
        val vm = RetosOnlineViewModel(retos, clima)
        vm.cargarRetos()
        advanceUntilIdle()
        assertFalse(vm.state.value.cargando)
        assertNotNull(vm.state.value.error)
    }
    @Test fun climaExternoIndependienteDeRetos() = runTest {
        coEvery { clima.temperaturaActual() } returns 22.5
        val vm = RetosOnlineViewModel(retos, clima)
        vm.cargarClima()
        advanceUntilIdle()
        assertEquals(22.5, vm.state.value.temperatura!!, 0.001)
        coVerify(exactly = 0) { retos.listar() }
    }
    @Test fun climaFallaSinBorrarRetos() = runTest {
        coEvery { retos.listar() } returns listOf(item)
        coEvery { clima.temperaturaActual() } throws IOException("Sin red")
        val vm = RetosOnlineViewModel(retos, clima)
        vm.cargarRetos(); vm.cargarClima()
        advanceUntilIdle()
        assertEquals(1, vm.state.value.retos.size)
        assertNotNull(vm.state.value.errorClima)
    }
    @Test fun validacionBloqueaCrearSinConsultarApi() = runTest {
        val vm = RetosOnlineViewModel(retos, clima)
        var validado = false
        vm.guardar(null, "", "", "", false, { validado = !it.valido }, { fail("No debe guardar") })
        advanceUntilIdle()
        assertTrue(validado)
        coVerify(exactly = 0) { retos.crear(any()) }
    }
    @Test fun crearGuardaYRecargaDelServidor() = runTest {
        coEvery { retos.crear(any()) } returns item
        coEvery { retos.listar() } returns listOf(item)
        val vm = RetosOnlineViewModel(retos, clima)
        var cerrada = false
        vm.guardar(null, " IA ", "Aprender", "Plaza", false, { fail("Validación inesperada") }, { cerrada = true })
        advanceUntilIdle()
        assertTrue(cerrada)
        assertEquals(listOf(item), vm.state.value.retos)
        coVerify { retos.crear(RetoRequest("IA", "Aprender", "Plaza", false)) }
    }
    @Test fun actualizarUsaIdCorrecto() = runTest {
        coEvery { retos.actualizar(1L, any()) } returns item.copy(completado = true)
        coEvery { retos.listar() } returns listOf(item.copy(completado = true))
        val vm = RetosOnlineViewModel(retos, clima)
        vm.guardar(1L, "IA", "Aprender", "Plaza", true, { fail("No debe fallar") }, {})
        advanceUntilIdle()
        assertTrue(vm.state.value.retos.single().completado)
        coVerify(exactly = 1) { retos.actualizar(1L, any()) }
    }
    @Test fun eliminarQuitaRetoEnServidor() = runTest {
        coJustRun { retos.eliminar(1L) }
        coEvery { retos.listar() } returns emptyList()
        val vm = RetosOnlineViewModel(retos, clima)
        vm.eliminar(1L)
        advanceUntilIdle()
        assertEquals(0, vm.state.value.retos.size)
        coVerify(exactly = 1) { retos.eliminar(1L) }
    }
    @Test fun errorGuardarSeMuestraSinCerrarFormulario() = runTest {
        coEvery { retos.crear(any()) } throws IOException("500")
        val vm = RetosOnlineViewModel(retos, clima)
        var ok = false
        vm.guardar(null, "IA", "Aprender", "Plaza", false, {}, { ok = true })
        advanceUntilIdle()
        assertFalse(ok)
        assertNotNull(vm.state.value.error)
        assertFalse(vm.state.value.guardando)
    }
    @Test fun errorEliminarSeMuestra() = runTest {
        coEvery { retos.eliminar(1L) } throws IOException("Error")
        val vm = RetosOnlineViewModel(retos, clima)
        vm.eliminar(1L)
        advanceUntilIdle()
        assertNotNull(vm.state.value.error)
        assertFalse(vm.state.value.guardando)
    }
}
