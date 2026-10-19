package cl.triskeledu.aprendoia.domain

import java.net.URI
import java.util.Locale

/** Solo reproduce YouTube o archivos MP4 servidos por HTTPS; nunca carga HTML arbitrario del QR. */
sealed interface VideoSource {
    data class YouTube(val videoId: String) : VideoSource
    data class Mp4(val url: String) : VideoSource
}

object VideoSourceParser {
    private val youtubeId = Regex("^[A-Za-z0-9_-]{11}$")
    private val youtubeHosts = setOf("youtube.com", "www.youtube.com", "m.youtube.com", "www.youtube-nocookie.com", "youtube-nocookie.com")

    fun parse(raw: String): VideoSource? {
        val uri = try { URI(raw.trim()) } catch (_: Exception) { return null }
        if (!uri.scheme.equals("https", ignoreCase = true)) return null
        if (!uri.userInfo.isNullOrBlank()) return null
        val host = uri.host?.lowercase(Locale.ROOT) ?: return null
        if (host == "youtu.be" || host == "www.youtu.be") {
            return youtube(uri.path?.removePrefix("/")?.substringBefore('/'))
        }
        if (host in youtubeHosts) {
            val path = uri.path.orEmpty()
            val id = when {
                path == "/watch" -> uri.rawQuery?.split('&')?.firstOrNull { it.startsWith("v=") }?.removePrefix("v=")
                path.startsWith("/shorts/") -> path.removePrefix("/shorts/").substringBefore('/')
                path.startsWith("/embed/") -> path.removePrefix("/embed/").substringBefore('/')
                path.startsWith("/live/") -> path.removePrefix("/live/").substringBefore('/')
                else -> null
            }
            return youtube(id)
        }
        return if (uri.path.orEmpty().lowercase(Locale.ROOT).endsWith(".mp4")) VideoSource.Mp4(uri.toString()) else null
    }

    private fun youtube(value: String?): VideoSource.YouTube? =
        value?.takeIf { youtubeId.matches(it) }?.let(VideoSource::YouTube)
}
