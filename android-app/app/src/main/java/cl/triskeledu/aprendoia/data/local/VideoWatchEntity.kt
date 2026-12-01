package cl.triskeledu.aprendoia.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Registra una sola visualización por jugador y cápsula. Un mismo video puede ser
 * reproducido múltiples veces, pero nunca se duplica su contador estadístico.
 * Al eliminar el jugador, Room/SQLite elimina sus registros asociados.
 */
@Entity(
    tableName = "video_watches",
    primaryKeys = ["playerId", "pointId"],
    indices = [Index("pointId")],
    foreignKeys = [
        ForeignKey(entity = PlayerEntity::class, parentColumns = ["id"],
            childColumns = ["playerId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = QrContentEntity::class, parentColumns = ["pointId"],
            childColumns = ["pointId"], onDelete = ForeignKey.CASCADE)
    ]
)
data class VideoWatchEntity(
    val playerId: Long,
    val pointId: Long,
    val watchedAtMillis: Long
)
