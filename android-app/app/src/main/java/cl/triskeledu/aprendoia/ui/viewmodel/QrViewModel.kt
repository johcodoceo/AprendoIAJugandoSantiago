package cl.triskeledu.aprendoia.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.triskeledu.aprendoia.data.local.QrContentEntity
import cl.triskeledu.aprendoia.data.local.QrDiscoveryEntity
import cl.triskeledu.aprendoia.data.repository.QrRepository
import cl.triskeledu.aprendoia.data.repository.QrScanOutcome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class QrViewModel(private val repository: QrRepository) : ViewModel() {
    val contents: StateFlow<List<QrContentEntity>> = repository.contents.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    private val activePlayerId = MutableStateFlow<Long?>(null)
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val discoveries: StateFlow<List<QrDiscoveryEntity>> = activePlayerId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.discoveries(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _processing = MutableStateFlow(false)
    val processing = _processing.asStateFlow()

    fun setPlayer(id: Long?) {
        if (activePlayerId.value != id) activePlayerId.value = id
    }

    fun scan(playerId: Long, raw: String, expectedPointId: Long?, callback: (QrScanOutcome) -> Unit) {
        if (_processing.value) return
        _processing.value = true
        viewModelScope.launch {
            val outcome = try {
                repository.scan(playerId, raw, expectedPointId)
            } catch (_: Exception) {
                QrScanOutcome.Rejected("No fue posible registrar el QR. Intenta nuevamente.")
            }
            _processing.value = false
            callback(outcome)
        }
    }

    companion object {
        fun factory(repository: QrRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { QrViewModel(repository) }
        }
    }
}
