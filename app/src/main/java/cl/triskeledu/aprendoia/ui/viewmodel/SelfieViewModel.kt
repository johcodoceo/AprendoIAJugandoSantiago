package cl.triskeledu.aprendoia.ui.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.triskeledu.aprendoia.data.local.SelfieRewardEntity
import cl.triskeledu.aprendoia.data.repository.SelfieOutcome
import cl.triskeledu.aprendoia.data.repository.SelfieRepository
import cl.triskeledu.aprendoia.platform.PhotoCheck
import cl.triskeledu.aprendoia.platform.SelfiePhotoStore
import cl.triskeledu.aprendoia.platform.SelfiePhotoValidator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Separa captura (UI), validación de imagen (plataforma) y puntos (repositorio). */
class SelfieViewModel(
    private val repository: SelfieRepository,
    private val photoStore: SelfiePhotoStore,
    private val photoValidator: SelfiePhotoValidator
) : ViewModel() {
    private val selectedPlayer = MutableStateFlow<Long?>(null)
    @OptIn(ExperimentalCoroutinesApi::class)
    val rewards: StateFlow<List<SelfieRewardEntity>> = selectedPlayer.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.rewardsForPlayer(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _checking = MutableStateFlow(false)
    val checking = _checking.asStateFlow()

    fun setPlayer(id: Long?) {
        if (selectedPlayer.value != id) selectedPlayer.value = id
    }

    /** Se llama con la fotografía guardada por CameraX o seleccionada desde la galería. */
    fun checkAndSave(playerId: Long, pointId: Long, uri: Uri, onResult: (SelfieOutcome) -> Unit) {
        if (_checking.value) {
            photoStore.discardTemporary(uri)
            onResult(SelfieOutcome.Rejected("Hay otra fotografía en proceso."))
            return
        }
        _checking.value = true
        viewModelScope.launch {
            var publishedUri: Uri? = null
            val result: SelfieOutcome = try {
                when (val check = photoValidator.verify(uri, pointId)) {
                    is PhotoCheck.Invalid -> SelfieOutcome.Rejected(check.reason)
                    PhotoCheck.Verified -> {
                        // Se publica DESPUÉS de que ML Kit reconoce el rostro y el QR.
                        // El registro en Room apunta al URI final de la galería.
                        val saved = photoStore.publish(uri)
                        publishedUri = saved
                        repository.awardValidated(playerId, pointId, saved.toString())
                    }
                }
            } catch (e: Exception) {
                Log.e("SelfieTourist", "No se pudo analizar o guardar la selfie", e)
                SelfieOutcome.Rejected(
                    "No se pudo leer o guardar la fotografía. Prueba con una imagen bien enfocada " +
                        "o selecciona una foto desde la galería. Revisa Logcat: SelfieTourist."
                )
            } finally {
                // No borrar jamás una imagen que el usuario eligió desde Photo Picker.
                photoStore.discardTemporary(uri)
                _checking.value = false
            }
            if (result !is SelfieOutcome.Awarded) {
                // Si Room rechazó el premio (por duplicado, etc.), revertimos la nueva foto.
                publishedUri?.let(photoStore::discardPublished)
            }
            onResult(result)
        }
    }

    companion object {
        fun factory(repository: SelfieRepository, photoStore: SelfiePhotoStore,
                    photoValidator: SelfiePhotoValidator): ViewModelProvider.Factory = viewModelFactory {
            initializer { SelfieViewModel(repository, photoStore, photoValidator) }
        }
    }
}
