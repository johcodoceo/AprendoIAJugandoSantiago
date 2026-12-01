package cl.triskeledu.aprendoia.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SelfieRewardDao {
    @Query("SELECT * FROM selfie_rewards WHERE playerId = :playerId ORDER BY awardedAtMillis DESC")
    fun observePlayerRewards(playerId: Long): Flow<List<SelfieRewardEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM qr_discoveries WHERE playerId = :playerId AND pointId = :pointId)")
    suspend fun isQrDiscovered(playerId: Long, pointId: Long): Boolean

    @Query("SELECT EXISTS(SELECT 1 FROM map_points WHERE id = :pointId AND touristSpot = 1)")
    suspend fun isTouristSpot(pointId: Long): Boolean

    @Query("SELECT EXISTS(SELECT 1 FROM selfie_rewards WHERE playerId = :playerId AND pointId = :pointId)")
    suspend fun alreadyRewarded(playerId: Long, pointId: Long): Boolean

    @Query("SELECT * FROM selfie_rewards WHERE playerId = :playerId AND pointId = :pointId LIMIT 1")
    suspend fun find(playerId: Long, pointId: Long): SelfieRewardEntity?

    @Query("UPDATE selfie_rewards SET remoteId = :remoteId, photoUri = :photoUri WHERE playerId = :playerId AND pointId = :pointId")
    suspend fun linkRemote(playerId: Long, pointId: Long, remoteId: String, photoUri: String): Int

    @Query("SELECT COUNT(*) FROM selfie_rewards WHERE pointId = :pointId")
    suspend fun countForPoint(pointId: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOnce(reward: SelfieRewardEntity): Long

    @Query("UPDATE players SET score = score + 100, selfiesCompleted = selfiesCompleted + 1 WHERE id = :playerId")
    suspend fun addBonus(playerId: Long): Int
}
