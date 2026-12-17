package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.AdminTab
import com.example.data.AuthHelper
import com.example.data.AuthResult
import com.example.data.ClientTab
import com.example.data.CloudSyncStatus
import com.example.data.FirebaseClient
import com.example.data.PaseaCatalog
import com.example.data.PaseaCostaRepository
import com.example.data.PaseaFormat
import com.example.data.UserWorkspace
import com.example.ui.components.AdminWalkFormDialog
import com.example.ui.components.ClientDetailDialog
import com.example.ui.components.ClientFormDialog
import com.example.ui.components.EmployeeFormDialog
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.PaseaCard
import com.example.ui.components.PhotoLightboxDialog
import com.example.ui.components.PinAccessDialog
import com.example.ui.components.WalkerChatSheet
import com.example.ui.screens.AdminClientsScreen
import com.example.ui.screens.AdminConfigScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminEmployeesScreen
import com.example.ui.screens.AdminNoticesScreen
import com.example.ui.screens.AdminPhotosScreen
import com.example.ui.screens.AdminStatsScreen
import com.example.ui.screens.AdminWalksScreen
import com.example.ui.screens.GoogleSignInPromptSheet
import com.example.ui.screens.GuestPetPreviewScreen
import com.example.ui.screens.GuestTrackingPreviewScreen
import com.example.ui.screens.GuestWalksPreviewScreen
import com.example.ui.screens.PetScreen
import com.example.ui.screens.PlansScreen
import com.example.ui.screens.TrackingScreen
import com.example.ui.screens.WalksScreen
import com.example.ui.theme.LocalPaseaColors
import com.example.ui.theme.PaseaCostaTheme
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.launch

sealed interface PendingServiceAction {
    data class SelectPlan(val planId: String, val cycle: Long) : PendingServiceAction
    data class OpenTab(val tab: ClientTab) : PendingServiceAction
    data object OpenAdmin : PendingServiceAction
    data object None : PendingServiceAction
}

