package cl.triskeledu.aprendoia.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.triskeledu.aprendoia.data.local.MapPointEntity
import cl.triskeledu.aprendoia.data.repository.MapPointRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** Los filtros viven en la UI; los datos y su ciclo de vida se obtienen del repositorio. */
class MapViewModel(repository: MapPointRepository) : ViewModel() {
    val points: StateFlow<List<MapPointEntity>> = repository.points.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )

    companion object {
        fun factory(repository: MapPointRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { MapViewModel(repository) }
        }
    }
}
