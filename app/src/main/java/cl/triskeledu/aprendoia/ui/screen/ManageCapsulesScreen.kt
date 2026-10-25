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
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.triskeledu.aprendoia.data.local.MapPointEntity
import cl.triskeledu.aprendoia.data.local.QrContentEntity
import cl.triskeledu.aprendoia.domain.CapsuleDraft

/** GenCont crea y edita borradores; solo Admin puede aprobar y generar un QR público. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageCapsulesScreen(
    isAdmin: Boolean, places: List<MapPointEntity>, contents: List<QrContentEntity>,
    busy: Boolean, message: String?, onBack: () -> Unit,
    onSave: (CapsuleDraft, (Map<String, String>) -> Unit, () -> Unit) -> Unit,
    onPublish: (Long, Boolean) -> Unit,
    onDelete: (Long) -> Unit,
    onQr: (Long) -> Unit,
    onPreview: (Long) -> Unit
) {
    var editingId by remember { mutableStateOf<Long?>(null) }
    var deleteCandidate by remember { mutableStateOf<Long?>(null) }
    Scaffold(topBar = {
        TopAppBar(title = { Text("Cápsulas educativas") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver") } })
    }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text(if (isAdmin) "Publicación y códigos QR" else "Creación de contenidos",
                    style = MaterialTheme.typography.titleLarge)
                Text(if (isAdmin) "Aprueba borradores para habilitar sus códigos QR." else
                    "Prepara videos para cada lugar. Admin revisará y publicará el QR.")
                Text("Al editar una cápsula, tendrás que imprimir de nuevo su QR: los códigos antiguos pueden dejar de coincidir.",
                    style = MaterialTheme.typography.bodySmall)
                message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
            }
            items(places, key = { it.id }) { point ->
                val capsule = contents.firstOrNull { it.pointId == point.id }
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(point.title, style = MaterialTheme.typography.titleMedium)
                        if (capsule == null) Text("Sin cápsula asignada")
                        else {
                            Text(capsule.videoTitle)
                            Text("${capsule.topic} · ${capsule.author}", style = MaterialTheme.typography.bodySmall)
                            Text(if (capsule.published) "PUBLICADO" else "BORRADOR",
                                color = if (capsule.published) MaterialTheme.colorScheme.primary else
                                    MaterialTheme.colorScheme.secondary)
                        }
                        if (capsule == null || !capsule.published) {
                            Button(onClick = { editingId = point.id }, enabled = !busy) {
                                Text(if (capsule == null) "Crear cápsula" else "Editar borrador")
                            }
                        }
                        if (capsule != null) {
                            OutlinedButton(onClick = { onPreview(point.id) }) {
                                Icon(Icons.Default.PlayCircle, null)
                                Text(" Ver video")
                            }
                            if (isAdmin) {
                                Button(onClick = { onPublish(point.id, !capsule.published) }, enabled = !busy) {
                                    Text(if (capsule.published) "Retirar publicación" else "Publicar y habilitar QR")
                                }
                                if (capsule.published) OutlinedButton(onClick = { onQr(point.id) }) {
                                    Text("Ver / guardar código QR")
                                }
                                if (!capsule.published && point.id > 6L) TextButton(
                                    onClick = { deleteCandidate = point.id }, enabled = !busy
                                ) { Text("Eliminar borrador") }
                                if (!capsule.published && point.id <= 6L) Text(
                                    "Cápsula inicial protegida: se puede editar o dejar sin publicar.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    editingId?.let { pointId ->
        val previous = contents.firstOrNull { it.pointId == pointId }
        CapsuleFormDialog(pointId, previous, busy, onDismiss = { editingId = null },
            onSave = { draft, onError -> onSave(draft, onError) { editingId = null } })
    }
    deleteCandidate?.let { id ->
        AlertDialog(onDismissRequest = { deleteCandidate = null }, title = { Text("Eliminar borrador") },
            text = { Text("Solo se eliminará si no tiene descubrimientos ni videos vistos.") },
            confirmButton = { TextButton(enabled = !busy, onClick = {
                onDelete(id); deleteCandidate = null
            }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { deleteCandidate = null }) { Text("Cancelar") } })
    }
}

@Composable
private fun CapsuleFormDialog(
    pointId: Long, previous: QrContentEntity?, busy: Boolean, onDismiss: () -> Unit,
    onSave: (CapsuleDraft, (Map<String, String>) -> Unit) -> Unit
) {
    var title by rememberSaveable(pointId) { mutableStateOf(previous?.videoTitle.orEmpty()) }
    var url by rememberSaveable(pointId) { mutableStateOf(previous?.videoUrl.orEmpty()) }
    var topic by rememberSaveable(pointId) { mutableStateOf(previous?.topic ?: "Inteligencia Artificial") }
    var author by rememberSaveable(pointId) { mutableStateOf(previous?.author ?: "GenCont") }
    var errors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    AlertDialog(onDismissRequest = onDismiss,
        title = { Text(if (previous == null) "Crear cápsula" else "Editar borrador") },
        text = {
            Column(Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(title, { title = it; errors = errors - "title" },
                    label = { Text("Nombre del video") }, singleLine = true,
                    isError = errors["title"] != null,
                    supportingText = { errors["title"]?.let { Text(it) } })
                OutlinedTextField(url, { url = it; errors = errors - "url" },
                    label = { Text("URL YouTube o MP4 HTTPS") }, minLines = 2, maxLines = 2,
                    isError = errors["url"] != null,
                    supportingText = { errors["url"]?.let { Text(it) } })
                OutlinedTextField(topic, { topic = it; errors = errors - "topic" },
                    label = { Text("Tema IA") }, singleLine = true,
                    isError = errors["topic"] != null,
                    supportingText = { errors["topic"]?.let { Text(it) } })
                OutlinedTextField(author, { author = it; errors = errors - "author" },
                    label = { Text("Autor") }, singleLine = true,
                    isError = errors["author"] != null,
                    supportingText = { errors["author"]?.let { Text(it) } })
            }
        },
        confirmButton = { TextButton(enabled = !busy, onClick = {
            onSave(CapsuleDraft(pointId, title, url, topic, author)) { errors = it }
        }) { Text("Guardar borrador") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}
