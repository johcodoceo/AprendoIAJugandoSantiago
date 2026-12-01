package cl.triskeledu.aprendoia.domain

/** Lista cerrada: ninguna notificación permite inyectar rutas arbitrarias. */
enum class NotificationDestination { HOME, MAP, DETAIL, VIDEO, COLLECTION, HISTORY, PROGRESS, PROFILE }

object NotificationRoutes {
    fun validate(destination: String, pointId: Long?): Boolean {
        val dest = NotificationDestination.entries.find { it.name == destination } ?: return false
        return when (dest) {
            NotificationDestination.DETAIL, NotificationDestination.VIDEO -> pointId != null && pointId > 0
            else -> pointId == null
        }
    }
}
