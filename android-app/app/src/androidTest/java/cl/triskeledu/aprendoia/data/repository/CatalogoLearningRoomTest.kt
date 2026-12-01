
package cl.triskeledu.aprendoia.data.repository

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cl.triskeledu.aprendoia.data.local.AppDatabase
import cl.triskeledu.aprendoia.domain.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CatalogoLearningRoomTest {

    private lateinit var db: AppDatabase
    private lateinit var catalogo: CatalogManagementRepository
    private var jugadorId = 0L

    @Before
    fun preparar() = runBlocking {
        val contexto = InstrumentationRegistry
            .getInstrumentation().targetContext

        db = Room.inMemoryDatabaseBuilder(
            contexto,
            AppDatabase::class.java
        ).build()

        catalogo = CatalogManagementRepository(db)

        MapPointRepository(db.mapPointDao()).seedDefaults()
        QrRepository(db).seedDemoContents()

        PlayerRepository(db.playerDao()).add(
            PlayerDraft(
                name = "Estudiante Prueba",
                alias = "estudiante_prueba",
                password = "clave123",
                avatarId = 0,
                email = "estudiante@correo.cl",
                phone = "+56912345678"
            )
        )

        jugadorId = requireNotNull(
            db.playerDao().findByAlias("estudiante_prueba")
        ).id
    }

    @After
    fun finalizar() {
        if (::db.isInitialized) db.close()
    }

    private fun lugar(
        titulo: String = "Nuevo lugar educativo",
        turistico: Boolean = true
    ) = PlaceDraft(
        title = titulo,
        description = "Lugar educativo para aprender inteligencia artificial",
        latitude = "-33,4489",
        longitude = "-70,6693",
        touristSpot = turistico
    )

    private fun capsula(
        id: Long,
        titulo: String = "Introducción a la inteligencia artificial"
    ) = CapsuleDraft(
        pointId = id,
        title = titulo,
        url = "https://www.youtube.com/watch?v=aircAruvnKk",
        topic = "Inteligencia artificial",
        author = "Equipo educativo"
    )

    private suspend fun crearLugar(): Long =
        catalogo.savePlace(null, lugar())

    private suspend fun publicarCapsula(id: Long) {
        catalogo.saveCapsule(capsula(id))
        catalogo.publish(id, true)
    }

    private suspend fun qrValido(id: Long): String {
        val contenido = requireNotNull(
            db.qrDao().getContent(id)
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

    // PRUEBA 1: Crear y modificar lugares

    @Test
    fun crearYEditarLugar() = runBlocking {
        val id = crearLugar()

        assertTrue(id >= 1000L)

        val creado = requireNotNull(
            db.mapPointDao().getById(id)
        )

        assertEquals("Nuevo lugar educativo", creado.title)
        assertTrue(creado.touristSpot)

        val resultado = catalogo.savePlace(
            id,
            lugar("Lugar educativo actualizado")
        )

        assertEquals(id, resultado)

        val actualizado = requireNotNull(
            db.mapPointDao().getById(id)
        )

        assertEquals(
            "Lugar educativo actualizado",
            actualizado.title
        )
    }

    // PRUEBA 2: Validación antes de guardar

    @Test
    fun rechazaLugarInvalido() = runBlocking {
        val invalido = PlaceDraft(
            "A", "Corto", "99", "180", false
        )

        var rechazado = false

        try {
            catalogo.savePlace(null, invalido)
        } catch (_: IllegalArgumentException) {
            rechazado = true
        }

        assertTrue(rechazado)
    }

    // PRUEBA 3: Protección del catálogo inicial

    @Test
    fun protegeLugaresYCapsulasIniciales() = runBlocking {
        var lugarProtegido = false
        var capsulaProtegida = false

        try {
            catalogo.deletePlace(1L)
        } catch (_: IllegalArgumentException) {
            lugarProtegido = true
        }

        try {
            catalogo.deleteCapsule(1L)
        } catch (_: IllegalArgumentException) {
            capsulaProtegida = true
        }

        assertTrue(lugarProtegido)
        assertTrue(capsulaProtegida)

        assertNotNull(db.mapPointDao().getById(1L))
        assertNotNull(db.qrDao().getContent(1L))
    }

    // PRUEBA 4: Publicar, retirar y editar cápsulas

    @Test
    fun publicarYActualizarCapsula() = runBlocking {
        val id = crearLugar()

        catalogo.saveCapsule(capsula(id))

        val inicial = requireNotNull(
            db.qrDao().getContent(id)
        )

        assertFalse(inicial.published)

        val codigoOriginal = inicial.code

        catalogo.publish(id, true)

        assertTrue(
            requireNotNull(db.qrDao().getContent(id)).published
        )

        var bloqueado = false

        try {
            catalogo.saveCapsule(
                capsula(id, "Cápsula modificada del lugar")
            )
        } catch (_: IllegalStateException) {
            bloqueado = true
        }

        assertTrue(bloqueado)

        // El administrador retira la publicación
        catalogo.publish(id, false)

        catalogo.saveCapsule(
            capsula(id, "Cápsula modificada del lugar")
        )

        val actualizado = requireNotNull(
            db.qrDao().getContent(id)
        )

        assertEquals(
            "Cápsula modificada del lugar",
            actualizado.videoTitle
        )

        // La edición conserva el QR original
        assertEquals(codigoOriginal, actualizado.code)
        assertFalse(actualizado.published)
    }

    // PRUEBA 5: Eliminar un lugar sin historial

    @Test
    fun eliminaLugarSinActividad() = runBlocking {
        val id = crearLugar()
        catalogo.saveCapsule(capsula(id))

        catalogo.deletePlace(id)

        assertNull(db.mapPointDao().getById(id))
        assertNull(db.qrDao().getContent(id))
    }

    // PRUEBA 6: Proteger registros con historial QR

    @Test
    fun noEliminaLugarConHistorial() = runBlocking {
        val id = crearLugar()
        publicarCapsula(id)

        val resultado = QrRepository(db).scan(
            jugadorId,
            qrValido(id),
            id
        )

        assertEquals(
            QrScanOutcome.Accepted(id, 10),
            resultado
        )

        var bloqueado = false

        try {
            catalogo.deletePlace(id)
        } catch (_: IllegalStateException) {
            bloqueado = true
        }

        assertTrue(bloqueado)
        assertNotNull(db.mapPointDao().getById(id))
    }

    // PRUEBA 7: No retirar categoría turística premiada

    @Test
    fun protegeLugarConSelfiePremiada() = runBlocking {
        val id = crearLugar()
        publicarCapsula(id)

        QrRepository(db).scan(
            jugadorId,
            qrValido(id),
            id
        )

        val premio = SelfieRepository(db).awardValidated(
            jugadorId,
            id,
            "content://selfie-prueba"
        )

        assertEquals(SelfieOutcome.Awarded(100), premio)

        var bloqueado = false

        try {
            catalogo.savePlace(
                id,
                lugar(
                    titulo = "Lugar turístico actualizado",
                    turistico = false
                )
            )
        } catch (_: IllegalStateException) {
            bloqueado = true
        }

        assertTrue(bloqueado)

        assertTrue(
            requireNotNull(
                db.mapPointDao().getById(id)
            ).touristSpot
        )
    }

    // PRUEBA 8: Aprendizaje sin descubrimientos

    @Test
    fun historialVacioParaJugadorNuevo() = runBlocking {
        val historial = LearningRepository(db)
            .observe(jugadorId)
            .first()

        assertTrue(historial.collection.isEmpty())
        assertTrue(historial.history.isEmpty())
        assertEquals(0, historial.seenCount)
    }

    // PRUEBA 9: Historial de QR, vídeos y selfies

    @Test
    fun historialIncluyeActividadesReales() = runBlocking {
        catalogo.publish(1L, true)

        QrRepository(db).scan(
            jugadorId,
            qrValido(1L),
            1L
        )

        assertEquals(
            WatchOutcome.Registered,
            VideoRepository(db).markWatched(jugadorId, 1L)
        )

        assertEquals(
            SelfieOutcome.Awarded(100),
            SelfieRepository(db).awardValidated(
                jugadorId,
                1L,
                "content://selfie-historial"
            )
        )

        val historial = LearningRepository(db)
            .observe(jugadorId)
            .first()

        assertEquals(1, historial.collection.size)
        assertEquals(3, historial.history.size)
        assertEquals(1, historial.seenCount)
        assertEquals(1, historial.touristCount)

        assertEquals(
            110,
            historial.history.sumOf { it.pointsEarned }
        )

        val tipos = historial.history.map { it.kind }.toSet()

        assertTrue(ActivityKind.QR_DISCOVERED in tipos)
        assertTrue(ActivityKind.VIDEO_WATCHED in tipos)
        assertTrue(ActivityKind.SELFIE_REWARDED in tipos)

        assertEquals(
            "Plaza de Armas",
            historial.collection.single().placeName
        )
    }

    // PRUEBA 10: Separación de datos entre jugadores

    @Test
    fun noMezclaHistorialEntreJugadores() = runBlocking {
        catalogo.publish(1L, true)

        QrRepository(db).scan(
            jugadorId,
            qrValido(1L),
            1L
        )

        PlayerRepository(db.playerDao()).add(
            PlayerDraft(
                name = "Segundo Jugador",
                alias = "segundo_jugador",
                password = "clave456",
                avatarId = 1,
                email = "segundo@correo.cl",
                phone = "+56998765432"
            )
        )

        val segundoId = requireNotNull(
            db.playerDao().findByAlias("segundo_jugador")
        ).id

        val aprendizaje = LearningRepository(db)

        val primero = aprendizaje.observe(jugadorId).first()
        val segundo = aprendizaje.observe(segundoId).first()

        assertEquals(1, primero.collection.size)
        assertTrue(segundo.collection.isEmpty())
        assertTrue(segundo.history.isEmpty())
    }
}
