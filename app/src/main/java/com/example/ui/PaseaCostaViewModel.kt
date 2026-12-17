package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AdminTab
import com.example.data.AppNotification
import com.example.data.ChatMessage
import com.example.data.ClientTab
import com.example.data.CloudSyncInfo
import com.example.data.CloudSyncStatus
import com.example.data.Employee
import com.example.data.FirestoreErrorHandler
import com.example.data.PaseaCatalog
import com.example.data.PaseaCostaRepository
import com.example.data.PaseaFormat
import com.example.data.Pet
import com.example.data.SyncSnapshot
import com.example.data.UserWorkspace
import com.example.data.Walk
import com.example.data.WalkPhoto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class PaseaData(
    val workspace: UserWorkspace = UserWorkspace(),
    val pets: List<Pet> = emptyList(),
    val employees: List<Employee> = emptyList(),
    val walks: List<Walk> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
    val chatMessages: List<ChatMessage> = emptyList(),
    val syncInfo: CloudSyncInfo = CloudSyncInfo()
) {
    val myPet: Pet? get() = pets.firstOrNull { it.mine }
    val unreadCount: Int get() = notifications.count { !it.read }
    val activeClientWalk: Walk?
        get() = myPet?.let { pet -> walks.firstOrNull { it.petId == pet.id && it.status == "active" } }

    fun assignedWalkerFor(pet: Pet?): Employee? {
        if (pet == null) return null
        val today = PaseaFormat.todayYmd()
        val activeWalkerId = walks.firstOrNull { it.petId == pet.id && it.status == "active" }?.walkerId
        val nextWalkerId = walks
            .filter { it.petId == pet.id && it.status == "scheduled" && it.date >= today }
            .sortedWith(compareBy<Walk> { it.date }.thenBy { it.slot })
            .firstOrNull()
            ?.walkerId
        val targetId = activeWalkerId ?: nextWalkerId ?: PaseaFormat.autoAssignWalkerId(pet, employees)
        return employees.firstOrNull { it.id == targetId }
    }
}

sealed interface WorkspaceUiState {
    data object Loading : WorkspaceUiState
    data class Ready(val data: PaseaData) : WorkspaceUiState
    data class Error(val message: String) : WorkspaceUiState
}

data class NavigationAndModalState(
    val isAdminMode: Boolean = false,
    val clientTab: ClientTab = ClientTab.PLANES,
    val adminTab: AdminTab = AdminTab.PANEL,
    val isEditingMyPet: Boolean = false,
    val showNotifsSheet: Boolean = false,
    val showChatSheet: Boolean = false,
    val chatAsWalker: Boolean = false,
    val chatWalkId: String? = null,
    val showPinDialog: Boolean = false,
    val pinError: String? = null,
    val lightboxPhoto: String? = null,
    val detailPetId: String? = null,
    val showClientFormModal: Boolean = false,
    val editingClientPet: Pet? = null,
    val showEmployeeFormModal: Boolean = false,
    val editingEmployee: Employee? = null,
    val showWalkFormModal: Boolean = false,
    val editingWalk: Walk? = null,
    val prefillWalkPetId: String? = null,
    val clientSearch: String = "",
    val clientCityFilter: String = "",
    val walkStatusFilter: String = "",
    val walkWalkerFilter: String = "",
    val walkDateFilter: String = "",
    val photoWalkerFilter: String = "",
    val photoDateFilter: String = "",
    val lastWalkDate: String = PaseaFormat.todayYmd(),
    val lastWalkSlot: String = PaseaCatalog.SLOTS.first().id,
    val lastWalkRepeat: Boolean = false,
    val toastMessage: String? = null,
    val isBusy: Boolean = false
)

