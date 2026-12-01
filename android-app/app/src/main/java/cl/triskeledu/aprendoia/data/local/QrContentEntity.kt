package cl.triskeledu.aprendoia.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/** Catálogo de QR de demostración: cada punto se vincula con una cápsula y un identificador. */
@Entity(
    tableName = "qr_contents",
    foreignKeys = [ForeignKey(
        entity = MapPointEntity::class,
        parentColumns = ["id"], childColumns = ["pointId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class QrContentEntity(
    @PrimaryKey val pointId: Long,
    val videoTitle: String,
    val videoUrl: String,
    val code: String,
    @ColumnInfo(defaultValue = "'Inteligencia Artificial'")
    val topic: String = "Inteligencia Artificial",
    @ColumnInfo(defaultValue = "'Material educativo de referencia'")
    val author: String = "Material educativo de referencia",
    @ColumnInfo(defaultValue = "1")
    val published: Boolean = true
)
