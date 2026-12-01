package cl.triskeledu.aprendoia.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Inbox persistente. playerId nullable: las cuentas fijas usan ownerKey admin/gencont.
 * La FK hace que los avisos desaparezcan al eliminar al jugador.
 */
@Entity(
    tableName = "local_notifications",
    foreignKeys = [ForeignKey(entity = PlayerEntity::class, parentColumns = ["id"],
        childColumns = ["playerId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("playerId"), Index("ownerKey")]
)
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerKey: String,
    val playerId: Long? = null,
    val title: String,
    val message: String,
    val type: String,
    val destination: String,
    val pointId: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
