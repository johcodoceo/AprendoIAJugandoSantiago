package cl.triskeledu.aprendoia.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PreferencesDao {
    @Query("SELECT * FROM player_preferences WHERE playerId = :playerId LIMIT 1")
    fun observePlayer(playerId: Long): Flow<PlayerPreferencesEntity?>

    @Query("SELECT * FROM staff_preferences WHERE roleKey = :roleKey LIMIT 1")
    fun observeStaff(roleKey: String): Flow<StaffPreferencesEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePlayer(preferences: PlayerPreferencesEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveStaff(preferences: StaffPreferencesEntity)
}
