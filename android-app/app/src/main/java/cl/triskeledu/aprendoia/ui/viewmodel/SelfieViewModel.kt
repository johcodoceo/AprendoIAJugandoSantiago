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
        if (selectedPlayer.value != id) {
            selectedPlayer.value = id
            _remoteStatus.value = null
            _remoteEvidence.value = emptyList()
        }
    }

    private val _remoteStatus = MutableStateFlow<String?>(null)
    val remoteStatus = _remoteStatus.asStateFlow()
    private val _remoteEvidence = MutableStateFlow<List<cl.triskeledu.aprendoia.data.remote.EvidenciaRemota>>(emptyList())
    val remoteEvidence = _remoteEvidence.asStateFlow()
    private val _syncing = MutableStateFlow(false)
    val syncing = _syncing.asStateFlow()

    fun syncProgress(playerId: Long) {
        if (_syncing.value) return
        _syncing.value = true
        viewModelScope.launch {
            try {
                val r = repository.syncProgress(playerId)
                if (selectedPlayer.value == playerId) {
                    _remoteStatus.value = "Servidor: ${r.progress.score} puntos · ${r.progress.qrFound} QR · ${r.progress.videosSeen} videos · ${r.progress.selfiesCompleted} selfies" +
                        if (r.skipped > 0) " · ${r.skipped} eventos de catálogo pendientes" else ""
                    _remoteEvidence.value = r.evidence
                }
            } catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (_: Exception) { if (selectedPlayer.value == playerId) _remoteStatus.value = "No se pudo consultar el servidor. Los datos de Room siguen disponibles; reintenta." }
            finally { _syncing.value = false }
        }
    }
    fun openRemotePhoto(playerId: Long, id: String, onResult: (Uri?) -> Unit) {
        viewModelScope.launch {
            val uri = try {
                val bytes = repository.remotePhoto(playerId, id)
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { photoStore.cacheRemote(bytes) }
            } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (_: Exception) { null }
            if (selectedPlayer.value == playerId) onResult(uri)
        }
    }
    fun recoverRemotePhoto(playerId: Long, pointId: Long, id: String, onResult: (SelfieOutcome) -> Unit) {
        openRemotePhoto(playerId, id) { uri ->
            if (uri == null) onResult(SelfieOutcome.Rejected("No se pudo recuperar la evidencia."))
            else checkAndSave(playerId, pointId, uri) { result -> onResult(result); syncProgress(playerId) }
        }
    }
    fun deleteRemotePhoto(playerId: Long, id: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = try { repository.deleteRemote(playerId, id); true }
                catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (_: Exception) { false }
            if (selectedPlayer.value == playerId) { onResult(ok); syncProgress(playerId) }
        }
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
            } catch (e: kotlinx.coroutines.CancellationException) {
                publishedUri?.let(photoStore::discardPublished)
                throw e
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
