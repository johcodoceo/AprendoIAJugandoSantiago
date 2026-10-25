package cl.triskeledu.aprendoia.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.material3.NavigationBarItem
/** Navegación común: indicador coloreado e icono que crece al seleccionar. */
enum class PlayerTab { HOME, MAP, SCANNER, COLLECTION, PROFILE }

@Composable
private fun RowScope.TabItem(selected: Boolean, onClick: () -> Unit, icon: ImageVector,
                    title: String, accent: Color) {
    val scale by animateFloatAsState(if (selected) 1.16f else 1f,
        animationSpec = spring(stiffness = 420f), label = "Animación pestaña $title")
    NavigationBarItem(selected = selected, onClick = onClick,
        icon = { Icon(icon, contentDescription = null, modifier = Modifier.scale(scale)) },
        label = { Text(title) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = accent,
            selectedTextColor = accent,
            indicatorColor = accent.copy(alpha = .13f),
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant))
}

@Composable
fun PlayerBottomNavigation(
    selected: PlayerTab,
    onHome: () -> Unit,
    onMap: () -> Unit,
    onScanner: () -> Unit,
    onCollection: () -> Unit,
    onProfile: () -> Unit
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 6.dp) {
        TabItem(selected == PlayerTab.HOME, onHome, Icons.Default.Home, "Inicio", Color(0xFF3258E8))
        TabItem(selected == PlayerTab.MAP, onMap, Icons.Default.LocationOn, "Mapa", Color(0xFF008B97))
        TabItem(selected == PlayerTab.SCANNER, onScanner, Icons.Default.QrCodeScanner, "QR", Color(0xFFCC4178))
        TabItem(selected == PlayerTab.COLLECTION, onCollection, Icons.Default.CollectionsBookmark, "Colección", Color(0xFF7048C7))
        TabItem(selected == PlayerTab.PROFILE, onProfile, Icons.Default.Person, "Perfil", Color(0xFF3258E8))
    }
}
