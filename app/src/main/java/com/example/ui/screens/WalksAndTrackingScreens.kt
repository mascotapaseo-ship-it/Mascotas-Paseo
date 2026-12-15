package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClientTab
import com.example.data.Employee
import com.example.data.PaseaCatalog
import com.example.data.PaseaFormat
import com.example.data.Pet
import com.example.data.PlanSpec
import com.example.data.Walk
import com.example.ui.NavigationAndModalState
import com.example.ui.PaseaData
import com.example.ui.components.BadgeTone
import com.example.ui.components.DateBadgeBox
import com.example.ui.components.KpiTile
import com.example.ui.components.PaseaCard
import com.example.ui.components.SimpleDropdownField
import com.example.ui.components.SmartAvatar
import com.example.ui.components.SmartPhotoContent
import com.example.ui.components.StatusBadge
import com.example.ui.theme.LocalPaseaColors
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.max
import kotlin.math.roundToInt

private fun ymdToUtcMillis(ymd: String): Long {
    val parts = ymd.split("-")
    val y = parts.getOrNull(0)?.toIntOrNull() ?: 2026
    val m = (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1
    val d = parts.getOrNull(2)?.toIntOrNull() ?: 1
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(y, m, d, 0, 0, 0)
    }.timeInMillis
}

