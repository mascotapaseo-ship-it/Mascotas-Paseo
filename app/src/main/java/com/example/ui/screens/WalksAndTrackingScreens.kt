package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClientTab
import com.example.data.Employee
import com.example.data.PaseaCatalog
import com.example.data.PaseaFormat
import com.example.data.Pet
import com.example.data.PlanSpec
import com.example.data.TrackPoint
import com.example.data.Walk
import com.example.ui.NavigationAndModalState
import com.example.ui.PaseaData
import com.example.ui.components.BadgeTone
import com.example.ui.components.DateBadgeBox
import com.example.ui.components.KpiTile
import com.example.ui.components.PaseaCard
import com.example.ui.components.SimpleDropdownField
import com.example.ui.components.SmartAvatar
import com.example.ui.components.WalkerTrustBadges
import com.example.ui.components.SmartPhotoContent
import com.example.ui.components.StatusBadge
import com.example.ui.theme.LocalPaseaColors
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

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
    val walker = data.assignedWalkerFor(pet)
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
                    if (walker != null) {
                        Spacer(Modifier.height(6.dp))
                        WalkerTrustBadges(
                            policeVerified = walker.policeVerified,
                            canineFirstAidCertified = walker.canineFirstAidCertified,
                            compact = true
                        )
                    }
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
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StatusBadge(
                        text = "Paseo en curso",
                        tone = BadgeTone.LIVE,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    TextButton(
                        onClick = { onNavigateTab(ClientTab.RASTREO) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.align(Alignment.CenterVertically)
                    ) {
                        Text("Ver rastreo")
                    }
                    TextButton(
                        onClick = onOpenChat,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                            .testTag("walks_live_chat_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Chat, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Chat en vivo")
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
                    shape = RoundedCornerShape(14.dp),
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
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier.fillMaxWidth().testTag("schedule_submit_button")
            ) {
                Text("Agendar paseo", style = MaterialTheme.typography.labelLarge)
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

@OptIn(ExperimentalLayoutApi::class)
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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .alpha(if (isPast || walk.status == "cancelled") 0.80f else 1f),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
            }
            if (!isPast && walk.status != "cancelled") {
                if (walk.status == "active") {
                    Button(
                        onClick = onGoTracking,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("walk_go_tracking_${walk.id}")
                    ) { Text("Ver rastreo", style = MaterialTheme.typography.labelMedium) }
                } else {
                    OutlinedButton(
                        onClick = onCancel,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("walk_cancel_${walk.id}")
                    ) { Text("Cancelar", style = MaterialTheme.typography.labelMedium) }
                }
            }
        }
        if (walk.photos.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(start = 60.dp)
            ) {
                walk.photos.take(4).forEach { ph ->
                    SmartPhotoContent(
                        src = ph.src,
                        fallbackText = "📸",
                        contentDescription = "Foto del paseo",
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, sem.line, RoundedCornerShape(10.dp))
                            .clickable { onOpenPhoto(ph.src) }
                    )
                }
                if (walk.photos.size > 4) {
                    Text(
                        "+${walk.photos.size - 4}",
                        style = MaterialTheme.typography.bodySmall,
                        color = sem.inkMuted,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
            }
        }
        if (isPast && walk.status != "cancelled" && walk.rating == 0L) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 60.dp)
            ) {
                Text("Califica:", style = MaterialTheme.typography.bodySmall, color = sem.inkMuted)
                Spacer(Modifier.width(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                    (1..5).forEach { star ->
                        IconButton(
                            onClick = { onRate(star) },
                            modifier = Modifier.testTag("rate_walk_${walk.id}_$star")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.StarBorder,
                                contentDescription = "$star estrellas",
                                tint = sem.sun,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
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
        val prevPos = route[(idx - 1).coerceAtLeast(0)]
        val animX by animateFloatAsState(
            targetValue = targetPos.x,
            animationSpec = tween(1350, easing = LinearEasing),
            label = "mx"
        )
        val animY by animateFloatAsState(
            targetValue = targetPos.y,
            animationSpec = tween(1350, easing = LinearEasing),
            label = "my"
        )
        var facingRight by remember(active.id) { mutableStateOf(true) }
        LaunchedEffect(targetPos.x, prevPos.x) {
            val dx = targetPos.x - prevPos.x
            if (abs(dx) > 0.4f) {
                facingRight = dx >= 0f
            }
        }
        val pct = ((idx.toFloat() / max(1, route.size - 1)) * 100f).roundToInt()
        val walker = data.employees.firstOrNull { it.id == active.walkerId } ?: data.assignedWalkerFor(pet)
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

        PaseaCard(modifier = modifier) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Rastreo en vivo", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Sigue a ${pet.name} caminando en tiempo real sobre su ruta.",
                        style = MaterialTheme.typography.bodySmall,
                        color = sem.inkMuted
                    )
                }
                StatusBadge("En vivo", BadgeTone.LIVE)
            }
            Spacer(Modifier.height(12.dp))

            LiveWalkMapView(
                route = route,
                completedWaypointIdx = idx,
                dogX = animX,
                dogY = animY,
                facingRight = facingRight,
                petLabel = pet.name,
                homeLabel = "CASA · ${pet.address.take(22)}",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            )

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
                shape = RoundedCornerShape(14.dp),
                color = sem.surfaceElevated,
                border = BorderStroke(1.dp, sem.line)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SmartAvatar(src = walker?.photo ?: "", fallbackName = walker?.name ?: "P", size = 42.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(walker?.name ?: "Paseador asignado", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${walker?.phone ?: ""} · en camino con ${pet.name}",
                                style = MaterialTheme.typography.bodySmall,
                                color = sem.inkMuted
                            )
                        }
                        StatusBadge("GPS activo", BadgeTone.OK)
                    }
                    if (walker != null) {
                        WalkerTrustBadges(
                            policeVerified = walker.policeVerified,
                            canineFirstAidCertified = walker.canineFirstAidCertified,
                            compact = true
                        )
                    }
                    val lastMsg = data.chatMessages.lastOrNull()
                    if (lastMsg != null) {
                        Surface(
                            onClick = onOpenChat,
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, sem.line),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tracking_chat_preview")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Chat,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${if (lastMsg.sender == "walker") walkerFirstName else "Tú"}: ${lastMsg.text}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = PaseaFormat.timeHm(lastMsg.atMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = sem.inkMuted
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onFinishWalk(active.id) },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 13.dp, horizontal = 14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = sem.sun,
                        contentColor = sem.sunInk
                    ),
                    modifier = Modifier.weight(1f).testTag("tracking_finish_button")
                ) {
                    Text("Finalizar paseo", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onOpenChat,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 13.dp, horizontal = 14.dp),
                    modifier = Modifier.weight(1f).testTag("tracking_chat_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Chat, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (data.chatMessages.isNotEmpty()) {
                            "Chat en vivo (${data.chatMessages.size})"
                        } else {
                            "Chat con $walkerFirstName"
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    } else if (next != null) {
        val walker = data.employees.firstOrNull { it.id == next.walkerId } ?: data.assignedWalkerFor(pet)
        PaseaCard(modifier = modifier) {
            Text("Rastreo en vivo", style = MaterialTheme.typography.titleLarge)
            Text(
                "Cuando el paseo esté en curso podrás ver la ubicación de ${pet.name} en tiempo real.",
                style = MaterialTheme.typography.bodySmall,
                color = sem.inkMuted
            )
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = sem.surfaceElevated,
                border = BorderStroke(1.dp, sem.line)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                    if (walker != null) {
                        WalkerTrustBadges(
                            policeVerified = walker.policeVerified,
                            canineFirstAidCertified = walker.canineFirstAidCertified,
                            compact = true
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onStartWalk(next) },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 13.dp, horizontal = 14.dp),
                    modifier = Modifier.weight(1f).testTag("tracking_simulate_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Simular paseo activo")
                }
                OutlinedButton(
                    onClick = { onNavigateTab(ClientTab.PASEOS) },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 13.dp, horizontal = 14.dp),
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
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 13.dp, horizontal = 18.dp),
                modifier = Modifier.testTag("tracking_schedule_first_button")
            ) { Text("Agendar un paseo") }
        }
    }
}

