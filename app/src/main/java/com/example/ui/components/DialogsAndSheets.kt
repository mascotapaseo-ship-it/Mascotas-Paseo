package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppNotification
import com.example.data.ChatMessage
import com.example.data.Employee
import com.example.data.PaseaCatalog
import com.example.data.PaseaFormat
import com.example.data.Pet
import com.example.data.Walk
import com.example.ui.theme.LocalPaseaColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    notifications: List<AppNotification>,
    onMarkAllRead: () -> Unit,
    onDismiss: () -> Unit
) {
    val sem = LocalPaseaColors.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Notificaciones", style = MaterialTheme.typography.titleLarge)
                if (notifications.any { !it.read }) {
                    TextButton(
                        onClick = onMarkAllRead,
                        modifier = Modifier.testTag("notif_mark_read_button")
                    ) {
                        Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Marcar leídas")
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            if (notifications.isEmpty()) {
                Text(
                    "Sin notificaciones todavía.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = sem.inkMuted,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(notifications, key = { it.id }) { item ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (!item.read) sem.sunBg.copy(alpha = 0.45f) else sem.surfaceElevated,
                            border = BorderStroke(1.dp, sem.line)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 6.dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (!item.read) sem.sun else sem.lineStrong)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (!item.read) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                    Text(
                                        text = PaseaFormat.timeAgo(item.atMs),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = sem.inkMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PinAccessDialog(
    errorText: String?,
    onSubmitPin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    val sem = LocalPaseaColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("Panel de administración", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Ingresa la contraseña del panel (por defecto 2398).",
                    style = MaterialTheme.typography.bodySmall,
                    color = sem.inkMuted
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) pin = it },
                    singleLine = true,
                    placeholder = { Text("••••", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    textStyle = MaterialTheme.typography.headlineSmall.copy(
                        textAlign = TextAlign.Center,
                        letterSpacing = 8.sp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pin_input")
                )
                if (!errorText.isNullOrBlank()) {
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = sem.danger,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmitPin(pin) },
                modifier = Modifier.testTag("admin_pin_submit")
            ) {
                Text("Entrar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalkerChatSheet(
    walker: Employee?,
    messages: List<ChatMessage>,
    onSend: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sem = LocalPaseaColors.current
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SmartAvatar(
                    src = walker?.photo ?: "",
                    fallbackName = walker?.name ?: "P",
                    size = 42.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text("Chat con tu paseador", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = walker?.let { "${it.name} · responde en minutos" } ?: "Normalmente responde en minutos",
                        style = MaterialTheme.typography.bodySmall,
                        color = sem.inkMuted
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar chat")
                }
            }
            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp),
                shape = RoundedCornerShape(14.dp),
                color = sem.surfaceElevated,
                border = BorderStroke(1.dp, sem.line)
            ) {
                if (messages.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Inicia la conversación con tu paseador.", color = sem.inkMuted)
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            val isMe = msg.sender == "me"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(
                                        topStart = 16.dp,
                                        topEnd = 16.dp,
                                        bottomStart = if (isMe) 16.dp else 4.dp,
                                        bottomEnd = if (isMe) 4.dp else 16.dp
                                    ),
                                    color = if (isMe) Color.Transparent else MaterialTheme.colorScheme.surface,
                                    border = if (isMe) null else BorderStroke(1.dp, sem.line)
                                ) {
                                    Box(
                                        modifier = (if (isMe) {
                                            Modifier.background(
                                                Brush.linearGradient(
                                                    listOf(MaterialTheme.colorScheme.primary, sem.seaGradientEnd)
                                                )
                                            )
                                        } else Modifier)
                                            .padding(horizontal = 13.dp, vertical = 9.dp)
                                    ) {
                                        Column {
                                            Text(
                                                text = msg.text,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = PaseaFormat.timeHm(msg.atMs),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isMe) Color.White.copy(alpha = 0.78f) else sem.inkMuted,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 200) draft = it },
                    placeholder = { Text("Escribe un mensaje...") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input")
                )
                Button(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSend(draft)
                            draft = ""
                        }
                    },
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("chat_send_button"),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Enviar mensaje")
                }
            }
        }
    }
}

@Composable
fun PhotoLightboxDialog(
    photoSrc: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.92f))
                .clickable(onClick = onDismiss)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            SmartPhotoContent(
                src = photoSrc,
                fallbackText = "🐾",
                contentDescription = "Foto del paseo ampliada",
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 260.dp, max = 460.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 12.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f))
                    .testTag("lightbox_close_button")
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Cerrar foto", tint = Color.White)
            }
        }
    }
}

