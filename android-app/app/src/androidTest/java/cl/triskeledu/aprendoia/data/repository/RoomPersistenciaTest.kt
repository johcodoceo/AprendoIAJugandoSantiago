
package cl.triskeledu.aprendoia.data.repository

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cl.triskeledu.aprendoia.data.local.AppDatabase
import cl.triskeledu.aprendoia.domain.NotificationDestination
import cl.triskeledu.aprendoia.domain.PlayerDraft
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomPersistenciaTest {

    private lateinit var db: AppDatabase
    private var jugadorId = 0L

    @Before
    fun preparar() = runBlocking {
        val contexto = InstrumentationRegistry
            .getInstrumentation().targetContext

        db = Room.inMemoryDatabaseBuilder(
            contexto,
            AppDatabase::class.java
        ).build()

        // Catálogo académico de Santiago
        MapPointRepository(db.mapPointDao()).seedDefaults()

        val qr = QrRepository(db)
        qr.seedDemoContents()

        // Publicar la primera cápsula
        assertEquals(
            1,
            db.qrDao().setPublished(1L, true)
        )

        // Crear jugador exclusivo de esta prueba
        PlayerRepository(db.playerDao()).add(
            PlayerDraft(
                name = "Estudiante Prueba",
                alias = "junit_santiago",
                password = "clave123",
                avatarId = 0,
                email = "junit@correo.cl",
                phone = "+56912345678"
            )
        )

        jugadorId = requireNotNull(
            db.playerDao().findByAlias("junit_santiago")
        ).id
    }

    @After
    fun finalizar() {
        if (::db.isInitialized) db.close()
    }

    private suspend fun crearQrValido(): String {
        val contenido = requireNotNull(
            db.qrDao().getContent(1L)
        )

        return JSONObject().apply {
            put("type", "aprendo_ia_qr")
            put("version", 1)
            put("pointId", contenido.pointId)
            put("videoTitle", contenido.videoTitle)
            put("videoUrl", contenido.videoUrl)
            put("code", contenido.code)
        }.toString()
    }

    @Test
    fun primerQrEntregaDiezPuntos() = runBlocking {
        val repo = QrRepository(db)

        val resultado = repo.scan(
            jugadorId,
            crearQrValido(),
            1L
        )

        assertEquals(
            QrScanOutcome.Accepted(1L, 10),
            resultado
        )

        val registros = db.qrDao()
            .observeDiscoveries(jugadorId).first()

        assertEquals(1, registros.size)
    }

    @Test
    fun qrRepetidoNoEntregaPuntosExtra() = runBlocking {
        val repo = QrRepository(db)
        val contenido = crearQrValido()

        val primero = repo.scan(jugadorId, contenido, 1L)
        val segundo = repo.scan(jugadorId, contenido, 1L)

        assertEquals(
            QrScanOutcome.Accepted(1L, 10),
            primero
        )
        assertEquals(
            QrScanOutcome.Accepted(1L, 0),
            segundo
        )

        assertEquals(
            1,
            db.qrDao().observeDiscoveries(jugadorId)
                .first().size
        )
    }

    @Test
    fun qrInvalidoEsRechazado() = runBlocking {
        val repo = QrRepository(db)

        val resultado = repo.scan(
            jugadorId,
            "codigo-invalido",
            1L
        )

        assertTrue(resultado is QrScanOutcome.Rejected)
    }

    @Test
    fun videoRequiereQrYNoSeDuplica() = runBlocking {
        val videos = VideoRepository(db)

        // Intento antes de descubrir el QR
        val previo = videos.markWatched(jugadorId, 1L)

        assertTrue(previo is WatchOutcome.Rejected)

        // Descubrir el QR
        QrRepository(db).scan(
            jugadorId,
            crearQrValido(),
            1L
        )

        // Primera visualización
        val primero = videos.markWatched(jugadorId, 1L)

        assertEquals(WatchOutcome.Registered, primero)

        // Segunda visualización
        val segundo = videos.markWatched(jugadorId, 1L)

        assertEquals(
            WatchOutcome.AlreadyRegistered,
            segundo
        )

        val registros = videos
            .watchesForPlayer(jugadorId).first()

        assertEquals(1, registros.size)
    }

    @Test
    fun selfieValidaEntregaCienPuntosUnaVez() = runBlocking {
        val selfies = SelfieRepository(db)

        // Sin descubrir el QR, no corresponde bonificación
        val previo = selfies.awardValidated(
            jugadorId, 1L, "content://foto-previa"
        )

        assertTrue(previo is SelfieOutcome.Rejected)

        // Descubrir el lugar
        QrRepository(db).scan(
            jugadorId,
            crearQrValido(),
            1L
        )

        // Primera selfie válida
        val primero = selfies.awardValidated(
            jugadorId, 1L, "content://foto-valida"
        )

        assertEquals(
            SelfieOutcome.Awarded(100),
            primero
        )

        // Intento de duplicar recompensa
        val segundo = selfies.awardValidated(
            jugadorId, 1L, "content://foto-repetida"
        )

        assertTrue(segundo is SelfieOutcome.Rejected)

        val registros = selfies
            .rewardsForPlayer(jugadorId).first()

        assertEquals(1, registros.size)
    }

    private class FakeRemote(var fail: Boolean = false, var confirmed: Boolean = true) : SelfieRemoteGateway {
        var calls = 0
        override suspend fun upload(playerId: Long, pointId: Long, uri: String): cl.triskeledu.aprendoia.data.remote.EvidenciaRemota {
            calls++
            if (fail) throw java.io.IOException("Red caída")
            return cl.triskeledu.aprendoia.data.remote.EvidenciaRemota("remote-1", pointId, "image/jpeg", "2026-01-01", confirmed, false)
        }
        override suspend fun sync(playerId: Long): RemoteProgressRepository.SyncResult = error("No usado")
        override suspend fun photo(playerId: Long, id: String): ByteArray = error("No usado")
        override suspend fun delete(playerId: Long, id: String) { error("No usado") }
    }

    @Test fun selfieRemotaNoPremiaSinConfirmacionYReintentaUnaVez() = runBlocking {
        QrRepository(db).scan(jugadorId, crearQrValido(), 1L)
        val gateway = FakeRemote(fail = true)
        val repo = SelfieRepository(db, gateway)
        assertTrue(repo.awardValidated(jugadorId, 1L, "content://photo") is SelfieOutcome.Rejected)
        assertEquals(10, db.playerDao().findById(jugadorId)!!.score)
        assertTrue(repo.rewardsForPlayer(jugadorId).first().isEmpty())
        gateway.fail = false
        gateway.confirmed = false
        assertTrue(repo.awardValidated(jugadorId, 1L, "content://photo") is SelfieOutcome.Rejected)
        assertEquals(10, db.playerDao().findById(jugadorId)!!.score)
        gateway.confirmed = true
        assertEquals(SelfieOutcome.Awarded(100), repo.awardValidated(jugadorId, 1L, "content://photo"))
        assertEquals(110, db.playerDao().findById(jugadorId)!!.score)
        assertEquals("remote-1", repo.rewardsForPlayer(jugadorId).first().single().remoteId)
        assertTrue(repo.awardValidated(jugadorId, 1L, "content://photo") is SelfieOutcome.Rejected)
        assertEquals(3, gateway.calls)
        assertEquals(110, db.playerDao().findById(jugadorId)!!.score)
    }

    @Test fun selfieEp4SeVinculaSinSumarPuntosOtraVez() = runBlocking {
        QrRepository(db).scan(jugadorId, crearQrValido(), 1L)
        assertEquals(SelfieOutcome.Awarded(100), SelfieRepository(db).awardValidated(jugadorId, 1L, "content://old"))
        val repo = SelfieRepository(db, FakeRemote())
        assertEquals(SelfieOutcome.Awarded(0), repo.awardValidated(jugadorId, 1L, "content://old"))
        assertEquals(110, db.playerDao().findById(jugadorId)!!.score)
        assertEquals("remote-1", repo.rewardsForPlayer(jugadorId).first().single().remoteId)
    }

    @Test
    fun notificacionesPertenecenAlJugador() = runBlocking {
        val repo = NotificationsRepository(db)
        val owner = "player:$jugadorId"

        // Bienvenida única
        val bienvenida = repo.welcome(owner)
        assertNotNull(bienvenida)
        assertNull(repo.welcome(owner))

        // Crear aviso de QR
        val id = repo.create(
            owner = owner,
            title = "QR descubierto",
            message = "Ganaste 10 puntos",
            type = "QR",
            destination = NotificationDestination.DETAIL,
            pointId = 1L
        )

        assertNotNull(repo.get(id, owner))

        // Otra cuenta no debe acceder al aviso
        assertNull(repo.get(id, "admin"))

        // Marcar como leído
        repo.markRead(id, owner)

        assertTrue(repo.get(id, owner)?.isRead == true)

        // Limpiar notificaciones leídas
        repo.markAllRead(owner)
        repo.clearRead(owner)

        assertTrue(repo.observe(owner).first().isEmpty())
    }
}
