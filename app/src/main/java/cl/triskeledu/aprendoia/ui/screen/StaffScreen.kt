package cl.triskeledu.aprendoia.ui.screen

import cl.triskeledu.aprendoia.ui.components.AppPrimaryButton as Button
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.SupervisedUserCircle
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.triskeledu.aprendoia.data.local.PlayerEntity
import cl.triskeledu.aprendoia.domain.FormErrors
import cl.triskeledu.aprendoia.domain.PlayerEdit
import cl.triskeledu.aprendoia.ui.components.AvatarFace
import cl.triskeledu.aprendoia.ui.components.AvatarPicker
import cl.triskeledu.aprendoia.ui.viewmodel.ActiveSession

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffScreen(
    role: ActiveSession, players: List<PlayerEntity>, busy: Boolean,
    onLogout: () -> Unit,
    onOpenMap: () -> Unit,
    onManagePlaces: () -> Unit,
    onManageCapsules: () -> Unit,
    onOpenRetosOnline: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenNotifications: () -> Unit,
    unreadNotifications: Int,
    onUpdate: (Long, PlayerEdit, (FormErrors) -> Unit, () -> Unit) -> Unit,
    onDelete: (Long, () -> Unit, (String) -> Unit) -> Unit
) {
    val admin = role == ActiveSession.Administrator
    var editing by remember { mutableStateOf<PlayerEntity?>(null) }
    var deleting by remember { mutableStateOf<PlayerEntity?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text(if (admin) "Panel Administrador" else "Panel de Contenido") },
            actions = { IconButton(onClick = onLogout) { Icon(Icons.Default.Logout, "Cerrar sesión") } }
        )
    }) { padding ->
        if (admin) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Icon(Icons.Default.SupervisedUserCircle, null, tint = MaterialTheme.colorScheme.primary)
                    Text("Administración de jugadores", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Puedes editar o eliminar los perfiles registrados en este teléfono.")
                    Button(onClick = onOpenProfile) {
                        Icon(Icons.Default.Settings, null)
                        Text("  Mi perfil y configuración")
                    }
                    Button(onClick = onOpenNotifications) {
                        Icon(Icons.Default.Notifications, null)
                        Text("  Notificaciones ($unreadNotifications)")
                    }
                    Button(onClick = onOpenRetosOnline, modifier = Modifier.fillMaxWidth()) {
                        Text("Administrar retos remotos (Spring Boot)")
                    }
                    Button(onClick = onManagePlaces, modifier = Modifier.fillMaxWidth()) {
                        Text("Administrar lugares de Santiago")
                    }
                    Button(onClick = onManageCapsules, modifier = Modifier.fillMaxWidth()) {
                        Text("Gestionar y publicar cápsulas QR")
                    }
                    Button(onClick = onOpenMap) {
                        Icon(Icons.Default.LocationOn, null)
                        Text("  Consultar mapa de Santiago")
                    }
                    message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
                if (players.isEmpty()) item { Text("No hay jugadores registrados todavía.") }
                items(players, key = { it.id }) { player ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            AvatarFace(player.avatarId)
                            Column(Modifier.weight(1f)) {
                                Text(player.name, fontWeight = FontWeight.SemiBold)
                                Text("@${player.alias} · ${player.score} pts", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { editing = player }) { Icon(Icons.Default.Edit, "Editar") }
                            IconButton(onClick = { deleting = player }) { Icon(Icons.Default.Delete, "Eliminar") }
                        }
                    }
                }
                item { Button(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Volver a seleccionar jugador") } }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(Icons.Default.VideoLibrary, null, tint = MaterialTheme.colorScheme.primary)
                Text("¡Bienvenido, Contenido!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Sesión del rol GenCont iniciada correctamente.")
                Card {
                    Text("Crea y edita cápsulas educativas en borrador. Admin las revisa y publica para activar el QR.",
                        modifier = Modifier.padding(20.dp))
                }
                Button(onClick = onOpenRetosOnline, modifier = Modifier.fillMaxWidth()) {
                    Text("Retos remotos y clima (API REST)")
                }
                Button(onClick = onManageCapsules, modifier = Modifier.fillMaxWidth()) {
                    Text("Crear y editar cápsulas educativas")
                }
                Button(onClick = onOpenProfile) {
                    Icon(Icons.Default.Settings, null)
                    Text("  Mi perfil y configuración")
                }
                Button(onClick = onOpenNotifications) {
                    Icon(Icons.Default.Notifications, null)
                    Text("  Notificaciones ($unreadNotifications)")
                }
                Button(onClick = onOpenMap) {
                    Icon(Icons.Default.LocationOn, null)
                    Text("  Consultar mapa de Santiago")
                }
                Button(onClick = onLogout) { Text("Cambiar de cuenta") }
            }
        }
    }

    editing?.let { player ->
        EditPlayerDialog(
            player = player, busy = busy,
            onDismiss = { editing = null },
            onSave = { edit, errorCallback ->
                onUpdate(player.id, edit, errorCallback) { editing = null }
            }
        )
    }
    deleting?.let { player ->
        AlertDialog(
            onDismissRequest = { if (!busy) deleting = null },
            title = { Text("Eliminar jugador") },
            text = { Text("¿Eliminar definitivamente a ${player.name}? Se perderán sus datos locales.") },
            confirmButton = {
                TextButton(enabled = !busy, onClick = {
                    onDelete(player.id, { deleting = null }, { message = it; deleting = null })
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun EditPlayerDialog(
    player: PlayerEntity, busy: Boolean, onDismiss: () -> Unit,
    onSave: (PlayerEdit, (FormErrors) -> Unit) -> Unit
) {
    var name by rememberSaveable(player.id) { mutableStateOf(player.name) }
    var alias by rememberSaveable(player.id) { mutableStateOf(player.alias) }
    var avatar by rememberSaveable(player.id) { mutableIntStateOf(player.avatarId) }
    var errors by remember(player.id) { mutableStateOf(FormErrors()) }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("Editar jugador") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it; errors = errors.copy(name = null) },
                    label = { Text("Nombre") }, singleLine = true,
                    isError = errors.name != null, supportingText = { errors.name?.let { Text(it) } }
                )
                OutlinedTextField(
                    value = alias, onValueChange = { alias = it; errors = errors.copy(alias = null) },
                    label = { Text("Alias") }, singleLine = true,
                    isError = errors.alias != null, supportingText = { errors.alias?.let { Text(it) } }
                )
                Text("Avatar:")
                AvatarPicker(avatar) { avatar = it }
                errors.general?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(enabled = !busy, onClick = { onSave(PlayerEdit(name, alias, avatar)) { errors = it } }) {
                Text("Guardar")
            }
        },
        dismissButton = { TextButton(enabled = !busy, onClick = onDismiss) { Text("Cancelar") } }
    )
}
