package cl.triskeledu.aprendoia.ui.screen

import cl.triskeledu.aprendoia.ui.components.AppSecondaryButton as OutlinedButton
import cl.triskeledu.aprendoia.ui.components.AppPrimaryButton as Button
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import cl.triskeledu.aprendoia.data.local.PlayerEntity
import cl.triskeledu.aprendoia.domain.FormErrors
import cl.triskeledu.aprendoia.domain.PasswordChangeErrors
import cl.triskeledu.aprendoia.domain.PasswordChangeInput
import cl.triskeledu.aprendoia.domain.PlayerEdit
import cl.triskeledu.aprendoia.ui.components.AvatarFace
import cl.triskeledu.aprendoia.ui.components.AvatarPicker
import cl.triskeledu.aprendoia.ui.components.PlayerBottomNavigation
import cl.triskeledu.aprendoia.ui.components.PlayerTab
import cl.triskeledu.aprendoia.ui.viewmodel.ActiveSession
import cl.triskeledu.aprendoia.ui.viewmodel.ProfileSettingsUiState

/** Pantalla 15: datos editables del jugador + estadísticas + preferencias y permisos nativos. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    player: PlayerEntity,
    busy: Boolean,
    settings: ProfileSettingsUiState,
    onSaveProfile: (PlayerEdit, (FormErrors) -> Unit, () -> Unit) -> Unit,
    onChangePassword: (PasswordChangeInput, (PasswordChangeErrors) -> Unit, () -> Unit) -> Unit,
    onNotificationChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onHome: () -> Unit,
    onMap: () -> Unit,
    onScanner: () -> Unit,
    onCollection: () -> Unit
) {
    var name by rememberSaveable(player.id) { mutableStateOf(player.name) }
    var alias by rememberSaveable(player.id) { mutableStateOf(player.alias) }
    var email by rememberSaveable(player.id) { mutableStateOf(player.email) }
    var phone by rememberSaveable(player.id) { mutableStateOf(player.phone) }
    var address by rememberSaveable(player.id) { mutableStateOf(player.address) }
    var avatar by rememberSaveable(player.id) { mutableIntStateOf(player.avatarId) }
    var errors by remember(player.id) { mutableStateOf(FormErrors()) }
    var notice by rememberSaveable(player.id) { mutableStateOf("") }
    var showPasswordForm by rememberSaveable(player.id) { mutableStateOf(false) }
    // No almacenar contraseñas escritas en SavedState (rotación / recreación de proceso).
    var currentPassword by remember(player.id) { mutableStateOf("") }
    var nextPassword by remember(player.id) { mutableStateOf("") }
    var confirmPassword by remember(player.id) { mutableStateOf("") }
    var passwordErrors by remember(player.id) { mutableStateOf(PasswordChangeErrors()) }
    var confirmLogout by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mi perfil y configuración") }, navigationIcon = {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver") }
        }) },
        bottomBar = { PlayerBottomNavigation(PlayerTab.PROFILE, onHome, onMap, onScanner, onCollection, {}) }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AvatarFace(player.avatarId)
                Column {
                    Text(player.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("@${player.alias} · Jugador", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Mis estadísticas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${player.score} puntos")
                        Text("${player.qrFound} QR encontrados")
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${player.videosSeen} videos")
                        Text("${player.selfiesCompleted} selfies")
                    }
                }
            }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Edit, null, tint = MaterialTheme.colorScheme.primary)
                        Text("  Editar mis datos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    OutlinedTextField(
                        value = name, onValueChange = { name = it; errors = errors.copy(name = null, general = null); notice = "" },
                        label = { Text("Nombre") }, leadingIcon = { Icon(Icons.Default.Person, null) },
                        isError = errors.name != null, supportingText = { errors.name?.let { Text(it) } },
                        singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = alias, onValueChange = { alias = it; errors = errors.copy(alias = null, general = null); notice = "" },
                        label = { Text("Alias") }, leadingIcon = { Icon(Icons.Default.Badge, null) },
                        isError = errors.alias != null, supportingText = { errors.alias?.let { Text(it) } },
                        singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(value = email, onValueChange = { email = it; errors = errors.copy(email = null) },
                        label = { Text("Correo electrónico") }, modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Email, null) },
                        isError = errors.email != null, supportingText = { errors.email?.let { Text(it) } }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it; errors = errors.copy(phone = null) },
                        label = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Phone, null) },
                        isError = errors.phone != null, supportingText = { errors.phone?.let { Text(it) } }, singleLine = true)
                    OutlinedTextField(value = address, onValueChange = { address = it; errors = errors.copy(address = null) },
                        label = { Text("Dirección (opcional)") }, modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Place, null) },
                        isError = errors.address != null, supportingText = { errors.address?.let { Text(it) } })
                    Text("Selecciona un avatar", fontWeight = FontWeight.SemiBold)
                    AvatarPicker(avatar) { avatar = it; notice = "" }
                    errors.avatar?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    errors.general?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    AnimatedVisibility(notice.isNotBlank()) {
                        Text(notice, color = MaterialTheme.colorScheme.primary)
                    }
                    Button(
                        onClick = {
                            onSaveProfile(PlayerEdit(name, alias, avatar, email, phone, address), { errors = it }) {
                                errors = FormErrors()
                                notice = "Perfil guardado correctamente en SQLite."
                            }
                        }, enabled = !busy, modifier = Modifier.fillMaxWidth()
                    ) {
                        if (busy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        else Icon(Icons.Default.Save, null)
                        Text("  Guardar cambios")
                    }
                }
            }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(16.dp).animateContentSize(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("Seguridad de la cuenta", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Tu contraseña de jugador puede modificarse sin perder los descubrimientos.",
                        style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(onClick = { showPasswordForm = !showPasswordForm }) {
                        Icon(Icons.Default.Lock, null)
                        Text(if (showPasswordForm) "  Ocultar formulario" else "  Cambiar contraseña")
                    }
                    AnimatedVisibility(showPasswordForm) {
                        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            OutlinedTextField(
                                currentPassword, { currentPassword = it; passwordErrors = passwordErrors.copy(current = null) },
                                label = { Text("Contraseña actual") }, visualTransformation = PasswordVisualTransformation(),
                                isError = passwordErrors.current != null,
                                supportingText = { passwordErrors.current?.let { Text(it) } },
                                modifier = Modifier.fillMaxWidth(), singleLine = true
                            )
                            OutlinedTextField(
                                nextPassword, { nextPassword = it; passwordErrors = passwordErrors.copy(newPassword = null) },
                                label = { Text("Nueva contraseña") }, visualTransformation = PasswordVisualTransformation(),
                                isError = passwordErrors.newPassword != null,
                                supportingText = { passwordErrors.newPassword?.let { Text(it) } },
                                modifier = Modifier.fillMaxWidth(), singleLine = true
                            )
                            OutlinedTextField(
                                confirmPassword, { confirmPassword = it; passwordErrors = passwordErrors.copy(confirmation = null) },
                                label = { Text("Confirmar nueva contraseña") }, visualTransformation = PasswordVisualTransformation(),
                                isError = passwordErrors.confirmation != null,
                                supportingText = { passwordErrors.confirmation?.let { Text(it) } },
                                modifier = Modifier.fillMaxWidth(), singleLine = true
                            )
                            passwordErrors.general?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                            Button(enabled = !busy, modifier = Modifier.fillMaxWidth(), onClick = {
                                onChangePassword(
                                    PasswordChangeInput(currentPassword, nextPassword, confirmPassword),
                                    { passwordErrors = it }
                                ) {
                                    currentPassword = ""; nextPassword = ""; confirmPassword = ""
                                    passwordErrors = PasswordChangeErrors()
                                    showPasswordForm = false
                                    notice = "Contraseña actualizada."
                                }
                            }) { Text("Actualizar contraseña") }
                        }
                    }
                }
            }
            NotificationPreferenceCard(settings, onNotificationChange)
            PermissionsCard()
            OutlinedButton(onClick = { confirmLogout = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Logout, null)
                Text("  Cerrar sesión y cambiar de jugador")
            }
        }
    }
    if (confirmLogout) {
        LogoutConfirmDialog(onDismiss = { confirmLogout = false }, onConfirm = onLogout)
    }
}

/** Los roles de personal mantienen credenciales fijas conforme al caso académico. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffProfileScreen(
    role: ActiveSession,
    settings: ProfileSettingsUiState,
    onNotificationChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val isAdmin = role == ActiveSession.Administrator
    val label = if (isAdmin) "Administrador" else "Creador de contenido"
    val alias = if (isAdmin) "Admin" else "GenCont"
    var confirmLogout by rememberSaveable { mutableStateOf(false) }
    Scaffold(topBar = {
        TopAppBar(title = { Text("Perfil y configuración") }, navigationIcon = {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver") }
        })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)) {
            Icon(Icons.Default.Settings, null, modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Nombre: $label")
                    Text("Alias: $alias")
                    Text("Cuenta académica predefinida: no editable desde el perfil.",
                        style = MaterialTheme.typography.bodySmall)
                }
            }
            NotificationPreferenceCard(settings, onNotificationChange)
            PermissionsCard()
            OutlinedButton(onClick = { confirmLogout = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Logout, null)
                Text("  Cerrar sesión")
            }
        }
    }
    if (confirmLogout) LogoutConfirmDialog({ confirmLogout = false }, onLogout)
}

@Composable
private fun NotificationPreferenceCard(settings: ProfileSettingsUiState, onChange: (Boolean) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.NotificationsActive, null, tint = MaterialTheme.colorScheme.primary)
                Text("  Preferencias de notificaciones", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold)
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Recibir novedades y desafíos", modifier = Modifier.weight(1f))
                if (settings.loading || settings.saving) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                Switch(checked = settings.notificationsEnabled, onCheckedChange = onChange,
                    enabled = !settings.loading && !settings.saving)
            }
            Text("Esta elección se guarda por cuenta en SQLite. Las notificaciones push reales se integrarán en una etapa posterior.",
                style = MaterialTheme.typography.bodySmall)
            settings.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
private fun PermissionsCard() {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var updated by remember { mutableIntStateOf(0) }
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) updated++
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        updated++
    }
    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        updated++
    }
    // updated fuerza la lectura tras volver desde el sistema; no pedimos permisos automáticamente.
    @Suppress("UNUSED_VARIABLE") val refresh = updated
    val cameraAllowed = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    val fineAllowed = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarseAllowed = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val locationStatus = when {
        fineAllowed -> "Ubicación precisa permitida"
        coarseAllowed -> "Ubicación aproximada permitida"
        else -> "Ubicación no permitida"
    }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Permisos del dispositivo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("La aplicación solicita acceso solo cuando lo necesitas.", style = MaterialTheme.typography.bodySmall)
            HorizontalDivider()
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Cámara")
                    Text(if (cameraAllowed) "Permiso concedido" else "Permiso no concedido",
                        style = MaterialTheme.typography.bodySmall)
                }
                OutlinedButton(onClick = { cameraLauncher.launch(Manifest.permission.CAMERA) }) {
                    Icon(Icons.Default.CameraAlt, null)
                    Text("  Revisar")
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Ubicación")
                    Text(locationStatus, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedButton(onClick = {
                    locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION))
                }) {
                    Icon(Icons.Default.Place, null)
                    Text("  Revisar")
                }
            }
            Text("Para revocar permisos o cambiar precisión, usa los ajustes del dispositivo.",
                style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = {
                val uri = Uri.fromParts("package", context.packageName, null)
                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri))
            }) { Text("Abrir ajustes de esta aplicación") }
        }
    }
}

@Composable
private fun LogoutConfirmDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Cerrar sesión") },
        text = { Text("Volverás a la selección de jugadores. Los datos permanecerán guardados.") },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Cerrar sesión") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}
