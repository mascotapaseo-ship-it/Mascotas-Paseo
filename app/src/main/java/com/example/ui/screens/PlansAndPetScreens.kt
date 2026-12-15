package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ClientTab
import com.example.data.Employee
import com.example.data.PaseaCatalog
import com.example.data.PaseaFormat
import com.example.data.Pet
import com.example.data.PlanSpec
import com.example.ui.PaseaData
import com.example.ui.components.BadgeTone
import com.example.ui.components.BannerStrip
import com.example.ui.components.PaseaCard
import com.example.ui.components.PhotoPickerRow
import com.example.ui.components.SimpleDropdownField
import com.example.ui.components.SmartAvatar
import com.example.ui.components.StatusBadge
import com.example.ui.components.ZoneSelectorField
import com.example.ui.theme.LocalPaseaColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlansScreen(
    data: PaseaData,
    onSetCycle: (Long) -> Unit,
    onPickPlan: (String) -> Unit,
    onNavigateTab: (ClientTab) -> Unit,
    onOpenWhatsApp: () -> Unit,
    onResetData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    val ws = data.workspace
    val cyc = ws.cycle
    val currentPlan = PaseaCatalog.getPlan(ws.plan)
    var showResetConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Showcase Card
        PaseaCard(contentPadding = PaddingValues(18.dp)) {
            StatusBadge(text = "Disponible en toda Colombia", tone = BadgeTone.LIVE)
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Paseos diarios para tu perro, con paseadores verificados.",
                style = MaterialTheme.typography.displaySmall
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Elige un plan mensual, registra a tu mascota y agenda paseos. Chat directo con tu paseador, foto en cada salida y calificación del servicio.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(195.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.img_hero_paseacosta),
                    contentDescription = "Paseador sonriente paseando tres perros en un parque soleado",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                HeroOverlayPill(
                    icon = { Icon(Icons.Rounded.VerifiedUser, null, tint = sem.ok, modifier = Modifier.size(14.dp)) },
                    label = "Paseador verificado",
                    modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                )
                HeroOverlayPill(
                    icon = { Icon(Icons.Rounded.LocationOn, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp)) },
                    label = "GPS en vivo",
                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                )
                HeroOverlayPill(
                    icon = { Icon(Icons.Rounded.CameraAlt, null, tint = sem.sun, modifier = Modifier.size(14.dp)) },
                    label = "Foto en cada paseo",
                    modifier = Modifier.align(Alignment.BottomStart).padding(10.dp)
                )
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeroStatBox("🏙️", "+8", "ciudades", Modifier.weight(1f))
                HeroStatBox("🦮", "+200", "paseadores", Modifier.weight(1f))
                HeroStatBox("⭐", "4.9★", "calificación", Modifier.weight(1f))
                HeroStatBox("🐾", "+5.000", "paseos", Modifier.weight(1f))
            }

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        if (data.myPet == null) onNavigateTab(ClientTab.MASCOTA)
                        else onNavigateTab(ClientTab.PASEOS)
                    },
                    modifier = Modifier.weight(1f).testTag("hero_primary_cta")
                ) {
                    Text(if (data.myPet == null) "Registrar mascota" else "Agendar paseo")
                }
                OutlinedButton(
                    onClick = { onNavigateTab(ClientTab.RASTREO) },
                    modifier = Modifier.weight(1f).testTag("hero_tracking_cta")
                ) {
                    Text("Ver rastreo")
                }
            }
        }

        if (currentPlan != null) {
            val subtitle = "${PaseaFormat.cop(PaseaCatalog.planMonthlyPrice(currentPlan, cyc))} al mes" +
                if (cyc == 3L) " · ${PaseaFormat.cop(PaseaCatalog.planBilledTotal(currentPlan, cyc))} cada 3 meses" else ""
            BannerStrip(
                title = "Tu plan: ${currentPlan.name}",
                subtitle = subtitle,
                actionLabel = if (data.myPet != null) "Ver mis paseos" else "Registrar mascota",
                actionTag = "active_plan_cta",
                onAction = { onNavigateTab(if (data.myPet != null) ClientTab.PASEOS else ClientTab.MASCOTA) }
            )
        }

        // Billing cycle switch
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, sem.line)
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    CycleToggleChip(
                        text = "Mensual",
                        selected = cyc == 1L,
                        onClick = { onSetCycle(1L) },
                        testTag = "cycle_monthly_btn",
                        modifier = Modifier.weight(1f)
                    )
                    CycleToggleChip(
                        text = "Trimestral · −10%",
                        selected = cyc == 3L,
                        onClick = { onSetCycle(3L) },
                        testTag = "cycle_quarterly_btn",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Text(
                text = if (cyc == 3L) "Pagas 3 meses y ahorras 10 %." else "Sin contrato. Cancela cuando quieras.",
                style = MaterialTheme.typography.bodySmall,
                color = sem.inkMuted
            )
        }

        // Plans list
        PaseaCatalog.PLANS.forEach { plan ->
            PlanCard(
                plan = plan,
                cycle = cyc,
                isCurrent = ws.plan == plan.id,
                onPick = { onPickPlan(plan.id) }
            )
        }

        // Trust badges
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "Paseadores verificados",
                "Foto y GPS en cada paseo",
                "Chat con tu paseador",
                "Sin permanencia",
                "Pago seguro Wompi / ePayco"
            ).forEach { label ->
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, sem.line)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(sem.ok)
                        )
                        Text(label, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Testimonials
        PaseaCard {
            Text("Lo que dicen nuestras familias", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PaseaCatalog.TESTIMONIALS.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = sem.surfaceElevated,
                        border = BorderStroke(1.dp, sem.line)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                repeat(item.stars) {
                                    Icon(
                                        Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = sem.sun,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = "«${item.text}»",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SmartAvatar(src = "", fallbackName = item.name, size = 30.dp)
                                Column {
                                    Text(item.name, style = MaterialTheme.typography.titleSmall)
                                    Text(item.city, style = MaterialTheme.typography.bodySmall, color = sem.inkMuted)
                                }
                            }
                        }
                    }
                }
            }
        }

        // FAQ Accordion
        PaseaCard {
            Text("Preguntas frecuentes", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            PaseaCatalog.FAQ.forEachIndexed { idx, qa ->
                var open by remember { mutableStateOf(false) }
                if (idx > 0) HorizontalDivider(color = sem.line)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { open = !open }
                        .padding(vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = qa.question,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (open) Icons.Rounded.Remove else Icons.Rounded.Add,
                            contentDescription = if (open) "Contraer" else "Expandir",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    AnimatedVisibility(visible = open) {
                        Text(
                            text = qa.answer,
                            style = MaterialTheme.typography.bodyMedium,
                            color = sem.inkMuted,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }

        // Footer actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${ws.brandName} · Colombia",
                style = MaterialTheme.typography.bodySmall,
                color = sem.inkMuted
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onOpenWhatsApp, modifier = Modifier.testTag("footer_whatsapp_btn")) {
                    Text("Escríbenos")
                }
                TextButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.testTag("footer_reset_btn")
                ) {
                    Text("Borrar mis datos", color = sem.inkMuted)
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Borrar datos") },
            text = { Text("¿Borrar tus datos guardados en la nube? Esta acción reinicia tu mascota, plan y paseos.") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = sem.danger)
                ) {
                    Text("Borrar todo")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun HeroOverlayPill(
    icon: @Composable () -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(99.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            icon()
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun HeroStatBox(icon: String, value: String, label: String, modifier: Modifier = Modifier) {
    val sem = LocalPaseaColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = sem.surfaceElevated,
        border = BorderStroke(1.dp, sem.line)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, fontSize = 16.sp)
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = sem.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun CycleToggleChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(9.dp),
        color = if (selected) MaterialTheme.colorScheme.onBackground else Color.Transparent
    ) {
        Box(
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.background else LocalPaseaColors.current.inkMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PlanCard(
    plan: PlanSpec,
    cycle: Long,
    isCurrent: Boolean,
    onPick: () -> Unit
) {
    val sem = LocalPaseaColors.current
    val monthly = PaseaCatalog.planMonthlyPrice(plan, cycle)
    val billed = PaseaCatalog.planBilledTotal(plan, cycle)

    PaseaCard(
        accentBorder = if (plan.top) MaterialTheme.colorScheme.primary else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = plan.name.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = sem.inkMuted,
                letterSpacing = 1.sp
            )
            when {
                isCurrent -> StatusBadge("Actual", BadgeTone.OK)
                plan.top -> StatusBadge("Popular", BadgeTone.SUN)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = PaseaFormat.cop(monthly),
                style = MaterialTheme.typography.displaySmall
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "/mes",
                style = MaterialTheme.typography.bodyMedium,
                color = sem.inkMuted,
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }
        Text(
            text = "${plan.per} · ${plan.walks} paseos al mes",
            style = MaterialTheme.typography.bodySmall,
            color = sem.inkMuted
        )
        if (cycle == 3L) {
            Text(
                text = "${PaseaFormat.cop(billed)} cada 3 meses",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            plan.features.forEach { feat ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(sem.ok),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Text(
                        text = feat,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        if (plan.top && !isCurrent) {
            Button(
                onClick = onPick,
                modifier = Modifier.fillMaxWidth().testTag("pick_plan_${plan.id}")
            ) {
                Text("Elegir ${plan.name}")
            }
        } else {
            OutlinedButton(
                onClick = onPick,
                enabled = !isCurrent,
                modifier = Modifier.fillMaxWidth().testTag("pick_plan_${plan.id}")
            ) {
                Text(if (isCurrent) "Plan actual" else "Elegir ${plan.name}")
            }
        }
    }
}

@Composable
fun PetScreen(
    pet: Pet?,
    isEditing: Boolean,
    employees: List<Employee>,
    onStartEdit: () -> Unit,
    onCancelEdit: () -> Unit,
    onSavePet: (
        name: String,
        breed: String,
        size: String,
        age: String,
        phone: String,
        zone: String,
        address: String,
        notes: String,
        photo: String
    ) -> Unit,
    onOpenChat: () -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (pet != null && !isEditing) {
        PetSummaryCard(
            pet = pet,
            employees = employees,
            onEdit = onStartEdit,
            onOpenChat = onOpenChat,
            modifier = modifier
        )
    } else {
        PetFormCard(
            existing = pet,
            onSave = onSavePet,
            onCancel = if (pet != null) onCancelEdit else null,
            onError = onError,
            modifier = modifier
        )
    }
}

@Composable
private fun PetSummaryCard(
    pet: Pet,
    employees: List<Employee>,
    onEdit: () -> Unit,
    onOpenChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    val walker = employees.firstOrNull { it.id == PaseaFormat.autoAssignWalkerId(pet, employees) }

    PaseaCard(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SmartAvatar(src = pet.photo, fallbackName = pet.name, size = 68.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(pet.name, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "${pet.breed.ifBlank { "Sin raza" }}" +
                        if (pet.size.isNotBlank()) " · ${pet.size}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = sem.inkMuted
                )
            }
        }
        if (walker != null) {
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SmartAvatar(src = walker.photo, fallbackName = walker.name, size = 28.dp)
                    Text(
                        "Paseador asignado: ${walker.name}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        val rows = buildList {
            if (pet.breed.isNotBlank()) add("Raza" to pet.breed)
            if (pet.size.isNotBlank()) add("Tamaño" to pet.size)
            if (pet.age.isNotBlank()) {
                val yr = if (pet.age == "1") "año" else "años"
                add("Edad" to "${pet.age} $yr")
            }
            if (pet.zone.isNotBlank()) add("Zona" to pet.zone)
            add("Recogida" to pet.address)
            if (pet.phone.isNotBlank()) add("Teléfono" to pet.phone)
            if (pet.notes.isNotBlank()) add("Cuidados" to pet.notes)
        }
        rows.forEachIndexed { idx, (k, v) ->
            if (idx > 0) HorizontalDivider(color = sem.line)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    k,
                    style = MaterialTheme.typography.bodySmall,
                    color = sem.inkMuted,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.width(96.dp)
                )
                Text(v, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onEdit,
                modifier = Modifier.testTag("pet_edit_button")
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Editar")
            }
            Button(
                onClick = onOpenChat,
                modifier = Modifier.weight(1f).testTag("pet_chat_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Chatear con paseador")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PetFormCard(
    existing: Pet?,
    onSave: (
        name: String,
        breed: String,
        size: String,
        age: String,
        phone: String,
        zone: String,
        address: String,
        notes: String,
        photo: String
    ) -> Unit,
    onCancel: (() -> Unit)?,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var breed by remember(existing) { mutableStateOf(existing?.breed ?: "") }
    var size by remember(existing) {
        mutableStateOf(
            if (PaseaCatalog.SIZES.contains(existing?.size)) existing!!.size else PaseaCatalog.SIZES[1]
        )
    }
    var age by remember(existing) { mutableStateOf(existing?.age ?: "") }
    var phone by remember(existing) { mutableStateOf(existing?.phone ?: "") }
    var zone by remember(existing) {
        mutableStateOf(
            if (PaseaCatalog.ALL_ZONES.contains(existing?.zone)) existing!!.zone else PaseaCatalog.ALL_ZONES.first()
        )
    }
    var address by remember(existing) { mutableStateOf(existing?.address ?: "") }
    var notes by remember(existing) { mutableStateOf(existing?.notes ?: "") }
    var photo by remember(existing) { mutableStateOf(existing?.photo ?: "") }
    var nameErr by remember { mutableStateOf<String?>(null) }
    var addressErr by remember { mutableStateOf<String?>(null) }
    var showBreedChips by remember { mutableStateOf(false) }

    PaseaCard(modifier = modifier) {
        Text(
            text = if (existing != null) "Editar mascota" else "Registra a tu mascota",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = "Con estos datos el paseador sabrá cómo recogerla y qué cuidados necesita.",
            style = MaterialTheme.typography.bodySmall,
            color = sem.inkMuted
        )
        Spacer(Modifier.height(14.dp))

        PhotoPickerRow(
            photoSrc = photo,
            fallbackEmoji = "🐕",
            allowCamera = true,
            onPhotoChanged = { photo = it },
            onError = onError
        )
        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = name,
            onValueChange = {
                if (it.length <= 30) {
                    name = it
                    nameErr = null
                }
            },
            label = { Text("Nombre de la mascota *") },
            placeholder = { Text("Ej.: Rocky") },
            isError = nameErr != null,
            supportingText = nameErr?.let { err -> { Text(err) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("pet_name_input")
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = breed,
            onValueChange = { if (it.length <= 40) breed = it },
            label = { Text("Raza") },
            placeholder = { Text("Ej.: Criollo") },
            trailingIcon = {
                TextButton(onClick = { showBreedChips = !showBreedChips }) {
                    Icon(
                        if (showBreedChips) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = "Razas sugeridas"
                    )
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("pet_breed_input")
        )
        AnimatedVisibility(visible = showBreedChips) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(top = 6.dp)
            ) {
                PaseaCatalog.BREEDS.forEach { suggestion ->
                    FilterChip(
                        selected = breed == suggestion,
                        onClick = {
                            breed = suggestion
                            showBreedChips = false
                        },
                        label = { Text(suggestion, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        SimpleDropdownField(
            label = "Tamaño",
            selected = size,
            options = PaseaCatalog.SIZES.map { it to it },
            onSelected = { size = it },
            testTag = "pet_size_dropdown"
        )
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = age,
                onValueChange = { if (it.length <= 2 && it.all { c -> c.isDigit() }) age = it },
                label = { Text("Edad (años)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(0.75f).testTag("pet_age_input")
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { if (it.length <= 20) phone = it },
                label = { Text("Teléfono") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.weight(1.25f).testTag("pet_phone_input")
            )
        }
        Spacer(Modifier.height(8.dp))

        ZoneSelectorField(
            selectedZone = zone,
            onZoneSelected = { zone = it },
            testTag = "pet_zone_selector"
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = address,
            onValueChange = {
                if (it.length <= 120) {
                    address = it
                    addressErr = null
                }
            },
            label = { Text("Dirección de recogida *") },
            placeholder = { Text("Calle, número y apartamento") },
            isError = addressErr != null,
            supportingText = addressErr?.let { err -> { Text(err) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("pet_address_input")
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = notes,
            onValueChange = { if (it.length <= 300) notes = it },
            label = { Text("Cuidados especiales") },
            placeholder = { Text("Alergias, miedo a otros perros, tira del collar...") },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth().testTag("pet_notes_input")
        )
        Spacer(Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (onCancel != null) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.testTag("pet_cancel_button")
                ) {
                    Text("Cancelar")
                }
            }
            Button(
                onClick = {
                    val cleanName = name.trim()
                    val cleanAddr = address.trim()
                    var ok = true
                    if (cleanName.length < 2) {
                        nameErr = "Escribe el nombre de tu mascota"
                        ok = false
                    }
                    if (cleanAddr.length < 5) {
                        addressErr = "Escribe la dirección de recogida"
                        ok = false
                    }
                    if (ok) {
                        onSave(cleanName, breed, size, age, phone, zone, cleanAddr, notes, photo)
                    }
                },
                modifier = Modifier.weight(1f).testTag("pet_save_button")
            ) {
                Text(if (existing != null) "Guardar cambios" else "Guardar mascota")
            }
        }
    }
}
