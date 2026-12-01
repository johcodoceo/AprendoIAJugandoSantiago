package cl.triskeledu.aprendoia.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.triskeledu.aprendoia.data.remote.RetoRemoto
import cl.triskeledu.aprendoia.domain.RetoFormErrors
import cl.triskeledu.aprendoia.ui.viewmodel.RetosOnlineUiState

/** Vista independiente de las APIs: las pruebas instrumentadas la montan con estado ficticio. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RetosOnlineScreen(
    state: RetosOnlineUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onRefreshClima: () -> Unit,
    onSave: (Long?, String, String, String, Boolean, (RetoFormErrors) -> Unit, () -> Unit) -> Unit,
    onDelete: (Long) -> Unit
) {
    var editando by remember { mutableStateOf<RetoRemoto?>(null) }
    var editarDialogo by remember { mutableStateOf(false) }
    var porEliminar by remember { mutableStateOf<RetoRemoto?>(null) }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Retos en línea") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver") } },
            actions = {
                IconButton(onClick = onRetry, enabled = !state.cargando) { Icon(Icons.Default.Refresh, "Actualizar retos") }
            }
        )
    }, floatingActionButton = {
        FloatingActionButton(onClick = { editando = null; editarDialogo = true }, modifier = Modifier.testTag("crearReto")) {
            Icon(Icons.Default.Add, "Crear reto")
        }
    }) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().padding(inner).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            item {
                Text("Desafíos educativos de Santiago", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Los cambios se guardan en Spring Boot y se comparten entre dispositivos. Tu progreso QR permanece en Room.")
            }
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Clima actual de Santiago", style = MaterialTheme.typography.titleMedium)
                        when {
                            state.temperatura != null -> Text("${state.temperatura} °C · Datos públicos de Open-Meteo", modifier = Modifier.testTag("temperatura"))
                            state.errorClima != null -> Text(state.errorClima)
                            else -> Text("Consultando clima...")
                        }
                        TextButton(onClick = onRefreshClima) { Text("Actualizar clima externo") }
                    }
                }
            }
            if (state.cargando) item { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(Modifier.testTag("cargandoRetos"))
            } }
            state.error?.let { mensaje ->
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(mensaje, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("errorRetos"))
                            Button(onClick = onRetry) { Text("Reintentar") }
                        }
                    }
                }
            }
            if (!state.cargando && state.error == null && state.retos.isEmpty()) {
                item { Text("Todavía no hay retos. Crea uno para comenzar.") }
            }
            items(state.retos, key = { it.id }) { reto ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(reto.titulo, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text(reto.lugar, color = MaterialTheme.colorScheme.primary)
                        Text(reto.descripcion)
                        Text(if (reto.completado) "Estado: completado" else "Estado: pendiente")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(onClick = { editando = reto; editarDialogo = true }, enabled = !state.guardando) {
                                Icon(Icons.Default.Edit, null); Spacer(Modifier.width(4.dp)); Text("Editar")
                            }
                            OutlinedButton(onClick = { porEliminar = reto }, enabled = !state.guardando) {
                                Icon(Icons.Default.Delete, null); Spacer(Modifier.width(4.dp)); Text("Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }
    if (editarDialogo) {
        RetoEditDialog(
            original = editando,
            guardando = state.guardando,
            onDismiss = { editarDialogo = false },
            onSave = { id, titulo, descripcion, lugar, completado, onValidation ->
                onSave(id, titulo, descripcion, lugar, completado, onValidation) { editarDialogo = false }
            }
        )
    }
    porEliminar?.let { reto ->
        AlertDialog(
            onDismissRequest = { if (!state.guardando) porEliminar = null },
            title = { Text("Eliminar reto") },
            text = { Text("¿Eliminar '${reto.titulo}' de la base de datos del servidor?") },
            confirmButton = {
                TextButton(enabled = !state.guardando, onClick = { onDelete(reto.id); porEliminar = null }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { porEliminar = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun RetoEditDialog(
    original: RetoRemoto?,
    guardando: Boolean,
    onDismiss: () -> Unit,
    onSave: (Long?, String, String, String, Boolean, (RetoFormErrors) -> Unit) -> Unit
) {
    var titulo by remember(original?.id) { mutableStateOf(original?.titulo.orEmpty()) }
    var descripcion by remember(original?.id) { mutableStateOf(original?.descripcion.orEmpty()) }
    var lugar by remember(original?.id) { mutableStateOf(original?.lugar.orEmpty()) }
    var completado by remember(original?.id) { mutableStateOf(original?.completado ?: false) }
    var errors by remember(original?.id) { mutableStateOf(RetoFormErrors()) }
    AlertDialog(
        onDismissRequest = { if (!guardando) onDismiss() },
        title = { Text(if (original == null) "Crear reto" else "Editar reto") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(titulo, { titulo = it; errors = errors.copy(titulo = null) },
                    label = { Text("Título") }, singleLine = true, isError = errors.titulo != null,
                    supportingText = { errors.titulo?.let { Text(it) } })
                OutlinedTextField(descripcion, { descripcion = it; errors = errors.copy(descripcion = null) },
                    label = { Text("Descripción") }, maxLines = 3, isError = errors.descripcion != null,
                    supportingText = { errors.descripcion?.let { Text(it) } })
                OutlinedTextField(lugar, { lugar = it; errors = errors.copy(lugar = null) },
                    label = { Text("Lugar de Santiago") }, singleLine = true, isError = errors.lugar != null,
                    supportingText = { errors.lugar?.let { Text(it) } })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = completado, onCheckedChange = { completado = it })
                    Text("Reto completado")
                }
            }
        },
        confirmButton = {
            TextButton(enabled = !guardando, onClick = {
                onSave(original?.id, titulo, descripcion, lugar, completado) { errors = it }
            }) { Text(if (guardando) "Guardando..." else "Guardar") }
        },
        dismissButton = { TextButton(enabled = !guardando, onClick = onDismiss) { Text("Cancelar") } }
    )
}
