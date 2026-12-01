package cl.triskeledu.aprendoia.data.remote

import android.content.Context
import java.security.SecureRandom

/** Credencial de capacidad por cuenta local e instalación. No se transmite contraseña de Room. */
class PlayerRemoteAccess(context: Context) {
    private val prefs = context.getSharedPreferences("remote_player_keys", Context.MODE_PRIVATE)
    @Synchronized fun header(playerId: Long): String {
        val key = "${playerId}_v1"
        val token = prefs.getString(key, null) ?: ByteArray(32).let { bytes ->
            SecureRandom().nextBytes(bytes)
            bytes.joinToString("") { "%02x".format(it.toInt() and 255) }.also {
                check(prefs.edit().putString(key, it).commit()) { "No se pudo guardar la credencial remota" }
            }
        }
        return "Bearer $token"
    }
}
