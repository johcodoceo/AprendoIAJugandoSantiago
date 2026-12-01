package cl.triskeledu.aprendoia.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.triskeledu.aprendoia.data.remote.RetoRemoto
import cl.triskeledu.aprendoia.data.remote.RetoRequest
import cl.triskeledu.aprendoia.data.repository.ClimaRepository
import cl.triskeledu.aprendoia.data.repository.RetosOnlineRepository
import cl.triskeledu.aprendoia.domain.RetoFormErrors
import cl.triskeledu.aprendoia.domain.RetoValidator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RetosOnlineUiState(
    val cargando: Boolean = false,
    val guardando: Boolean = false,
    val retos: List<RetoRemoto> = emptyList(),
    val error: String? = null,
    val temperatura: Double? = null,
    val errorClima: String? = null
)

class RetosOnlineViewModel(
    private val repository: RetosOnlineRepository,
    private val climaRepository: ClimaRepository
) : ViewModel() {
    private val _state = MutableStateFlow(RetosOnlineUiState())
    val state = _state.asStateFlow()

    fun cargarRetos() {
        viewModelScope.launch {
            _state.value = _state.value.copy(cargando = true, error = null)
            try {
                val retos = repository.listar()
                _state.value = _state.value.copy(retos = retos, cargando = false)
            } catch (cancel: CancellationException) { throw cancel
            } catch (error: Exception) {
                java.util.logging.Logger.getLogger("RETOS_API").log(java.util.logging.Level.WARNING, "Error real al consultar Spring Boot", error)
                _state.value = _state.value.copy(cargando = false, error = "No fue posible conectar con el servidor de retos. Verifica que Spring Boot esté ejecutándose y que la dirección IP sea correcta.")
            }
        }
    }

    fun cargarClima() {
        viewModelScope.launch {
            try {
                val temperatura = climaRepository.temperaturaActual()
                _state.value = _state.value.copy(temperatura = temperatura, errorClima = null)
            } catch (cancel: CancellationException) { throw cancel
            } catch (error: Exception) {
                _state.value = _state.value.copy(errorClima = "Clima no disponible (requiere Internet).")
            }
        }
    }

    fun guardar(
        id: Long?, titulo: String, descripcion: String, lugar: String, completado: Boolean,
        onValidation: (RetoFormErrors) -> Unit,
        onSuccess: () -> Unit
    ) {
        val errores = RetoValidator.validar(titulo, descripcion, lugar)
        if (!errores.valido) { onValidation(errores); return }
        if (_state.value.guardando) return
        viewModelScope.launch {
            _state.value = _state.value.copy(guardando = true, error = null)
            try {
                val request = RetoRequest(titulo.trim(), descripcion.trim(), lugar.trim(), completado)
                if (id == null) repository.crear(request) else repository.actualizar(id, request)
                _state.value = _state.value.copy(retos = repository.listar(), guardando = false)
                onSuccess()
            } catch (cancel: CancellationException) { throw cancel
            } catch (error: Exception) {
                _state.value = _state.value.copy(guardando = false, error = "No se pudieron guardar los cambios en el servidor.")
            }
        }
    }

    fun eliminar(id: Long) {
        if (_state.value.guardando) return
        viewModelScope.launch {
            _state.value = _state.value.copy(guardando = true, error = null)
            try {
                repository.eliminar(id)
                _state.value = _state.value.copy(retos = repository.listar(), guardando = false)
            } catch (cancel: CancellationException) { throw cancel
            } catch (error: Exception) {
                _state.value = _state.value.copy(guardando = false, error = "No se pudo eliminar el reto del servidor.")
            }
        }
    }

    companion object {
        fun factory(retos: RetosOnlineRepository, clima: ClimaRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { RetosOnlineViewModel(retos, clima) }
        }
    }
}
