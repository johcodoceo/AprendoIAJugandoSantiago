package cl.triskeledu.aprendoia.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import cl.triskeledu.aprendoia.R
import java.text.Normalizer
import java.util.Locale

/** Fotografías facilitadas para el proyecto, almacenadas localmente, sin necesidad de internet. */
object SantiagoPhotos {
    private fun key(value: String): String = Normalizer.normalize(value, Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT).trim()

    @DrawableRes fun imageFor(place: String): Int? {
        val title = key(place)
        return when {
            title.contains("plaza de armas") -> R.drawable.plaza_armas
            title.contains("santa lucia") -> R.drawable.cerro_santa_lucia
            title.contains("bellas artes") -> R.drawable.museo_bellas_artes
            title.contains("moneda") -> R.drawable.palacio_moneda
            title.contains("lastarria") -> R.drawable.barrio_lastarria
            title.contains("forestal") -> R.drawable.parque_forestal
            else -> null
        }
    }

    fun creditFor(place: String): String? = if (imageFor(place) != null)
        "Fotografía proporcionada para el proyecto" else null
}

@Composable
fun PlacePhoto(place: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    val image = SantiagoPhotos.imageFor(place)
    Box(modifier.clip(shape).background(Color(0xFFEAF1FF)), contentAlignment = Alignment.Center) {
        if (image != null) {
            Image(
                painter = painterResource(id = image),
                contentDescription = "Fotografía de $place",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(Icons.Default.Landscape, contentDescription = "Sin fotografía de $place",
                tint = MaterialTheme.colorScheme.primary)
        }
    }
}
