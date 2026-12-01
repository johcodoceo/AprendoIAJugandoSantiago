package cl.triskeledu.aprendoia.data.repository

import androidx.room.withTransaction
import cl.triskeledu.aprendoia.data.local.AppDatabase
import cl.triskeledu.aprendoia.data.local.MapPointEntity
import cl.triskeledu.aprendoia.data.local.QrContentEntity
import cl.triskeledu.aprendoia.domain.CapsuleDraft
import cl.triskeledu.aprendoia.domain.CatalogRules
import cl.triskeledu.aprendoia.domain.PlaceDraft
import java.util.UUID

/** Acciones del personal sobre el catálogo local. Prohíbe borrados con historial de jugadores. */
class CatalogManagementRepository(private val db: AppDatabase) {
    suspend fun savePlace(existingId: Long?, draft: PlaceDraft): Long {
        require(CatalogRules.placeErrors(draft).isEmpty()) { "Formulario de lugar inválido." }
        return db.withTransaction {
            val dao = db.mapPointDao()
            val latitude = draft.latitude.trim().replace(',', '.').toDouble()
            val longitude = draft.longitude.trim().replace(',', '.').toDouble()
            if (existingId == null) {
                // Reservamos IDs >=1000 para los creados por el personal: no colisionan con demos.
                val id = maxOf(999L, dao.maxId() ?: 0L) + 1L
                dao.insertPoint(MapPointEntity(id, draft.title.trim(), draft.description.trim(),
                    latitude, longitude, draft.touristSpot))
                id
            } else {
                val old = dao.getById(existingId) ?: error("El lugar ya no existe.")
                // Evita invalidar una selfie ya premiada desmarcando un lugar turístico.
                if (old.touristSpot && !draft.touristSpot && db.selfieRewardDao().countForPoint(existingId) > 0)
                    error("Hay selfies premiadas en este hito. No puedes quitar su categoría turística.")
                check(dao.updatePoint(existingId, draft.title.trim(), draft.description.trim(),
                    latitude, longitude, draft.touristSpot) == 1)
                existingId
            }
        }
    }

    suspend fun deletePlace(pointId: Long) = db.withTransaction {
        require(pointId > 6L) { "Los seis lugares académicos iniciales están protegidos." }
        val dao = db.mapPointDao()
        check(dao.getById(pointId) != null) { "El lugar ya fue eliminado." }
        check(db.qrDao().countDiscoveries(pointId) == 0 && db.qrDao().countWatches(pointId) == 0 &&
            db.selfieRewardDao().countForPoint(pointId) == 0) {
            "Este lugar tiene actividad de jugadores. No se puede eliminar su historial."
        }
        // Cascada elimina la cápsula sin uso del lugar. Nunca borra descubrimientos.
        check(dao.deletePoint(pointId) == 1)
    }

    suspend fun saveCapsule(input: CapsuleDraft) = db.withTransaction {
        require(CatalogRules.capsuleErrors(input).isEmpty()) { "Formulario de cápsula inválido." }
        check(db.mapPointDao().getById(input.pointId) != null) { "El lugar no existe." }
        val dao = db.qrDao()
        val previous = dao.getContent(input.pointId)
        // Las cápsulas publicadas solo se cambian tras retirarlas desde Admin.
        check(previous?.published != true) {
            "La cápsula ya está publicada. El Administrador debe retirarla antes de editarla."
        }
        val next = QrContentEntity(
            pointId = input.pointId,
            videoTitle = input.title.trim(),
            videoUrl = input.url.trim(),
            code = previous?.code ?: "aprendo-ia-${UUID.randomUUID()}",
            topic = input.topic.trim(),
            author = input.author.trim(),
            published = false
        )
        if (previous == null) dao.insertContent(next)
        else check(dao.updateContent(next) == 1)
    }

    suspend fun publish(pointId: Long, published: Boolean) = db.withTransaction {
        val dao = db.qrDao()
        val content = dao.getContent(pointId) ?: error("Todavía no hay cápsula en este lugar.")
        if (published) {
            check(CatalogRules.capsuleErrors(CapsuleDraft(
                content.pointId, content.videoTitle, content.videoUrl, content.topic, content.author
            )).isEmpty()) { "La cápsula tiene campos inválidos." }
        }
        check(dao.setPublished(pointId, published) == 1)
    }

    suspend fun deleteCapsule(pointId: Long) = db.withTransaction {
        // Los seis contenidos de demostración se siembran automáticamente al iniciar.
        // Protegemos su eliminación para que no "resuciten" en el siguiente arranque.
        require(pointId > 6L) { "Las seis cápsulas iniciales están protegidas; puedes retirarlas o editarlas." }
        val dao = db.qrDao()
        check(dao.countDiscoveries(pointId) == 0 && dao.countWatches(pointId) == 0) {
            "Este contenido tiene descubrimientos o reproducciones. Puedes retirarlo, no borrarlo."
        }
        check(dao.deleteContent(pointId) == 1) { "La cápsula ya no existe." }
    }
}
