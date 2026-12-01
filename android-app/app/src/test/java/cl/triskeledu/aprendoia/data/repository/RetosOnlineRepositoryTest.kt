package cl.triskeledu.aprendoia.data.repository

import cl.triskeledu.aprendoia.data.remote.ClimaActual
import cl.triskeledu.aprendoia.data.remote.ClimaApi
import cl.triskeledu.aprendoia.data.remote.ClimaResponse
import cl.triskeledu.aprendoia.data.remote.RetoRemoto
import cl.triskeledu.aprendoia.data.remote.RetoRequest
import cl.triskeledu.aprendoia.data.remote.RetosApi
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class RetosOnlineRepositoryTest {
    private val api = mockk<RetosApi>()
    private val repo = RetosOnlineRepositoryImpl(api)
    private val request = RetoRequest("IA", "Descripción", "Plaza", false)
    private val item = RetoRemoto(4L, "IA", "Descripción", "Plaza", false)

    @Test fun listarDesdeApi() = runTest {
        coEvery { api.listar() } returns listOf(item)
        assertEquals(listOf(item), repo.listar())
        coVerify(exactly = 1) { api.listar() }
    }
    @Test fun crearEnviaContenido() = runTest {
        coEvery { api.crear(request) } returns item
        assertEquals(item, repo.crear(request))
        coVerify { api.crear(request) }
    }
    @Test fun actualizaPorIdentificador() = runTest {
        coEvery { api.actualizar(4L, request) } returns item
        assertEquals(item, repo.actualizar(4L, request))
        coVerify { api.actualizar(4L, request) }
    }
    @Test fun eliminaPorIdentificador() = runTest {
        coJustRun { api.eliminar(4L) }
        repo.eliminar(4L)
        coVerify(exactly = 1) { api.eliminar(4L) }
    }
    @Test fun propagaErroresDeRed() = runTest {
        coEvery { api.listar() } throws IOException("Sin servicio")
        try { repo.listar(); fail("Debió propagarse") } catch (e: IOException) { assertEquals("Sin servicio", e.message) }
    }
    @Test fun climaDevuelveTemperatura() = runTest {
        val climaApi = mockk<ClimaApi>()
        coEvery { climaApi.obtenerClima(any(), any(), any(), any()) } returns ClimaResponse(ClimaActual(19.8, 0))
        assertEquals(19.8, ClimaRepositoryImpl(climaApi).temperaturaActual(), 0.001)
    }
}
