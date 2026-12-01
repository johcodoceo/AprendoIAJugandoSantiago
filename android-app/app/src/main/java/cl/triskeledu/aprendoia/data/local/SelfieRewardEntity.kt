package cl.triskeledu.aprendoia.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/** Una recompensa por jugador y lugar. La foto permanece en la galería del dispositivo. */
@Entity(
    tableName = "selfie_rewards",
    primaryKeys = ["playerId", "pointId"],
    indices = [Index("pointId")],
    foreignKeys = [
        ForeignKey(entity = PlayerEntity::class, parentColumns = ["id"], childColumns = ["playerId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = MapPointEntity::class, parentColumns = ["id"], childColumns = ["pointId"], onDelete = ForeignKey.CASCADE)
    ]
)
data class SelfieRewardEntity(
    val playerId: Long,
    val pointId: Long,
    val photoUri: String,
    val awardedAtMillis: Long,
    val remoteId: String? = null
)
