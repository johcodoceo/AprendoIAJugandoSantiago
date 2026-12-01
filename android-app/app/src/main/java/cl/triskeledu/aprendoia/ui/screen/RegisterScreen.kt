package cl.triskeledu.aprendoia.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import cl.triskeledu.aprendoia.domain.FormErrors
import cl.triskeledu.aprendoia.domain.PlayerDraft
import cl.triskeledu.aprendoia.ui.components.AvatarFace
import cl.triskeledu.aprendoia.ui.components.AvatarPicker
import cl.triskeledu.aprendoia.ui.components.AdventureButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(busy: Boolean, onBack: () -> Unit, onRegister: (PlayerDraft, (FormErrors) -> Unit) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var alias by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var avatar by rememberSaveable { mutableIntStateOf(0) }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var errors by remember { mutableStateOf(FormErrors()) }
    var headerVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { headerVisible = true }

    Scaffold(topBar = { TopAppBar(title = { Text("Crea tu jugador") }, navigationIcon = {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver") }
    }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            AnimatedVisibility(headerVisible,
                enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 3 }) {
                Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
                    Column(Modifier.fillMaxWidth().background(Brush.horizontalGradient(
                        listOf(Color(0xFF3258E8), Color(0xFF7048C7)))).padding(19.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        AvatarFace(avatar)
                        Text("¡Empieza tu aventura!", style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text("Crea tu perfil, descubre Santiago y suma recompensas.",
                            color = Color.White.copy(alpha = .92f),
                            style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            ElevatedCard(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(name, { name = it; errors = errors.copy(name = null) }, modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nombre completo *") }, leadingIcon = { Icon(Icons.Default.Person, null) },
                        isError = errors.name != null, supportingText = { errors.name?.let { Text(it) } }, singleLine = true)
                    OutlinedTextField(alias, { alias = it; errors = errors.copy(alias = null) }, modifier = Modifier.fillMaxWidth(),
                        label = { Text("Alias del jugador *") }, leadingIcon = { Icon(Icons.Default.Badge, null) },
                        isError = errors.alias != null, supportingText = { errors.alias?.let { Text(it) } }, singleLine = true)
                    OutlinedTextField(email, { email = it; errors = errors.copy(email = null) }, modifier = Modifier.fillMaxWidth(),
                        label = { Text("Correo electrónico *") }, leadingIcon = { Icon(Icons.Default.Email, null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = errors.email != null, supportingText = { errors.email?.let { Text(it) } }, singleLine = true)
                    OutlinedTextField(phone, { phone = it; errors = errors.copy(phone = null) }, modifier = Modifier.fillMaxWidth(),
                        label = { Text("Teléfono *") }, leadingIcon = { Icon(Icons.Default.Phone, null) },
                        placeholder = { Text("+56 9 1234 5678") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = errors.phone != null, supportingText = { errors.phone?.let { Text(it) } }, singleLine = true)
                    OutlinedTextField(address, { address = it; errors = errors.copy(address = null) }, modifier = Modifier.fillMaxWidth(),
                        label = { Text("Dirección (opcional)") }, leadingIcon = { Icon(Icons.Default.Home, null) },
                        isError = errors.address != null, supportingText = { errors.address?.let { Text(it) } }, maxLines = 2)
                    OutlinedTextField(password, { password = it; errors = errors.copy(password = null) }, modifier = Modifier.fillMaxWidth(),
                        label = { Text("Contraseña *") }, leadingIcon = { Icon(Icons.Default.Lock, null) },
                        trailingIcon = { IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility, "Ver contraseña")
                        } },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        isError = errors.password != null, supportingText = { errors.password?.let { Text(it) } }, singleLine = true)
                }
            }
            Text("Elige tu avatar", style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth())
            AvatarPicker(avatar) { avatar = it }
            Text("* Campos obligatorios · La dirección es opcional.", style = MaterialTheme.typography.labelSmall)
            errors.general?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            AdventureButton("Crear jugador y comenzar", onClick = {
                onRegister(PlayerDraft(name, alias, password, avatar, email, phone, address)) { errors = it }
            }, enabled = !busy, modifier = Modifier.fillMaxWidth())
        }
    }
}
