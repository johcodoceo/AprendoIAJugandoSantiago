package cl.triskeledu.aprendoia.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MapPointDao {
    @Query("SELECT * FROM map_points ORDER BY title COLLATE NOCASE")
    fun observeAll(): Flow<List<MapPointEntity>>

    @Query("SELECT * FROM map_points WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<MapPointEntity?>

    @Query("SELECT * FROM map_points WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): MapPointEntity?

    @Query("SELECT MAX(id) FROM map_points")
    suspend fun maxId(): Long?

    @Insert
    suspend fun insertPoint(point: MapPointEntity)

    @Query("UPDATE map_points SET title = :title, description = :description, latitude = :latitude, longitude = :longitude, touristSpot = :touristSpot WHERE id = :id")
    suspend fun updatePoint(id: Long, title: String, description: String, latitude: Double, longitude: Double, touristSpot: Boolean): Int

    @Query("DELETE FROM map_points WHERE id = :id")
    suspend fun deletePoint(id: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDefaults(points: List<MapPointEntity>)
}
