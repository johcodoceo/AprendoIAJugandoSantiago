package cl.triskeledu.aprendoia.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/** Una configuración por jugador; sus preferencias desaparecen si se elimina su perfil. */
@Entity(tableName = "player_preferences", foreignKeys = [ForeignKey(
    entity = PlayerEntity::class, parentColumns = ["id"], childColumns = ["playerId"],
    onDelete = ForeignKey.CASCADE
)])
data class PlayerPreferencesEntity(
    @PrimaryKey val playerId: Long,
    val notificationsEnabled: Boolean = true
)

/** Las cuentas académicas están fijas, pero conservan su preferencia en SQLite. */
@Entity(tableName = "staff_preferences")
data class StaffPreferencesEntity(
    @PrimaryKey val roleKey: String,
    val notificationsEnabled: Boolean = true
)
