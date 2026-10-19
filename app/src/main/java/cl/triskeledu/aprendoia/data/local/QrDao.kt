package cl.triskeledu.aprendoia.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface QrDao {
    @Query("SELECT * FROM qr_contents ORDER BY pointId")
    fun observeContents(): Flow<List<QrContentEntity>>

    @Query("SELECT * FROM qr_contents WHERE pointId = :pointId LIMIT 1")
    suspend fun getContent(pointId: Long): QrContentEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun seedContents(contents: List<QrContentEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertContent(content: QrContentEntity)

    @Update
    suspend fun updateContent(content: QrContentEntity): Int

    @Query("UPDATE qr_contents SET published = :published WHERE pointId = :pointId")
    suspend fun setPublished(pointId: Long, published: Boolean): Int

    @Query("DELETE FROM qr_contents WHERE pointId = :pointId")
    suspend fun deleteContent(pointId: Long): Int

    @Query("SELECT COUNT(*) FROM qr_discoveries WHERE pointId = :pointId")
    suspend fun countDiscoveries(pointId: Long): Int

    @Query("SELECT COUNT(*) FROM video_watches WHERE pointId = :pointId")
    suspend fun countWatches(pointId: Long): Int

    @Query("SELECT * FROM qr_discoveries WHERE playerId = :playerId ORDER BY scannedAtMillis DESC")
    fun observeDiscoveries(playerId: Long): Flow<List<QrDiscoveryEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDiscovery(discovery: QrDiscoveryEntity): Long

    @Query("UPDATE players SET score = score + 10, qrFound = qrFound + 1, placesVisited = placesVisited + 1 WHERE id = :playerId")
    suspend fun giveFirstScanReward(playerId: Long): Int
}
