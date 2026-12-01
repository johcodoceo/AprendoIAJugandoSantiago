package cl.triskeledu.aprendoia.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.StateFlow
import cl.triskeledu.aprendoia.platform.NotificationLaunch
import cl.triskeledu.aprendoia.data.local.NotificationEntity
import cl.triskeledu.aprendoia.domain.NotificationDestination
import cl.triskeledu.aprendoia.domain.CatalogVisibility
import cl.triskeledu.aprendoia.domain.NotificationRoutes
import cl.triskeledu.aprendoia.ui.viewmodel.NotificationsViewModel
import cl.triskeledu.aprendoia.ui.viewmodel.NotificationsUiState
import cl.triskeledu.aprendoia.ui.screen.NotificationsScreen
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cl.triskeledu.aprendoia.data.repository.QrScanOutcome
import cl.triskeledu.aprendoia.data.repository.WatchOutcome
import cl.triskeledu.aprendoia.ui.screen.CollectionScreen
import cl.triskeledu.aprendoia.ui.screen.HistoryScreen
import cl.triskeledu.aprendoia.ui.screen.SelfieTouristScreen
import cl.triskeledu.aprendoia.domain.ActivityKind
import cl.triskeledu.aprendoia.ui.screen.ProgressScreen
import cl.triskeledu.aprendoia.ui.screen.DashboardScreen
import cl.triskeledu.aprendoia.ui.screen.RegisterScreen
import cl.triskeledu.aprendoia.ui.screen.SelectionScreen
import cl.triskeledu.aprendoia.ui.screen.StaffScreen
import cl.triskeledu.aprendoia.ui.screen.ManagePlacesScreen
import cl.triskeledu.aprendoia.ui.screen.ManageCapsulesScreen
import cl.triskeledu.aprendoia.ui.screen.StaffQrScreen
import cl.triskeledu.aprendoia.ui.viewmodel.CatalogManagementViewModel
import cl.triskeledu.aprendoia.ui.viewmodel.RetosOnlineViewModel
import cl.triskeledu.aprendoia.ui.screen.RetosOnlineScreen
import cl.triskeledu.aprendoia.ui.screen.WelcomeScreen
import cl.triskeledu.aprendoia.ui.screen.ProfileScreen
import cl.triskeledu.aprendoia.ui.screen.StaffProfileScreen
import cl.triskeledu.aprendoia.ui.screen.SantiagoMapScreen
import cl.triskeledu.aprendoia.ui.screen.MapPointDetailScreen
import cl.triskeledu.aprendoia.ui.screen.QrScannerScreen
import cl.triskeledu.aprendoia.ui.screen.QrResultScreen
import cl.triskeledu.aprendoia.ui.screen.VideoEducationalScreen
import cl.triskeledu.aprendoia.ui.viewmodel.ActiveSession
import cl.triskeledu.aprendoia.ui.viewmodel.AppViewModel
import cl.triskeledu.aprendoia.ui.viewmodel.LearningUiState
import cl.triskeledu.aprendoia.ui.viewmodel.LearningViewModel
import cl.triskeledu.aprendoia.ui.viewmodel.MapViewModel
import cl.triskeledu.aprendoia.ui.viewmodel.QrViewModel
import cl.triskeledu.aprendoia.ui.viewmodel.VideoViewModel
import cl.triskeledu.aprendoia.ui.viewmodel.SelfieViewModel
import cl.triskeledu.aprendoia.ui.viewmodel.ProfileViewModel
import cl.triskeledu.aprendoia.ui.viewmodel.ProfileSettingsUiState
import cl.triskeledu.aprendoia.ui.viewmodel.profileOwner

