package cl.triskeledu.aprendoia.data.repository

import android.content.Context
import android.content.SharedPreferences
import cl.triskeledu.aprendoia.data.local.*
import cl.triskeledu.aprendoia.data.remote.*
import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class RemoteProgressRepositoryTest {
    private val db = mockk<AppDatabase>()
    private val qr = mockk<QrDao>()
    private val players = mockk<PlayerDao>()
    private val videos = mockk<VideoWatchDao>()
    private val context = mockk<Context>()
    private val prefs = mockk<SharedPreferences>()
    private val progress = mockk<ProgresoApi>()
    private val selfies = mockk<SelfiesApi>()
    private val token = "a".repeat(64)
    private val auth = "Bearer $token"
    private val summary = ProgresoRemoto(10, 1, 1, 0, emptyList())
    private val evidence = EvidenciaRemota("e1",1,"image/jpeg","2026-01-01",true,false)

    init {
        every { db.qrDao() } returns qr
        every { db.playerDao() } returns players
        every { db.videoWatchDao() } returns videos
        every { context.getSharedPreferences("remote_player_keys", Context.MODE_PRIVATE) } returns prefs
        every { prefs.getString("1_v1", null) } returns token
        coEvery { players.findById(1L) } returns mockk<PlayerEntity>()
        every { qr.observeDiscoveries(1L) } returns flowOf(listOf(QrDiscoveryEntity(1,1,0)))
        every { videos.observeForPlayer(1L) } returns flowOf(listOf(VideoWatchEntity(1,1,0)))
        coEvery { qr.getContent(1L) } returns QrContentEntity(1,"T","https://example.org","code")
        coEvery { progress.qr(auth, any()) } just Runs
        coEvery { progress.video(auth, any()) } just Runs
        coEvery { progress.progreso(auth) } returns summary
        coEvery { selfies.listar(auth) } returns listOf(evidence)
    }
    private fun repo() = RemoteProgressRepository(db,context,progress,selfies)
    private fun http(code: Int) = HttpException(Response.error<Unit>(code, "error".toResponseBody()))

    @Test fun syncReenviaQrVideoYConsulta() = runTest {
        val result = repo().sync(1)
        assertEquals(summary,result.progress)
        assertEquals(listOf(evidence),result.evidence)
        assertEquals(0,result.skipped)
        coVerifyOrder { progress.qr(auth,EventoSolicitud(1,"code")); progress.video(auth,EventoSolicitud(1,"code")); progress.progreso(auth); selfies.listar(auth) }
    }
    @Test fun omiteCatalogoDesconocidoYVideoSinQr() = runTest {
        coEvery { qr.getContent(1L) } returns null
        assertEquals(2,repo().sync(1).skipped)
        coVerify(exactly=0) { progress.qr(any(),any()); progress.video(any(),any()) }
    }
    @Test fun qrRechazadoImpideVideo() = runTest {
        coEvery { progress.qr(auth,any()) } throws http(422)
        assertEquals(2,repo().sync(1).skipped)
        coVerify(exactly=0) { progress.video(any(),any()) }
    }
    @Test fun videoEnConflictoSeCuentaComoPendiente() = runTest {
        coEvery { progress.video(auth,any()) } throws http(409)
        assertEquals(1,repo().sync(1).skipped)
    }
    @Test fun redCaidaNoSeConfundeConCatalogoPendiente() = runTest {
        coEvery { progress.qr(auth,any()) } throws http(503)
        try { repo().sync(1); fail("Debía fallar") } catch(e: HttpException) { assertEquals(503,e.code()) }
        coVerify(exactly=0) { progress.progreso(any()) }
    }
    @Test fun descargaYEliminacionAutorizadas() = runTest {
        val bytes = byteArrayOf(1,2,3)
        coEvery { selfies.foto(auth,"e1") } returns bytes.toResponseBody()
        coEvery { selfies.eliminar(auth,"e1") } just Runs
        val r = repo()
        assertArrayEquals(bytes,r.photo(1,"e1"))
        r.delete(1,"e1")
        coVerify { selfies.eliminar(auth,"e1") }
    }
    @Test fun descargaDemasiadoGrandeEsRechazada() = runTest {
        coEvery { selfies.foto(auth,"e1") } returns ByteArray(8*1024*1024+1).toResponseBody()
        try { repo().photo(1,"e1"); fail("Debía rechazar tamaño") } catch(_: IllegalArgumentException) { }
    }
    @Test fun jugadorAusenteNoConsultaServidor() = runTest {
        coEvery { players.findById(1L) } returns null
        try { repo().sync(1); fail("Debía rechazar jugador") } catch(_: IllegalStateException) { }
        coVerify(exactly=0) { progress.progreso(any()) }
    }
}
