package cl.triskeledu.aprendoia.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

enum class PlayerTab { HOME, MAP, SCANNER, COLLECTION, PROFILE }

/** Barra común: los botones funcionan en Dashboard, mapa, colección e historial. */
@Composable
fun PlayerBottomNavigation(
    selected: PlayerTab,
    onHome: () -> Unit,
    onMap: () -> Unit,
    onScanner: () -> Unit,
    onCollection: () -> Unit,
    onProfile: () -> Unit
) {
    NavigationBar {
        NavigationBarItem(selected == PlayerTab.HOME, onClick = onHome,
            icon = { Icon(Icons.Default.Home, contentDescription = null) }, label = { Text("Inicio") })
        NavigationBarItem(selected == PlayerTab.MAP, onClick = onMap,
            icon = { Icon(Icons.Default.LocationOn, contentDescription = null) }, label = { Text("Mapa") })
        NavigationBarItem(selected == PlayerTab.SCANNER, onClick = onScanner,
            icon = { Icon(Icons.Default.QrCodeScanner, contentDescription = null) }, label = { Text("QR") })
        NavigationBarItem(selected == PlayerTab.COLLECTION, onClick = onCollection,
            icon = { Icon(Icons.Default.CollectionsBookmark, contentDescription = null) }, label = { Text("Colección") })
        NavigationBarItem(selected == PlayerTab.PROFILE, onClick = onProfile,
            icon = { Icon(Icons.Default.Person, contentDescription = null) }, label = { Text("Perfil") })
    }
}
