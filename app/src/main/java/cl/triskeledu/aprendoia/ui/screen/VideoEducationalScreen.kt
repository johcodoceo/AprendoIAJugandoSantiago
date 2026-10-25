package cl.triskeledu.aprendoia.ui.screen

import cl.triskeledu.aprendoia.ui.components.AppSecondaryButton as OutlinedButton
import cl.triskeledu.aprendoia.ui.components.AppPrimaryButton as Button
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import cl.triskeledu.aprendoia.data.local.QrContentEntity
import cl.triskeledu.aprendoia.domain.VideoSource
import cl.triskeledu.aprendoia.domain.VideoSourceParser
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

/** Pantalla 9 del anexo: contenido dentro de la app, tema, autor y seguimiento por jugador. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoEducationalScreen(
    pointName: String,
    content: QrContentEntity?,
    canTrack: Boolean,
    watched: Boolean,
    saving: Boolean,
    onBack: () -> Unit,
    onMarkWatched: ((String) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var started by remember(content?.pointId) { mutableStateOf(false) }
    var localError by remember(content?.pointId) { mutableStateOf<String?>(null) }
    val source = remember(content?.videoUrl) { VideoSourceParser.parse(content?.videoUrl.orEmpty()) }

    val confirmWatched: () -> Unit = {
        if (canTrack && !watched && !saving) {
            onMarkWatched { message -> localError = message }
        }
    }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Video educativo") }, navigationIcon = {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Volver") }
        })
    }) { inner ->
        Column(
            Modifier.fillMaxSize().padding(inner).verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (content == null) {
                Text("No hay una cápsula disponible para este punto.")
                OutlinedButton(onClick = onBack) { Text("Volver") }
            } else {
                Text(pointName, color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge)
                Text(content.videoTitle, style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold)
                when (source) {
                    is VideoSource.YouTube -> YouTubeEmbeddedPlayer(
                        videoId = source.videoId,
                        onStarted = { started = true },
                        onCompleted = {
                            started = true
                            confirmWatched()
                        }
                    )
                    is VideoSource.Mp4 -> Mp4EmbeddedPlayer(
                        url = source.url,
                        onStarted = { started = true },
                        onCompleted = { started = true; confirmWatched() }
                    )
                    null -> Card(Modifier.fillMaxWidth()) {
                        Text("El enlace de esta cápsula no es compatible. Se aceptan videos de YouTube o archivos .mp4 por HTTPS.",
                            modifier = Modifier.padding(18.dp))
                    }
                }
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Acerca de esta cápsula", fontWeight = FontWeight.Bold)
                        Text("Tema: ${content.topic}")
                        Text("Autor o fuente: ${content.author}")
                        Text("Modalidad: microaprendizaje sobre inteligencia artificial en Santiago.",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        if (!canTrack) {
                            Text("Vista previa", fontWeight = FontWeight.SemiBold)
                            Text("El Administrador y el Creador pueden ver las cápsulas, pero no registran puntajes ni visualizaciones de jugadores.")
                        } else if (watched) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary)
                                Text("¡Ya has visto este video!", fontWeight = FontWeight.Bold)
                            }
                            Text("La visualización está guardada en SQLite. Puedes volver a verlo sin aumentar el contador.")
                        } else {
                            Text("Tu aprendizaje", fontWeight = FontWeight.SemiBold)
                            Text("Al terminar el video se registra automáticamente como visto. También puedes confirmarlo si ya lo revisaste.")
                            Button(
                                modifier = Modifier.fillMaxWidth(),
                                enabled = started && !saving && source != null,
                                onClick = confirmWatched
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null)
                                Text(if (saving) "  Guardando..." else "  Confirmar que vi el video")
                            }
                            if (!started) Text("Primero inicia la reproducción para habilitar la confirmación.",
                                style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                if (localError != null) Text(localError!!, color = MaterialTheme.colorScheme.error)
                if (source != null) {
                    OutlinedButton(onClick = {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(content.videoUrl)))
                            // Permite confirmar luego de revisar el video externo si el embed está restringido.
                            started = true
                        } catch (_: ActivityNotFoundException) {
                            localError = "No hay una aplicación para abrir el enlace."
                        } catch (_: SecurityException) {
                            localError = "No fue posible abrir el enlace."
                        }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.OpenInNew, contentDescription = null)
                        Text("  Abrir original (opcional)")
                    }
                }
                OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("Volver al lugar")
                }
            }
        }
    }
}

/** Mantiene el reproductor oficial YouTube IFrame embebido, sin descarga de videos ni autoplay. */
@Composable
private fun YouTubeEmbeddedPlayer(
    videoId: String,
    onStarted: () -> Unit,
    onCompleted: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestStart by rememberUpdatedState(onStarted)
    val latestEnd by rememberUpdatedState(onCompleted)
    val playerView = remember(context, videoId) {
        YouTubePlayerView(context).apply {
            addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
                override fun onReady(youTubePlayer: YouTubePlayer) {
                    youTubePlayer.cueVideo(videoId, 0f)
                }
                override fun onStateChange(youTubePlayer: YouTubePlayer, state: PlayerConstants.PlayerState) {
                    when (state) {
                        PlayerConstants.PlayerState.PLAYING -> latestStart()
                        PlayerConstants.PlayerState.ENDED -> latestEnd()
                        else -> Unit
                    }
                }
            })
        }
    }
    DisposableEffect(playerView, lifecycleOwner) {
        lifecycleOwner.lifecycle.addObserver(playerView)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(playerView)
            playerView.release()
        }
    }
    AndroidView(factory = { playerView }, modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f))
}

/** Archivos directos MP4: reproductor nativo Android con play/pausa/búsqueda. */
@Composable
private fun Mp4EmbeddedPlayer(
    url: String,
    onStarted: () -> Unit,
    onCompleted: () -> Unit
) {
    val context = LocalContext.current
    val latestStart by rememberUpdatedState(onStarted)
    val latestEnd by rememberUpdatedState(onCompleted)
    val player = remember(context, url) {
        VideoView(context).apply {
            setVideoURI(Uri.parse(url))
            val controls = MediaController(context)
            controls.setAnchorView(this)
            setMediaController(controls)
            setOnCompletionListener { latestEnd() }
            setOnErrorListener { _, _, _ -> true }
        }
    }
    DisposableEffect(player) { onDispose { player.stopPlayback() } }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AndroidView(factory = { player }, modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f))
        Button(onClick = { player.start(); latestStart() }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.PlayArrow, contentDescription = null)
            Text("  Reproducir MP4")
        }
    }
}
