package cl.triskeledu.aprendoia.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.triskeledu.aprendoia.data.local.NotificationEntity
import cl.triskeledu.aprendoia.data.repository.NotificationsRepository
import cl.triskeledu.aprendoia.domain.NotificationDestination
import cl.triskeledu.aprendoia.platform.LocalNotificationPublisher
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

data class NotificationsUiState(
    val owner: String? = null,
    val items: List<NotificationEntity> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
) {
    val unread: Int get() = items.count { !it.isRead }
}

class NotificationsViewModel(
    private val repository: NotificationsRepository,
    private val publisher: LocalNotificationPublisher
) : ViewModel() {
    private var owner: String? = null
    private var observer: Job? = null
    private val stateMutable = MutableStateFlow(NotificationsUiState())
    val state: StateFlow<NotificationsUiState> = stateMutable

    fun setSession(session: ActiveSession?) {
        val key = profileOwner(session)
        if (owner == key) return
        owner = key
        observer?.cancel()
        stateMutable.value = NotificationsUiState(owner = key, loading = key != null)
        if (key == null) return
        observer = viewModelScope.launch {
            try {
                repository.welcome(key)
                repository.observe(key).collect { items ->
                    if (owner == key) stateMutable.value = NotificationsUiState(owner = key, items = items)
                }
            } catch (_: Exception) {
                if (owner == key) stateMutable.value = NotificationsUiState(
                    owner = key, error = "No se pudieron cargar los avisos.")
            }
        }
    }

    private fun add(ownerKey: String, title: String, text: String, type: String,
                    destination: NotificationDestination, pointId: Long? = null) {
        if (owner != ownerKey) return
        viewModelScope.launch {
            try {
                if (owner != ownerKey) return@launch
                val id = repository.create(ownerKey, title, text, type, destination, pointId)
                val item = repository.get(id, ownerKey)
                if (item != null) publisher.publish(item)
            } catch (_: Exception) {
                if (owner == ownerKey) stateMutable.value = stateMutable.value.copy(
                    error = "No se pudo guardar la notificación.")
            }
        }
    }

    fun test() {
        val key = owner ?: return
        add(key, "Notificación de prueba", "¡Los avisos de Aprendo IA están funcionando!",
            "TEST", NotificationDestination.MAP)
    }

    fun qrDiscovered(playerId: Long, pointId: Long, placeName: String) {
        add("player:$playerId", "¡Nuevo QR descubierto!", "Conseguiste 10 puntos en $placeName.",
            "QR", NotificationDestination.DETAIL, pointId)
    }

    fun videoWatched(playerId: Long, pointId: Long, title: String) {
        add("player:$playerId", "¡Cápsula completada!", "Revisaste $title.",
            "VIDEO", NotificationDestination.VIDEO, pointId)
    }

    fun selfieAwarded(playerId: Long, pointId: Long, name: String) {
        add("player:$playerId", "¡Bonificación turística!", "Ganaste 100 puntos en $name.",
            "SELFIE", NotificationDestination.DETAIL, pointId)
    }

    fun markRead(id: Long) {
        val key = owner ?: return
        viewModelScope.launch { repository.markRead(id, key) }
    }

    fun markAllRead() {
        val key = owner ?: return
        viewModelScope.launch { repository.markAllRead(key) }
    }

    fun deleteRead() {
        val key = owner ?: return
        viewModelScope.launch { repository.clearRead(key) }
    }

    /** Se consulta la fila con dueño explícito antes de enrutar un aviso del sistema. */
    suspend fun resolveSystemTap(id: Long, requestedOwner: String): NotificationEntity? {
        if (owner != requestedOwner) return null
        return try {
            val item = repository.get(id, requestedOwner) ?: return null
            repository.markRead(id, requestedOwner)
            item
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        fun factory(repository: NotificationsRepository,
                    publisher: LocalNotificationPublisher): ViewModelProvider.Factory = viewModelFactory {
            initializer { NotificationsViewModel(repository, publisher) }
        }
    }
}