@Composable
fun LiveWalkMapView(
    route: List<TrackPoint>,
    completedWaypointIdx: Int,
    dogX: Float,
    dogY: Float,
    facingRight: Boolean,
    petLabel: String,
    homeLabel: String,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    val primary = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val textMeasurer = rememberTextMeasurer()

    val inf = rememberInfiniteTransition(label = "live_walk_map")
    val pulseR by inf.animateFloat(
        initialValue = 0.9f,
        targetValue = 2.0f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "beacon_pulse_r"
    )
    val pulseAlpha by inf.animateFloat(
        initialValue = 0.42f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "beacon_pulse_alpha"
    )
    val walkPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(640, easing = LinearEasing), RepeatMode.Restart),
        label = "dog_walk_phase"
    )

    val labelStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(sem.surfaceElevated)
            .border(1.dp, sem.line, RoundedCornerShape(18.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sx = size.width / 100f
            val sy = size.height / 100f

            // Subtle urban city blocks for modern cartographic depth
            val blockColor = surfaceColor.copy(alpha = 0.58f)
            val blocks = listOf(
                Triple(4f, 4f, 28f to 22f),
                Triple(36f, 6f, 26f to 18f),
                Triple(66f, 4f, 30f to 22f),
                Triple(6f, 32f, 20f to 26f),
                Triple(34f, 30f, 28f to 24f),
                Triple(66f, 30f, 30f to 26f),
                Triple(6f, 64f, 26f to 26f),
                Triple(38f, 62f, 24f to 28f),
                Triple(68f, 62f, 26f to 26f)
            )
            blocks.forEach { (bx, by, bSize) ->
                drawRoundRect(
                    color = blockColor,
                    topLeft = Offset(bx * sx, by * sy),
                    size = Size(bSize.first * sx, bSize.second * sy),
                    cornerRadius = CornerRadius(10.dp.toPx())
                )
            }

            // Avenues & street grid
            for (g in listOf(31f, 60f)) {
                drawLine(
                    color = surfaceColor.copy(alpha = 0.88f),
                    start = Offset(g * sx, 0f),
                    end = Offset(g * sx, size.height),
                    strokeWidth = 3.5.dp.toPx()
                )
                drawLine(
                    color = surfaceColor.copy(alpha = 0.88f),
                    start = Offset(0f, g * sy),
                    end = Offset(size.width, g * sy),
                    strokeWidth = 3.5.dp.toPx()
                )
            }

            // Stylized green parks with soft tree circles
            drawRoundRect(
                color = sem.okBg.copy(alpha = 0.92f),
                topLeft = Offset(6f * sx, 6f * sy),
                size = Size(25f * sx, 17f * sy),
                cornerRadius = CornerRadius(10.dp.toPx())
            )
            drawRoundRect(
                color = sem.okBg.copy(alpha = 0.92f),
                topLeft = Offset(67f * sx, 31f * sy),
                size = Size(27f * sx, 20f * sy),
                cornerRadius = CornerRadius(10.dp.toPx())
            )
            val treeColor = sem.ok.copy(alpha = 0.16f)
            listOf(
                Offset(11f * sx, 11f * sy),
                Offset(26f * sx, 18f * sy),
                Offset(73f * sx, 36f * sy),
                Offset(88f * sx, 46f * sy)
            ).forEach { tc ->
                drawCircle(color = treeColor, radius = 6.dp.toPx(), center = tc)
            }

            val safeIdx = completedWaypointIdx.coerceIn(0, (route.size - 1).coerceAtLeast(0))
            val dogCenter = Offset(dogX * sx, dogY * sy)

            // Remaining dashed route ahead of the live dog position
            if (safeIdx < route.size - 1) {
                val remainPath = Path().apply {
                    moveTo(dogCenter.x, dogCenter.y)
                    for (i in (safeIdx + 1) until route.size) {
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

            // Completed glowing route trail ending smoothly right beneath the dog
            if (route.isNotEmpty()) {
                val donePath = Path().apply {
                    moveTo(route[0].x * sx, route[0].y * sy)
                    for (i in 1..safeIdx) {
                        lineTo(route[i].x * sx, route[i].y * sy)
                    }
                    lineTo(dogCenter.x, dogCenter.y)
                }
                drawPath(
                    path = donePath,
                    color = primary.copy(alpha = 0.22f),
                    style = Stroke(
                        width = 10.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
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
            val homeCenter = route.firstOrNull()?.let { Offset(it.x * sx, it.y * sy) }
                ?: Offset(50f * sx, 86f * sy)
            drawCircle(color = surfaceColor, radius = 8.5.dp.toPx(), center = homeCenter)
            drawCircle(color = sem.sun, radius = 6.dp.toPx(), center = homeCenter)

            // Animated walking-dog vector marker
            drawWalkingDogMarker(
                center = dogCenter,
                walkPhase = walkPhase,
                pulseScale = pulseR,
                pulseAlpha = pulseAlpha,
                facingRight = facingRight,
                primary = primary,
                collarColor = sem.sun,
                surfaceColor = surfaceColor
            )

            // Crisp floating pet tag right above the beacon
            val tagLayout = textMeasurer.measure(
                text = petLabel,
                style = labelStyle.copy(color = Color.White)
            )
            val padX = 7.dp.toPx()
            val padY = 3.dp.toPx()
            val tagW = tagLayout.size.width + padX * 2
            val tagH = tagLayout.size.height + padY * 2
            val tagX = (dogCenter.x - tagW / 2f).coerceIn(6.dp.toPx(), size.width - tagW - 6.dp.toPx())
            val tagY = (dogCenter.y - 25.dp.toPx() - tagH).coerceAtLeast(6.dp.toPx())
            drawRoundRect(
                color = primary,
                topLeft = Offset(tagX, tagY),
                size = Size(tagW, tagH),
                cornerRadius = CornerRadius(99.dp.toPx())
            )
            drawText(
                textLayoutResult = tagLayout,
                topLeft = Offset(tagX + padX, tagY + padY)
            )
        }

        Surface(
            shape = RoundedCornerShape(99.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
            border = BorderStroke(1.dp, sem.ok.copy(alpha = 0.35f)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Text(
                "PARQUE",
                style = MaterialTheme.typography.labelSmall,
                color = sem.ok,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
            )
        }

        Surface(
            shape = RoundedCornerShape(99.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, sem.line),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp)
        ) {
            Text(
                homeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = sem.inkMuted,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

private fun DrawScope.drawWalkingDogMarker(
    center: Offset,
    walkPhase: Float,
    pulseScale: Float,
    pulseAlpha: Float,
    facingRight: Boolean,
    primary: Color,
    collarColor: Color,
    surfaceColor: Color
) {
    val beaconRadius = 18.5.dp.toPx()

    // Expanding live GPS pulse halo
    drawCircle(
        color = primary.copy(alpha = pulseAlpha),
        radius = beaconRadius * pulseScale,
        center = center
    )

    // Soft ambient shadow beneath beacon
    drawCircle(
        color = Color.Black.copy(alpha = 0.14f),
        radius = beaconRadius + 1.5.dp.toPx(),
        center = Offset(center.x, center.y + 2.dp.toPx())
    )

    // Crisp circular GPS marker card + border ring
    drawCircle(
        color = surfaceColor,
        radius = beaconRadius,
        center = center
    )
    drawCircle(
        color = primary,
        radius = beaconRadius,
        center = center,
        style = Stroke(width = 2.4.dp.toPx())
    )

    // Walking gait kinematics
    val stride = sin(walkPhase)
    val oppStride = -stride
    val bounceY = -abs(cos(walkPhase)) * 0.08f
    val tailWag = sin(walkPhase * 2f) * 0.22f
    val s = 11.2.dp.toPx()

    withTransform({
        translate(left = center.x, top = center.y + bounceY * s)
        if (!facingRight) {
            scale(scaleX = -1f, scaleY = 1f, pivot = Offset.Zero)
        }
    }) {
        val farColor = primary.copy(alpha = 0.65f)
        val legStroke = 0.16f * s

        // Far-side legs (depth layer)
        drawLine(
            color = farColor,
            start = Offset(-0.34f * s, 0.18f * s),
            end = Offset(-0.34f * s + oppStride * 0.26f * s, 0.60f * s - max(0f, oppStride) * 0.11f * s),
            strokeWidth = legStroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = farColor,
            start = Offset(0.24f * s, 0.18f * s),
            end = Offset(0.24f * s + stride * 0.26f * s, 0.60f * s - max(0f, stride) * 0.11f * s),
            strokeWidth = legStroke,
            cap = StrokeCap.Round
        )

        // Wagging curved tail
        val tailPath = Path().apply {
            moveTo(-0.50f * s, -0.02f * s)
            quadraticTo(
                -0.78f * s,
                (-0.16f + tailWag * 0.4f) * s,
                -0.80f * s,
                (-0.38f + tailWag) * s
            )
        }
        drawPath(
            path = tailPath,
            color = primary,
            style = Stroke(width = 0.14f * s, cap = StrokeCap.Round)
        )

        // Sculpted dog torso
        drawRoundRect(
            color = primary,
            topLeft = Offset(-0.54f * s, -0.14f * s),
            size = Size(0.92f * s, 0.42f * s),
            cornerRadius = CornerRadius(0.21f * s, 0.21f * s)
        )

        // Neck & head
        drawLine(
            color = primary,
            start = Offset(0.26f * s, 0.02f * s),
            end = Offset(0.42f * s, -0.28f * s),
            strokeWidth = 0.28f * s,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = primary,
            radius = 0.25f * s,
            center = Offset(0.44f * s, -0.30f * s)
        )

        // Snout + nose tip
        drawLine(
            color = primary,
            start = Offset(0.50f * s, -0.25f * s),
            end = Offset(0.76f * s, -0.22f * s),
            strokeWidth = 0.20f * s,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = surfaceColor,
            radius = 0.045f * s,
            center = Offset(0.52f * s, -0.35f * s)
        )

        // Ear
        val earPath = Path().apply {
            moveTo(0.30f * s, -0.44f * s)
            quadraticTo(0.16f * s, -0.32f * s, 0.24f * s, -0.12f * s)
            quadraticTo(0.34f * s, -0.22f * s, 0.38f * s, -0.38f * s)
            close()
        }
        drawPath(path = earPath, color = farColor)

        // Amber GPS safety collar + tag
        drawLine(
            color = collarColor,
            start = Offset(0.26f * s, -0.12f * s),
            end = Offset(0.52f * s, -0.02f * s),
            strokeWidth = 0.10f * s,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = collarColor,
            radius = 0.075f * s,
            center = Offset(0.53f * s, 0.03f * s)
        )

        // Near-side legs (foreground layer)
        drawLine(
            color = primary,
            start = Offset(-0.40f * s, 0.18f * s),
            end = Offset(-0.40f * s + stride * 0.29f * s, 0.62f * s - max(0f, stride) * 0.12f * s),
            strokeWidth = legStroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = primary,
            start = Offset(0.20f * s, 0.18f * s),
            end = Offset(0.20f * s + oppStride * 0.29f * s, 0.62f * s - max(0f, oppStride) * 0.12f * s),
            strokeWidth = legStroke,
            cap = StrokeCap.Round
        )
    }
}
