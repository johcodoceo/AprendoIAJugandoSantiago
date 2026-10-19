package cl.triskeledu.aprendoia.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import cl.triskeledu.aprendoia.domain.FormErrors
import cl.triskeledu.aprendoia.domain.PlayerDraft
import cl.triskeledu.aprendoia.ui.components.AvatarFace
import cl.triskeledu.aprendoia.ui.components.AvatarPicker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    busy: Boolean,
    onBack: () -> Unit,
    onRegister: (PlayerDraft, (FormErrors) -> Unit) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var alias by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var avatar by rememberSaveable { mutableIntStateOf(0) }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var errors by remember { mutableStateOf(FormErrors()) }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Crear nuevo jugador") }, navigationIcon = {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver") }
        })
    }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AvatarFace(avatar)
            Text("Tu aventura empieza aquí", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Cada jugador guarda sus propios puntos y descubrimientos.", style = MaterialTheme.typography.bodyMedium)
            OutlinedTextField(
                value = name, onValueChange = { name = it; errors = errors.copy(name = null, general = null) },
                label = { Text("Nombre") }, leadingIcon = { Icon(Icons.Default.Person, null) },
                isError = errors.name != null, supportingText = { errors.name?.let { Text(it) } },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = alias, onValueChange = { alias = it; errors = errors.copy(alias = null, general = null) },
                label = { Text("Alias") }, leadingIcon = { Icon(Icons.Default.Badge, null) },
                isError = errors.alias != null, supportingText = { errors.alias?.let { Text(it) } },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = password, onValueChange = { password = it; errors = errors.copy(password = null, general = null) },
                label = { Text("Contraseña") }, leadingIcon = { Icon(Icons.Default.Lock, null) },
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility, "Mostrar u ocultar contraseña")
                    }
                },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                isError = errors.password != null, supportingText = { errors.password?.let { Text(it) } },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(4.dp))
            Text("Selecciona tu avatar", modifier = Modifier.fillMaxWidth(), fontWeight = FontWeight.SemiBold)
            AvatarPicker(avatar) { avatar = it }
            errors.general?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    onRegister(PlayerDraft(name, alias, password, avatar)) { errors = it }
                }, enabled = !busy,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (busy) CircularProgressIndicator(modifier = Modifier.height(20.dp), strokeWidth = 2.dp)
                else Text("Crear jugador")
            }
        }
    }
}