private fun utcMillisToYmd(millis: Long): String {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = millis }
    return "${cal.get(Calendar.YEAR)}-${PaseaFormat.pad2(cal.get(Calendar.MONTH) + 1)}-${PaseaFormat.pad2(cal.get(Calendar.DAY_OF_MONTH))}"
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WalksScreen(
    data: PaseaData,
    uiState: NavigationAndModalState,
    onNavigateTab: (ClientTab) -> Unit,
    onScheduleWalks: (date: String, slotId: String, repeat: Boolean) -> Unit,
    onCancelWalk: (String) -> Unit,
    onRateWalk: (String, Int) -> Unit,
    onOpenChat: () -> Unit,
    onOpenPhoto: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    val plan = PaseaCatalog.getPlan(data.workspace.plan)
    val pet = data.myPet

    if (plan == null || pet == null) {
        OnboardingCard(
            plan = plan,
            cycle = data.workspace.cycle,
            pet = pet,
            onNavigateTab = onNavigateTab,
            modifier = modifier
        )
        return
    }

    val today = PaseaFormat.todayYmd()
    val maxDate = PaseaFormat.addDays(today, 60)
    val mk = PaseaFormat.monthKey(today)
    val mine = data.walks.filter { it.petId == pet.id }
    val used = mine.count { PaseaFormat.monthKey(it.date) == mk }
    val left = max(0, plan.walks - used)
    val progress = (used.toFloat() / plan.walks.coerceAtLeast(1)).coerceIn(0f, 1f)
    val walker = data.employees.firstOrNull { it.id == PaseaFormat.autoAssignWalkerId(pet, data.employees) }
    val renewal = PaseaFormat.nextRenewal(data.workspace.startedAt, data.workspace.cycle)

    val activeWalk = mine.firstOrNull { it.status == "active" }
    val upcoming = mine
        .filter { (it.date >= today || it.status == "active") && it.status != "cancelled" }
        .sortedWith(compareBy<Walk> { it.date }.thenBy { it.slot })
    val past = mine
        .filter { (it.date < today && it.status != "active") || it.status == "cancelled" }
        .sortedWith(compareByDescending<Walk> { it.date }.thenByDescending { it.slot })

    var selectedDate by remember(uiState.lastWalkDate) {
        mutableStateOf(
            if (uiState.lastWalkDate in today..maxDate) uiState.lastWalkDate else today
        )
    }
    var selectedSlot by remember(uiState.lastWalkSlot) { mutableStateOf(uiState.lastWalkSlot) }
    var repeat4Weeks by remember(uiState.lastWalkRepeat) { mutableStateOf(uiState.lastWalkRepeat) }
    var showDatePicker by remember { mutableStateOf(false) }
    var historyExpanded by remember { mutableStateOf(false) }

    val selectedMk = PaseaFormat.monthKey(selectedDate)
    val usedInSelectedMonth = mine.count { PaseaFormat.monthKey(it.date) == selectedMk }
    val remainingSelected = plan.walks - usedInSelectedMonth
    val requestedCount = if (repeat4Weeks) 4 else 1

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Active Plan Card
        PaseaCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Plan ${plan.name}", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "${pet.name} · paseador ${walker?.name ?: "por asignar"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = sem.inkMuted
                    )
                }
                StatusBadge("Activo", BadgeTone.OK)
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "$left",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "de ${plan.walks} paseos disponibles en ${PaseaFormat.monthLabel(mk)}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = sem.surfaceElevated
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "${PaseaFormat.cop(PaseaCatalog.planMonthlyPrice(plan, data.workspace.cycle))} al mes" +
                    (if (data.workspace.cycle == 3L) " · se cobra ${PaseaFormat.cop(PaseaCatalog.planBilledTotal(plan, 3L))} cada 3 meses" else "") +
                    " · próximo cobro ${PaseaFormat.fmtFull(renewal)}",
                style = MaterialTheme.typography.bodySmall,
                color = sem.inkMuted
            )
            if (activeWalk != null) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge("Paseo en curso", BadgeTone.LIVE)
                    Spacer(Modifier.width(8.dp))
                    TextButton(
                        onClick = { onNavigateTab(ClientTab.RASTREO) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Ver rastreo en vivo")
                    }
                }
            } else if (upcoming.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Próximo paseo: ${PaseaFormat.fmtLong(upcoming.first().date)} · ${PaseaCatalog.slotLabel(upcoming.first().slot)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenChat,
                    modifier = Modifier.testTag("walks_open_chat_button"),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Chat, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Chat con ${walker?.name?.substringBefore(" ") ?: "paseador"}")
                }
                OutlinedButton(
                    onClick = { onNavigateTab(ClientTab.PLANES) },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) { Text("Cambiar plan") }
                OutlinedButton(
                    onClick = { onNavigateTab(ClientTab.MASCOTA) },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) { Text("Ver mascota") }
            }
        }

        // Schedule Walk Form
        PaseaCard {
            Text("Agendar un paseo", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = PaseaFormat.fmtLong(selectedDate),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Fecha") },
                    trailingIcon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = "Elegir fecha") },
                    modifier = Modifier.fillMaxWidth().testTag("schedule_date_field")
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { showDatePicker = true }
                )
            }
            Spacer(Modifier.height(10.dp))
            SimpleDropdownField(
                label = "Horario",
                selected = selectedSlot,
                options = PaseaCatalog.SLOTS.map { it.id to it.label },
                onSelected = { selectedSlot = it },
                testTag = "schedule_slot_dropdown"
            )
            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { repeat4Weeks = !repeat4Weeks }
            ) {
                Checkbox(
                    checked = repeat4Weeks,
                    onCheckedChange = { repeat4Weeks = it },
                    modifier = Modifier.testTag("schedule_repeat_checkbox")
                )
                Text("Repetir 4 semanas", style = MaterialTheme.typography.bodyMedium)
            }
            val hintText: String
            val hintColor: Color
            when {
                usedInSelectedMonth >= plan.walks -> {
                    hintText = "Ya usaste tus ${plan.walks} paseos de ${PaseaFormat.monthLabel(selectedMk)}. Cambia de plan o espera al próximo mes."
                    hintColor = sem.warn
                }
                requestedCount > remainingSelected -> {
                    hintText = "Solo te quedan $remainingSelected paseos en ${PaseaFormat.monthLabel(selectedMk)}. Con \"Repetir 4 semanas\" necesitas $requestedCount."
                    hintColor = sem.warn
                }
                else -> {
                    hintText = if (repeat4Weeks) {
                        "Se agendarán 4 paseos ($remainingSelected disponibles)."
                    } else {
                        "$remainingSelected paseos disponibles en ${PaseaFormat.monthLabel(selectedMk)}."
                    }
                    hintColor = sem.inkMuted
                }
            }
            Text(
                text = hintText,
                style = MaterialTheme.typography.bodySmall,
                color = hintColor,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { onScheduleWalks(selectedDate, selectedSlot, repeat4Weeks) },
                enabled = remainingSelected >= requestedCount,
                modifier = Modifier.fillMaxWidth().testTag("schedule_submit_button")
            ) {
                Text("Agendar paseo")
            }
        }

        // Upcoming Walks Card
        PaseaCard {
            Text("Próximos paseos", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            if (upcoming.isEmpty()) {
                Text(
                    "Sin paseos programados. Agenda el primero arriba.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = sem.inkMuted
                )
            } else {
                upcoming.forEachIndexed { idx, walk ->
                    if (idx > 0) HorizontalDivider(color = sem.line)
                    WalkRowClientItem(
                        walk = walk,
                        walker = data.employees.firstOrNull { it.id == walk.walkerId },
                        isPast = false,
                        onCancel = { onCancelWalk(walk.id) },
                        onGoTracking = { onNavigateTab(ClientTab.RASTREO) },
                        onRate = { stars -> onRateWalk(walk.id, stars) },
                        onOpenPhoto = onOpenPhoto
                    )
                }
            }
        }

        // Past Walk History Card
        if (past.isNotEmpty()) {
            val shown = past.take(20)
            PaseaCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { historyExpanded = !historyExpanded }
                        .testTag("walk_history_toggle"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Historial de paseos", style = MaterialTheme.typography.titleLarge)
                        StatusBadge("${past.size}", BadgeTone.NEUTRAL)
                    }
                    Icon(
                        if (historyExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (historyExpanded) "Ocultar historial" else "Mostrar historial"
                    )
                }
                AnimatedVisibility(visible = historyExpanded) {
                    Column(modifier = Modifier.padding(top = 10.dp)) {
                        shown.forEachIndexed { idx, walk ->
                            if (idx > 0) HorizontalDivider(color = sem.line)
                            WalkRowClientItem(
                                walk = walk,
                                walker = data.employees.firstOrNull { it.id == walk.walkerId },
                                isPast = walk.status != "cancelled",
                                onCancel = {},
                                onGoTracking = {},
                                onRate = { stars -> onRateWalk(walk.id, stars) },
                                onOpenPhoto = onOpenPhoto
                            )
                        }
                        if (past.size > shown.size) {
                            Text(
                                "Mostrando los últimos ${shown.size} paseos.",
                                style = MaterialTheme.typography.bodySmall,
                                color = sem.inkMuted,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val minUtc = remember(today) { ymdToUtcMillis(today) }
        val maxUtc = remember(maxDate) { ymdToUtcMillis(maxDate) }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = ymdToUtcMillis(selectedDate),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis in minUtc..maxUtc
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDate = utcMillisToYmd(millis)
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
}

@Composable
private fun OnboardingCard(
    plan: PlanSpec?,
    cycle: Long,
    pet: Pet?,
    onNavigateTab: (ClientTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    PaseaCard(modifier = modifier) {
        Text("Empecemos", style = MaterialTheme.typography.titleLarge)
        Text(
            "Para agendar paseos necesitas un plan activo y los datos de tu mascota.",
            style = MaterialTheme.typography.bodySmall,
            color = sem.inkMuted
        )
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OnboardingStepRow(
                number = 1,
                done = plan != null,
                title = "Elige tu plan",
                subtitle = if (plan != null) {
                    "${plan.name} · ${PaseaFormat.cop(PaseaCatalog.planMonthlyPrice(plan, cycle))} al mes"
                } else {
                    "Planes desde ${PaseaFormat.cop(PaseaCatalog.PLANS.first().price)} al mes"
                },
                actionLabel = if (plan == null) "Ver planes" else null,
                onAction = { onNavigateTab(ClientTab.PLANES) }
            )
            OnboardingStepRow(
                number = 2,
                done = pet != null,
                title = "Registra tu mascota",
                subtitle = pet?.name ?: "Nombre, zona y dirección de recogida",
                actionLabel = if (pet == null) "Registrar" else null,
                onAction = { onNavigateTab(ClientTab.MASCOTA) }
            )
            OnboardingStepRow(
                number = 3,
                done = false,
                title = "Agenda tus paseos",
                subtitle = "Elige fecha y horario, o repítelos 4 semanas",
                actionLabel = null,
                onAction = {}
            )
        }
    }
}

@Composable
private fun OnboardingStepRow(
    number: Int,
    done: Boolean,
    title: String,
    subtitle: String,
    actionLabel: String?,
    onAction: () -> Unit
) {
    val sem = LocalPaseaColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (done) sem.ok.copy(alpha = 0.4f) else sem.line)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (done) sem.ok else sem.surfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                if (done) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                } else {
                    Text(number.toString(), style = MaterialTheme.typography.labelLarge, color = sem.inkMuted)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = sem.inkMuted)
            }
            if (actionLabel != null) {
                OutlinedButton(
                    onClick = onAction,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(actionLabel, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun WalkRowClientItem(
    walk: Walk,
    walker: Employee?,
    isPast: Boolean,
    onCancel: () -> Unit,
    onGoTracking: () -> Unit,
    onRate: (Int) -> Unit,
    onOpenPhoto: (String) -> Unit
) {
    val sem = LocalPaseaColors.current
    val today = PaseaFormat.todayYmd()
    val tomorrow = PaseaFormat.addDays(today, 1)
    val cal = remember(walk.date) { PaseaFormat.parseYmd(walk.date) }
    val dayName = PaseaCatalog.DAYS[cal.get(Calendar.DAY_OF_WEEK) - 1].replaceFirstChar { it.uppercaseChar() }
    val dateLabel = "${cal.get(Calendar.DAY_OF_MONTH)} de ${PaseaCatalog.MONTHS[cal.get(Calendar.MONTH)]}"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .alpha(if (isPast || walk.status == "cancelled") 0.78f else 1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DateBadgeBox(walk.date)
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(dayName, style = MaterialTheme.typography.titleMedium)
                when {
                    walk.status == "cancelled" -> StatusBadge("Cancelado", BadgeTone.DANGER)
                    walk.status == "active" -> StatusBadge("En curso", BadgeTone.LIVE)
                    isPast && walk.rating > 0 -> StatusBadge("★".repeat(walk.rating.toInt()), BadgeTone.OK)
                    isPast -> StatusBadge("Realizado", BadgeTone.NEUTRAL)
                    walk.date == today -> StatusBadge("Hoy", BadgeTone.LIVE)
                    walk.date == tomorrow -> StatusBadge("Mañana", BadgeTone.NEUTRAL)
                    else -> StatusBadge("Programado", BadgeTone.NEUTRAL)
                }
            }
            Text(
                text = "$dateLabel · ${PaseaCatalog.slotLabel(walk.slot)} · ${walker?.name ?: "por asignar"}",
                style = MaterialTheme.typography.bodySmall,
                color = sem.inkMuted
            )
            if (walk.photos.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    walk.photos.take(4).forEach { ph ->
                        SmartPhotoContent(
                            src = ph.src,
                            fallbackText = "📸",
                            contentDescription = "Foto del paseo",
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, sem.line, RoundedCornerShape(8.dp))
                                .clickable { onOpenPhoto(ph.src) }
                        )
                    }
                    if (walk.photos.size > 4) {
                        Text("+${walk.photos.size - 4}", style = MaterialTheme.typography.bodySmall, color = sem.inkMuted)
                    }
                }
            }
            if (isPast && walk.status != "cancelled" && walk.rating == 0L) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    Text("Califica:", style = MaterialTheme.typography.bodySmall, color = sem.inkMuted)
                    Spacer(Modifier.width(4.dp))
                    (1..5).forEach { star ->
                        IconButton(
                            onClick = { onRate(star) },
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("rate_walk_${walk.id}_$star")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.StarBorder,
                                contentDescription = "$star estrellas",
                                tint = sem.sun
                            )
                        }
                    }
                }
            }
        }
        if (!isPast && walk.status != "cancelled") {
            if (walk.status == "active") {
                Button(
                    onClick = onGoTracking,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("walk_go_tracking_${walk.id}")
                ) { Text("Ver rastreo", style = MaterialTheme.typography.labelMedium) }
            } else {
                OutlinedButton(
                    onClick = onCancel,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("walk_cancel_${walk.id}")
                ) { Text("Cancelar", style = MaterialTheme.typography.labelMedium) }
            }
        }
    }
}

