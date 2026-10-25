package cl.triskeledu.aprendoia.ui.screen

import cl.triskeledu.aprendoia.ui.components.AppSecondaryButton as OutlinedButton
import cl.triskeledu.aprendoia.ui.components.AppPrimaryButton as Button
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.triskeledu.aprendoia.data.local.MapPointEntity
import cl.triskeledu.aprendoia.domain.PlaceDraft
import java.util.Locale

/** Panel exclusivamente de Administrador. El listado se actualiza automáticamente por Room Flow. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagePlacesScreen(
    places: List<MapPointEntity>, busy: Boolean, message: String?,
    onBack: () -> Unit,
    onSave: (Long?, PlaceDraft, (Map<String, String>) -> Unit, () -> Unit) -> Unit,
    onDelete: (Long) -> Unit,
    onOpenCapsules: () -> Unit
) {
    var editing by remember { mutableStateOf<MapPointEntity?>(null) }
    var newPlace by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<MapPointEntity?>(null) }
    Scaffold(topBar = {
        TopAppBar(title = { Text("Administrar lugares") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver") } })
    }) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Puntos georreferenciados de Santiago", style = MaterialTheme.typography.titleLarge)
                Text("Los lugares se almacenan en SQLite y aparecen automáticamente en el mapa.",
                    style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Button(onClick = { newPlace = true }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                    Text("+ Registrar lugar")
                }
                OutlinedButton(onClick = onOpenCapsules, modifier = Modifier.fillMaxWidth()) {
                    Text("Administrar cápsulas educativas")
                }
                message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
            }
            items(places, key = { it.id }) { item ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Place, null)
                            Text(item.title, style = MaterialTheme.typography.titleMedium)
                        }
                        Text(item.description, maxLines = 3, style = MaterialTheme.typography.bodySmall)
                        Text("${if (item.touristSpot) "Turístico" else "Cultural"} · " +
                            String.format(Locale.US, "%.5f, %.5f", item.latitude, item.longitude))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { editing = item }, enabled = !busy) {
                                Icon(Icons.Default.Edit, null)
                                Text(" Editar")
                            }
                            if (item.id > 6) {
                                TextButton(onClick = { deleting = item }, enabled = !busy) {
                                    Icon(Icons.Default.Delete, null)
                                    Text(" Eliminar")
                                }
                            } else Text("Demo protegida", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
    if (newPlace || editing != null) {
        PlaceFormDialog(editing, busy, onDismiss = { newPlace = false; editing = null },
            onSave = { draft, onError ->
                onSave(editing?.id, draft, onError) { editing = null; newPlace = false }
            })
    }
    deleting?.let { place ->
        AlertDialog(onDismissRequest = { deleting = null }, title = { Text("Eliminar lugar") },
            text = { Text("¿Eliminar ${place.title}? Si tiene descubrimientos o selfies, se rechazará el borrado para proteger el historial.") },
            confirmButton = { TextButton(enabled = !busy, onClick = {
                onDelete(place.id); deleting = null
            }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancelar") } })
    }
}

@Composable
private fun PlaceFormDialog(
    existing: MapPointEntity?, busy: Boolean, onDismiss: () -> Unit,
    onSave: (PlaceDraft, (Map<String, String>) -> Unit) -> Unit
) {
    var name by rememberSaveable(existing?.id) { mutableStateOf(existing?.title.orEmpty()) }
    var description by rememberSaveable(existing?.id) { mutableStateOf(existing?.description.orEmpty()) }
    var latitude by rememberSaveable(existing?.id) { mutableStateOf(existing?.latitude?.toString().orEmpty()) }
    var longitude by rememberSaveable(existing?.id) { mutableStateOf(existing?.longitude?.toString().orEmpty()) }
    var tourist by rememberSaveable(existing?.id) { mutableStateOf(existing?.touristSpot ?: false) }
    var errors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (existing == null) "Nuevo lugar" else "Editar lugar") },
        text = {
            Column(Modifier.heightIn(max = 470.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(name, { name = it; errors = errors - "title" },
                    label = { Text("Nombre") }, singleLine = true, isError = errors["title"] != null,
                    supportingText = { errors["title"]?.let { Text(it) } })
                OutlinedTextField(description, { description = it; errors = errors - "description" },
                    label = { Text("Descripción") }, minLines = 2, maxLines = 3,
                    isError = errors["description"] != null,
                    supportingText = { errors["description"]?.let { Text(it) } })
                OutlinedTextField(latitude, { latitude = it; errors = errors - "latitude" },
                    label = { Text("Latitud (ej. -33.44)") }, singleLine = true,
                    isError = errors["latitude"] != null,
                    supportingText = { errors["latitude"]?.let { Text(it) } })
                OutlinedTextField(longitude, { longitude = it; errors = errors - "longitude" },
                    label = { Text("Longitud (ej. -70.65)") }, singleLine = true,
                    isError = errors["longitude"] != null,
                    supportingText = { errors["longitude"]?.let { Text(it) } })
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Checkbox(checked = tourist, onCheckedChange = { tourist = it })
                    Text("Hito turístico (+100 por selfie válida)")
                }
            }
        },
        confirmButton = { TextButton(enabled = !busy, onClick = {
            onSave(PlaceDraft(name, description, latitude, longitude, tourist)) { errors = it }
        }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}