@Composable
fun ClientDetailDialog(
    pet: Pet,
    employees: List<Employee>,
    walks: List<Walk>,
    onEdit: () -> Unit,
    onDismiss: () -> Unit
) {
    val sem = LocalPaseaColors.current
    val plan = PaseaCatalog.getPlan(pet.plan)
    val mk = PaseaFormat.monthKey(PaseaFormat.todayYmd())
    val petWalks = walks.filter { it.petId == pet.id }.sortedByDescending { it.date }
    val monthWalks = petWalks.filter { PaseaFormat.monthKey(it.date) == mk }
    val doneMonth = monthWalks.count { it.status == "done" }
    val doneAll = petWalks.count { it.status == "done" }
    val rev = PaseaCatalog.planRevenueOf(pet)
    val walker = employees.firstOrNull { it.id == PaseaFormat.autoAssignWalkerId(pet, employees) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        SmartAvatar(src = pet.photo, fallbackName = pet.name, size = 56.dp)
                        Column {
                            Text(pet.name, style = MaterialTheme.typography.titleLarge)
                            Text(
                                "${pet.ownerName} · ${pet.zone.ifBlank { pet.city }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = sem.inkMuted
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar detalle")
                    }
                }

                Text(
                    text = if (plan != null) {
                        "Plan ${plan.name} · ${PaseaFormat.cop(PaseaCatalog.planMonthlyPrice(plan, pet.cycle))}/mes"
                    } else "Sin plan activo",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KpiTile(
                        label = "Mes",
                        value = "${monthWalks.size}",
                        sub = "$doneMonth hechos",
                        modifier = Modifier.weight(1f)
                    )
                    KpiTile(
                        label = "Ingresos",
                        value = PaseaFormat.cop(rev),
                        sub = if (pet.cycle == 3L) "trimestral" else "mensual",
                        accentColor = sem.ok,
                        modifier = Modifier.weight(1f)
                    )
                    KpiTile(
                        label = "Total",
                        value = "$doneAll",
                        sub = "histórico",
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(color = sem.line)
                FactRow("Raza", pet.breed.ifBlank { "Sin raza" })
                if (pet.size.isNotBlank()) FactRow("Tamaño", pet.size)
                if (pet.age.isNotBlank()) FactRow("Edad", "${pet.age} años")
                FactRow("Dirección", pet.address)
                if (pet.phone.isNotBlank()) FactRow("Teléfono", pet.phone)
                if (pet.email.isNotBlank()) FactRow("Email", pet.email)
                if (pet.notes.isNotBlank()) FactRow("Cuidados", pet.notes)
                if (walker != null) FactRow("Paseador", walker.name)

                if (petWalks.isNotEmpty()) {
                    Text("Últimos paseos", style = MaterialTheme.typography.titleMedium)
                    petWalks.take(5).forEach { w ->
                        val wr = employees.firstOrNull { it.id == w.walkerId }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = sem.surfaceElevated,
                            border = BorderStroke(1.dp, sem.line)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                DateBadgeBox(w.date)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(PaseaCatalog.slotLabel(w.slot), style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${wr?.name ?: "Sin asignar"} · ${w.status}" +
                                            if (w.rating > 0) " · ${"★".repeat(w.rating.toInt())}" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = sem.inkMuted
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) { Text("Cerrar") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onEdit,
                        modifier = Modifier.testTag("client_detail_edit_button")
                    ) { Text("Editar cliente") }
                }
            }
        }
    }
}

@Composable
private fun FactRow(label: String, value: String) {
    val sem = LocalPaseaColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = sem.inkMuted,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(82.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ClientFormDialog(
    existingPet: Pet?,
    onSave: (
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
    ) -> Unit,
    onError: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sem = LocalPaseaColors.current
    var name by remember(existingPet) { mutableStateOf(existingPet?.name ?: "") }
    var breed by remember(existingPet) { mutableStateOf(existingPet?.breed ?: "") }
    var size by remember(existingPet) {
        mutableStateOf(
            if (PaseaCatalog.SIZES.contains(existingPet?.size)) existingPet!!.size else PaseaCatalog.SIZES[1]
        )
    }
    var age by remember(existingPet) { mutableStateOf(existingPet?.age ?: "") }
    var ownerName by remember(existingPet) { mutableStateOf(existingPet?.ownerName ?: "") }
    var phone by remember(existingPet) { mutableStateOf(existingPet?.phone ?: "") }
    var email by remember(existingPet) { mutableStateOf(existingPet?.email ?: "") }
    var zone by remember(existingPet) {
        mutableStateOf(
            if (PaseaCatalog.ALL_ZONES.contains(existingPet?.zone)) existingPet!!.zone else PaseaCatalog.ALL_ZONES.first()
        )
    }
    var address by remember(existingPet) { mutableStateOf(existingPet?.address ?: "") }
    var plan by remember(existingPet) { mutableStateOf(existingPet?.plan ?: "") }
    var cycle by remember(existingPet) { mutableStateOf(existingPet?.cycle ?: 1L) }
    var notes by remember(existingPet) { mutableStateOf(existingPet?.notes ?: "") }
    var photo by remember(existingPet) { mutableStateOf(existingPet?.photo ?: "") }
    var validationErr by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (existingPet != null) "Editar cliente" else "Nuevo cliente",
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar")
                    }
                }

                PhotoPickerRow(
                    photoSrc = photo,
                    fallbackEmoji = "🐕",
                    allowCamera = false,
                    onPhotoChanged = { photo = it },
                    onError = onError
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 30) name = it },
                    label = { Text("Nombre de la mascota *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("client_form_pet_name")
                )
                OutlinedTextField(
                    value = breed,
                    onValueChange = { if (it.length <= 40) breed = it },
                    label = { Text("Raza") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                SimpleDropdownField(
                    label = "Tamaño",
                    selected = size,
                    options = PaseaCatalog.SIZES.map { it to it },
                    onSelected = { size = it }
                )
                OutlinedTextField(
                    value = age,
                    onValueChange = { if (it.length <= 2 && it.all { c -> c.isDigit() }) age = it },
                    label = { Text("Edad (años)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ownerName,
                    onValueChange = { if (it.length <= 60) ownerName = it },
                    label = { Text("Nombre del dueño *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("client_form_owner")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { if (it.length <= 20) phone = it },
                    label = { Text("Teléfono") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { if (it.length <= 60) email = it },
                    label = { Text("Email") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ZoneSelectorField(selectedZone = zone, onZoneSelected = { zone = it })
                OutlinedTextField(
                    value = address,
                    onValueChange = { if (it.length <= 120) address = it },
                    label = { Text("Dirección de recogida *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("client_form_address")
                )
                SimpleDropdownField(
                    label = "Plan",
                    selected = plan,
                    options = listOf("" to "Sin plan") + PaseaCatalog.PLANS.map {
                        it.id to "${it.name} · ${PaseaFormat.cop(it.price)}"
                    },
                    onSelected = { plan = it }
                )
                SimpleDropdownField(
                    label = "Ciclo",
                    selected = cycle.toString(),
                    options = listOf("1" to "Mensual", "3" to "Trimestral (−10%)"),
                    onSelected = { cycle = if (it == "3") 3L else 1L }
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { if (it.length <= 300) notes = it },
                    label = { Text("Cuidados especiales") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!validationErr.isNullOrBlank()) {
                    Text(validationErr!!, style = MaterialTheme.typography.bodySmall, color = sem.danger)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            when {
                                name.trim().length < 2 -> validationErr = "Escribe el nombre de la mascota"
                                ownerName.trim().length < 2 -> validationErr = "Escribe el nombre del dueño"
                                address.trim().length < 5 -> validationErr = "Escribe la dirección completa"
                                else -> {
                                    validationErr = null
                                    onSave(
                                        existingPet?.id,
                                        existingPet?.mine ?: false,
                                        name, breed, size, age, ownerName, phone, email,
                                        zone, address, plan.ifBlank { null }, cycle, notes, photo
                                    )
                                }
                            }
                        },
                        modifier = Modifier.testTag("client_form_save")
                    ) {
                        Text(if (existingPet != null) "Guardar cambios" else "Registrar cliente")
                    }
                }
            }
        }
    }
}

@Composable
fun EmployeeFormDialog(
    existing: Employee?,
    onSave: (
        existing: Employee?,
        name: String,
        phone: String,
        city: String,
        rating: Double,
        zonesCsv: String,
        photo: String
    ) -> Unit,
    onError: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sem = LocalPaseaColors.current
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var phone by remember(existing) { mutableStateOf(existing?.phone ?: "") }
    var city by remember(existing) { mutableStateOf(existing?.city ?: "Atlántico") }
    var rating by remember(existing) { mutableStateOf((existing?.rating ?: 5.0).toString()) }
    var zonesCsv by remember(existing) { mutableStateOf(existing?.zones?.joinToString(", ") ?: "Barranquilla · Norte") }
    var photo by remember(existing) { mutableStateOf(existing?.photo ?: "") }
    var validationErr by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (existing != null) "Editar empleado" else "Nuevo empleado",
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar")
                    }
                }
                PhotoPickerRow(
                    photoSrc = photo,
                    fallbackEmoji = "🧑",
                    allowCamera = false,
                    onPhotoChanged = { photo = it },
                    onError = onError
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 40) name = it },
                    label = { Text("Nombre completo *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("employee_form_name")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { if (it.length <= 20) phone = it },
                    label = { Text("Teléfono") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = { if (it.length <= 40) city = it },
                        label = { Text("Ciudad") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = rating,
                        onValueChange = { if (it.length <= 4) rating = it },
                        label = { Text("Calif. (0-5)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(0.75f)
                    )
                }
                OutlinedTextField(
                    value = zonesCsv,
                    onValueChange = { if (it.length <= 500) zonesCsv = it },
                    label = { Text("Zonas (separadas por coma)") },
                    placeholder = { Text("Bogotá · Chapinero, Bogotá · Usaquén") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!validationErr.isNullOrBlank()) {
                    Text(validationErr!!, style = MaterialTheme.typography.bodySmall, color = sem.danger)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.trim().length < 2) {
                                validationErr = "Escribe el nombre completo"
                            } else {
                                validationErr = null
                                onSave(
                                    existing,
                                    name,
                                    phone,
                                    city,
                                    (rating.toDoubleOrNull() ?: 5.0).coerceIn(0.0, 5.0),
                                    zonesCsv,
                                    photo
                                )
                            }
                        },
                        modifier = Modifier.testTag("employee_form_save")
                    ) {
                        Text(if (existing != null) "Guardar cambios" else "Registrar empleado")
                    }
                }
            }
        }
    }
}

@Composable
fun SimpleDropdownField(
    label: String,
    selected: String,
    options: List<Pair<String, String>>,
    onSelected: (String) -> Unit,
    testTag: String? = null,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val display = options.firstOrNull { it.first == selected }?.second ?: selected
    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = display,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { Icon(Icons.Rounded.ExpandMore, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { expanded = true }
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (value, text) ->
                DropdownMenuItem(
                    text = { Text(text) },
                    onClick = {
                        onSelected(value)
                        expanded = false
                    }
                )
            }
        }
    }
}
