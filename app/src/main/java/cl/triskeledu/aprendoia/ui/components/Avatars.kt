package cl.triskeledu.aprendoia.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val avatarEmojis = listOf("👩‍💻", "👨‍🎓", "👩‍🔬", "🧑‍🚀")

@Composable
fun AvatarFace(id: Int, modifier: Modifier = Modifier) {
    Text(text = avatarEmojis.getOrElse(id) { "🙂" }, modifier = modifier, fontSize = 35.sp)
}

@Composable
fun AvatarPicker(selected: Int, onSelected: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        avatarEmojis.forEachIndexed { index, emoji ->
            val active = index == selected
            Card(
                onClick = { onSelected(index) },
                shape = CircleShape,
                border = BorderStroke(if (active) 3.dp else 1.dp, if (active) MaterialTheme.colorScheme.primary else Color.LightGray),
                colors = CardDefaults.cardColors(containerColor = if (active) Color(0xFFE6F1FF) else Color.White)
            ) {
                Text(emoji, modifier = Modifier.padding(12.dp), fontSize = 26.sp)
            }
        }
    }
}
