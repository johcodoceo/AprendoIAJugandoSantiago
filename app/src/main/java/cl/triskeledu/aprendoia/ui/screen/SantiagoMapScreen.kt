package cl.triskeledu.aprendoia.ui.screen

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.QrCodeScanner
import java.util.Locale
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import cl.triskeledu.aprendoia.data.local.MapPointEntity
import cl.triskeledu.aprendoia.ui.components.PlacePhoto
import cl.triskeledu.aprendoia.domain.GeoDistance
import cl.triskeledu.aprendoia.ui.components.PlayerBottomNavigation
import cl.triskeledu.aprendoia.ui.components.PlayerTab
import cl.triskeledu.aprendoia.platform.DeviceLocation
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.BoundingBox
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

private val centerSantiago = GeoPoint(-33.4392, -70.6490)
// Área de exploración: impide arrastrar el mapa a lugares lejanos o fuera del contenedor.
private val santiagoBounds = BoundingBox(-33.25, -70.45, -33.65, -70.93)
private fun inSantiago(lat: Double, lon: Double) =
    lat in santiagoBounds.latSouth..santiagoBounds.latNorth &&
        lon in santiagoBounds.lonWest..santiagoBounds.lonEast

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SantiagoMapScreen(
    points: List<MapPointEntity>,
    discoveredPointIds: Set<Long>,
    showPlayerNav: Boolean,
    onBack: () -> Unit,
    onOpenPoint: (Long) -> Unit,
    onOpenScanner: () -> Unit,
    onHome: () -> Unit,
    onCollection: () -> Unit,
    onProfile: () -> Unit
) {
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    var location by remember { mutableStateOf<Location?>(null) }
    var locationMessage by remember { mutableStateOf<String?>(null) }
    var locationError by remember { mutableStateOf(false) }
    val pendingRequest = remember { mutableStateOf<(() -> Unit)?>(null) }

    val map = remember(context) {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(14.2)
            controller.setCenter(centerSantiago)
            setMinZoomLevel(12.0)
            setMaxZoomLevel(18.5)
            setScrollableAreaLimitDouble(santiagoBounds)
            setHorizontalMapRepetitionEnabled(false)
            setVerticalMapRepetitionEnabled(false)
            // La vista nativa no puede dibujar fuera de sus propios bordes redondeados.
            clipToOutline = true
        }
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, map) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> map.onResume()
                Lifecycle.Event.ON_PAUSE -> map.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        map.onResume()
        onDispose {
            pendingRequest.value?.invoke()
            lifecycleOwner.lifecycle.removeObserver(observer)
            map.onPause()
            map.onDetach()
        }
    }

    fun findMe() {
        pendingRequest.value?.invoke()
        locationMessage = "Buscando ubicación del dispositivo…"
        locationError = false
        pendingRequest.value = DeviceLocation.requestOnce(context, onStatus = { locationMessage = it }) { result, error ->
            location = result
            locationError = error != null
            locationMessage = error ?: if (result == null) "Todavía no se obtuvo una ubicación." else
                "Posición recibida: %.4f, %.4f · precisión aproximada ±%.0f m%s".format(
                    Locale.US, result.latitude, result.longitude, result.accuracy,
                    if (result.isFromMockProvider) " · simulada" else ""
                )
            if (result != null) {
                if (inSantiago(result.latitude, result.longitude)) {
                    map.controller.animateTo(GeoPoint(result.latitude, result.longitude))
                    map.controller.setZoom(15.0)
                } else {
                    locationMessage = "GPS correcto: %.4f, %.4f. Estás fuera del mapa de Santiago; toca 'Volver a Santiago'.".format(
                        Locale.US, result.latitude, result.longitude)
                }
            }
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.any { it }) findMe()
        else {
            locationError = true
            locationMessage = "Permiso denegado. Puedes seguir usando el mapa sin GPS."
        }
    }
    fun requestMyLocation() {
        if (DeviceLocation.hasPermission(context)) findMe()
        else permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }

    val visiblePoints = remember(points, query) {
        points.filter { it.title.contains(query.trim(), ignoreCase = true) ||
            it.description.contains(query.trim(), ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mapa de Santiago") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Volver") } },
                actions = { IconButton(onClick = { requestMyLocation() }) { Icon(Icons.Default.MyLocation, "Mi ubicación") } }
            )
        },
        bottomBar = {
            if (showPlayerNav) PlayerBottomNavigation(PlayerTab.MAP,
                onHome, {}, onOpenScanner, onCollection, onProfile)
        }
    ) { insets ->
        Column(Modifier.fillMaxSize().padding(insets)) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    label = { Text("Buscar lugar") }, singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Place, null) },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("${visiblePoints.size} lugares de práctica · selecciona un marcador",
                    style = MaterialTheme.typography.bodySmall)
                locationMessage?.let { message ->
                    Text(message, style = MaterialTheme.typography.bodySmall,
                        color = if (locationError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary)
                    if (locationError) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = {
                                context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                            }) { Text("Ajustes GPS") }
                            TextButton(onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Diagnóstico Aprendo IA", message))
                            }) { Text("Copiar diagnóstico") }
                        }
                    }
                }
            }
            Box(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 12.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(20.dp))) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { map },
                    update = { mapView ->
                        mapView.overlays.removeAll { it is Marker }
                        visiblePoints.forEach { point ->
                            val marker = Marker(mapView).apply {
                                position = GeoPoint(point.latitude, point.longitude)
                                title = point.title
                                subDescription = if (point.id in discoveredPointIds) "QR completado" else "QR por descubrir (demo)"
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                setOnMarkerClickListener { _, _ -> onOpenPoint(point.id); true }
                            }
                            mapView.overlays.add(marker)
                        }
                        location?.takeIf { inSantiago(it.latitude, it.longitude) }?.let { fix ->
                            mapView.overlays.add(Marker(mapView).apply {
                                position = GeoPoint(fix.latitude, fix.longitude)
                                title = "Tu ubicación aproximada"
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            })
                        }
                        mapView.invalidate()
                    }
                )
                Text("© OpenStreetMap contributors", modifier = Modifier.align(Alignment.BottomEnd)
                    .background(Color.White.copy(alpha = 0.86f), RoundedCornerShape(topStart = 6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall, color = Color.Black)
            }
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 5.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text("Lugares cercanos", style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    AssistChip(onClick = {
                        map.controller.animateTo(centerSantiago)
                        map.controller.setZoom(14.2)
                    }, label = { Text("Volver a Santiago") },
                        leadingIcon = { Icon(Icons.Default.Home, null) })
                    AssistChip(onClick = { requestMyLocation() }, label = { Text("Mi ubicación") },
                        leadingIcon = { Icon(Icons.Default.MyLocation, null) })
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(158.dp).padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                if (visiblePoints.isEmpty()) item {
                    Text("No hay lugares con ese nombre.", modifier = Modifier.padding(16.dp))
                }
                items(visiblePoints, key = { it.id }) { point ->
                    Card(Modifier.fillMaxWidth().clickable { onOpenPoint(point.id) }) {
                        Row(
                            Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PlacePhoto(point.title, Modifier.height(54.dp).width(72.dp))
                            Column(Modifier.weight(1f)) {
                                Text(point.title, style = MaterialTheme.typography.titleSmall)
                                Text("${if (point.id in discoveredPointIds) "QR completado" else "QR pendiente"} · ${if (point.touristSpot) "Hito turístico" else "Punto cultural"}",
                                    style = MaterialTheme.typography.bodySmall)
                            }
                            location?.let { fix ->
                                Text(GeoDistance.label(GeoDistance.meters(
                                    fix.latitude, fix.longitude, point.latitude, point.longitude)),
                                    style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
