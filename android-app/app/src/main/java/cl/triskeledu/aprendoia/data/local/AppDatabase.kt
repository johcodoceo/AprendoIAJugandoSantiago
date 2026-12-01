package cl.triskeledu.aprendoia.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PlayerEntity::class, MapPointEntity::class, QrContentEntity::class, QrDiscoveryEntity::class, VideoWatchEntity::class, SelfieRewardEntity::class, PlayerPreferencesEntity::class, StaffPreferencesEntity::class, NotificationEntity::class],
    version = 10,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun mapPointDao(): MapPointDao
    abstract fun qrDao(): QrDao
    abstract fun videoWatchDao(): VideoWatchDao
    abstract fun selfieRewardDao(): SelfieRewardDao
    abstract fun preferencesDao(): PreferencesDao
    abstract fun notificationDao(): NotificationDao
}
