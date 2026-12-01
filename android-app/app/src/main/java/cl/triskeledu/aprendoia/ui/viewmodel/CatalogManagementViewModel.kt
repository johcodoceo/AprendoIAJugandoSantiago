package cl.triskeledu.aprendoia.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.triskeledu.aprendoia.data.repository.CatalogManagementRepository
import cl.triskeledu.aprendoia.domain.CapsuleDraft
import cl.triskeledu.aprendoia.domain.CatalogRules
import cl.triskeledu.aprendoia.domain.PlaceDraft
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Único punto de entrada a las modificaciones; la pantalla nunca escribe directamente en Room. */
class CatalogManagementViewModel(private val repository: CatalogManagementRepository) : ViewModel() {
    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()
    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()
    fun clearMessage() { _message.value = null }

    fun savePlace(role: ActiveSession?, id: Long?, draft: PlaceDraft,
                  onErrors: (Map<String, String>) -> Unit, onSaved: () -> Unit) {
        if (role != ActiveSession.Administrator) { _message.value = "Solo Admin puede modificar lugares."; return }
        val errors = CatalogRules.placeErrors(draft)
        if (errors.isNotEmpty()) { onErrors(errors); return }
        execute("Lugar guardado.", onSaved) { repository.savePlace(id, draft) }
    }

    fun deletePlace(role: ActiveSession?, id: Long) {
        if (role != ActiveSession.Administrator) return
        execute("Lugar eliminado.") { repository.deletePlace(id) }
    }

    fun saveCapsule(role: ActiveSession?, draft: CapsuleDraft,
                    onErrors: (Map<String, String>) -> Unit, onSaved: () -> Unit) {
        if (role != ActiveSession.Administrator && role != ActiveSession.ContentCreator) return
        val errors = CatalogRules.capsuleErrors(draft)
        if (errors.isNotEmpty()) { onErrors(errors); return }
        execute("Borrador guardado. Admin debe publicarlo.", onSaved) { repository.saveCapsule(draft) }
    }

    fun publish(role: ActiveSession?, pointId: Long, published: Boolean) {
        if (role != ActiveSession.Administrator) return
        execute(if (published) "Cápsula publicada: su QR está disponible." else
            "Cápsula retirada: su QR ya no desbloquea contenido.") {
            repository.publish(pointId, published)
        }
    }

    fun deleteCapsule(role: ActiveSession?, pointId: Long) {
        if (role != ActiveSession.Administrator) return
        execute("Cápsula eliminada.") { repository.deleteCapsule(pointId) }
    }

    private fun execute(success: String, onSaved: () -> Unit = {}, action: suspend () -> Unit) {
        if (_busy.value) return
        _message.value = null
        viewModelScope.launch {
            _busy.value = true
            try { action(); _message.value = success; onSaved() }
            catch (e: Exception) { _message.value = e.message ?: "No se pudo completar la operación." }
            finally { _busy.value = false }
        }
    }

    companion object {
        fun factory(repository: CatalogManagementRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { CatalogManagementViewModel(repository) }
        }
    }
}
