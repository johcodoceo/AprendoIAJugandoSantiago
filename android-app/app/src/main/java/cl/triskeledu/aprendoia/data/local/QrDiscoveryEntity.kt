package cl.triskeledu.aprendoia.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/** PK compuesta impide duplicar el mismo QR por jugador; otros jugadores pueden descubrirlo. */
@Entity(
    tableName = "qr_discoveries",
    primaryKeys = ["playerId", "pointId"],
    indices = [Index("pointId")],
    foreignKeys = [
        ForeignKey(entity = PlayerEntity::class, parentColumns = ["id"], childColumns = ["playerId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = MapPointEntity::class, parentColumns = ["id"], childColumns = ["pointId"], onDelete = ForeignKey.CASCADE)
    ]
)
data class QrDiscoveryEntity(
    val playerId: Long,
    val pointId: Long,
    val scannedAtMillis: Long
)
