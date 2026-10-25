package cl.triskeledu.aprendoia.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "players", indices = [Index(value = ["aliasKey"], unique = true)])
data class PlayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val alias: String,
    val aliasKey: String,
    val salt: String,
    val passwordHash: String,
    val avatarId: Int,
    val score: Int = 0,
    val qrFound: Int = 0,
    val videosSeen: Int = 0,
    val placesVisited: Int = 0,
    val selfiesCompleted: Int = 0,
    @ColumnInfo(defaultValue = "''") val email: String = "",
    @ColumnInfo(defaultValue = "''") val phone: String = "",
    @ColumnInfo(defaultValue = "''") val address: String = ""
)
