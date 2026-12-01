package cl.triskeledu.aprendoia

import android.app.Application
import androidx.room.Room
import cl.triskeledu.aprendoia.data.local.AppDatabase
import cl.triskeledu.aprendoia.data.local.MIGRATION_1_2
import cl.triskeledu.aprendoia.data.local.MIGRATION_2_3
import cl.triskeledu.aprendoia.data.local.MIGRATION_3_4
import cl.triskeledu.aprendoia.data.local.MIGRATION_4_5
import cl.triskeledu.aprendoia.data.local.MIGRATION_5_6
import cl.triskeledu.aprendoia.data.local.MIGRATION_6_7
import cl.triskeledu.aprendoia.data.local.MIGRATION_7_8
import cl.triskeledu.aprendoia.data.local.MIGRATION_8_9
import cl.triskeledu.aprendoia.data.local.MIGRATION_9_10
import cl.triskeledu.aprendoia.data.repository.RemoteProgressRepository
import cl.triskeledu.aprendoia.data.repository.LearningRepository
import cl.triskeledu.aprendoia.data.repository.MapPointRepository
import cl.triskeledu.aprendoia.data.repository.CatalogManagementRepository
import cl.triskeledu.aprendoia.data.repository.PlayerRepository
import cl.triskeledu.aprendoia.data.repository.PreferencesRepository
import cl.triskeledu.aprendoia.data.repository.NotificationsRepository
import cl.triskeledu.aprendoia.platform.LocalNotificationPublisher
import cl.triskeledu.aprendoia.data.repository.QrRepository
import cl.triskeledu.aprendoia.data.repository.VideoRepository
import cl.triskeledu.aprendoia.data.repository.SelfieRepository
import cl.triskeledu.aprendoia.platform.SelfiePhotoStore
import cl.triskeledu.aprendoia.platform.SelfiePhotoValidator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration

class AprendoIaApplication : Application() {
    val retosOnlineRepository: cl.triskeledu.aprendoia.data.repository.RetosOnlineRepository by lazy {
        cl.triskeledu.aprendoia.data.repository.RetosOnlineRepositoryImpl(cl.triskeledu.aprendoia.data.remote.RedCliente.retos)
    }
    val climaRepository: cl.triskeledu.aprendoia.data.repository.ClimaRepository by lazy {
        cl.triskeledu.aprendoia.data.repository.ClimaRepositoryImpl(cl.triskeledu.aprendoia.data.remote.RedCliente.clima)
    }

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val database by lazy {
        Room.databaseBuilder(applicationContext, AppDatabase::class.java, "aprendo_ia.sqlite")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10) // NO borrar datos de la etapa anterior
            .build()
    }
    val repository: PlayerRepository by lazy { PlayerRepository(database.playerDao()) }
    val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(database.preferencesDao()) }
    val notificationsRepository: NotificationsRepository by lazy { NotificationsRepository(database) }
    val notificationPublisher: LocalNotificationPublisher by lazy { LocalNotificationPublisher(applicationContext, preferencesRepository) }
    val mapRepository: MapPointRepository by lazy { MapPointRepository(database.mapPointDao()) }

    val catalogManagementRepository: CatalogManagementRepository by lazy { CatalogManagementRepository(database) }

    private val remoteProgress by lazy { RemoteProgressRepository(database, applicationContext) }
    private fun requestSync(playerId: Long) {
        applicationScope.launch { try { remoteProgress.sync(playerId) }
            catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (_: Exception) { /* Room conserva eventos para reintentar desde Progreso. */ }
        }
    }
    val qrRepository: QrRepository by lazy { QrRepository(database, ::requestSync) }
    val videoRepository: VideoRepository by lazy { VideoRepository(database, ::requestSync) }
    val learningRepository: LearningRepository by lazy { LearningRepository(database) }
    val selfieRepository: SelfieRepository by lazy { SelfieRepository(database, remoteProgress) }
    val selfieStore: SelfiePhotoStore by lazy { SelfiePhotoStore(applicationContext) }
    val selfieValidator: SelfiePhotoValidator by lazy { SelfiePhotoValidator(applicationContext, database.qrDao()) }

    override fun onCreate() {
        super.onCreate()
        Configuration.getInstance().userAgentValue = packageName
        notificationPublisher.createChannel()
        applicationScope.launch {
            mapRepository.seedDefaults()
            qrRepository.seedDemoContents()
        }
    }
}