private object Destinations {
    const val WELCOME = "welcome"
    const val REGISTER = "register"
    const val SELECT = "selection"
    const val DASHBOARD = "dashboard"
    const val RETOS_ONLINE = "retos-online"
    const val PROGRESS = "progress"
    const val PROFILE = "profile"
    const val NOTIFICATIONS = "notifications"
    const val STAFF = "staff"
    const val MANAGE_PLACES = "staff/manage-places"
    const val MANAGE_CAPSULES = "staff/manage-capsules"
    const val STAFF_QR = "staff/code/{pointId}"
    fun staffQr(id: Long) = "staff/code/$id"
    const val COLLECTION = "collection"
    const val HISTORY = "history"
    const val MAP = "santiago-map"
    const val DETAIL = "map-point/{id}"
    fun detail(id: Long) = "map-point/$id"
    const val SCANNER = "qr-scanner/{pointId}"
    fun scanner(pointId: Long? = null) = "qr-scanner/${pointId ?: -1L}"
    const val RESULT = "qr-result/{pointId}/{earned}"
    fun result(pointId: Long, earned: Int) = "qr-result/$pointId/$earned"
    const val VIDEO = "video/{pointId}"
    fun video(pointId: Long) = "video/$pointId"
    const val SELFIE = "selfie/{pointId}"
    fun selfie(pointId: Long) = "selfie/$pointId"
}

