package cl.triskeledu.aprendoia.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.triskeledu.aprendoia.data.repository.LearningRepository
import cl.triskeledu.aprendoia.domain.LearningJourney
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

data class LearningUiState(
    val playerId: Long? = null,
    val loading: Boolean = false,
    val journey: LearningJourney = LearningJourney()
)

/** Al cambiar de jugador flatMapLatest cancela la suscripción al jugador anterior. */
class LearningViewModel(private val repository: LearningRepository) : ViewModel() {
    private val activePlayerId = MutableStateFlow<Long?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<LearningUiState> = activePlayerId.flatMapLatest { id ->
        if (id == null) flowOf(LearningUiState())
        else repository.observe(id)
            .map { LearningUiState(playerId = id, journey = it) }
            .onStart { emit(LearningUiState(playerId = id, loading = true)) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LearningUiState(loading = true))

    fun setPlayer(id: Long?) { if (activePlayerId.value != id) activePlayerId.value = id }

    companion object {
        fun factory(repository: LearningRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { LearningViewModel(repository) }
        }
    }
}
