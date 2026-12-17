package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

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
                .navigationBarsPadding()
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
                    "Solo para el administrador. Ingresa la contraseña para gestionar clientes, paseadores y rutas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = sem.inkMuted
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) pin = it },
                    singleLine = true,
                    isError = !errorText.isNullOrBlank(),
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text("••••", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { onSubmitPin(pin) }),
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
                enabled = pin.length >= 4,
                shape = RoundedCornerShape(12.dp),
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
    onDismiss: () -> Unit,
    activeWalk: Walk? = null,
    pet: Pet? = null,
    isWalkerConsole: Boolean = false
) {
    val sem = LocalPaseaColors.current
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val isLiveWalk = activeWalk?.status == "active"

    val quickReplies = remember(isWalkerConsole, pet?.name) {
        val petLabel = pet?.name?.takeIf { it.isNotBlank() } ?: "tu perro"
        if (isWalkerConsole) {
            listOf(
                "Ya recogí a $petLabel",
                "Todo bien en el parque",
                "Ya tomó agua",
                "Vamos de regreso"
            )
        } else {
            listOf(
                "¿Cómo va el paseo?",
                "¿Ya tomó agua?",
                "¿Me envías una foto?",
                "Ya voy llegando"
            )
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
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
                    size = 44.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isWalkerConsole) {
                            "Consola de chat · ${pet?.name ?: "Cliente"}"
                        } else {
                            "Chat con tu paseador"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isWalkerConsole) {
                            "${walker?.name ?: "Paseador"} · Cliente: ${pet?.ownerName?.ifBlank { "Titular" } ?: "Titular"}"
                        } else {
                            walker?.let { "${it.name} · ${it.phone.ifBlank { "responde en minutos" }}" }
                                ?: "Normalmente responde en minutos"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = sem.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isLiveWalk) {
                    StatusBadge("En paseo · En vivo", BadgeTone.LIVE)
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("chat_close_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar chat")
                }
            }

            if (activeWalk != null) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isLiveWalk) sem.okBg else sem.surfaceElevated,
                    border = BorderStroke(
                        1.dp,
                        if (isLiveWalk) sem.ok.copy(alpha = 0.28f) else sem.line
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DirectionsWalk,
                            contentDescription = null,
                            tint = if (isLiveWalk) sem.ok else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        val walkSummary = if (isLiveWalk) {
                            "${pet?.name ?: "Tu perro"} · ${String.format(Locale("es", "CO"), "%.2f", activeWalk.distance)} km recorridos · Tiempo real"
                        } else {
                            "${pet?.name ?: "Tu perro"} · ${PaseaFormat.fmtLong(activeWalk.date)} · ${PaseaCatalog.slotLabel(activeWalk.slot)}"
                        }
                        Text(
                            text = walkSummary,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isLiveWalk) sem.ok else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (walker != null && !isWalkerConsole) {
                Spacer(Modifier.height(8.dp))
                WalkerTrustBadges(
                    policeVerified = walker.policeVerified,
                    canineFirstAidCertified = walker.canineFirstAidCertified,
                    compact = true
                )
            }

            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(276.dp),
                shape = RoundedCornerShape(14.dp),
                color = sem.surfaceElevated,
                border = BorderStroke(1.dp, sem.line)
            ) {
                if (messages.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (isWalkerConsole) {
                                "Envía una actualización en tiempo real al cliente."
                            } else {
                                "Inicia la conversación con tu paseador."
                            },
                            color = sem.inkMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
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
                            val isOutgoing = if (isWalkerConsole) msg.sender == "walker" else msg.sender == "me"
                            val senderLabel = when {
                                msg.sender == "walker" -> walker?.name?.substringBefore(" ") ?: "Paseador"
                                isWalkerConsole -> pet?.ownerName?.ifBlank { "Cliente" } ?: "Cliente"
                                else -> "Tú"
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isOutgoing) Arrangement.End else Arrangement.Start
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(
                                        topStart = 16.dp,
                                        topEnd = 16.dp,
                                        bottomStart = if (isOutgoing) 16.dp else 4.dp,
                                        bottomEnd = if (isOutgoing) 4.dp else 16.dp
                                    ),
                                    color = if (isOutgoing) Color.Transparent else MaterialTheme.colorScheme.surface,
                                    border = if (isOutgoing) null else BorderStroke(1.dp, sem.line)
                                ) {
                                    Box(
                                        modifier = (if (isOutgoing) {
                                            Modifier.background(
                                                Brush.linearGradient(
                                                    listOf(MaterialTheme.colorScheme.primary, sem.seaGradientEnd)
                                                )
                                            )
                                        } else Modifier)
                                            .padding(horizontal = 13.dp, vertical = 9.dp)
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = senderLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isOutgoing) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.primary,
                                                fontSize = 10.sp
                                            )
                                            Text(
                                                text = msg.text,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (isOutgoing) Color.White else MaterialTheme.colorScheme.onSurface
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = PaseaFormat.timeHm(msg.atMs),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isOutgoing) Color.White.copy(alpha = 0.78f) else sem.inkMuted,
                                                    fontSize = 10.sp
                                                )
                                                if (isOutgoing) {
                                                    Icon(
                                                        imageVector = if (msg.createdAt != null) Icons.Rounded.DoneAll else Icons.Rounded.Schedule,
                                                        contentDescription = if (msg.createdAt != null) "Sincronizado" else "Enviando",
                                                        tint = Color.White.copy(alpha = 0.82f),
                                                        modifier = Modifier.size(12.dp)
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
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickReplies.forEachIndexed { idx, chipText ->
                    FilterChip(
                        selected = false,
                        onClick = { onSend(chipText) },
                        label = { Text(chipText, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("chat_quick_reply_$idx")
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 200) draft = it },
                    placeholder = {
                        Text(if (isWalkerConsole) "Escribe como paseador..." else "Escribe un mensaje...")
                    },
                    shape = RoundedCornerShape(24.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (draft.isNotBlank()) {
                                onSend(draft)
                                draft = ""
                            }
                        }
                    ),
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
                    enabled = draft.isNotBlank(),
                    shape = CircleShape,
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
    onScheduleWalk: () -> Unit,
    onDelete: () -> Unit,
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
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, sem.line),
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
                if (walker != null) FactRow("Paseador sugerido", walker.name)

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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onScheduleWalk,
                        modifier = Modifier.weight(1f).testTag("client_detail_assign_walk_button")
                    ) {
                        Icon(Icons.Rounded.DirectionsWalk, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Asignar paseo")
                    }
                    Button(
                        onClick = onEdit,
                        modifier = Modifier.weight(1f).testTag("client_detail_edit_button")
                    ) { Text("Editar cliente") }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = { showDeleteConfirm = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = sem.danger),
                        modifier = Modifier.testTag("client_detail_delete_button")
                    ) {
                        Icon(Icons.Rounded.Delete, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Eliminar cliente")
                    }
                    TextButton(onClick = onDismiss) { Text("Cerrar") }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Eliminar cliente") },
            text = { Text("¿Eliminar a ${pet.ownerName} (${pet.name})? Esta acción quita la ficha de cliente.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = sem.danger)
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancelar") }
            }
        )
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
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, sem.line),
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

@OptIn(ExperimentalLayoutApi::class)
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
        notes: String,
        photo: String,
        policeVerified: Boolean,
        canineFirstAidCertified: Boolean
    ) -> Unit,
    onDelete: ((Employee) -> Unit)? = null,
    onError: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sem = LocalPaseaColors.current
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var phone by remember(existing) { mutableStateOf(existing?.phone ?: "") }
    var city by remember(existing) {
        mutableStateOf(
            existing?.city?.takeIf { c -> PaseaCatalog.CITIES.any { it.group == c } }
                ?: PaseaCatalog.CITIES.first().group
        )
    }
    var rating by remember(existing) { mutableStateOf((existing?.rating ?: 5.0).toString()) }
    var selectedZones by remember(existing) {
        mutableStateOf(existing?.zones?.ifEmpty { listOf("Barranquilla · Norte") } ?: listOf("Barranquilla · Norte"))
    }
    var customRoutesText by remember(existing) {
        val customOnly = existing?.zones.orEmpty().filterNot { PaseaCatalog.ALL_ZONES.contains(it) }
        mutableStateOf(customOnly.joinToString(", "))
    }
    var notes by remember(existing) { mutableStateOf(existing?.notes ?: "") }
    var photo by remember(existing) { mutableStateOf(existing?.photo ?: "") }
    var policeVerified by remember(existing) { mutableStateOf(existing?.policeVerified ?: true) }
    var canineFirstAidCertified by remember(existing) { mutableStateOf(existing?.canineFirstAidCertified ?: true) }
    var validationErr by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val cityZones = remember(city) {
        PaseaCatalog.CITIES.firstOrNull { it.group == city }?.zones.orEmpty()
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, sem.line),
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
                        if (existing != null) "Editar trabajador y rutas" else "Nuevo trabajador",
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
                    SimpleDropdownField(
                        label = "Ciudad base",
                        selected = city,
                        options = PaseaCatalog.CITIES.map { it.group to it.group },
                        onSelected = { city = it },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = rating,
                        onValueChange = { if (it.length <= 4) rating = it },
                        label = { Text("Calif. (0-5)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(0.65f)
                    )
                }

                Text(
                    "Rutas y zonas asignadas (${city})",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    cityZones.forEach { z ->
                        val isPicked = selectedZones.contains(z)
                        FilterChip(
                            selected = isPicked,
                            onClick = {
                                selectedZones = if (isPicked) selectedZones - z else selectedZones + z
                            },
                            label = { Text(z.substringAfter(" · "), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = customRoutesText,
                    onValueChange = { if (it.length <= 300) customRoutesText = it },
                    label = { Text("Rutas adicionales (separadas por coma)") },
                    placeholder = { Text("Ej.: Ruta Parque Venezuela, Turno AM") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("employee_form_custom_routes")
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { if (it.length <= 200) notes = it },
                    label = { Text("Indicaciones de ruta / horario") },
                    placeholder = { Text("Ej.: Prioriza turno 6-8 AM y perros grandes") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("employee_form_notes")
                )

                Text(
                    "Credenciales y certificaciones",
                    style = MaterialTheme.typography.labelLarge
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = sem.surfaceElevated,
                    border = BorderStroke(1.dp, sem.line)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { policeVerified = !policeVerified }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = if (policeVerified) sem.ok else sem.inkMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Antecedentes policiales verificados", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Certificado judicial y validación de identidad",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = sem.inkMuted
                                )
                            }
                            Switch(
                                checked = policeVerified,
                                onCheckedChange = { policeVerified = it },
                                modifier = Modifier.testTag("employee_form_police_switch")
                            )
                        }
                        HorizontalDivider(color = sem.line)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { canineFirstAidCertified = !canineFirstAidCertified }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MedicalServices,
                                contentDescription = null,
                                tint = if (canineFirstAidCertified) MaterialTheme.colorScheme.primary else sem.inkMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Primeros auxilios caninos", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Certificado vigente en atención canina de emergencia",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = sem.inkMuted
                                )
                            }
                            Switch(
                                checked = canineFirstAidCertified,
                                onCheckedChange = { canineFirstAidCertified = it },
                                modifier = Modifier.testTag("employee_form_first_aid_switch")
                            )
                        }
                    }
                }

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
                                val combinedZones = (selectedZones + customRoutesText.split(",")
                                    .map { it.trim() }
                                    .filter { it.isNotEmpty() })
                                    .distinct()
                                onSave(
                                    existing,
                                    name,
                                    phone,
                                    city,
                                    (rating.toDoubleOrNull() ?: 5.0).coerceIn(0.0, 5.0),
                                    combinedZones.joinToString(", "),
                                    notes,
                                    photo,
                                    policeVerified,
                                    canineFirstAidCertified
                                )
                            }
                        },
                        modifier = Modifier.testTag("employee_form_save")
                    ) {
                        Text(if (existing != null) "Guardar cambios" else "Registrar trabajador")
                    }
                }
                if (existing != null && onDelete != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        TextButton(
                            onClick = { showDeleteConfirm = true },
                            colors = ButtonDefaults.textButtonColors(contentColor = sem.danger),
                            modifier = Modifier.testTag("employee_form_delete")
                        ) {
                            Icon(Icons.Rounded.Delete, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Eliminar trabajador")
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm && existing != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Eliminar trabajador") },
            text = { Text("¿Eliminar a ${existing.name} del equipo de paseadores?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(existing)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = sem.danger)
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancelar") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminWalkFormDialog(
    existingWalk: Walk?,
    prefillPetId: String?,
    pets: List<Pet>,
    employees: List<Employee>,
    onSave: (
        existingWalk: Walk?,
        petId: String,
        walkerId: String?,
        date: String,
        slotId: String,
        status: String,
        notes: String
    ) -> Unit,
    onDelete: ((Walk) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sem = LocalPaseaColors.current
    val initialPetId = existingWalk?.petId ?: prefillPetId ?: pets.firstOrNull()?.id.orEmpty()
    var petId by remember(existingWalk, prefillPetId, pets) { mutableStateOf(initialPetId) }
    val selectedPet = pets.firstOrNull { it.id == petId }
    val defaultWalker = existingWalk?.walkerId
        ?: PaseaFormat.autoAssignWalkerId(selectedPet, employees)
        ?: ""
    var walkerId by remember(existingWalk, petId) { mutableStateOf(defaultWalker) }
    var date by remember(existingWalk) { mutableStateOf(existingWalk?.date ?: PaseaFormat.todayYmd()) }
    var slotId by remember(existingWalk) { mutableStateOf(existingWalk?.slot ?: PaseaCatalog.SLOTS.first().id) }
    var status by remember(existingWalk) { mutableStateOf(existingWalk?.status ?: "scheduled") }
    var notes by remember(existingWalk) { mutableStateOf(existingWalk?.notes ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var validationErr by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, sem.line),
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
                        if (existingWalk != null) "Asignar / editar ruta" else "Asignar paseo y ruta",
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar")
                    }
                }

                if (pets.isEmpty()) {
                    Text(
                        "Primero agrega al menos un cliente o mascota para poder asignar paseos.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = sem.inkMuted
                    )
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                        Text("Entendido")
                    }
                } else {
                    SimpleDropdownField(
                        label = "Cliente y mascota *",
                        selected = petId,
                        options = pets.map { p -> p.id to "${p.name} · ${p.ownerName} (${p.zone.ifBlank { p.city }})" },
                        onSelected = { newPetId ->
                            petId = newPetId
                            if (existingWalk == null) {
                                val nextPet = pets.firstOrNull { it.id == newPetId }
                                walkerId = PaseaFormat.autoAssignWalkerId(nextPet, employees).orEmpty()
                            }
                        },
                        testTag = "admin_walk_pet_dropdown"
                    )

                    SimpleDropdownField(
                        label = "Trabajador / paseador asignado",
                        selected = walkerId,
                        options = listOf("" to "Sin asignar") + employees.map { e ->
                            val activeLabel = if (e.status == "active") "" else " (inactivo)"
                            val zonesHint = if (e.zones.isNotEmpty()) " · ${e.zones.first()}" else ""
                            e.id to "${e.name}$activeLabel$zonesHint"
                        },
                        onSelected = { walkerId = it },
                        testTag = "admin_walk_walker_dropdown"
                    )

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = PaseaFormat.fmtLong(date),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Fecha del paseo") },
                            trailingIcon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = "Elegir fecha") },
                            modifier = Modifier.fillMaxWidth().testTag("admin_walk_date_field")
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { showDatePicker = true }
                        )
                    }

                    SimpleDropdownField(
                        label = "Horario",
                        selected = slotId,
                        options = PaseaCatalog.SLOTS.map { it.id to it.label },
                        onSelected = { slotId = it },
                        testTag = "admin_walk_slot_dropdown"
                    )

                    SimpleDropdownField(
                        label = "Estado",
                        selected = status,
                        options = listOf(
                            "scheduled" to "Programado",
                            "active" to "En curso",
                            "done" to "Completado",
                            "cancelled" to "Cancelado"
                        ),
                        onSelected = { status = it },
                        testTag = "admin_walk_status_dropdown"
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { if (it.length <= 300) notes = it },
                        label = { Text("Ruta / punto de recogida / indicaciones") },
                        placeholder = { Text("Ej.: Recoger en portería, ruta Parque del Country") },
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("admin_walk_notes_input")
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
                                if (petId.isBlank()) {
                                    validationErr = "Selecciona un cliente"
                                } else {
                                    validationErr = null
                                    onSave(existingWalk, petId, walkerId.ifBlank { null }, date, slotId, status, notes)
                                }
                            },
                            modifier = Modifier.testTag("admin_walk_save_button")
                        ) {
                            Text(if (existingWalk != null) "Guardar ruta" else "Asignar paseo")
                        }
                    }

                    if (existingWalk != null && onDelete != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            TextButton(
                                onClick = { showDeleteConfirm = true },
                                colors = ButtonDefaults.textButtonColors(contentColor = sem.danger),
                                modifier = Modifier.testTag("admin_walk_delete_button")
                            ) {
                                Icon(Icons.Rounded.Delete, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Eliminar paseo")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val parts = date.split("-")
        val initialUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                parts.getOrNull(0)?.toIntOrNull() ?: 2026,
                (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1,
                parts.getOrNull(2)?.toIntOrNull() ?: 1,
                0, 0, 0
            )
        }.timeInMillis
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtc)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = millis }
                            date = "${cal.get(Calendar.YEAR)}-${PaseaFormat.pad2(cal.get(Calendar.MONTH) + 1)}-${PaseaFormat.pad2(cal.get(Calendar.DAY_OF_MONTH))}"
                        }
                        showDatePicker = false
                    }
                ) { Text("Elegir") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showDeleteConfirm && existingWalk != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Eliminar paseo") },
            text = { Text("¿Seguro que quieres eliminar este paseo programado?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(existingWalk)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = sem.danger)
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancelar") }
            }
        )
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
            shape = RoundedCornerShape(14.dp),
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
                val isSelected = value == selected
                DropdownMenuItem(
                    text = {
                        Text(
                            text = text,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else null,
                    onClick = {
                        onSelected(value)
                        expanded = false
                    }
                )
            }
        }
    }
}