@Composable
fun PaseaCostaApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    remember(context) { FirebaseClient.ensureInitialized(context) }
    val auth = remember { FirebaseClient.auth() }
    val webClientId = remember(context) { context.getString(R.string.default_web_client_id) }

    val currentUser by remember(auth) { AuthHelper.authStateFlow(auth) }
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

    LaunchedEffect(Unit) {
        if (auth.currentUser == null) {
            AuthHelper.attemptAutoSignIn(context, webClientId, auth)
        }
    }

    var authBusy by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var showSignInSheet by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<PendingServiceAction?>(null) }
    var guestTheme by remember { mutableStateOf("light") }
    var guestCycle by remember { mutableLongStateOf(1L) }
    var guestTab by remember { mutableStateOf(ClientTab.PLANES) }

    val requestSignInForService: (PendingServiceAction) -> Unit = { action ->
        pendingAction = action
        authError = null
        showSignInSheet = true
    }

    val user = currentUser
    if (user == null) {
        PaseaCostaTheme(themeMode = guestTheme) {
            GuestAppContent(
                selectedTab = guestTab,
                cycle = guestCycle,
                onSelectTab = { guestTab = it },
                onSetCycle = { guestCycle = it },
                onCycleTheme = {
                    val order = listOf("auto", "light", "dark")
                    guestTheme = order[(order.indexOf(guestTheme).coerceAtLeast(0) + 1) % order.size]
                },
                onRequestService = requestSignInForService
            )

            if (showSignInSheet) {
                val (promptTitle, promptSubtitle, planIdForSheet) = when (val act = pendingAction) {
                    is PendingServiceAction.SelectPlan -> {
                        val planName = PaseaCatalog.getPlan(act.planId)?.name ?: "tu plan"
                        Triple(
                            "Inicia sesión para activar el Plan $planName",
                            "Conecta tu cuenta de Google para guardar tu plan, registrar a tu mascota y agendar tus paseos.",
                            act.planId
                        )
                    }
                    is PendingServiceAction.OpenTab -> when (act.tab) {
                        ClientTab.MASCOTA -> Triple(
                            "Inicia sesión para registrar a tu mascota",
                            "Conecta tu cuenta de Google para guardar el perfil de tu perro y asignarle un paseador verificado.",
                            null
                        )
                        ClientTab.PASEOS -> Triple(
                            "Inicia sesión para agendar paseos",
                            "Conecta tu cuenta de Google para reservar horarios, ver a tu paseador y recibir fotos.",
                            null
                        )
                        ClientTab.RASTREO -> Triple(
                            "Inicia sesión para activar el rastreo GPS",
                            "Conecta tu cuenta de Google para seguir el recorrido de tu perro en tiempo real.",
                            null
                        )
                        ClientTab.PLANES -> Triple(
                            "Inicia sesión con Google",
                            "Guarda tu plan, tu mascota y tus paseos sincronizados en la nube.",
                            null
                        )
                    }
                    PendingServiceAction.OpenAdmin -> Triple(
                        "Inicia sesión para abrir el panel",
                        "Conecta tu cuenta de Google antes de ingresar al panel de administración.",
                        null
                    )
                    PendingServiceAction.None, null -> Triple(
                        "Inicia sesión con Google",
                        "Conecta tu cuenta de Google para pedir servicios, registrar tu mascota y gestionar tus paseos.",
                        null
                    )
                }

                GoogleSignInPromptSheet(
                    title = promptTitle,
                    subtitle = promptSubtitle,
                    selectedPlanId = planIdForSheet,
                    selectedCycle = (pendingAction as? PendingServiceAction.SelectPlan)?.cycle ?: guestCycle,
                    isLoading = authBusy,
                    errorMessage = authError,
                    onGoogleSignIn = {
                        scope.launch {
                            authBusy = true
                            authError = null
                            when (val res = AuthHelper.signInWithGoogleButton(context, webClientId, auth)) {
                                is AuthResult.Error -> authError = res.message
                                AuthResult.Cancelled -> Unit
                                is AuthResult.Success -> {
                                    showSignInSheet = false
                                }
                            }
                            authBusy = false
                        }
                    },
                    onDismiss = {
                        showSignInSheet = false
                        pendingAction = null
                        authError = null
                    }
                )
            }
        }
    } else {
        key(user.uid) {
            val vm: PaseaCostaViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val firestore = FirebaseClient.ensureInitialized(app)
                        val firebaseAuth = FirebaseClient.auth()
                        PaseaCostaViewModel(
                            uid = user.uid,
                            repo = PaseaCostaRepository(firestore, firebaseAuth)
                        )
                    }
                }
            )
            val workspaceState by vm.workspaceState.collectAsStateWithLifecycle()
            val uiState by vm.ui.collectAsStateWithLifecycle()

            LaunchedEffect(user.uid, workspaceState is WorkspaceUiState.Ready) {
                if (workspaceState is WorkspaceUiState.Ready) {
                    val action = pendingAction
                    if (action != null) {
                        pendingAction = null
                        when (action) {
                            is PendingServiceAction.SelectPlan -> {
                                vm.activatePlanFromPending(action.planId, action.cycle)
                            }
                            is PendingServiceAction.OpenTab -> {
                                vm.selectClientTab(action.tab)
                            }
                            PendingServiceAction.OpenAdmin -> {
                                vm.onLockClicked()
                            }
                            PendingServiceAction.None -> {
                                if (guestTab != ClientTab.PLANES) {
                                    vm.selectClientTab(guestTab)
                                }
                            }
                        }
                    }
                }
            }

            val themeMode = (workspaceState as? WorkspaceUiState.Ready)?.data?.workspace?.theme ?: guestTheme
            PaseaCostaTheme(themeMode = themeMode) {
                AuthenticatedAppContent(
                    workspaceState = workspaceState,
                    uiState = uiState,
                    userEmail = user.email,
                    userDisplayName = user.displayName,
                    userPhotoUrl = user.photoUrl?.toString(),
                    vm = vm,
                    onSignOut = {
                        scope.launch {
                            guestTab = ClientTab.PLANES
                            pendingAction = null
                            showSignInSheet = false
                            AuthHelper.signOut(
                                context = context,
                                auth = auth,
                                onBeforeSignOut = { vm.prepareForSignOut() }
                            )
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GuestAppContent(
    selectedTab: ClientTab,
    cycle: Long,
    onSelectTab: (ClientTab) -> Unit,
    onSetCycle: (Long) -> Unit,
    onCycleTheme: () -> Unit,
    onRequestService: (PendingServiceAction) -> Unit
) {
    val context = LocalContext.current
    val sem = LocalPaseaColors.current
    val snackbarHostState = remember { SnackbarHostState() }
    val guestData = remember(cycle) {
        PaseaData(
            workspace = UserWorkspace(
                brandName = "PaseaCosta",
                cycle = cycle
            )
        )
    }

    BackHandler(enabled = selectedTab != ClientTab.PLANES) {
        onSelectTab(ClientTab.PLANES)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 640.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Column {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                        ),
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(MaterialTheme.colorScheme.primary, sem.seaGradientEnd)
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Pets,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        actions = {
                            FilledTonalButton(
                                onClick = { onRequestService(PendingServiceAction.None) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("top_guest_sign_in_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Login,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = stringResource(R.string.guest_sign_in_action),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            IconButton(
                                onClick = onCycleTheme,
                                modifier = Modifier.testTag("top_theme_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Brightness6,
                                    contentDescription = stringResource(R.string.change_theme)
                                )
                            }
                            IconButton(
                                onClick = { onRequestService(PendingServiceAction.OpenAdmin) },
                                modifier = Modifier.testTag("top_admin_lock_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = stringResource(R.string.admin_lock),
                                    tint = sem.inkMuted
                                )
                            }
                        }
                    )
                    HorizontalDivider(color = sem.line)
                }
            },
            bottomBar = {
                if (!isWide) {
                    Column {
                        HorizontalDivider(color = sem.line)
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            val navColors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = sem.inkMuted,
                                unselectedTextColor = sem.inkMuted
                            )
                            ClientTab.entries.forEach { tab ->
                                val isSelected = selectedTab == tab
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { onSelectTab(tab) },
                                    colors = navColors,
                                    icon = { Icon(clientTabIcon(tab, isSelected), contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_client_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        openWhatsAppSupport(context, guestData.workspace.whatsapp) { _ -> }
                    },
                    containerColor = WhatsAppGreen,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.testTag("whatsapp_fab")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Chat,
                        contentDescription = stringResource(R.string.whatsapp_support)
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWide) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        val railColors = NavigationRailItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = sem.inkMuted,
                            unselectedTextColor = sem.inkMuted
                        )
                        ClientTab.entries.forEach { tab ->
                            val isSelected = selectedTab == tab
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = { onSelectTab(tab) },
                                colors = railColors,
                                icon = { Icon(clientTabIcon(tab, isSelected), contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        when (selectedTab) {
                            ClientTab.PLANES -> PlansScreen(
                                data = guestData,
                                isGuestMode = true,
                                onSetCycle = onSetCycle,
                                onPickPlan = { planId ->
                                    onRequestService(PendingServiceAction.SelectPlan(planId, cycle))
                                },
                                onHeroPrimaryAction = {
                                    onRequestService(PendingServiceAction.OpenTab(ClientTab.MASCOTA))
                                },
                                onNavigateTab = onSelectTab,
                                onOpenWhatsApp = {
                                    openWhatsAppSupport(context, guestData.workspace.whatsapp) { _ -> }
                                },
                                onResetData = {}
                            )
                            ClientTab.MASCOTA -> GuestPetPreviewScreen(
                                onRequestSignInForPet = {
                                    onRequestService(PendingServiceAction.OpenTab(ClientTab.MASCOTA))
                                },
                                onViewPlans = { onSelectTab(ClientTab.PLANES) }
                            )
                            ClientTab.PASEOS -> GuestWalksPreviewScreen(
                                onRequestSignInForWalks = {
                                    onRequestService(PendingServiceAction.OpenTab(ClientTab.PASEOS))
                                },
                                onViewPlans = { onSelectTab(ClientTab.PLANES) }
                            )
                            ClientTab.RASTREO -> GuestTrackingPreviewScreen(
                                onRequestSignInForTracking = {
                                    onRequestService(PendingServiceAction.OpenTab(ClientTab.RASTREO))
                                },
                                onNavigateTab = onSelectTab
                            )
                        }
                        Spacer(Modifier.height(72.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedAppContent(
    workspaceState: WorkspaceUiState,
    uiState: NavigationAndModalState,
    userEmail: String?,
    userDisplayName: String?,
    userPhotoUrl: String?,
    vm: PaseaCostaViewModel,
    onSignOut: () -> Unit
) {
    when (workspaceState) {
        is WorkspaceUiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator()
                    Text("Cargando PaseaCosta...", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        is WorkspaceUiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                PaseaCard {
                    Text("No se pudo conectar", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        workspaceState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = LocalPaseaColors.current.inkMuted
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { vm.bootstrap() }, modifier = Modifier.weight(1f)) {
                            Text("Reintentar")
                        }
                        OutlinedButton(onClick = onSignOut) {
                            Text("Cerrar sesión")
                        }
                    }
                }
            }
        }

        is WorkspaceUiState.Ready -> {
            MainScaffold(
                data = workspaceState.data,
                uiState = uiState,
                userEmail = userEmail,
                userDisplayName = userDisplayName,
                userPhotoUrl = userPhotoUrl,
                vm = vm,
                onSignOut = onSignOut
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScaffold(
    data: PaseaData,
    uiState: NavigationAndModalState,
    userEmail: String?,
    userDisplayName: String?,
    userPhotoUrl: String?,
    vm: PaseaCostaViewModel,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val sem = LocalPaseaColors.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.clearToast()
    }

    val shouldInterceptBack = uiState.isAdminMode ||
        uiState.clientTab != ClientTab.PLANES ||
        uiState.isEditingMyPet ||
        uiState.showNotifsSheet ||
        uiState.showChatSheet ||
        uiState.showPinDialog ||
        uiState.lightboxPhoto != null ||
        uiState.detailPetId != null ||
        uiState.showClientFormModal ||
        uiState.showEmployeeFormModal ||
        uiState.showWalkFormModal

    BackHandler(enabled = shouldInterceptBack) {
        vm.navigateBack()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 640.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Column {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                        ),
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(MaterialTheme.colorScheme.primary, sem.seaGradientEnd)
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = data.workspace.brandName.firstOrNull()?.uppercaseChar()?.toString() ?: "P",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Text(
                                    text = data.workspace.brandName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        actions = {
                            val (syncIcon, syncTint, syncDesc) = when (data.syncInfo.status) {
                                CloudSyncStatus.SYNCED -> Triple(
                                    Icons.Rounded.CloudDone,
                                    sem.ok,
                                    "Sincronizado en tiempo real con Firestore"
                                )
                                CloudSyncStatus.SYNCING -> Triple(
                                    Icons.Rounded.CloudSync,
                                    sem.sun,
                                    "Sincronizando cambios con Firestore"
                                )
                                CloudSyncStatus.OFFLINE_CACHE -> Triple(
                                    Icons.Rounded.CloudOff,
                                    sem.inkMuted,
                                    "Modo sin conexión usando caché local"
                                )
                            }
                            IconButton(
                                onClick = { vm.syncNow() },
                                modifier = Modifier.testTag("top_sync_status_button")
                            ) {
                                Icon(
                                    imageVector = syncIcon,
                                    contentDescription = syncDesc,
                                    tint = syncTint
                                )
                            }
                            IconButton(
                                onClick = { vm.toggleNotifs(true) },
                                modifier = Modifier.testTag("top_notifications_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (data.unreadCount > 0) {
                                            Badge(containerColor = sem.sun, contentColor = sem.sunInk) {
                                                Text(if (data.unreadCount > 9) "9+" else data.unreadCount.toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsNone,
                                        contentDescription = stringResource(R.string.notifications)
                                    )
                                }
                            }
                            IconButton(
                                onClick = { vm.cycleTheme() },
                                modifier = Modifier.testTag("top_theme_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Brightness6,
                                    contentDescription = stringResource(R.string.change_theme)
                                )
                            }
                            IconButton(
                                onClick = { vm.onLockClicked() },
                                modifier = Modifier.testTag("top_admin_lock_button")
                            ) {
                                Icon(
                                    imageVector = if (uiState.isAdminMode) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                    contentDescription = stringResource(R.string.admin_lock),
                                    tint = if (uiState.isAdminMode) sem.ok else sem.inkMuted
                                )
                            }
                        }
                    )
                    HorizontalDivider(color = sem.line)
                }
            },
            bottomBar = {
                if (!isWide && !uiState.isAdminMode) {
                    Column {
                        HorizontalDivider(color = sem.line)
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            val navColors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = sem.inkMuted,
                                unselectedTextColor = sem.inkMuted
                            )
                            ClientTab.entries.forEach { tab ->
                                val isSelected = uiState.clientTab == tab
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { vm.selectClientTab(tab) },
                                    colors = navColors,
                                    icon = { Icon(clientTabIcon(tab, isSelected), contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_client_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            },
            floatingActionButton = {
                if (!uiState.isAdminMode) {
                    FloatingActionButton(
                        onClick = {
                            openWhatsAppSupport(context, data.workspace.whatsapp) { err ->
                                vm.showToast(err)
                            }
                        },
                        containerColor = WhatsAppGreen,
                        contentColor = Color.White,
                        shape = CircleShape,
                        modifier = Modifier.testTag("whatsapp_fab")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Chat,
                            contentDescription = stringResource(R.string.whatsapp_support)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWide) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        val railColors = NavigationRailItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = sem.inkMuted,
                            unselectedTextColor = sem.inkMuted
                        )
                        if (!uiState.isAdminMode) {
                            ClientTab.entries.forEach { tab ->
                                val isSelected = uiState.clientTab == tab
                                NavigationRailItem(
                                    selected = isSelected,
                                    onClick = { vm.selectClientTab(tab) },
                                    colors = railColors,
                                    icon = { Icon(clientTabIcon(tab, isSelected), contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1) }
                                )
                            }
                        } else {
                            AdminTab.entries.forEach { tab ->
                                val isSelected = uiState.adminTab == tab
                                NavigationRailItem(
                                    selected = isSelected,
                                    onClick = { vm.selectAdminTab(tab) },
                                    colors = railColors,
                                    icon = { Icon(adminTabIcon(tab), contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1) }
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    if (!isWide && uiState.isAdminMode) {
                        AdminHorizontalTabStrip(
                            selected = uiState.adminTab,
                            onSelect = { vm.selectAdminTab(it) }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 760.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            if (!uiState.isAdminMode) {
                                when (uiState.clientTab) {
                                    ClientTab.PLANES -> PlansScreen(
                                        data = data,
                                        userEmail = userEmail ?: data.workspace.email.takeIf { it.isNotBlank() },
                                        userDisplayName = userDisplayName ?: data.workspace.displayName.takeIf { it.isNotBlank() },
                                        userPhotoUrl = userPhotoUrl ?: data.workspace.photoUrl.takeIf { it.isNotBlank() },
                                        onSetCycle = { vm.setCycle(it) },
                                        onPickPlan = { vm.pickPlan(it) },
                                        onNavigateTab = { vm.selectClientTab(it) },
                                        onOpenWhatsApp = {
                                            openWhatsAppSupport(context, data.workspace.whatsapp) { err ->
                                                vm.showToast(err)
                                            }
                                        },
                                        onResetData = { vm.resetAllData() },
                                        onSignOut = onSignOut
                                    )
                                    ClientTab.MASCOTA -> PetScreen(
                                        pet = data.myPet,
                                        isEditing = uiState.isEditingMyPet,
                                        employees = data.employees,
                                        onStartEdit = { vm.setEditingMyPet(true) },
                                        onCancelEdit = { vm.setEditingMyPet(false) },
                                        onSavePet = { name, breed, size, age, phone, zone, address, notes, photo ->
                                            vm.saveMyPet(name, breed, size, age, phone, zone, address, notes, photo)
                                        },
                                        onOpenChat = { vm.openChat() },
                                        onError = { vm.showToast(it) },
                                        assignedWalker = data.assignedWalkerFor(data.myPet)
                                    )
                                    ClientTab.PASEOS -> WalksScreen(
                                        data = data,
                                        uiState = uiState,
                                        onNavigateTab = { vm.selectClientTab(it) },
                                        onScheduleWalks = { d, s, r -> vm.scheduleWalks(d, s, r) },
                                        onCancelWalk = { vm.cancelWalk(it) },
                                        onRateWalk = { id, stars -> vm.rateWalk(id, stars) },
                                        onOpenChat = { vm.openChat() },
                                        onOpenPhoto = { vm.openLightbox(it) }
                                    )
                                    ClientTab.RASTREO -> TrackingScreen(
                                        data = data,
                                        onNavigateTab = { vm.selectClientTab(it) },
                                        onStartWalk = { vm.startWalk(it) },
                                        onFinishWalk = { vm.finishWalk(it) },
                                        onOpenChat = { vm.openChat() }
                                    )
                                }
                            } else {
                                when (uiState.adminTab) {
                                    AdminTab.PANEL -> AdminDashboardScreen(
                                        data = data,
                                        onNavigateAdminTab = { vm.selectAdminTab(it) },
                                        onNewEmployee = { vm.openEmployeeForm(null) },
                                        onNewClient = { vm.openClientForm(null) },
                                        onNewWalk = { vm.openWalkForm(null, null) },
                                        onEditWalk = { vm.openWalkForm(it, null) },
                                        onFilterUnassigned = {
                                            vm.updateWalkFilters(status = "scheduled", walker = "__unassigned__")
                                            vm.selectAdminTab(AdminTab.PASEOS)
                                        },
                                        onExitAdmin = { vm.exitAdminMode() }
                                    )
                                    AdminTab.CLIENTES -> AdminClientsScreen(
                                        data = data,
                                        uiState = uiState,
                                        onSearchChanged = { vm.updateClientFilters(query = it) },
                                        onCityFilterChanged = { vm.updateClientFilters(city = it) },
                                        onNewClient = { vm.openClientForm(null) },
                                        onViewClient = { vm.openClientDetail(it.id) },
                                        onEditClient = { vm.openClientForm(it) }
                                    )
                                    AdminTab.EMPLEADOS -> AdminEmployeesScreen(
                                        data = data,
                                        onNewEmployee = { vm.openEmployeeForm(null) },
                                        onEditEmployee = { vm.openEmployeeForm(it) },
                                        onToggleEmployee = { vm.toggleEmployeeStatus(it) },
                                        onViewWalkerWalks = { emp ->
                                            vm.updateWalkFilters(status = "", walker = emp.id)
                                            vm.selectAdminTab(AdminTab.PASEOS)
                                        }
                                    )
                                    AdminTab.PASEOS -> AdminWalksScreen(
                                        data = data,
                                        uiState = uiState,
                                        onFilterChanged = { st, wk -> vm.updateWalkFilters(status = st, walker = wk) },
                                        onNewWalk = { vm.openWalkForm(null, null) },
                                        onEditWalk = { vm.openWalkForm(it, null) },
                                        onStartWalk = { vm.startWalk(it) },
                                        onFinishWalk = { vm.finishWalk(it) },
                                        onChatWalk = { vm.openChat(asWalker = true, targetWalk = it) }
                                    )
                                    AdminTab.FOTOS -> AdminPhotosScreen(
                                        data = data,
                                        uiState = uiState,
                                        onWalkerFilterChanged = { vm.updatePhotoFilters(walker = it) },
                                        onOpenPhoto = { vm.openLightbox(it) }
                                    )
                                    AdminTab.STATS -> AdminStatsScreen(data = data)
                                    AdminTab.AVISOS -> AdminNoticesScreen(
                                        data = data,
                                        onMarkAllRead = { vm.markAllNotificationsRead() }
                                    )
                                    AdminTab.CONFIG -> AdminConfigScreen(
                                        data = data,
                                        userEmail = userEmail,
                                        onSaveConfig = { b, w, p -> vm.saveConfig(b, w, p) },
                                        onSyncNow = { vm.syncNow() },
                                        onExportJson = { shareExportJson(context, vm.buildExportJson()) },
                                        onResetAll = { vm.resetAllData() },
                                        onSignOut = onSignOut
                                    )
                                }
                            }
                            Spacer(Modifier.height(72.dp))
                        }
                    }
                }
            }
        }
    }

    // Overlays, Sheets & Modals
    if (uiState.showNotifsSheet) {
        NotificationsSheet(
            notifications = data.notifications,
            onMarkAllRead = { vm.markAllNotificationsRead() },
            onDismiss = { vm.toggleNotifs(false) }
        )
    }

    if (uiState.showPinDialog) {
        PinAccessDialog(
            errorText = uiState.pinError,
            onSubmitPin = { vm.submitAdminPin(it) },
            onDismiss = { vm.dismissPinDialog() }
        )
    }

    if (uiState.showChatSheet) {
        val targetWalk = uiState.chatWalkId?.let { id -> data.walks.firstOrNull { it.id == id } }
            ?: data.activeClientWalk
        val targetPet = targetWalk?.let { w -> data.pets.firstOrNull { it.id == w.petId } } ?: data.myPet
        val walker = targetWalk?.walkerId?.let { wid -> data.employees.firstOrNull { it.id == wid } }
            ?: data.assignedWalkerFor(targetPet)
        WalkerChatSheet(
            walker = walker,
            messages = data.chatMessages,
            onSend = { vm.sendChatMessage(it) },
            onDismiss = { vm.closeChat() },
            activeWalk = targetWalk,
            pet = targetPet,
            isWalkerConsole = uiState.chatAsWalker
        )
    }

    uiState.lightboxPhoto?.let { photo ->
        PhotoLightboxDialog(
            photoSrc = photo,
            onDismiss = { vm.openLightbox(null) }
        )
    }

    uiState.detailPetId?.let { petId ->
        val targetPet = data.pets.firstOrNull { it.id == petId }
        if (targetPet != null) {
            ClientDetailDialog(
                pet = targetPet,
                employees = data.employees,
                walks = data.walks,
                onEdit = { vm.openClientForm(targetPet) },
                onScheduleWalk = { vm.openWalkForm(null, targetPet.id) },
                onDelete = { vm.deleteClient(targetPet) },
                onDismiss = { vm.openClientDetail(null) }
            )
        }
    }

    if (uiState.showClientFormModal) {
        ClientFormDialog(
            existingPet = uiState.editingClientPet,
            onSave = { id, mine, name, breed, size, age, owner, phone, email, zone, addr, plan, cycle, notes, photo ->
                vm.saveAdminClient(id, mine, name, breed, size, age, owner, phone, email, zone, addr, plan, cycle, notes, photo)
            },
            onError = { vm.showToast(it) },
            onDismiss = { vm.closeClientForm() }
        )
    }

    if (uiState.showEmployeeFormModal) {
        EmployeeFormDialog(
            existing = uiState.editingEmployee,
            onSave = { existing, name, phone, city, rating, zonesCsv, notes, photo, policeVerified, canineFirstAidCertified ->
                vm.saveEmployee(
                    existing,
                    name,
                    phone,
                    city,
                    rating,
                    zonesCsv,
                    notes,
                    photo,
                    policeVerified,
                    canineFirstAidCertified
                )
            },
            onDelete = { vm.deleteEmployee(it) },
            onError = { vm.showToast(it) },
            onDismiss = { vm.closeEmployeeForm() }
        )
    }

    if (uiState.showWalkFormModal) {
        AdminWalkFormDialog(
            existingWalk = uiState.editingWalk,
            prefillPetId = uiState.prefillWalkPetId,
            pets = data.pets,
            employees = data.employees,
            onSave = { existingWalk, petId, walkerId, date, slotId, status, notes ->
                vm.saveAdminWalk(existingWalk, petId, walkerId, date, slotId, status, notes)
            },
            onDelete = { vm.deleteAdminWalk(it) },
            onDismiss = { vm.closeWalkForm() }
        )
    }
}

@Composable
private fun AdminHorizontalTabStrip(
    selected: AdminTab,
    onSelect: (AdminTab) -> Unit
) {
    val sem = LocalPaseaColors.current
    Column {
        Surface(
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AdminTab.entries.forEach { tab ->
                    val isSelected = selected == tab
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(99.dp))
                            .clickable { onSelect(tab) }
                            .testTag("nav_admin_${tab.name.lowercase()}"),
                        shape = RoundedCornerShape(99.dp),
                        color = if (isSelected) sem.sun else sem.surfaceElevated,
                        shadowElevation = if (isSelected) 2.dp else 0.dp,
                        border = if (isSelected) null else BorderStroke(1.dp, sem.line)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = adminTabIcon(tab),
                                contentDescription = null,
                                tint = if (isSelected) sem.sunInk else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isSelected) sem.sunInk else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = sem.line)
    }
}

private fun clientTabIcon(tab: ClientTab, selected: Boolean): ImageVector = when (tab) {
    ClientTab.PLANES -> if (selected) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome
    ClientTab.MASCOTA -> if (selected) Icons.Rounded.Pets else Icons.Outlined.Pets
    ClientTab.PASEOS -> if (selected) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
    ClientTab.RASTREO -> if (selected) Icons.Rounded.MyLocation else Icons.Outlined.MyLocation
}

private fun adminTabIcon(tab: AdminTab): ImageVector = when (tab) {
    AdminTab.PANEL -> Icons.Rounded.Dashboard
    AdminTab.CLIENTES -> Icons.Rounded.Group
    AdminTab.EMPLEADOS -> Icons.Rounded.Badge
    AdminTab.PASEOS -> Icons.Rounded.DirectionsWalk
    AdminTab.FOTOS -> Icons.Rounded.PhotoLibrary
    AdminTab.STATS -> Icons.Rounded.BarChart
    AdminTab.AVISOS -> Icons.Rounded.Notifications
    AdminTab.CONFIG -> Icons.Rounded.Settings
}

private fun openWhatsAppSupport(
    context: Context,
    whatsappNumber: String,
    onError: (String) -> Unit
) {
    val cleanNumber = whatsappNumber.filter { it.isDigit() }.ifBlank { "573000000000" }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$cleanNumber"))
    runCatching {
        context.startActivity(intent)
    }.onFailure {
        onError("No se pudo abrir WhatsApp ($cleanNumber).")
    }
}

private fun shareExportJson(context: Context, json: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "application/json"
        putExtra(Intent.EXTRA_SUBJECT, "paseacosta-backup.json")
        putExtra(Intent.EXTRA_TEXT, json)
    }
    val shareIntent = Intent.createChooser(sendIntent, "Exportar datos de PaseaCosta")
    context.startActivity(shareIntent)
}
