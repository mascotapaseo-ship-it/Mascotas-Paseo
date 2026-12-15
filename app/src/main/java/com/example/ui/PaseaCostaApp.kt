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
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import androidx.compose.ui.text.style.TextAlign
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
import com.example.data.PaseaCostaRepository
import com.example.data.PaseaFormat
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
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.PetScreen
import com.example.ui.screens.PlansScreen
import com.example.ui.screens.TrackingScreen
import com.example.ui.screens.WalksScreen
import com.example.ui.theme.LocalPaseaColors
import com.example.ui.theme.PaseaCostaTheme
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.launch

@Composable
fun PaseaCostaApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    remember(context) { FirebaseClient.ensureInitialized(context) }
    val auth = remember { FirebaseClient.auth() }
    val webClientId = remember(context) { context.getString(R.string.default_web_client_id) }

    val currentUser by remember(auth) { AuthHelper.authStateFlow(auth) }
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

    var authBusy by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (auth.currentUser == null) {
            authBusy = true
            when (val res = AuthHelper.attemptAutoSignIn(context, webClientId, auth)) {
                is AuthResult.Error -> authError = res.message
                else -> Unit
            }
            authBusy = false
        }
    }

    val user = currentUser
    if (user == null) {
        PaseaCostaTheme {
            AuthScreen(
                isLoading = authBusy,
                errorMessage = authError,
                onGoogleSignIn = {
                    scope.launch {
                        authBusy = true
                        authError = null
                        when (val res = AuthHelper.signInWithGoogleButton(context, webClientId, auth)) {
                            is AuthResult.Error -> authError = res.message
                            AuthResult.Cancelled -> Unit
                            is AuthResult.Success -> Unit
                        }
                        authBusy = false
                    }
                }
            )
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

            val themeMode = (workspaceState as? WorkspaceUiState.Ready)?.data?.workspace?.theme ?: "auto"
            PaseaCostaTheme(themeMode = themeMode) {
                AuthenticatedAppContent(
                    workspaceState = workspaceState,
                    uiState = uiState,
                    userEmail = user.email,
                    vm = vm,
                    onSignOut = {
                        scope.launch {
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

@Composable
private fun AuthenticatedAppContent(
    workspaceState: WorkspaceUiState,
    uiState: NavigationAndModalState,
    userEmail: String?,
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
        uiState.showEmployeeFormModal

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
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.94f)
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(9.dp))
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
            },
            bottomBar = {
                if (!isWide && !uiState.isAdminMode) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        ClientTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = uiState.clientTab == tab,
                                onClick = { vm.selectClientTab(tab) },
                                icon = { Icon(clientTabIcon(tab), contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_client_${tab.name.lowercase()}")
                            )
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
                        if (!uiState.isAdminMode) {
                            ClientTab.entries.forEach { tab ->
                                NavigationRailItem(
                                    selected = uiState.clientTab == tab,
                                    onClick = { vm.selectClientTab(tab) },
                                    icon = { Icon(clientTabIcon(tab), contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1) }
                                )
                            }
                        } else {
                            AdminTab.entries.forEach { tab ->
                                NavigationRailItem(
                                    selected = uiState.adminTab == tab,
                                    onClick = { vm.selectAdminTab(tab) },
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
                                        onSetCycle = { vm.setCycle(it) },
                                        onPickPlan = { vm.pickPlan(it) },
                                        onNavigateTab = { vm.selectClientTab(it) },
                                        onOpenWhatsApp = {
                                            openWhatsAppSupport(context, data.workspace.whatsapp) { err ->
                                                vm.showToast(err)
                                            }
                                        },
                                        onResetData = { vm.resetAllData() }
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
                                        onError = { vm.showToast(it) }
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
                                        onNewClient = { vm.openClientForm(null) }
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
                                        onToggleEmployee = { vm.toggleEmployeeStatus(it) }
                                    )
                                    AdminTab.PASEOS -> AdminWalksScreen(
                                        data = data,
                                        uiState = uiState,
                                        onFilterChanged = { st, wk -> vm.updateWalkFilters(status = st, walker = wk) },
                                        onStartWalk = { vm.startWalk(it) },
                                        onFinishWalk = { vm.finishWalk(it) }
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
        val walker = data.employees.firstOrNull {
            it.id == PaseaFormat.autoAssignWalkerId(data.myPet, data.employees)
        }
        WalkerChatSheet(
            walker = walker,
            messages = data.chatMessages,
            onSend = { vm.sendChatMessage(it) },
            onDismiss = { vm.closeChat() }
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
            onSave = { existing, name, phone, city, rating, zonesCsv, photo ->
                vm.saveEmployee(existing, name, phone, city, rating, zonesCsv, photo)
            },
            onError = { vm.showToast(it) },
            onDismiss = { vm.closeEmployeeForm() }
        )
    }
}

@Composable
private fun AdminHorizontalTabStrip(
    selected: AdminTab,
    onSelect: (AdminTab) -> Unit
) {
    val sem = LocalPaseaColors.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, sem.line)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdminTab.entries.forEach { tab ->
                val isSelected = selected == tab
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .clickable { onSelect(tab) }
                        .testTag("nav_admin_${tab.name.lowercase()}"),
                    shape = RoundedCornerShape(99.dp),
                    color = if (isSelected) sem.sun else sem.surfaceElevated,
                    border = if (isSelected) null else BorderStroke(1.dp, sem.line)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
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
                            color = if (isSelected) sem.sunInk else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun clientTabIcon(tab: ClientTab): ImageVector = when (tab) {
    ClientTab.PLANES -> Icons.Rounded.AutoAwesome
    ClientTab.MASCOTA -> Icons.Rounded.Pets
    ClientTab.PASEOS -> Icons.Rounded.CalendarMonth
    ClientTab.RASTREO -> Icons.Rounded.MyLocation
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
