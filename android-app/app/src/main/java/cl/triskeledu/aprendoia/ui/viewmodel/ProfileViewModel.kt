package cl.triskeledu.aprendoia.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.triskeledu.aprendoia.data.repository.PreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/** owner evita mostrar una preferencia del perfil anterior durante los cambios de cuenta. */
data class ProfileSettingsUiState(
    val owner: String? = null,
    val notificationsEnabled: Boolean = true,
    val loading: Boolean = true,
    val saving: Boolean = false,
    val error: String? = null
)

fun profileOwner(session: ActiveSession?): String? = when (session) {
    is ActiveSession.Player -> "player:${session.playerId}"
    ActiveSession.Administrator -> "admin"
    ActiveSession.ContentCreator -> "gencont"
    null -> null
}

class ProfileViewModel(private val repository: PreferencesRepository) : ViewModel() {
    private val owner = MutableStateFlow<String?>(null)
    private val stateMutable = MutableStateFlow(ProfileSettingsUiState())
    val state: StateFlow<ProfileSettingsUiState> = stateMutable

    fun setSession(session: ActiveSession?) {
        val key = profileOwner(session)
        if (owner.value == key) return
        owner.value = key
        stateMutable.value = ProfileSettingsUiState(owner = key, loading = key != null)
        observer?.cancel()
        if (key == null) return
        // El collector se cancela al cambiar de cuenta; cada publicación comprueba su propietario.
        observer = viewModelScope.launch {
            repository.observe(key).collect { value ->
                if (owner.value == key) {
                    stateMutable.value = stateMutable.value.copy(owner = key,
                        notificationsEnabled = value, loading = false, saving = false, error = null)
                }
            }
        }
    }

    private var observer: kotlinx.coroutines.Job? = null

    fun setNotifications(enabled: Boolean) {
        val key = owner.value ?: return
        if (stateMutable.value.loading || stateMutable.value.saving) return
        viewModelScope.launch {
            if (owner.value != key) return@launch
            stateMutable.value = stateMutable.value.copy(saving = true, error = null)
            try {
                repository.setNotifications(key, enabled)
                // Reconciliamos inmediatamente; la observación de Room mantiene la fuente de verdad.
                if (owner.value == key) stateMutable.value = stateMutable.value.copy(
                    notificationsEnabled = enabled, saving = false
                )
            } catch (_: Exception) {
                if (owner.value == key) stateMutable.value = stateMutable.value.copy(
                    saving = false, error = "No se pudo guardar la preferencia."
                )
            }
        }
    }

    companion object {
        fun factory(repository: PreferencesRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { ProfileViewModel(repository) }
        }
    }
}