@Composable
fun TrackingScreen(
    data: PaseaData,
    onNavigateTab: (ClientTab) -> Unit,
    onStartWalk: (Walk) -> Unit,
    onFinishWalk: (String) -> Unit,
    onOpenChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    val pet = data.myPet
    if (pet == null) {
        PaseaCard(modifier = modifier) {
            Text("Rastreo en vivo", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(
                "Registra tu mascota para ver su ubicación durante los paseos.",
                style = MaterialTheme.typography.bodyMedium,
                color = sem.inkMuted
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = { onNavigateTab(ClientTab.MASCOTA) },
                modifier = Modifier.testTag("tracking_register_pet_btn")
            ) { Text("Registrar mascota") }
        }
        return
    }

    val today = PaseaFormat.todayYmd()
    val active = data.walks.firstOrNull { it.petId == pet.id && it.status == "active" }
    val next = data.walks
        .filter { it.petId == pet.id && it.status == "scheduled" && it.date >= today }
        .sortedWith(compareBy<Walk> { it.date }.thenBy { it.slot })
        .firstOrNull()

    if (active != null) {
        val route = remember(pet.id, pet.zone) { PaseaFormat.petRoute(pet) }
        val idx = active.trackIdx.toInt().coerceIn(0, (route.size - 1).coerceAtLeast(0))
        val targetPos = route[idx]
        val animX by animateFloatAsState(targetPos.x, animationSpec = tween(1100, easing = LinearEasing), label = "mx")
        val animY by animateFloatAsState(targetPos.y, animationSpec = tween(1100, easing = LinearEasing), label = "my")
        val pct = ((idx.toFloat() / max(1, route.size - 1)) * 100f).roundToInt()
        val walker = data.employees.firstOrNull { it.id == active.walkerId }
        val walkerFirstName = walker?.name?.substringBefore(" ") ?: "Paseador"

        var elapsedSeconds by remember(active.id, active.startedAtMs) { mutableLongStateOf(0L) }
        LaunchedEffect(active.id, active.startedAtMs) {
            while (true) {
                val startMs = active.startedAtMs ?: System.currentTimeMillis()
                elapsedSeconds = max(0L, (System.currentTimeMillis() - startMs) / 1000L)
                delay(1000L)
            }
        }
        val formattedTime = "${elapsedSeconds / 60}:${PaseaFormat.pad2((elapsedSeconds % 60).toInt())}"

        val inf = rememberInfiniteTransition(label = "radar")
        val pulseR by inf.animateFloat(
            initialValue = 1.0f,
            targetValue = 2.6f,
            animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Restart),
            label = "radar_radius"
        )
        val pulseAlpha by inf.animateFloat(
            initialValue = 0.55f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Restart),
            label = "radar_alpha"
        )

        val primary = MaterialTheme.colorScheme.primary
        val surfaceColor = MaterialTheme.colorScheme.surface

        PaseaCard(modifier = modifier) {
            Text("Rastreo en vivo", style = MaterialTheme.typography.titleLarge)
            Text(
                "Sigue a ${pet.name} durante el paseo. El punto azul es tu mascota.",
                style = MaterialTheme.typography.bodySmall,
                color = sem.inkMuted
            )
            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(sem.surfaceElevated)
                    .border(1.dp, sem.line, RoundedCornerShape(14.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val sx = size.width / 100f
                    val sy = size.height / 100f

                    // Grid lines
                    for (g in 10..90 step 10) {
                        drawLine(
                            color = sem.line.copy(alpha = 0.7f),
                            start = Offset(g * sx, 0f),
                            end = Offset(g * sx, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                        drawLine(
                            color = sem.line.copy(alpha = 0.7f),
                            start = Offset(0f, g * sy),
                            end = Offset(size.width, g * sy),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Parks
                    drawRoundRect(
                        color = sem.okBg.copy(alpha = 0.9f),
                        topLeft = Offset(6f * sx, 6f * sy),
                        size = Size(24f * sx, 16f * sy),
                        cornerRadius = CornerRadius(8.dp.toPx())
                    )
                    drawRoundRect(
                        color = sem.okBg.copy(alpha = 0.9f),
                        topLeft = Offset(68f * sx, 32f * sy),
                        size = Size(26f * sx, 18f * sy),
                        cornerRadius = CornerRadius(8.dp.toPx())
                    )

                    // Remaining dashed route
                    if (idx < route.size - 1) {
                        val remainPath = Path().apply {
                            moveTo(route[idx].x * sx, route[idx].y * sy)
                            for (i in (idx + 1) until route.size) {
                                lineTo(route[i].x * sx, route[i].y * sy)
                            }
                        }
                        drawPath(
                            path = remainPath,
                            color = sem.lineStrong,
                            style = Stroke(
                                width = 3.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                            )
                        )
                    }

                    // Completed solid route
                    if (idx >= 1) {
                        val donePath = Path().apply {
                            moveTo(route[0].x * sx, route[0].y * sy)
                            for (i in 1..idx) {
                                lineTo(route[i].x * sx, route[i].y * sy)
                            }
                        }
                        drawPath(
                            path = donePath,
                            color = primary,
                            style = Stroke(
                                width = 4.5.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }

                    // Home marker
                    drawCircle(
                        color = surfaceColor,
                        radius = 8.dp.toPx(),
                        center = Offset(50f * sx, 86f * sy)
                    )
                    drawCircle(
                        color = sem.sun,
                        radius = 6.dp.toPx(),
                        center = Offset(50f * sx, 86f * sy)
                    )

                    // Pulsing live marker
                    val center = Offset(animX * sx, animY * sy)
                    drawCircle(
                        color = primary.copy(alpha = pulseAlpha),
                        radius = (8.dp.toPx() * pulseR),
                        center = center
                    )
                    drawCircle(
                        color = surfaceColor,
                        radius = 9.dp.toPx(),
                        center = center
                    )
                    drawCircle(
                        color = primary,
                        radius = 6.5.dp.toPx(),
                        center = center
                    )
                }

                // Crisp Compose Text Labels for Parks & Home
                Text(
                    "PARQUE",
                    style = MaterialTheme.typography.labelSmall,
                    color = sem.ok,
                    modifier = Modifier.padding(start = 28.dp, top = 28.dp)
                )
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, sem.line),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        "CASA · ${pet.address.take(22)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = sem.inkMuted,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiTile(
                    label = "Distancia",
                    value = String.format(Locale("es", "CO"), "%.2f", active.distance),
                    sub = "km recorridos",
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                KpiTile(
                    label = "Tiempo",
                    value = formattedTime,
                    sub = "en curso",
                    accentColor = sem.sun,
                    modifier = Modifier.weight(1f)
                )
                KpiTile(
                    label = "Progreso",
                    value = "$pct%",
                    sub = "del recorrido",
                    accentColor = sem.ok,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = sem.surfaceElevated,
                border = BorderStroke(1.dp, sem.line)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SmartAvatar(src = walker?.photo ?: "", fallbackName = walker?.name ?: "P", size = 40.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(walker?.name ?: "Paseador asignado", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${walker?.phone ?: ""} · en camino con ${pet.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = sem.inkMuted
                        )
                    }
                    StatusBadge("En vivo", BadgeTone.LIVE)
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onFinishWalk(active.id) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = sem.sun,
                        contentColor = sem.sunInk
                    ),
                    modifier = Modifier.weight(1f).testTag("tracking_finish_button")
                ) {
                    Text("Finalizar paseo")
                }
                OutlinedButton(
                    onClick = onOpenChat,
                    modifier = Modifier.weight(1f).testTag("tracking_chat_button")
                ) {
                    Text("Chat con $walkerFirstName")
                }
            }
        }
    } else if (next != null) {
        val walker = data.employees.firstOrNull { it.id == next.walkerId }
        PaseaCard(modifier = modifier) {
            Text("Rastreo en vivo", style = MaterialTheme.typography.titleLarge)
            Text(
                "Cuando el paseo esté en curso podrás ver la ubicación de ${pet.name} en tiempo real.",
                style = MaterialTheme.typography.bodySmall,
                color = sem.inkMuted
            )
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = sem.surfaceElevated,
                border = BorderStroke(1.dp, sem.line)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DateBadgeBox(next.date)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${PaseaFormat.fmtLong(next.date)} · ${PaseaCatalog.slotLabel(next.slot)}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            "Paseador: ${walker?.name ?: "por asignar"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = sem.inkMuted
                        )
                    }
                    StatusBadge("Programado", BadgeTone.NEUTRAL)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onStartWalk(next) },
                    modifier = Modifier.weight(1f).testTag("tracking_simulate_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Simular paseo activo")
                }
                OutlinedButton(
                    onClick = { onNavigateTab(ClientTab.PASEOS) },
                    modifier = Modifier.testTag("tracking_schedule_other_button")
                ) {
                    Text("Agendar otro")
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "En producción, el paseador inicia el paseo desde su app y tú lo ves aquí en vivo.",
                style = MaterialTheme.typography.bodySmall,
                color = sem.inkMuted
            )
        }
    } else {
        PaseaCard(modifier = modifier) {
            Text("Rastreo en vivo", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(
                "No tienes paseos programados todavía.",
                style = MaterialTheme.typography.bodyMedium,
                color = sem.inkMuted
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = { onNavigateTab(ClientTab.PASEOS) },
                modifier = Modifier.testTag("tracking_schedule_first_button")
            ) { Text("Agendar un paseo") }
        }
    }
}