class PaseaCostaViewModel(
    private val uid: String,
    private val repo: PaseaCostaRepository
) : ViewModel() {

    private val _workspaceState = MutableStateFlow<WorkspaceUiState>(WorkspaceUiState.Loading)
    val workspaceState: StateFlow<WorkspaceUiState> = _workspaceState.asStateFlow()

    private val _ui = MutableStateFlow(NavigationAndModalState())
    val ui: StateFlow<NavigationAndModalState> = _ui.asStateFlow()

    private var streamJob: Job? = null
    private var simJob: Job? = null
    private var activeSimWalkId: String? = null

    init {
        bootstrap()
    }

    fun bootstrap() {
        streamJob?.cancel()
        streamJob = viewModelScope.launch {
            _workspaceState.value = WorkspaceUiState.Loading
            val seedRes = repo.ensureSeeded()
            if (seedRes.isFailure) {
                val err = seedRes.exceptionOrNull()!!
                if (err is CancellationException) throw err
                _workspaceState.value = WorkspaceUiState.Error(
                    FirestoreErrorHandler.mapToSpanishMessage(err)
                )
                return@launch
            }

            combine(
                repo.observeWorkspace(uid),
                repo.observePets(uid),
                repo.observeEmployees(uid),
                repo.observeWalks(uid),
                repo.observeNotifications(uid),
                repo.observeChatMessages(uid)
            ) { arr ->
                @Suppress("UNCHECKED_CAST")
                val wsRes = arr[0] as Result<SyncSnapshot<UserWorkspace?>>
                @Suppress("UNCHECKED_CAST")
                val petsRes = arr[1] as Result<SyncSnapshot<List<Pet>>>
                @Suppress("UNCHECKED_CAST")
                val empRes = arr[2] as Result<SyncSnapshot<List<Employee>>>
                @Suppress("UNCHECKED_CAST")
                val walksRes = arr[3] as Result<SyncSnapshot<List<Walk>>>
                @Suppress("UNCHECKED_CAST")
                val notifsRes = arr[4] as Result<SyncSnapshot<List<AppNotification>>>
                @Suppress("UNCHECKED_CAST")
                val chatRes = arr[5] as Result<SyncSnapshot<List<ChatMessage>>>

                val results = listOf(wsRes, petsRes, empRes, walksRes, notifsRes, chatRes)
                val firstFailure = results.firstOrNull { it.isFailure }
                if (firstFailure != null) {
                    WorkspaceUiState.Error(
                        firstFailure.exceptionOrNull()?.message
                            ?: "No pudimos cargar tu información en la nube."
                    )
                } else {
                    val snapshots = results.mapNotNull { it.getOrNull() }
                    val pendingCount = snapshots.count { it.hasPendingWrites }
                    val allFromCache = snapshots.isNotEmpty() && snapshots.all { it.isFromCache }
                    val syncStatus = when {
                        pendingCount > 0 -> CloudSyncStatus.SYNCING
                        allFromCache -> CloudSyncStatus.OFFLINE_CACHE
                        else -> CloudSyncStatus.SYNCED
                    }
                    val ws = wsRes.getOrNull()?.data ?: UserWorkspace(userId = uid)
                    val data = PaseaData(
                        workspace = ws,
                        pets = petsRes.getOrNull()?.data.orEmpty(),
                        employees = empRes.getOrNull()?.data.orEmpty(),
                        walks = walksRes.getOrNull()?.data.orEmpty(),
                        notifications = notifsRes.getOrNull()?.data.orEmpty(),
                        chatMessages = chatRes.getOrNull()?.data.orEmpty(),
                        syncInfo = CloudSyncInfo(
                            status = syncStatus,
                            pendingCollections = pendingCount,
                            lastSyncedAtMs = System.currentTimeMillis()
                        )
                    )
                    WorkspaceUiState.Ready(data)
                }
            }
                .catch { err ->
                    if (err is CancellationException) throw err
                    emit(WorkspaceUiState.Error(FirestoreErrorHandler.mapToSpanishMessage(err)))
                }
                .collect { next ->
                    _workspaceState.value = next
                    if (next is WorkspaceUiState.Ready) {
                        val activeWalk = next.data.walks.firstOrNull { it.status == "active" }
                        if (activeWalk != null && activeSimWalkId != activeWalk.id) {
                            launchWalkSimulation(activeWalk.id)
                        } else if (activeWalk == null) {
                            stopWalkSimulation()
                        }
                    }
                }
        }
    }

    fun prepareForSignOut() {
        stopWalkSimulation()
        streamJob?.cancel()
        streamJob = null
    }

    fun syncNow() {
        viewModelScope.launch {
            repo.syncPendingWrites().onSuccess {
                showToast("Datos sincronizados con Firebase Firestore")
            }.onFailure { err ->
                showToast(FirestoreErrorHandler.mapToSpanishMessage(err))
            }
        }
    }

    private fun currentData(): PaseaData? =
        (_workspaceState.value as? WorkspaceUiState.Ready)?.data

    fun showToast(message: String) {
        _ui.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        _ui.update { it.copy(toastMessage = null) }
    }

    fun selectClientTab(tab: ClientTab) {
        _ui.update { it.copy(clientTab = tab, isEditingMyPet = false) }
    }

    fun selectAdminTab(tab: AdminTab) {
        _ui.update { it.copy(adminTab = tab) }
    }

    fun cycleTheme() {
        val current = currentData()?.workspace?.theme ?: "auto"
        val order = listOf("auto", "light", "dark")
        val next = order[(order.indexOf(current).coerceAtLeast(0) + 1) % order.size]
        val label = when (next) {
            "light" -> "Claro"
            "dark" -> "Oscuro"
            else -> "Auto"
        }
        viewModelScope.launch {
            repo.updateWorkspaceFields(mapOf("theme" to next)).onSuccess {
                showToast("Tema: $label")
            }.onFailure {
                showToast(it.message ?: "Error al cambiar tema")
            }
        }
    }

    fun onLockClicked() {
        if (_ui.value.isAdminMode) {
            _ui.update { it.copy(isAdminMode = false) }
            showToast("Modo cliente")
        } else {
            _ui.update { it.copy(showPinDialog = true, pinError = null) }
        }
    }

    fun dismissPinDialog() {
        _ui.update { it.copy(showPinDialog = false, pinError = null) }
    }

    fun submitAdminPin(pin: String) {
        val expected = currentData()?.workspace?.adminPin?.takeIf { it.length >= 4 } ?: PaseaCatalog.DEFAULT_PIN
        if (pin.trim() == expected) {
            _ui.update {
                it.copy(
                    isAdminMode = true,
                    adminTab = AdminTab.PANEL,
                    showPinDialog = false,
                    pinError = null
                )
            }
            showToast("Panel de administración")
        } else {
            _ui.update { it.copy(pinError = "Contraseña incorrecta") }
        }
    }

    fun exitAdminMode() {
        _ui.update { it.copy(isAdminMode = false) }
    }

    fun navigateBack(): Boolean {
        val state = _ui.value
        return when {
            state.lightboxPhoto != null -> {
                _ui.update { it.copy(lightboxPhoto = null) }; true
            }
            state.showChatSheet -> {
                _ui.update { it.copy(showChatSheet = false) }; true
            }
            state.showNotifsSheet -> {
                _ui.update { it.copy(showNotifsSheet = false) }; true
            }
            state.showPinDialog -> {
                dismissPinDialog(); true
            }
            state.showClientFormModal -> {
                closeClientForm(); true
            }
            state.showEmployeeFormModal -> {
                closeEmployeeForm(); true
            }
            state.showWalkFormModal -> {
                closeWalkForm(); true
            }
            state.detailPetId != null -> {
                _ui.update { it.copy(detailPetId = null) }; true
            }
            state.isEditingMyPet -> {
                _ui.update { it.copy(isEditingMyPet = false) }; true
            }
            state.isAdminMode && state.adminTab != AdminTab.PANEL -> {
                _ui.update { it.copy(adminTab = AdminTab.PANEL) }; true
            }
            state.isAdminMode -> {
                _ui.update { it.copy(isAdminMode = false) }; true
            }
            state.clientTab != ClientTab.PLANES -> {
                _ui.update { it.copy(clientTab = ClientTab.PLANES) }; true
            }
            else -> false
        }
    }

    fun setCycle(cycle: Long) {
        viewModelScope.launch {
            repo.updateWorkspaceFields(mapOf("cycle" to cycle))
                .onFailure { showToast(it.message ?: "Error al cambiar ciclo") }
        }
    }

    fun pickPlan(planId: String) {
        val data = currentData() ?: return
        val plan = PaseaCatalog.getPlan(planId) ?: return
        viewModelScope.launch {
            repo.selectPlan(
                planId = planId,
                cycle = data.workspace.cycle,
                currentStartedAt = data.workspace.startedAt,
                myPetId = data.myPet?.id
            ).onSuccess {
                repo.addNotification("Plan ${plan.name} activado")
                showToast("Plan ${plan.name} activado")
            }.onFailure {
                showToast(it.message ?: "No se pudo activar el plan")
            }
        }
    }

    fun activatePlanFromPending(planId: String, cycle: Long) {
        val data = currentData() ?: return
        val plan = PaseaCatalog.getPlan(planId) ?: return
        val validCycle = if (cycle == 3L) 3L else 1L
        viewModelScope.launch {
            repo.selectPlan(
                planId = planId,
                cycle = validCycle,
                currentStartedAt = data.workspace.startedAt,
                myPetId = data.myPet?.id
            ).onSuccess {
                repo.addNotification("Plan ${plan.name} activado")
                showToast("Plan ${plan.name} activado")
            }.onFailure {
                showToast(it.message ?: "No se pudo activar el plan")
            }
        }
    }

    fun setEditingMyPet(editing: Boolean) {
        _ui.update { it.copy(isEditingMyPet = editing) }
    }

    fun saveMyPet(
        name: String,
        breed: String,
        size: String,
        age: String,
        phone: String,
        zone: String,
        address: String,
        notes: String,
        photo: String
    ) {
        val data = currentData() ?: return
        val existing = data.myPet
        val city = PaseaCatalog.departmentOfZone(zone)
        val syncedOwner = data.workspace.displayName.ifBlank { "Cliente" }
        val pet = (existing ?: Pet()).copy(
            userId = uid,
            mine = true,
            name = name.trim(),
            breed = breed.trim(),
            size = size.trim(),
            age = age.trim(),
            ownerName = existing?.ownerName?.ifBlank { syncedOwner } ?: syncedOwner,
            email = existing?.email?.ifBlank { data.workspace.email } ?: data.workspace.email,
            phone = phone.trim(),
            city = city,
            zone = zone.trim(),
            address = address.trim(),
            notes = notes.trim(),
            photo = photo,
            plan = existing?.plan ?: data.workspace.plan,
            cycle = existing?.cycle ?: data.workspace.cycle
        )
        viewModelScope.launch {
            _ui.update { it.copy(isBusy = true) }
            repo.savePet(existing?.id, pet).onSuccess {
                _ui.update { it.copy(isEditingMyPet = false, isBusy = false) }
                if (existing == null) {
                    repo.addNotification("Mascota registrada: ${pet.name}")
                    showToast("Mascota registrada")
                } else {
                    showToast("Mascota actualizada")
                }
            }.onFailure { err ->
                _ui.update { it.copy(isBusy = false) }
                showToast(err.message ?: "No se pudo guardar la mascota")
            }
        }
    }

    fun scheduleWalks(date: String, slotId: String, repeat4Weeks: Boolean) {
        val data = currentData() ?: return
        val pet = data.myPet ?: return
        val plan = PaseaCatalog.getPlan(data.workspace.plan) ?: return
        val today = PaseaFormat.todayYmd()
        if (date < today) {
            showToast("La fecha no puede ser pasada")
            return
        }
        val count = if (repeat4Weeks) 4 else 1
        val mk = PaseaFormat.monthKey(date)
        val usedInMonth = data.walks.count { it.petId == pet.id && PaseaFormat.monthKey(it.date) == mk }
        if (usedInMonth + count > plan.walks) {
            showToast("No tienes paseos suficientes este mes")
            return
        }
        val walkerId = PaseaFormat.autoAssignWalkerId(pet, data.employees)
        val newWalks = mutableListOf<Walk>()
        for (i in 0 until count) {
            val dd = if (repeat4Weeks) PaseaFormat.addDays(date, i * 7) else date
            val mk2 = PaseaFormat.monthKey(dd)
            val used2 = data.walks.count { it.petId == pet.id && PaseaFormat.monthKey(it.date) == mk2 } +
                newWalks.count { PaseaFormat.monthKey(it.date) == mk2 }
            if (used2 >= plan.walks) break
            val duplicate = data.walks.any {
                it.petId == pet.id && it.date == dd && it.slot == slotId && it.status != "cancelled"
            }
            if (duplicate) continue
            newWalks.add(
                Walk(
                    id = "w_${UUID.randomUUID().toString().take(8)}",
                    userId = uid,
                    petId = pet.id,
                    date = dd,
                    slot = slotId,
                    walkerId = walkerId,
                    status = "scheduled"
                )
            )
        }
        if (newWalks.isEmpty()) {
            showToast("Ya tienes un paseo agendado en ese horario")
            return
        }
        _ui.update {
            it.copy(lastWalkDate = date, lastWalkSlot = slotId, lastWalkRepeat = repeat4Weeks)
        }
        viewModelScope.launch {
            repo.createWalksBatch(newWalks).onSuccess { added ->
                showToast(if (added > 1) "Se agendaron $added paseos" else "Paseo agendado")
            }.onFailure { err ->
                showToast(err.message ?: "No se pudo agendar")
            }
        }
    }

    fun cancelWalk(walkId: String) {
        viewModelScope.launch {
            repo.updateWalkFields(walkId, mapOf("status" to "cancelled")).onSuccess {
                showToast("Paseo cancelado")
            }.onFailure { err ->
                showToast(err.message ?: "Error al cancelar paseo")
            }
        }
    }

    fun rateWalk(walkId: String, stars: Int) {
        viewModelScope.launch {
            repo.updateWalkFields(walkId, mapOf("rating" to stars.toLong())).onSuccess {
                showToast("Calificación guardada")
            }.onFailure { err ->
                showToast(err.message ?: "No se pudo guardar la calificación")
            }
        }
    }

    fun startWalk(walk: Walk) {
        val data = currentData() ?: return
        if (walk.status == "active") return
        val pet = data.pets.firstOrNull { it.id == walk.petId }
        viewModelScope.launch {
            repo.updateWalkFields(
                walk.id,
                mapOf(
                    "status" to "active",
                    "startedAtMs" to System.currentTimeMillis(),
                    "trackIdx" to 0L,
                    "distance" to 0.0
                )
            ).onSuccess {
                pet?.let { repo.addNotification("Paseo iniciado para ${it.name}") }
                showToast("Rastreo en vivo activado")
                launchWalkSimulation(walk.id)
            }.onFailure { err ->
                showToast(err.message ?: "No se pudo iniciar el paseo")
            }
        }
    }

    fun finishWalk(walkId: String) {
        stopWalkSimulation()
        val data = currentData() ?: return
        val walk = data.walks.firstOrNull { it.id == walkId }
        val pet = walk?.let { w -> data.pets.firstOrNull { it.id == w.petId } }
        viewModelScope.launch {
            repo.updateWalkFields(
                walkId,
                mapOf(
                    "status" to "done",
                    "finishedAtMs" to System.currentTimeMillis()
                )
            ).onSuccess {
                repo.addNotification("Paseo completado" + (pet?.let { " para ${it.name}" } ?: ""))
                showToast("Paseo completado")
            }.onFailure { err ->
                showToast(err.message ?: "Error al finalizar paseo")
            }
        }
    }

    private fun launchWalkSimulation(walkId: String) {
        if (activeSimWalkId == walkId && simJob?.isActive == true) return
        simJob?.cancel()
        activeSimWalkId = walkId
        simJob = viewModelScope.launch {
            while (isActive) {
                delay(1400L)
                val data = currentData() ?: continue
                val walk = data.walks.firstOrNull { it.id == walkId }
                if (walk == null || walk.status != "active") {
                    activeSimWalkId = null
                    break
                }
                val pet = data.pets.firstOrNull { it.id == walk.petId }
                val route = PaseaFormat.petRoute(pet)
                val maxIdx = (route.size - 1).coerceAtLeast(1)
                val nextIdx = (walk.trackIdx.toInt() + 1).coerceAtMost(maxIdx)
                val nextDist = ((walk.distance + 0.06) * 100).toInt() / 100.0
                val updatedPhotos = walk.photos.toMutableList()
                if (nextIdx > 0 && nextIdx % 12 == 0 && nextIdx < maxIdx && updatedPhotos.size < 10) {
                    val emojis = listOf("🐕", "🌳", "🐾", "🏞️", "🦴", "🌻")
                    val c1 = listOf("#FEF3C7", "#E0F2FE", "#D1FAE5")
                    val c2 = listOf("#F5A623", "#0E8FA8", "#34D399")
                    val i = updatedPhotos.size
                    updatedPhotos.add(
                        WalkPhoto(
                            id = "ph_${UUID.randomUUID().toString().take(6)}",
                            src = PaseaFormat.demoTag(emojis[i % emojis.size], c1[i % 3], c2[i % 3]),
                            at = System.currentTimeMillis()
                        )
                    )
                }
                val photoMaps = updatedPhotos.map { mapOf("id" to it.id, "src" to it.src, "at" to it.at) }
                repo.updateWalkFields(
                    walkId,
                    mapOf(
                        "trackIdx" to nextIdx.toLong(),
                        "distance" to nextDist,
                        "photos" to photoMaps
                    )
                )
                if (nextIdx >= maxIdx) {
                    delay(900L)
                    finishWalk(walkId)
                    break
                }
            }
        }
    }

    private fun stopWalkSimulation() {
        simJob?.cancel()
        simJob = null
        activeSimWalkId = null
    }

    fun toggleNotifs(open: Boolean? = null) {
        _ui.update { it.copy(showNotifsSheet = open ?: !it.showNotifsSheet) }
    }

    fun markAllNotificationsRead() {
        val data = currentData() ?: return
        val unreadIds = data.notifications.filter { !it.read }.map { it.id }
        if (unreadIds.isEmpty()) return
        viewModelScope.launch {
            repo.markAllNotificationsRead(unreadIds)
                .onFailure { showToast(it.message ?: "Error al marcar avisos") }
        }
    }

    fun openChat(asWalker: Boolean = false, targetWalk: Walk? = null) {
        val data = currentData() ?: return
        if (!asWalker && data.myPet == null) {
            showToast("Registra tu mascota primero")
            selectClientTab(ClientTab.MASCOTA)
            return
        }
        val activeWalk = targetWalk ?: data.activeClientWalk
        _ui.update {
            it.copy(
                showChatSheet = true,
                chatAsWalker = asWalker,
                chatWalkId = activeWalk?.id
            )
        }
        if (data.chatMessages.isEmpty()) {
            val pet = activeWalk?.let { w -> data.pets.firstOrNull { it.id == w.petId } } ?: data.myPet
            val walker = activeWalk?.walkerId?.let { wid -> data.employees.firstOrNull { it.id == wid } }
                ?: data.assignedWalkerFor(pet)
            val greeting = if (activeWalk?.status == "active" && pet != null) {
                "¡Hola! Soy ${walker?.name ?: "tu paseador"}, ya estoy paseando a ${pet.name}. Escríbeme por aquí en tiempo real."
            } else {
                "Hola, soy ${walker?.name ?: "tu paseador"}, tu paseador asignado. ¿Alguna indicación para el paseo?"
            }
            viewModelScope.launch {
                repo.addChatMessage("walker", greeting)
            }
        }
    }

    fun closeChat() {
        _ui.update { it.copy(showChatSheet = false, chatAsWalker = false, chatWalkId = null) }
    }

    fun sendChatMessage(rawText: String) {
        val text = rawText.trim().take(200)
        if (text.isEmpty()) return
        val asWalker = _ui.value.chatAsWalker
        val data = currentData()
        val count = data?.chatMessages?.size ?: 0
        viewModelScope.launch {
            if (asWalker) {
                repo.addChatMessage("walker", text)
                    .onFailure { showToast(it.message ?: "No se pudo enviar el mensaje") }
            } else {
                repo.addChatMessage("me", text).onSuccess {
                    val activeWalk = data?.activeClientWalk
                    if (activeWalk != null || !(_ui.value.isAdminMode)) {
                        delay(1100L)
                        val reply = contextualWalkerReply(text, activeWalk, data?.myPet, count)
                        repo.addChatMessage("walker", reply)
                    }
                }.onFailure {
                    showToast(it.message ?: "No se pudo enviar el mensaje")
                }
            }
        }
    }

    private fun contextualWalkerReply(
        clientMsg: String,
        activeWalk: Walk?,
        pet: Pet?,
        count: Int
    ): String {
        val q = clientMsg.lowercase()
        val petName = pet?.name ?: "tu perro"
        return when {
            q.contains("agua") || q.contains("sed") ->
                "Sí, $petName ya tomó agua fresca y va súper bien hidratado."
            q.contains("foto") ->
                "¡Claro! En un momento tomo una foto de $petName en el parque y la subo al reporte."
            q.contains("cómo") || q.contains("como") || q.contains("va") ->
                if (activeWalk != null) {
                    "Vamos excelente con $petName, llevamos ${String.format(java.util.Locale("es", "CO"), "%.2f", activeWalk.distance)} km de recorrido tranquilo."
                } else {
                    "Todo listo para el próximo paseo de $petName, ahí estaré puntual."
                }
            q.contains("lleg") || q.contains("casa") || q.contains("bajando") ->
                "¡Perfecto! Apenas terminemos la vuelta regreso con $petName a la dirección de recogida."
            else -> PaseaCatalog.WALKER_REPLIES[(count + 1) % PaseaCatalog.WALKER_REPLIES.size]
        }
    }

    fun openLightbox(src: String?) {
        _ui.update { it.copy(lightboxPhoto = src) }
    }

    fun openClientDetail(petId: String?) {
        _ui.update { it.copy(detailPetId = petId) }
    }

    fun openClientForm(pet: Pet? = null) {
        _ui.update { it.copy(detailPetId = null, editingClientPet = pet, showClientFormModal = true) }
    }

    fun closeClientForm() {
        _ui.update { it.copy(showClientFormModal = false, editingClientPet = null) }
    }

    fun saveAdminClient(
        existingId: String?,
        existingMine: Boolean,
        name: String,
        breed: String,
        size: String,
        age: String,
        ownerName: String,
        phone: String,
        email: String,
        zone: String,
        address: String,
        plan: String?,
        cycle: Long,
        notes: String,
        photo: String
    ) {
        val pet = Pet(
            id = existingId ?: "",
            userId = uid,
            mine = existingMine,
            name = name.trim(),
            breed = breed.trim(),
            size = size.trim(),
            age = age.trim(),
            ownerName = ownerName.trim().ifBlank { "Cliente" },
            phone = phone.trim(),
            email = email.trim(),
            city = PaseaCatalog.departmentOfZone(zone),
            zone = zone.trim(),
            address = address.trim(),
            notes = notes.trim(),
            photo = photo,
            plan = plan?.takeIf { it.isNotBlank() },
            cycle = cycle
        )
        viewModelScope.launch {
            repo.savePet(existingId, pet).onSuccess {
                closeClientForm()
                if (existingId == null) {
                    repo.addNotification("Nuevo cliente: ${pet.ownerName} · ${pet.name}")
                    showToast("Cliente registrado")
                } else {
                    showToast("Cliente actualizado")
                }
            }.onFailure {
                showToast(it.message ?: "Error al guardar cliente")
            }
        }
    }

    fun deleteClient(pet: Pet) {
        viewModelScope.launch {
            repo.deletePet(pet.id).onSuccess {
                _ui.update { it.copy(detailPetId = null, showClientFormModal = false, editingClientPet = null) }
                repo.addNotification("Cliente eliminado: ${pet.ownerName} · ${pet.name}")
                showToast("Cliente eliminado")
            }.onFailure {
                showToast(it.message ?: "No se pudo eliminar el cliente")
            }
        }
    }

    fun openWalkForm(walk: Walk? = null, petId: String? = null) {
        _ui.update {
            it.copy(
                detailPetId = null,
                editingWalk = walk,
                prefillWalkPetId = walk?.petId ?: petId,
                showWalkFormModal = true
            )
        }
    }

    fun closeWalkForm() {
        _ui.update {
            it.copy(
                showWalkFormModal = false,
                editingWalk = null,
                prefillWalkPetId = null
            )
        }
    }

    fun saveAdminWalk(
        existingWalk: Walk?,
        petId: String,
        walkerId: String?,
        date: String,
        slotId: String,
        status: String,
        notes: String
    ) {
        val cleanPetId = petId.trim()
        if (cleanPetId.isEmpty()) {
            showToast("Selecciona un cliente / mascota")
            return
        }
        val cleanDate = date.trim().take(10)
        if (cleanDate.length != 10) {
            showToast("Fecha inválida (usa AAAA-MM-DD)")
            return
        }
        val data = currentData()
        val pet = data?.pets?.firstOrNull { it.id == cleanPetId }
        val walker = data?.employees?.firstOrNull { it.id == walkerId }
        val walk = Walk(
            id = existingWalk?.id ?: "",
            userId = uid,
            petId = cleanPetId,
            date = cleanDate,
            slot = slotId,
            walkerId = walkerId?.takeIf { it.isNotBlank() },
            status = status,
            notes = notes.trim().take(300)
        )
        viewModelScope.launch {
            repo.saveAdminWalk(existingWalk?.id, walk).onSuccess {
                closeWalkForm()
                val msg = if (existingWalk == null) {
                    "Paseo asignado: ${pet?.name ?: "Mascota"}" + (walker?.let { " → ${it.name}" } ?: "")
                } else {
                    "Ruta actualizada: ${pet?.name ?: "Mascota"}" + (walker?.let { " → ${it.name}" } ?: "")
                }
                repo.addNotification(msg)
                showToast(if (existingWalk == null) "Paseo y paseador asignados" else "Paseo actualizado")
            }.onFailure {
                showToast(it.message ?: "Error al guardar el paseo")
            }
        }
    }

    fun deleteAdminWalk(walk: Walk) {
        viewModelScope.launch {
            repo.deleteWalk(walk.id).onSuccess {
                closeWalkForm()
                showToast("Paseo eliminado")
            }.onFailure {
                showToast(it.message ?: "No se pudo eliminar el paseo")
            }
        }
    }

    fun openEmployeeForm(emp: Employee? = null) {
        _ui.update { it.copy(editingEmployee = emp, showEmployeeFormModal = true) }
    }

    fun closeEmployeeForm() {
        _ui.update { it.copy(showEmployeeFormModal = false, editingEmployee = null) }
    }

    fun saveEmployee(
        existing: Employee?,
        name: String,
        phone: String,
        city: String,
        rating: Double,
        zonesCsv: String,
        notes: String,
        photo: String,
        policeVerified: Boolean,
        canineFirstAidCertified: Boolean
    ) {
        val parsedZones = zonesCsv.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(40)
        val emp = Employee(
            id = existing?.id ?: "",
            userId = uid,
            name = name.trim(),
            phone = phone.trim(),
            photo = photo,
            city = city.trim(),
            zones = parsedZones,
            status = existing?.status ?: "active",
            rating = rating.coerceIn(0.0, 5.0),
            walksDone = existing?.walksDone ?: 0L,
            notes = notes.trim().take(200),
            policeVerified = policeVerified,
            canineFirstAidCertified = canineFirstAidCertified
        )
        viewModelScope.launch {
            repo.saveEmployee(existing?.id, emp).onSuccess {
                closeEmployeeForm()
                if (existing == null) {
                    repo.addNotification("Nuevo empleado: ${emp.name}")
                    showToast("Empleado registrado")
                } else {
                    showToast("Empleado y rutas actualizados")
                }
            }.onFailure {
                showToast(it.message ?: "Error al guardar empleado")
            }
        }
    }

    fun deleteEmployee(emp: Employee) {
        viewModelScope.launch {
            repo.deleteEmployee(emp.id).onSuccess {
                closeEmployeeForm()
                repo.addNotification("Empleado eliminado: ${emp.name}")
                showToast("Empleado eliminado")
            }.onFailure {
                showToast(it.message ?: "No se pudo eliminar el empleado")
            }
        }
    }

    fun toggleEmployeeStatus(emp: Employee) {
        val next = if (emp.status == "active") "inactive" else "active"
        viewModelScope.launch {
            repo.toggleEmployeeStatus(emp.id, next).onSuccess {
                showToast(if (next == "active") "Empleado activado" else "Empleado desactivado")
            }.onFailure {
                showToast(it.message ?: "Error al cambiar estado")
            }
        }
    }

    fun saveConfig(brandName: String, whatsapp: String, pin: String) {
        val cleanPin = pin.trim()
        if (cleanPin.isNotEmpty() && cleanPin.length < 4) {
            showToast("La contraseña debe tener al menos 4 dígitos")
            return
        }
        val currentPin = currentData()?.workspace?.adminPin ?: PaseaCatalog.DEFAULT_PIN
        val fields = mapOf(
            "brandName" to brandName.trim().ifBlank { "PaseaCosta" }.take(40),
            "whatsapp" to whatsapp.trim().ifBlank { "573000000000" }.take(20),
            "adminPin" to (cleanPin.ifBlank { currentPin }).take(6)
        )
        viewModelScope.launch {
            repo.updateWorkspaceFields(fields).onSuccess {
                showToast("Configuración guardada")
            }.onFailure {
                showToast(it.message ?: "Error al guardar configuración")
            }
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            _ui.update { it.copy(isBusy = true) }
            repo.resetAllUserData().onSuccess {
                _ui.update {
                    it.copy(
                        isBusy = false,
                        isAdminMode = false,
                        clientTab = ClientTab.PLANES,
                        isEditingMyPet = false
                    )
                }
                showToast("Datos reiniciados")
            }.onFailure { err ->
                _ui.update { it.copy(isBusy = false) }
                showToast(err.message ?: "No se pudieron borrar los datos")
            }
        }
    }

    fun updateClientFilters(query: String? = null, city: String? = null) {
        _ui.update {
            it.copy(
                clientSearch = query ?: it.clientSearch,
                clientCityFilter = city ?: it.clientCityFilter
            )
        }
    }

    fun updateWalkFilters(status: String? = null, walker: String? = null, date: String? = null) {
        _ui.update {
            it.copy(
                walkStatusFilter = status ?: it.walkStatusFilter,
                walkWalkerFilter = walker ?: it.walkWalkerFilter,
                walkDateFilter = date ?: it.walkDateFilter
            )
        }
    }

    fun updatePhotoFilters(walker: String? = null, date: String? = null) {
        _ui.update {
            it.copy(
                photoWalkerFilter = walker ?: it.photoWalkerFilter,
                photoDateFilter = date ?: it.photoDateFilter
            )
        }
    }

    fun buildExportJson(): String {
        val data = currentData() ?: return "{}"
        return JSONObject().apply {
            put("brandName", data.workspace.brandName)
            put("whatsapp", data.workspace.whatsapp)
            put("plan", data.workspace.plan)
            put("cycle", data.workspace.cycle)
            put("startedAt", data.workspace.startedAt)
            put("pets", JSONArray().apply {
                data.pets.forEach { p ->
                    put(JSONObject().apply {
                        put("id", p.id)
                        put("name", p.name)
                        put("ownerName", p.ownerName)
                        put("breed", p.breed)
                        put("zone", p.zone)
                        put("address", p.address)
                        put("plan", p.plan)
                    })
                }
            })
            put("employees", JSONArray().apply {
                data.employees.forEach { e ->
                    put(JSONObject().apply {
                        put("id", e.id)
                        put("name", e.name)
                        put("city", e.city)
                        put("status", e.status)
                        put("rating", e.rating)
                    })
                }
            })
            put("walksCount", data.walks.size)
        }.toString(2)
    }

    override fun onCleared() {
        super.onCleared()
        stopWalkSimulation()
        streamJob?.cancel()
    }
}

class PaseaCostaViewModelFactory(
    private val uid: String,
    private val repo: PaseaCostaRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return PaseaCostaViewModel(uid, repo) as T
    }
}
