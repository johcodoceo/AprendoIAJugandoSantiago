package cl.triskeledu.aprendoia.data.repository

import androidx.room.withTransaction
import cl.triskeledu.aprendoia.data.local.AppDatabase
import cl.triskeledu.aprendoia.data.local.NotificationEntity
import cl.triskeledu.aprendoia.domain.NotificationDestination
import cl.triskeledu.aprendoia.domain.NotificationRoutes

class NotificationsRepository(private val database: AppDatabase) {
    private val dao get() = database.notificationDao()
    fun observe(owner: String) = dao.observe(owner)

    private fun ownerPlayerId(owner: String): Long? = when {
        owner == "admin" || owner == "gencont" -> null
        owner.startsWith("player:") -> owner.substringAfter(':').toLongOrNull()?.takeIf { it > 0L }
        else -> null
    }

    private fun validOwner(owner: String): Boolean = owner == "admin" || owner == "gencont" ||
        (owner.startsWith("player:") && ownerPlayerId(owner) != null)

    suspend fun welcome(owner: String): Long? = database.withTransaction {
        require(validOwner(owner))
        if (dao.welcomeCount(owner) > 0) return@withTransaction null
        val staff = owner == "admin" || owner == "gencont"
        dao.insert(NotificationEntity(
            ownerKey = owner, playerId = ownerPlayerId(owner),
            title = "¡Bienvenido a Aprendo IA!",
            message = if (staff) "Revisa el mapa y tus herramientas de gestión."
                      else "Explora Santiago y descubre contenidos de inteligencia artificial.",
            type = "WELCOME", destination = NotificationDestination.MAP.name
        ))
    }

    suspend fun create(owner: String, title: String, message: String, type: String,
                       destination: NotificationDestination, pointId: Long? = null): Long {
        require(validOwner(owner))
        require(NotificationRoutes.validate(destination.name, pointId))
        require(title.isNotBlank() && message.isNotBlank())
        return dao.insert(NotificationEntity(
            ownerKey = owner, playerId = ownerPlayerId(owner),
            title = title.take(80), message = message.take(240), type = type,
            destination = destination.name, pointId = pointId
        ))
    }

    suspend fun get(id: Long, owner: String): NotificationEntity? = dao.getOwned(id, owner)
    suspend fun markRead(id: Long, owner: String) = dao.markRead(id, owner)
    suspend fun markAllRead(owner: String) = dao.markAllRead(owner)
    suspend fun clearRead(owner: String) = dao.clearRead(owner)
}
