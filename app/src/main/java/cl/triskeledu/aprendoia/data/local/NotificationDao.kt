package cl.triskeledu.aprendoia.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {
    @Query("SELECT * FROM local_notifications WHERE ownerKey = :owner ORDER BY createdAtMillis DESC, id DESC")
    fun observe(owner: String): Flow<List<NotificationEntity>>

    @Query("SELECT * FROM local_notifications WHERE id = :id AND ownerKey = :owner LIMIT 1")
    suspend fun getOwned(id: Long, owner: String): NotificationEntity?

    @Query("SELECT COUNT(*) FROM local_notifications WHERE ownerKey = :owner AND type = 'WELCOME'")
    suspend fun welcomeCount(owner: String): Int

    @Insert suspend fun insert(notification: NotificationEntity): Long

    @Query("UPDATE local_notifications SET isRead = 1 WHERE id = :id AND ownerKey = :owner")
    suspend fun markRead(id: Long, owner: String): Int

    @Query("UPDATE local_notifications SET isRead = 1 WHERE ownerKey = :owner AND isRead = 0")
    suspend fun markAllRead(owner: String)

    @Query("DELETE FROM local_notifications WHERE ownerKey = :owner AND isRead = 1")
    suspend fun clearRead(owner: String)
}
