package cl.triskeledu.aprendoia.data.repository

import cl.triskeledu.aprendoia.data.local.PlayerPreferencesEntity
import cl.triskeledu.aprendoia.data.local.PreferencesDao
import cl.triskeledu.aprendoia.data.local.StaffPreferencesEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Repositorio desacoplado de Compose; ausencia de fila equivale al valor inicial `true`. */
class PreferencesRepository(private val dao: PreferencesDao) {
    fun observe(owner: String): Flow<Boolean> = when {
        owner.startsWith("player:") -> dao.observePlayer(playerId(owner)).map { it?.notificationsEnabled ?: true }
        owner == "admin" || owner == "gencont" -> dao.observeStaff(owner).map { it?.notificationsEnabled ?: true }
        else -> throw IllegalArgumentException("Propietario inválido")
    }

    suspend fun setNotifications(owner: String, enabled: Boolean) {
        when {
            owner.startsWith("player:") -> dao.savePlayer(PlayerPreferencesEntity(playerId(owner), enabled))
            owner == "admin" || owner == "gencont" -> dao.saveStaff(StaffPreferencesEntity(owner, enabled))
            else -> throw IllegalArgumentException("Propietario inválido")
        }
    }

    private fun playerId(owner: String): Long = owner.removePrefix("player:").toLong().also {
        require(it > 0L) { "Jugador inválido" }
    }
}
