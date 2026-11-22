package cl.triskeledu.aprendoia

import android.os.Bundle
import android.content.Intent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import cl.triskeledu.aprendoia.platform.NotificationLaunch
import cl.triskeledu.aprendoia.platform.EXTRA_NOTICE_ID
import cl.triskeledu.aprendoia.platform.EXTRA_NOTICE_OWNER
import cl.triskeledu.aprendoia.ui.viewmodel.NotificationsViewModel
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.triskeledu.aprendoia.ui.navigation.AprendoIaNavigation
import cl.triskeledu.aprendoia.ui.theme.AprendoIaTheme
import cl.triskeledu.aprendoia.ui.viewmodel.AppViewModel
import cl.triskeledu.aprendoia.ui.viewmodel.LearningViewModel
import cl.triskeledu.aprendoia.ui.viewmodel.MapViewModel
import cl.triskeledu.aprendoia.ui.viewmodel.QrViewModel
import cl.triskeledu.aprendoia.ui.viewmodel.VideoViewModel
import cl.triskeledu.aprendoia.ui.viewmodel.SelfieViewModel
import cl.triskeledu.aprendoia.ui.viewmodel.ProfileViewModel
import cl.triskeledu.aprendoia.ui.viewmodel.CatalogManagementViewModel
import cl.triskeledu.aprendoia.ui.viewmodel.RetosOnlineViewModel

class MainActivity : ComponentActivity() {
    private val pendingNotification = MutableStateFlow<NotificationLaunch?>(null)

    private fun receiveNotice(intent: Intent?) {
        val id = intent?.getLongExtra(EXTRA_NOTICE_ID, -1L) ?: -1L
        val owner = intent?.getStringExtra(EXTRA_NOTICE_OWNER)
        if (id > 0 && !owner.isNullOrBlank()) {
            pendingNotification.value = NotificationLaunch(id, owner)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        receiveNotice(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        receiveNotice(intent)
        val app = application as AprendoIaApplication
        setContent {
            AppRoot(
                repositoryFactory = AppViewModel.factory(app.repository),
                mapFactory = MapViewModel.factory(app.mapRepository),
                qrFactory = QrViewModel.factory(app.qrRepository),
                videoFactory = VideoViewModel.factory(app.videoRepository),
                learningFactory = LearningViewModel.factory(app.learningRepository),
                selfieFactory = SelfieViewModel.factory(app.selfieRepository, app.selfieStore, app.selfieValidator),
                profileFactory = ProfileViewModel.factory(app.preferencesRepository),
                noticesFactory = NotificationsViewModel.factory(app.notificationsRepository, app.notificationPublisher),
                catalogFactory = CatalogManagementViewModel.factory(app.catalogManagementRepository),
                retosFactory = RetosOnlineViewModel.factory(app.retosOnlineRepository, app.climaRepository),
                pendingNotice = pendingNotification,
                onNoticeHandled = {
                    pendingNotification.value = null
                    intent?.removeExtra(EXTRA_NOTICE_ID)
                    intent?.removeExtra(EXTRA_NOTICE_OWNER)
                }
            )
        }
    }
}

@Composable
private fun AppRoot(
    repositoryFactory: androidx.lifecycle.ViewModelProvider.Factory,
    mapFactory: androidx.lifecycle.ViewModelProvider.Factory,
    qrFactory: androidx.lifecycle.ViewModelProvider.Factory,
    videoFactory: androidx.lifecycle.ViewModelProvider.Factory,
    learningFactory: androidx.lifecycle.ViewModelProvider.Factory,
    selfieFactory: androidx.lifecycle.ViewModelProvider.Factory,
    profileFactory: androidx.lifecycle.ViewModelProvider.Factory,
    noticesFactory: androidx.lifecycle.ViewModelProvider.Factory,
    catalogFactory: androidx.lifecycle.ViewModelProvider.Factory,
    retosFactory: androidx.lifecycle.ViewModelProvider.Factory,
    pendingNotice: StateFlow<NotificationLaunch?>,
    onNoticeHandled: () -> Unit
) {
    val vm: AppViewModel = viewModel(factory = repositoryFactory)
    val mapVm: MapViewModel = viewModel(factory = mapFactory)
    val qrVm: QrViewModel = viewModel(factory = qrFactory)
    val videoVm: VideoViewModel = viewModel(factory = videoFactory)
    val learningVm: LearningViewModel = viewModel(factory = learningFactory)
    val selfieVm: SelfieViewModel = viewModel(factory = selfieFactory)
    val profileVm: ProfileViewModel = viewModel(factory = profileFactory)
    val noticesVm: NotificationsViewModel = viewModel(factory = noticesFactory)
    val catalogVm: CatalogManagementViewModel = viewModel(factory = catalogFactory)
    val retosVm: RetosOnlineViewModel = viewModel(factory = retosFactory)
    AprendoIaTheme {
        AprendoIaNavigation(vm, mapVm, qrVm, videoVm, learningVm, selfieVm, profileVm,
            noticesVm, catalogVm, retosVm, pendingNotice, onNoticeHandled)
    }
}
