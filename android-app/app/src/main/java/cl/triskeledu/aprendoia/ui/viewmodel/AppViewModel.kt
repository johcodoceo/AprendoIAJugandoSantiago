package cl.triskeledu.aprendoia.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.triskeledu.aprendoia.data.local.PlayerEntity
import cl.triskeledu.aprendoia.data.repository.DuplicateAliasException
import cl.triskeledu.aprendoia.data.repository.IncorrectCurrentPasswordException
import cl.triskeledu.aprendoia.data.repository.PlayerRepository
import cl.triskeledu.aprendoia.domain.FormErrors
import cl.triskeledu.aprendoia.domain.PasswordChangeErrors
import cl.triskeledu.aprendoia.domain.PasswordChangeInput
import cl.triskeledu.aprendoia.domain.PasswordChangeValidator
import cl.triskeledu.aprendoia.domain.PlayerDraft
import cl.triskeledu.aprendoia.domain.PlayerEdit
import cl.triskeledu.aprendoia.domain.PlayerValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ActiveSession {
    data class Player(val playerId: Long) : ActiveSession
    data object Administrator : ActiveSession
    data object ContentCreator : ActiveSession
}

class AppViewModel(private val repository: PlayerRepository) : ViewModel() {
    val players: StateFlow<List<PlayerEntity>> = repository.players.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    private val _session = MutableStateFlow<ActiveSession?>(null)
    val session = _session.asStateFlow()
    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()

    fun register(input: PlayerDraft, onError: (FormErrors) -> Unit, onSuccess: () -> Unit) {
        val errors = PlayerValidator.registration(input)
        if (!errors.isValid) { onError(errors); return }
        if (_busy.value) return
        viewModelScope.launch {
            _busy.value = true
            try {
                repository.add(input)
                onSuccess()
            } catch (_: DuplicateAliasException) {
                onError(FormErrors(alias = "Este alias ya existe."))
            } catch (_: Exception) {
                onError(FormErrors(general = "No fue posible guardar el jugador."))
            } finally {
                _busy.value = false
            }
        }
    }

    fun login(alias: String, password: String, onError: (String) -> Unit, onSuccess: (ActiveSession) -> Unit) {
        if (password.isBlank()) { onError("Ingresa la contraseña."); return }
        if (_busy.value) return
        // Las dos cuentas fijas existen únicamente porque lo exige el caso académico.
        if (alias.equals("Admin", ignoreCase = true) && password == "123") {
            _session.value = ActiveSession.Administrator
            onSuccess(ActiveSession.Administrator)
            return
        }
        if (alias.equals("GenCont", ignoreCase = true) && password == "123") {
            _session.value = ActiveSession.ContentCreator
            onSuccess(ActiveSession.ContentCreator)
            return
        }
        viewModelScope.launch {
            _busy.value = true
            try {
                val player = repository.authenticatePlayer(alias, password)
                if (player == null) onError("Contraseña incorrecta o usuario inexistente.")
                else {
                    val next = ActiveSession.Player(player.id)
                    _session.value = next
                    onSuccess(next)
                }
            } catch (_: Exception) {
                onError("Ocurrió un error al consultar los jugadores.")
            } finally {
                _busy.value = false
            }
        }
    }

    fun updatePlayer(id: Long, input: PlayerEdit, onError: (FormErrors) -> Unit, onSuccess: () -> Unit) {
        val errors = PlayerValidator.editing(input)
        if (!errors.isValid) { onError(errors); return }
        if (_busy.value) return
        viewModelScope.launch {
            _busy.value = true
            try {
                repository.edit(id, input)
                onSuccess()
            } catch (_: DuplicateAliasException) {
                onError(FormErrors(alias = "Este alias ya existe."))
            } catch (_: Exception) {
                onError(FormErrors(general = "No fue posible editar el jugador."))
            } finally { _busy.value = false }
        }
    }

    fun updateOwnProfile(input: PlayerEdit, onError: (FormErrors) -> Unit, onSuccess: () -> Unit) {
        val id = (_session.value as? ActiveSession.Player)?.playerId ?: run {
            onError(FormErrors(general = "Debes iniciar sesión como jugador.")); return
        }
        updatePlayer(id, input, onError, onSuccess)
    }

    fun changeOwnPassword(
        input: PasswordChangeInput,
        onError: (PasswordChangeErrors) -> Unit,
        onSuccess: () -> Unit
    ) {
        val id = (_session.value as? ActiveSession.Player)?.playerId ?: run {
            onError(PasswordChangeErrors(general = "Sesión no disponible.")); return
        }
        val errors = PasswordChangeValidator.validate(input)
        if (!errors.isValid) { onError(errors); return }
        if (_busy.value) return
        viewModelScope.launch {
            _busy.value = true
            try {
                repository.changePassword(id, input.current, input.newPassword)
                onSuccess()
            } catch (_: IncorrectCurrentPasswordException) {
                onError(PasswordChangeErrors(current = "La contraseña actual es incorrecta."))
            } catch (_: Exception) {
                onError(PasswordChangeErrors(general = "No se pudo cambiar la contraseña."))
            } finally { _busy.value = false }
        }
    }

    fun deletePlayer(id: Long, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (_busy.value) return
        viewModelScope.launch {
            _busy.value = true
            try {
                repository.delete(id)
                if ((_session.value as? ActiveSession.Player)?.playerId == id) _session.value = null
                onSuccess()
            } catch (_: Exception) {
                onError("No fue posible eliminar el perfil.")
            } finally { _busy.value = false }
        }
    }

    fun logout() { _session.value = null }

    companion object {
        fun factory(repository: PlayerRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { AppViewModel(repository) }
        }
    }
}
