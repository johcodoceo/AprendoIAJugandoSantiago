package cl.triskeledu.aprendoia.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Puntos de demostración; no implica que haya códigos QR físicos instalados. */
@Entity(tableName = "map_points")
data class MapPointEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val touristSpot: Boolean
)
