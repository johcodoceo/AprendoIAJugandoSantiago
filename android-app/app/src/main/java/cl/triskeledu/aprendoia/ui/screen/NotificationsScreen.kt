package cl.triskeledu.aprendoia.ui.screen

import cl.triskeledu.aprendoia.ui.components.AppSecondaryButton as OutlinedButton
import cl.triskeledu.aprendoia.ui.components.AppPrimaryButton as Button
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import cl.triskeledu.aprendoia.data.local.NotificationEntity
import cl.triskeledu.aprendoia.ui.viewmodel.NotificationsUiState
import java.text.DateFormat
import java.util.Date

/** Centro de avisos persistente por cuenta. La bandeja funciona incluso sin permiso del sistema. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    state: NotificationsUiState,
    preferenceEnabled: Boolean,
    onBack: () -> Unit,
    onOpen: (NotificationEntity) -> Unit,
    onTest: () -> Unit,
    onReadAll: () -> Unit,
    onClearRead: () -> Unit
) {
    val context = LocalContext.current
    var showOnlyUnread by remember(state.owner) { mutableStateOf(false) }
    var notificationPermission by remember { mutableStateOf(
        Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    ) }
    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        notificationPermission = it
    }
    val visibleItems = state.items.filter { !showOnlyUnread || !it.isRead }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Notificaciones (${state.unread})") }, navigationIcon = {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver") }
        })
    }) { insets ->
        Column(Modifier.fillMaxSize().padding(insets).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Centro de avisos", style = MaterialTheme.typography.titleMedium)
                    Text("Tus avisos se guardan en SQLite aunque no concedas permisos.",
                        style = MaterialTheme.typography.bodySmall)
                    Text(if (!preferenceEnabled) "Avisos del dispositivo desactivados desde Perfil."
                        else if (!notificationPermission) "Debes permitir notificaciones del sistema para verlas fuera de la app."
                        else "Avisos del dispositivo habilitados.",
                        color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.bodySmall)
                    if (Build.VERSION.SDK_INT >= 33 && !notificationPermission) {
                        OutlinedButton(onClick = { askPermission.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                            Icon(Icons.Default.Notifications, null)
                            Text("  Solicitar permiso")
                        }
                    }
                    Button(onClick = onTest) { Text("Enviar notificación de prueba") }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { showOnlyUnread = !showOnlyUnread }) {
                    Text(if (showOnlyUnread) "Mostrar todas" else "Solo no leídas")
                }
                TextButton(onClick = onReadAll, enabled = state.unread > 0) {
                    Icon(Icons.Default.DoneAll, null)
                    Text("Leídas")
                }
                TextButton(onClick = onClearRead, enabled = state.items.any { it.isRead }) {
                    Text("Limpiar")
                }
            }
            when {
                state.loading -> CircularProgressIndicator()
                state.error != null -> Text(state.error, color = MaterialTheme.colorScheme.error)
                visibleItems.isEmpty() -> Text("No tienes avisos en esta vista todavía.")
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()) {
                    items(visibleItems, key = { it.id }) { notice ->
                        Card(Modifier.fillMaxWidth().clickable { onOpen(notice) }) {
                            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(notice.title, fontWeight = if (notice.isRead) FontWeight.Normal else FontWeight.Bold,
                                        modifier = Modifier.weight(1f))
                                    if (!notice.isRead) Text("●", color = MaterialTheme.colorScheme.primary)
                                }
                                Text(notice.message)
                                Text(DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                                    .format(Date(notice.createdAtMillis)), style = MaterialTheme.typography.labelSmall)
                                Text("Tocar para abrir", color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