@Composable
fun AprendoIaNavigation(
    vm: AppViewModel,
    mapVm: MapViewModel,
    qrVm: QrViewModel,
    videoVm: VideoViewModel,
    learningVm: LearningViewModel,
    selfieVm: SelfieViewModel,
    profileVm: ProfileViewModel,
    noticesVm: NotificationsViewModel,
    catalogVm: CatalogManagementViewModel,
    retosVm: RetosOnlineViewModel,
    pendingNotice: StateFlow<NotificationLaunch?>,
    onNoticeHandled: () -> Unit
) {
    val nav = rememberNavController()
    val players by vm.players.collectAsStateWithLifecycle()
    val mapPoints by mapVm.points.collectAsStateWithLifecycle()
    val session by vm.session.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val qrContents by qrVm.contents.collectAsStateWithLifecycle()
    val qrProcessing by qrVm.processing.collectAsStateWithLifecycle()
    val watchedVideos by videoVm.watched.collectAsStateWithLifecycle()
    val savingVideo by videoVm.saving.collectAsStateWithLifecycle()
    val selfieRewards by selfieVm.rewards.collectAsStateWithLifecycle()
    val checkingSelfie by selfieVm.checking.collectAsStateWithLifecycle()
    val remoteStatus by selfieVm.remoteStatus.collectAsStateWithLifecycle()
    val remoteEvidence by selfieVm.remoteEvidence.collectAsStateWithLifecycle()
    val syncingRemote by selfieVm.syncing.collectAsStateWithLifecycle()
    val learningState by learningVm.state.collectAsStateWithLifecycle()
    val profileSettings by profileVm.state.collectAsStateWithLifecycle()
    val noticesState by noticesVm.state.collectAsStateWithLifecycle()
    val retosState by retosVm.state.collectAsStateWithLifecycle()
    val catalogBusy by catalogVm.busy.collectAsStateWithLifecycle()
    val catalogMessage by catalogVm.message.collectAsStateWithLifecycle()
    val incomingNotice by pendingNotice.collectAsStateWithLifecycle()
    val activePlayerId = (session as? ActiveSession.Player)?.playerId
    // Nunca pintar resultados del perfil anterior, ni siquiera durante la transición del Flow.
    val currentLearningState = if (activePlayerId != null && learningState.playerId == activePlayerId)
        learningState else LearningUiState(loading = true)
    // Permite abrir el video inmediatamente después de un escaneo confirmado,
    // incluso antes de que Room publique la nueva lista mediante Flow.
    var newlyUnlocked by remember { mutableStateOf<Pair<Long, Long>?>(null) }
    LaunchedEffect(activePlayerId) {
        qrVm.setPlayer(activePlayerId)
        videoVm.setPlayer(activePlayerId)
        learningVm.setPlayer(activePlayerId)
        selfieVm.setPlayer(activePlayerId)
    }
    LaunchedEffect(session) {
        profileVm.setSession(session)
        noticesVm.setSession(session)
    }
    val currentProfileSettings = if (profileSettings.owner == profileOwner(session))
        profileSettings else ProfileSettingsUiState(owner = profileOwner(session))
    val activeOwner = profileOwner(session)
    val currentNoticesState = if (noticesState.owner == activeOwner) noticesState
        else NotificationsUiState(owner = activeOwner, loading = activeOwner != null)
    val discoveredPointIds = currentLearningState.journey.collection.map { it.pointId }.toSet() +
        listOfNotNull(newlyUnlocked?.takeIf { it.first == activePlayerId }?.second)
    // El catálogo editable puede contener borradores. Sólo los QR publicados o ya
    // descubiertos deben aparecer como desafíos en el mapa del jugador.
    val publishedPointIds = qrContents.asSequence().filter { it.published }.map { it.pointId }.toSet()
    val playerVisibleIds = CatalogVisibility.visiblePointIds(publishedPointIds, discoveredPointIds)

    fun showPlayerHome() {
        nav.navigate(Destinations.DASHBOARD) {
            popUpTo(Destinations.DASHBOARD) { inclusive = false }
            launchSingleTop = true
        }
    }
    fun openCollection() {
        nav.navigate(Destinations.COLLECTION) {
            popUpTo(Destinations.DASHBOARD) { inclusive = false }
            launchSingleTop = true
        }
    }
    fun openNoticeDestination(notice: NotificationEntity) {
        if (notice.ownerKey != activeOwner ||
            !NotificationRoutes.validate(notice.destination, notice.pointId)) return
        val destination = NotificationDestination.entries.firstOrNull {
            it.name == notice.destination
        } ?: return
        val isStaff = activePlayerId == null
        val route = when (destination) {
            NotificationDestination.HOME -> if (isStaff) Destinations.STAFF else Destinations.DASHBOARD
            NotificationDestination.MAP -> Destinations.MAP
            NotificationDestination.DETAIL -> Destinations.detail(notice.pointId ?: return)
            NotificationDestination.VIDEO -> {
                val pointId = notice.pointId ?: return
                // Nunca permitir un video bloqueado desde una notificación antigua.
                if (!isStaff && pointId !in discoveredPointIds) return
                Destinations.video(pointId)
            }
            NotificationDestination.COLLECTION -> if (isStaff) Destinations.MAP else Destinations.COLLECTION
            NotificationDestination.HISTORY -> if (isStaff) Destinations.STAFF else Destinations.HISTORY
            NotificationDestination.PROGRESS -> if (isStaff) Destinations.STAFF else Destinations.PROGRESS
            NotificationDestination.PROFILE -> Destinations.PROFILE
        }
        nav.navigate(route) { launchSingleTop = true }
    }
    // Un toque del sistema no elude la autenticación ni puede abrir datos de otra cuenta.
    LaunchedEffect(incomingNotice, session, noticesState.owner, learningState.playerId, learningState.loading) {
        val requested = incomingNotice ?: return@LaunchedEffect
        when {
            session == null -> {
                nav.navigate(Destinations.SELECT) { launchSingleTop = true }
            }
            activeOwner != requested.owner -> {
                logoutToSelection(vm, nav)
            }
            noticesState.owner == requested.owner -> {
                // Si un enlace lleva a video, esperar la autorización del jugador desde Room.
                if (activePlayerId != null &&
                    (learningState.playerId != activePlayerId || learningState.loading)) return@LaunchedEffect
                val record = noticesVm.resolveSystemTap(requested.id, requested.owner)
                if (record != null) openNoticeDestination(record)
                else nav.navigate(Destinations.NOTIFICATIONS) { launchSingleTop = true }
                onNoticeHandled()
            }
        }
    }
    NavHost(navController = nav, startDestination = Destinations.WELCOME) {
        composable(Destinations.WELCOME) {
            WelcomeScreen(
                onStart = { nav.navigate(Destinations.SELECT) },
                onRegister = { nav.navigate(Destinations.REGISTER) }
            )
        }
        composable(Destinations.REGISTER) {
            RegisterScreen(
                busy = busy, onBack = { nav.popBackStack() },
                onRegister = { data, onError ->
                    vm.register(data, onError) {
                        nav.navigate(Destinations.SELECT) {
                            popUpTo(Destinations.REGISTER) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }
        composable(Destinations.SELECT) {
            SelectionScreen(
                players = players, busy = busy,
                onRegister = { nav.navigate(Destinations.REGISTER) },
                onLogin = { alias, password, onError ->
                    vm.login(alias, password, onError) { signedIn ->
                        nav.navigate(if (signedIn is ActiveSession.Player) Destinations.DASHBOARD else Destinations.STAFF) {
                            popUpTo(Destinations.SELECT) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }
        composable(Destinations.DASHBOARD) {
            val player = players.firstOrNull { it.id == activePlayerId }
            if (player != null) DashboardScreen(
                player = player,
                onLogout = { logoutToSelection(vm, nav) },
                onOpenMap = { nav.navigate(Destinations.MAP) },
                onOpenScanner = { nav.navigate(Destinations.scanner()) },
                onOpenCollection = { openCollection() },
                onOpenHistory = { nav.navigate(Destinations.HISTORY) },
                onOpenProgress = { nav.navigate(Destinations.PROGRESS) },
                onOpenProfile = { nav.navigate(Destinations.PROFILE) },
                onOpenNotifications = { nav.navigate(Destinations.NOTIFICATIONS) },
                onOpenRetosOnline = { nav.navigate(Destinations.RETOS_ONLINE) },
                unreadNotifications = currentNoticesState.unread
            ) else SessionUnavailable()
        }
        composable(Destinations.RETOS_ONLINE) {
            if (session != null) {
                LaunchedEffect(Unit) {
                    retosVm.cargarRetos()
                    retosVm.cargarClima()
                }
                RetosOnlineScreen(
                    state = retosState,
                    onBack = { nav.popBackStack() },
                    onRetry = retosVm::cargarRetos,
                    onRefreshClima = retosVm::cargarClima,
                    onSave = retosVm::guardar,
                    onDelete = retosVm::eliminar
                )
            } else SessionUnavailable()
        }
        composable(Destinations.PROGRESS) {
            val player = players.firstOrNull { it.id == activePlayerId }
            if (player != null) ProgressScreen(
                playerName = player.name,
                playerScore = player.score,
                state = currentLearningState,
                availablePlaceIds = playerVisibleIds,
                onBack = { nav.popBackStack() },
                onHome = { showPlayerHome() },
                onMap = { nav.navigate(Destinations.MAP) },
                onScanner = { nav.navigate(Destinations.scanner()) },
                onCollection = { openCollection() },
                onHistory = { nav.navigate(Destinations.HISTORY) },
                onProfile = { nav.navigate(Destinations.PROFILE) },
                remoteStatus = remoteStatus,
                remoteEvidence = remoteEvidence,
                syncing = syncingRemote,
                onSync = { selfieVm.syncProgress(player.id) },
                onRemotePhoto = { id, done -> selfieVm.openRemotePhoto(player.id, id, done) },
                onDeletePhoto = { id, done -> selfieVm.deleteRemotePhoto(player.id, id, done) },
                linkedPoints = selfieRewards.filter { it.playerId == player.id && it.remoteId != null }.map { it.pointId }.toSet(),
                recovering = checkingSelfie,
                onRecoverPhoto = { pointId, id, done -> selfieVm.recoverRemotePhoto(player.id, pointId, id, done) }
            ) else SessionUnavailable()
        }
        composable(Destinations.PROFILE) {
            when (val role = session) {
                is ActiveSession.Player -> {
                    val player = players.firstOrNull { it.id == role.playerId }
                    if (player != null) ProfileScreen(
                        player = player, busy = busy, settings = currentProfileSettings,
                        onSaveProfile = vm::updateOwnProfile,
                        onChangePassword = vm::changeOwnPassword,
                        onNotificationChange = profileVm::setNotifications,
                        onBack = { nav.popBackStack() },
                        onLogout = { logoutToSelection(vm, nav) },
                        onHome = { showPlayerHome() },
                        onMap = { nav.navigate(Destinations.MAP) },
                        onScanner = { nav.navigate(Destinations.scanner()) },
                        onCollection = { openCollection() }
                    ) else SessionUnavailable()
                }
                ActiveSession.Administrator, ActiveSession.ContentCreator -> StaffProfileScreen(
                    role = requireNotNull(role), settings = currentProfileSettings,
                    onNotificationChange = profileVm::setNotifications,
                    onBack = { nav.popBackStack() },
                    onLogout = { logoutToSelection(vm, nav) }
                )
                null -> SessionUnavailable()
            }
        }
        composable(Destinations.STAFF) {
            val role = session
            if (role == ActiveSession.Administrator || role == ActiveSession.ContentCreator) {
                StaffScreen(
                    role = role!!, players = players, busy = busy,
                    onLogout = { logoutToSelection(vm, nav) },
                    onOpenMap = { nav.navigate(Destinations.MAP) },
                    onManagePlaces = { catalogVm.clearMessage(); nav.navigate(Destinations.MANAGE_PLACES) },
                    onManageCapsules = { catalogVm.clearMessage(); nav.navigate(Destinations.MANAGE_CAPSULES) },
                    onOpenRetosOnline = { nav.navigate(Destinations.RETOS_ONLINE) },
                    onOpenProfile = { nav.navigate(Destinations.PROFILE) },
                    onOpenNotifications = { nav.navigate(Destinations.NOTIFICATIONS) },
                    unreadNotifications = currentNoticesState.unread,
                    onUpdate = vm::updatePlayer,
                    onDelete = vm::deletePlayer
                )
            } else SessionUnavailable()
        }
        composable(Destinations.NOTIFICATIONS) {
            if (activeOwner != null) NotificationsScreen(
                state = currentNoticesState,
                preferenceEnabled = currentProfileSettings.notificationsEnabled,
                onBack = { nav.popBackStack() },
                onOpen = { notice ->
                    if (notice.ownerKey == activeOwner) {
                        noticesVm.markRead(notice.id)
                        openNoticeDestination(notice)
                    }
                },
                onTest = noticesVm::test,
                onReadAll = noticesVm::markAllRead,
                onClearRead = noticesVm::deleteRead
            ) else SessionUnavailable()
        }
        composable(Destinations.COLLECTION) {
            val player = players.firstOrNull { it.id == activePlayerId }
            if (player != null) CollectionScreen(
                playerName = player.name,
                state = currentLearningState,
                onHome = { showPlayerHome() },
                onMap = { nav.navigate(Destinations.MAP) },
                onScanner = { nav.navigate(Destinations.scanner()) },
                onHistory = { nav.navigate(Destinations.HISTORY) },
                onProgress = { nav.navigate(Destinations.PROGRESS) },
                onProfile = { nav.navigate(Destinations.PROFILE) },
                onVideo = { nav.navigate(Destinations.video(it)) },
                onPoint = { nav.navigate(Destinations.detail(it)) },
                onSelfie = { nav.navigate(Destinations.selfie(it)) }
            ) else SessionUnavailable()
        }
        composable(Destinations.HISTORY) {
            if (activePlayerId != null) HistoryScreen(
                state = currentLearningState,
                onBack = { nav.popBackStack() },
                onHome = { showPlayerHome() },
                onMap = { nav.navigate(Destinations.MAP) },
                onScanner = { nav.navigate(Destinations.scanner()) },
                onCollection = { openCollection() },
                onProfile = { nav.navigate(Destinations.PROFILE) },
                onOpenEvent = { event ->
                    nav.navigate(when (event.kind) {
                        ActivityKind.QR_DISCOVERED -> Destinations.detail(event.pointId)
                        ActivityKind.VIDEO_WATCHED -> Destinations.video(event.pointId)
                        ActivityKind.SELFIE_REWARDED -> Destinations.selfie(event.pointId)
                    })
                }
            ) else SessionUnavailable()
        }
        composable(Destinations.MANAGE_PLACES) {
            if (session == ActiveSession.Administrator) {
                ManagePlacesScreen(
                    places = mapPoints, busy = catalogBusy, message = catalogMessage,
                    onBack = { nav.popBackStack() },
                    onSave = { id, input, errors, done ->
                        catalogVm.savePlace(session, id, input, errors, done)
                    },
                    onDelete = { catalogVm.deletePlace(session, it) },
                    onOpenCapsules = { catalogVm.clearMessage(); nav.navigate(Destinations.MANAGE_CAPSULES) }
                )
            } else SessionUnavailable()
        }
        composable(Destinations.MANAGE_CAPSULES) {
            if (session == ActiveSession.Administrator || session == ActiveSession.ContentCreator) {
                ManageCapsulesScreen(
                    isAdmin = session == ActiveSession.Administrator,
                    places = mapPoints, contents = qrContents,
                    busy = catalogBusy, message = catalogMessage,
                    onBack = { nav.popBackStack() },
                    onSave = { input, errors, done ->
                        catalogVm.saveCapsule(session, input, errors, done)
                    },
                    onPublish = { id, approved -> catalogVm.publish(session, id, approved) },
                    onDelete = { id -> catalogVm.deleteCapsule(session, id) },
                    onQr = { id -> nav.navigate(Destinations.staffQr(id)) },
                    onPreview = { id -> nav.navigate(Destinations.video(id)) }
                )
            } else SessionUnavailable()
        }
        composable(Destinations.STAFF_QR,
            arguments = listOf(navArgument("pointId") { type = NavType.LongType })
        ) { entry ->
            if (session == ActiveSession.Administrator) {
                val pointId = entry.arguments?.getLong("pointId") ?: -1L
                StaffQrScreen(qrContents.firstOrNull { it.pointId == pointId && it.published },
                    onBack = { nav.popBackStack() })
            } else SessionUnavailable()
        }
        composable(Destinations.MAP) {
            if (session != null) {
                SantiagoMapScreen(
                    points = if (activePlayerId == null) mapPoints else mapPoints.filter { it.id in playerVisibleIds },
                    discoveredPointIds = discoveredPointIds,
                    showPlayerNav = activePlayerId != null,
                    onBack = { nav.popBackStack() },
                    onOpenPoint = { nav.navigate(Destinations.detail(it)) },
                    onOpenScanner = { nav.navigate(Destinations.scanner()) },
                    onHome = { showPlayerHome() },
                    onCollection = { openCollection() },
                    onProfile = { nav.navigate(Destinations.PROFILE) }
                )
            } else SessionUnavailable()
        }
        composable(Destinations.DETAIL, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
            if (session != null) {
                val id = entry.arguments?.getLong("id") ?: -1L
                // Un jugador no puede entrar por navegación residual a un punto no publicado
                // que no descubrió. El personal sí puede revisar todos los borradores.
                if (activePlayerId != null && id !in playerVisibleIds) {
                    SessionUnavailable()
                    return@composable
                }
                MapPointDetailScreen(
                    point = mapPoints.firstOrNull { it.id == id },
                    discovered = id in discoveredPointIds,
                    canScan = activePlayerId != null,
                    canViewVideo = qrContents.any { it.pointId == id && it.published } &&
                        (activePlayerId == null || id in discoveredPointIds),
                    onViewVideo = { nav.navigate(Destinations.video(id)) },
                    canSelfie = activePlayerId != null && id in discoveredPointIds &&
                        mapPoints.any { it.id == id && it.touristSpot },
                    selfieCompleted = selfieRewards.any { it.playerId == activePlayerId && it.pointId == id },
                    onSelfie = { nav.navigate(Destinations.selfie(id)) },
                    onBack = { nav.popBackStack() },
                    onSeeMap = {
                        nav.navigate(Destinations.MAP) { launchSingleTop = true }
                    },
                    onScan = { nav.navigate(Destinations.scanner(id)) }
                )
            } else SessionUnavailable()
        }
        composable(Destinations.SCANNER, arguments = listOf(navArgument("pointId") { type = NavType.LongType })) { entry ->
            if (activePlayerId == null) {
                SessionUnavailable()
            } else {
                val expectedId = (entry.arguments?.getLong("pointId") ?: -1L).takeIf { it > 0 }
                QrScannerScreen(
                    placeName = mapPoints.firstOrNull { it.id == expectedId }?.title,
                    processing = qrProcessing,
                    onBack = { nav.popBackStack() },
                    onScan = { raw, onError ->
                        qrVm.scan(activePlayerId, raw, expectedId) { outcome ->
                            when (outcome) {
                                is QrScanOutcome.Accepted -> {
                                    newlyUnlocked = activePlayerId to outcome.pointId
                                    if (outcome.earned > 0) {
                                        noticesVm.qrDiscovered(activePlayerId, outcome.pointId,
                                            mapPoints.firstOrNull { it.id == outcome.pointId }?.title ?: "Santiago")
                                    }
                                    nav.navigate(Destinations.result(outcome.pointId, outcome.earned)) {
                                    popUpTo(Destinations.SCANNER) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                                is QrScanOutcome.Rejected -> onError(outcome.message)
                            }
                        }
                    }
                )
            }
        }
        composable(
            Destinations.RESULT,
            arguments = listOf(
                navArgument("pointId") { type = NavType.LongType },
                navArgument("earned") { type = NavType.IntType }
            )
        ) { entry ->
            if (activePlayerId == null) {
                SessionUnavailable()
            } else {
                val pointId = entry.arguments?.getLong("pointId") ?: -1L
                val point = mapPoints.firstOrNull { it.id == pointId }
                QrResultScreen(
                    placeName = point?.title ?: "Lugar de Santiago",
                    touristSpot = point?.touristSpot ?: false,
                    content = qrContents.firstOrNull { it.pointId == pointId },
                    earned = entry.arguments?.getInt("earned") ?: 0,
                    onSeeVideo = { nav.navigate(Destinations.video(pointId)) },
                    selfieCompleted = selfieRewards.any { it.playerId == activePlayerId && it.pointId == pointId },
                    onSelfie = { nav.navigate(Destinations.selfie(pointId)) },
                    onGoMap = {
                        nav.navigate(Destinations.MAP) {
                            popUpTo(Destinations.DASHBOARD) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
        composable(Destinations.SELFIE,
            arguments = listOf(navArgument("pointId") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("pointId") ?: -1L
            val point = mapPoints.firstOrNull { it.id == id }
            val player = activePlayerId
            if (player != null && point?.touristSpot == true && id in discoveredPointIds) {
                SelfieTouristScreen(
                    pointName = point.title,
                    reward = selfieRewards.firstOrNull { it.playerId == player && it.pointId == id },
                    checking = checkingSelfie,
                    onBack = { nav.popBackStack() },
                    onCaptured = { uri, onResult -> selfieVm.checkAndSave(player, id, uri) { outcome ->
                        if (outcome is cl.triskeledu.aprendoia.data.repository.SelfieOutcome.Awarded && outcome.earned > 0) {
                            noticesVm.selfieAwarded(player, id, point.title)
                        }
                        onResult(outcome)
                    } }
                )
            } else SessionUnavailable()
        }
        composable(Destinations.VIDEO,
            arguments = listOf(navArgument("pointId") { type = NavType.LongType })
        ) { entry ->
            val pointId = entry.arguments?.getLong("pointId") ?: -1L
            val isStaff = session == ActiveSession.Administrator || session == ActiveSession.ContentCreator
            val playerCanView = activePlayerId != null && pointId in discoveredPointIds &&
                qrContents.any { it.pointId == pointId && it.published }
            if (isStaff || playerCanView) {
                VideoEducationalScreen(
                    pointName = mapPoints.firstOrNull { it.id == pointId }?.title ?: "Santiago",
                    content = qrContents.firstOrNull { it.pointId == pointId },
                    canTrack = playerCanView,
                    watched = watchedVideos.any { it.pointId == pointId },
                    saving = savingVideo,
                    onBack = { nav.popBackStack() },
                    onMarkWatched = { onError ->
                        val id = activePlayerId
                        if (id == null) onError("El rol actual solo puede previsualizar videos.")
                        else videoVm.markWatched(id, pointId) { result ->
                            if (result is WatchOutcome.Rejected) onError(result.reason)
                            if (result is WatchOutcome.Registered) {
                                noticesVm.videoWatched(id, pointId,
                                    qrContents.firstOrNull { it.pointId == pointId }?.videoTitle ?: "Cápsula IA")
                            }
                        }
                    }
                )
            } else {
                SessionUnavailable()
            }
        }
    }
}

private fun logoutToSelection(vm: AppViewModel, nav: NavHostController) {
    vm.logout()
    nav.navigate(Destinations.SELECT) {
        popUpTo(Destinations.SELECT) { inclusive = true }
        launchSingleTop = true
    }
}

@Composable
private fun SessionUnavailable() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Sesión no disponible. Regresa a la selección de jugadores.")
    }
}
