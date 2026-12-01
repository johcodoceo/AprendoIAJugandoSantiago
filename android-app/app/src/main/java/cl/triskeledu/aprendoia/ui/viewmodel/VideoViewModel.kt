package cl.triskeledu.aprendoia.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.triskeledu.aprendoia.data.local.VideoWatchEntity
import cl.triskeledu.aprendoia.data.repository.VideoRepository
import cl.triskeledu.aprendoia.data.repository.WatchOutcome
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** El ViewModel nunca recibe Context ni manipula elementos Compose. */
class VideoViewModel(private val repository: VideoRepository) : ViewModel() {
    private val playerId = MutableStateFlow<Long?>(null)
    @OptIn(ExperimentalCoroutinesApi::class)
    val watched: StateFlow<List<VideoWatchEntity>> = playerId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.watchesForPlayer(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _saving = MutableStateFlow(false)
    val saving = _saving.asStateFlow()

    fun setPlayer(id: Long?) {
        if (playerId.value != id) playerId.value = id
    }

    fun markWatched(id: Long, pointId: Long, onResult: (WatchOutcome) -> Unit) {
        if (_saving.value) return
        _saving.value = true
        viewModelScope.launch {
            val result = try {
                repository.markWatched(id, pointId)
            } catch (_: Exception) {
                WatchOutcome.Rejected("No fue posible guardar la visualización.")
            } finally {
                _saving.value = false
            }
            onResult(result)
        }
    }

    companion object {
        fun factory(repository: VideoRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { VideoViewModel(repository) }
        }
    }
}
