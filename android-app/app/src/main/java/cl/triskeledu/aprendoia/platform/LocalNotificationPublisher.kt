package cl.triskeledu.aprendoia.platform

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import cl.triskeledu.aprendoia.MainActivity
import cl.triskeledu.aprendoia.data.local.NotificationEntity
import cl.triskeledu.aprendoia.data.repository.PreferencesRepository
import kotlinx.coroutines.flow.first

const val EXTRA_NOTICE_ID = "cl.triskeledu.aprendoia.NOTICE_ID"
const val EXTRA_NOTICE_OWNER = "cl.triskeledu.aprendoia.NOTICE_OWNER"

/** Avisos locales del dispositivo (no FCM). Respeta permiso Android 13+ y preferencia del usuario. */
class LocalNotificationPublisher(
    private val context: Context,
    private val preferences: PreferencesRepository
) {
    private val channelId = "aprendo_ia_avisos"

    fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(NotificationChannel(
                channelId, "Avisos de Aprendo IA", NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Descubrimientos QR, cápsulas y actividades educativas" })
        }
    }

    suspend fun publish(notification: NotificationEntity) {
        // Se almacena en bandeja aunque se haya denegado el permiso. La publicación del
        // sistema solo ocurre si las preferencias Y los permisos lo permiten.
        if (!preferences.observe(notification.ownerKey).first()) return
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra(EXTRA_NOTICE_ID, notification.id)
            putExtra(EXTRA_NOTICE_OWNER, notification.ownerKey)
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        // ID único evita que otro jugador reutilice el PendingIntent de la notificación anterior.
        val pendingIntent = PendingIntent.getActivity(context, notification.id.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val androidNotice = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(notification.title)
            .setContentText(notification.message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notification.message))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(notification.id.toInt(), androidNotice)
        } catch (_: SecurityException) {
            // La notificación interna ya está guardada; el permiso del sistema puede cambiar.
        }
    }
}
