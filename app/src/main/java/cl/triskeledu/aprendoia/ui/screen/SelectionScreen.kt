package cl.triskeledu.aprendoia.ui.screen

import cl.triskeledu.aprendoia.ui.components.AppPrimaryButton as Button
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import cl.triskeledu.aprendoia.data.local.PlayerEntity
import cl.triskeledu.aprendoia.ui.components.AvatarFace

private data class SelectionTarget(val title: String, val alias: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectionScreen(
    players: List<PlayerEntity>, busy: Boolean,
    onRegister: () -> Unit,
    onLogin: (String, String, (String) -> Unit) -> Unit
) {
    var selected by remember { mutableStateOf<SelectionTarget?>(null) }
    var password by rememberSaveable { mutableStateOf("") }
    var loginError by remember { mutableStateOf<String?>(null) }

    Scaffold(topBar = { TopAppBar(title = { Text("Selecciona tu jugador") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(Modifier.fillMaxWidth().padding(top = 8.dp), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.fillMaxWidth().background(Brush.horizontalGradient(
                        listOf(Color(0xFF3258E8), Color(0xFF008B97)))).padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("Elige tu aventura", color = Color.White,
                            fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
                        Text("Accede como jugador o gestiona el contenido del proyecto.",
                            style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = .92f))
                    }
                }
                Text("Accesos del proyecto", style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 13.dp), fontWeight = FontWeight.Bold)
                Text("Las cuentas del equipo están predefinidas.", style = MaterialTheme.typography.bodySmall)
            }
            item {
                SelectionCard("Administrador", "Admin", "Gestionar jugadores", null,
                    onClick = { selected = SelectionTarget("Administrador", "Admin"); password = ""; loginError = null },
                    icon = { Icon(Icons.Default.AdminPanelSettings, null) })
            }
            item {
                SelectionCard("Contenido", "GenCont", "Creador de contenido", null,
                    onClick = { selected = SelectionTarget("Contenido", "GenCont"); password = ""; loginError = null },
                    icon = { Icon(Icons.Default.VideoLibrary, null) })
            }
            item {
                Text("Jugadores registrados", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 10.dp))
            }
            if (players.isEmpty()) item {
                Text("Todavía no hay jugadores. ¡Crea el primero!", style = MaterialTheme.typography.bodyMedium)
            }
            items(players, key = { it.id }) { player ->
                SelectionCard(player.name, player.alias, "${player.score} puntos", player.avatarId,
                    onClick = { selected = SelectionTarget(player.name, player.alias); password = ""; loginError = null },
                    icon = { Icon(Icons.Default.Person, null) })
            }
            item {
                Button(onClick = onRegister, modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
                    Icon(Icons.Default.Add, null)
                    Spacer(Modifier.padding(4.dp))
                    Text("Crear nuevo jugador")
                }
            }
        }
    }

    selected?.let { target ->
        AlertDialog(
            onDismissRequest = { if (!busy) selected = null },
            title = { Text("Ingresar como ${target.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Alias: ${target.alias}")
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; loginError = null },
                        label = { Text("Contraseña") },
                        singleLine = true, visualTransformation = PasswordVisualTransformation(),
                        leadingIcon = { Icon(Icons.Default.Lock, null) },
                        isError = loginError != null,
                        supportingText = { loginError?.let { Text(it) } }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { onLogin(target.alias, password) { loginError = it } }, enabled = !busy) {
                    Text("Ingresar")
                }
            },
            dismissButton = { TextButton(onClick = { selected = null }, enabled = !busy) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun SelectionCard(
    name: String, alias: String, details: String, avatarId: Int?, onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Card(onClick = onClick, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            if (avatarId != null) AvatarFace(avatarId) else icon()
            Column(modifier = Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.Bold)
                Text("@$alias · $details", style = MaterialTheme.typography.bodySmall)
            }
            Text("→", color = MaterialTheme.colorScheme.primary)
        }
    }
}
