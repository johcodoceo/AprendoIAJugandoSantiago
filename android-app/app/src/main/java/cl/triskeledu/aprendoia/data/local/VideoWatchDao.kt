package cl.triskeledu.aprendoia.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoWatchDao {
    @Query("SELECT * FROM video_watches WHERE playerId = :playerId ORDER BY watchedAtMillis DESC")
    fun observeForPlayer(playerId: Long): Flow<List<VideoWatchEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM qr_discoveries WHERE playerId = :playerId AND pointId = :pointId)")
    suspend fun hasDiscovered(playerId: Long, pointId: Long): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfNew(item: VideoWatchEntity): Long

    @Query("UPDATE players SET videosSeen = videosSeen + 1 WHERE id = :playerId")
    suspend fun incrementWatchedVideos(playerId: Long): Int
}
