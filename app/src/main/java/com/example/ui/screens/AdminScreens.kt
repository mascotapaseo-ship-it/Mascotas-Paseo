package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdminTab
import com.example.data.CloudSyncStatus
import com.example.data.Employee
import com.example.data.PaseaCatalog
import com.example.data.PaseaFormat
import com.example.data.Pet
import com.example.data.Walk
import com.example.ui.NavigationAndModalState
import com.example.ui.PaseaData
import com.example.ui.components.BadgeTone
import com.example.ui.components.BannerStrip
import com.example.ui.components.DateBadgeBox
import com.example.ui.components.InteractiveSevenDayBarChart
import com.example.ui.components.KpiTile
import com.example.ui.components.MonthlyRevenueInteractiveChartCard
import com.example.ui.components.PaseaCard
import com.example.ui.components.SimpleDropdownField
import com.example.ui.components.SmartAvatar
import com.example.ui.components.SmartPhotoContent
import com.example.ui.components.StatusBadge
import com.example.ui.components.WalkerPerformanceInteractiveChartCard
import com.example.ui.components.WalkerTrustBadges
import com.example.ui.theme.LocalPaseaColors
import java.util.Calendar
import java.util.Locale
import kotlin.math.max

private data class BusinessStats(
    val totalClients: Int,
    val activeClients: Int,
    val activeEmployees: Int,
    val doneThisMonth: Int,
    val scheduledThisMonth: Int,
    val activeThisMonth: Int,
    val upcoming7DaysCount: Int,
    val monthlyRevenue: Long,
    val avgRatingText: String,
    val ratedCount: Int,
    val last7Days: List<Pair<String, Int>>,
    val walkerPerf: List<Pair<Employee, Int>>
)

private fun computeBusinessStats(data: PaseaData): BusinessStats {
    val today = PaseaFormat.todayYmd()
    val mk = PaseaFormat.monthKey(today)
    val next7 = PaseaFormat.addDays(today, 7)
    val walksThisMonth = data.walks.filter { PaseaFormat.monthKey(it.date) == mk }
    val rated = data.walks.filter { it.rating > 0 }
    val avgRatingText = if (rated.isNotEmpty()) {
        String.format(Locale("es", "CO"), "%.1f", rated.map { it.rating }.average())
    } else "—"
    val last7 = (6 downTo 0).map { offset ->
        val d = PaseaFormat.addDays(today, -offset)
        val dow = PaseaCatalog.DAYS_SHORT[PaseaFormat.parseYmd(d).get(Calendar.DAY_OF_WEEK) - 1]
        val cnt = data.walks.count { it.date == d && it.status == "done" }
        dow to cnt
    }
    val walkerPerf = data.employees.map { emp ->
        emp to data.walks.count { it.walkerId == emp.id && it.status == "done" }
    }.sortedByDescending { it.second }.take(5)

    return BusinessStats(
        totalClients = data.pets.size,
        activeClients = data.pets.count { !it.plan.isNullOrBlank() },
        activeEmployees = data.employees.count { it.status == "active" },
        doneThisMonth = walksThisMonth.count { it.status == "done" },
        scheduledThisMonth = walksThisMonth.count { it.status == "scheduled" },
        activeThisMonth = walksThisMonth.count { it.status == "active" },
        upcoming7DaysCount = data.walks.count { it.status == "scheduled" && it.date in today..next7 },
        monthlyRevenue = data.pets.sumOf { PaseaCatalog.planRevenueOf(it) },
        avgRatingText = avgRatingText,
        ratedCount = rated.size,
        last7Days = last7,
        walkerPerf = walkerPerf
    )
}

@Composable
fun AdminDashboardScreen(
    data: PaseaData,
    onNavigateAdminTab: (AdminTab) -> Unit,
    onNewEmployee: () -> Unit,
    onNewClient: () -> Unit,
    onNewWalk: () -> Unit,
    onEditWalk: (Walk) -> Unit,
    onFilterUnassigned: () -> Unit,
    onExitAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    val st = remember(data.pets, data.employees, data.walks) { computeBusinessStats(data) }
    val today = PaseaFormat.todayYmd()
    val nextWalks = data.walks
        .filter { (it.status == "scheduled" || it.status == "active") && it.date >= today }
        .sortedWith(compareBy<Walk> { it.date }.thenBy { it.slot })
        .take(5)
    val unassignedCount = remember(data.walks, today) {
        data.walks.count { it.status == "scheduled" && it.date >= today && it.walkerId.isNullOrBlank() }
    }
    val activeNowCount = remember(data.walks) {
        data.walks.count { it.status == "active" }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BannerStrip(
            title = "Panel de administración",
            subtitle = "${data.pets.size} clientes · ${data.employees.size} empleados · PIN protegido",
            isAdminAccent = true,
            actionLabel = "Salir",
            actionTag = "admin_banner_exit_btn",
            onAction = onExitAdmin
        )

        if (unassignedCount > 0 || activeNowCount > 0) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (unassignedCount > 0) sem.warnBg else sem.okBg,
                border = BorderStroke(
                    1.dp,
                    if (unassignedCount > 0) sem.warn.copy(alpha = 0.35f) else sem.ok.copy(alpha = 0.35f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (unassignedCount > 0) {
                                "$unassignedCount ${if (unassignedCount == 1) "ruta sin paseador" else "rutas sin paseador"}"
                            } else {
                                "$activeNowCount ${if (activeNowCount == 1) "paseo en curso ahora" else "paseos en curso ahora"}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = if (unassignedCount > 0) sem.warn else sem.ok
                        )
                        Text(
                            text = if (unassignedCount > 0) {
                                "Asigna un paseador disponible para asegurar el servicio."
                            } else {
                                "Supervisa el recorrido y finalización desde Paseos."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = sem.inkMuted
                        )
                    }
                    OutlinedButton(
                        onClick = if (unassignedCount > 0) onFilterUnassigned else { { onNavigateAdminTab(AdminTab.PASEOS) } },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("admin_supervision_cta")
                    ) {
                        Text(
                            if (unassignedCount > 0) "Asignar" else "Supervisar",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiTile(
                label = "Clientes",
                value = "${st.totalClients}",
                sub = "${st.activeClients} con plan activo",
                accentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            KpiTile(
                label = "Paseos del mes",
                value = "${st.doneThisMonth}",
                sub = "${st.scheduledThisMonth} programados" +
                    if (st.activeThisMonth > 0) " · ${st.activeThisMonth} en curso" else "",
                accentColor = sem.sun,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiTile(
                label = "Empleados activos",
                value = "${st.activeEmployees}",
                sub = "de ${data.employees.size}",
                accentColor = sem.ok,
                modifier = Modifier.weight(1f)
            )
            KpiTile(
                label = "Ingresos mes",
                value = PaseaFormat.cop(st.monthlyRevenue),
                sub = "planes activos",
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiTile(
                label = "Calificación",
                value = st.avgRatingText + if (st.avgRatingText != "—") "★" else "",
                sub = "${st.ratedCount} calificados",
                modifier = Modifier.weight(1f)
            )
            KpiTile(
                label = "Próximos 7 días",
                value = "${st.upcoming7DaysCount}",
                sub = "paseos agendados",
                modifier = Modifier.weight(1f)
            )
        }

        MonthlyRevenueInteractiveChartCard(data = data)

        WalkerPerformanceInteractiveChartCard(data = data)

        PaseaCard {
            Text("Paseos últimos 7 días", style = MaterialTheme.typography.titleLarge)
            Text("Cantidad de paseos completados por día.", style = MaterialTheme.typography.bodySmall, color = sem.inkMuted)
            Spacer(Modifier.height(12.dp))
            InteractiveSevenDayBarChart(st.last7Days)
        }

        PaseaCard {
            Text("Ranking de empleados", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            if (st.walkerPerf.isEmpty()) {
                Text("Sin empleados registrados.", style = MaterialTheme.typography.bodyMedium, color = sem.inkMuted)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    st.walkerPerf.forEach { (emp, count) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = sem.surfaceElevated,
                            border = BorderStroke(1.dp, sem.line)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SmartAvatar(src = emp.photo, fallbackName = emp.name, size = 38.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(emp.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${emp.city.ifBlank { "—" }} · ${String.format(Locale("es", "CO"), "%.1f", emp.rating)}★",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = sem.inkMuted
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "$count",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text("paseos", style = MaterialTheme.typography.labelSmall, color = sem.inkMuted)
                                }
                            }
                        }
                    }
                }
            }
        }

        PaseaCard {
            Text("Próximos paseos", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            if (nextWalks.isEmpty()) {
                Text("Sin paseos programados.", style = MaterialTheme.typography.bodyMedium, color = sem.inkMuted)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    nextWalks.forEach { w ->
                        val pet = data.pets.firstOrNull { it.id == w.petId }
                        val walker = data.employees.firstOrNull { it.id == w.walkerId }
                        Surface(
                            onClick = { onEditWalk(w) },
                            shape = RoundedCornerShape(12.dp),
                            color = sem.surfaceElevated,
                            border = BorderStroke(1.dp, sem.line)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                DateBadgeBox(w.date)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pet?.name ?: "Mascota", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${PaseaFormat.fmtLong(w.date)} · ${PaseaCatalog.slotLabel(w.slot)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = sem.inkMuted
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (w.status == "active") StatusBadge("En curso", BadgeTone.LIVE)
                                        if (walker != null) {
                                            StatusBadge(walker.name, BadgeTone.NEUTRAL)
                                        } else {
                                            StatusBadge("Sin paseador · Asignar", BadgeTone.WARN)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        PaseaCard {
            Text("Acciones rápidas", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = onNewClient, modifier = Modifier.testTag("quick_new_client_btn")) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Agregar cliente")
                }
                Button(onClick = onNewEmployee, modifier = Modifier.testTag("quick_new_emp_btn")) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Agregar trabajador")
                }
                OutlinedButton(onClick = onNewWalk, modifier = Modifier.testTag("quick_new_walk_btn")) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Asignar ruta / paseo")
                }
                OutlinedButton(onClick = { onNavigateAdminTab(AdminTab.PASEOS) }) {
                    Text("Ver paseos")
                }
                OutlinedButton(onClick = { onNavigateAdminTab(AdminTab.FOTOS) }) {
                    Text("Galería")
                }
            }
        }
    }
}

@Composable
fun AdminClientsScreen(
    data: PaseaData,
    uiState: NavigationAndModalState,
    onSearchChanged: (String) -> Unit,
    onCityFilterChanged: (String) -> Unit,
    onNewClient: () -> Unit,
    onViewClient: (Pet) -> Unit,
    onEditClient: (Pet) -> Unit,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    val cities = remember(data.pets) {
        data.pets.map { it.city }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val q = uiState.clientSearch.trim().lowercase()
    val filtered = data.pets.filter { p ->
        val matchCity = uiState.clientCityFilter.isBlank() || p.city == uiState.clientCityFilter
        val matchQ = q.isBlank() || listOf(p.name, p.ownerName, p.breed, p.address, p.phone)
            .any { it.lowercase().contains(q) }
        matchCity && matchQ
    }
    val mk = PaseaFormat.monthKey(PaseaFormat.todayYmd())

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BannerStrip(
            title = "Clientes",
            subtitle = "${data.pets.size} cuentas · ${data.pets.count { !it.plan.isNullOrBlank() }} activas",
            isAdminAccent = true,
            actionLabel = "+ Nuevo",
            actionTag = "admin_new_client_btn",
            onAction = onNewClient
        )

        OutlinedTextField(
            value = uiState.clientSearch,
            onValueChange = onSearchChanged,
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text("Buscar por nombre, dueño, raza, dirección...") },
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("admin_client_search")
        )
        SimpleDropdownField(
            label = "Filtrar por ciudad",
            selected = uiState.clientCityFilter,
            options = listOf("" to "Todas las ciudades") + cities.map { it to it },
            onSelected = onCityFilterChanged
        )

        if (filtered.isEmpty()) {
            PaseaCard {
                Text(
                    if (data.pets.isEmpty()) "Sin clientes registrados." else "Sin resultados con ese filtro.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = sem.inkMuted
                )
            }
        } else {
            filtered.forEach { p ->
                val plan = PaseaCatalog.getPlan(p.plan)
                val used = data.walks.count { it.petId == p.id && PaseaFormat.monthKey(it.date) == mk }
                val total = plan?.walks ?: 0
                val left = max(0, total - used)
                val rev = PaseaCatalog.planRevenueOf(p)

                PaseaCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SmartAvatar(src = p.photo, fallbackName = p.name, size = 48.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${p.name} · ${p.ownerName}",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${p.breed.ifBlank { "Sin raza" }} · ${p.zone.ifBlank { "—" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = sem.inkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(6.dp))
                            @OptIn(ExperimentalLayoutApi::class)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (plan != null) {
                                    StatusBadge(plan.name, BadgeTone.OK)
                                    StatusBadge("$left/$total paseos", BadgeTone.NEUTRAL)
                                } else {
                                    StatusBadge("Sin plan", BadgeTone.NEUTRAL)
                                }
                                StatusBadge(
                                    PaseaFormat.cop(rev) + if (plan != null && p.cycle == 3L) "/3m" else "/mes",
                                    BadgeTone.NEUTRAL
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onViewClient(p) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) { Text("Ver") }
                        OutlinedButton(
                            onClick = { onEditClient(p) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) { Text("Editar") }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminEmployeesScreen(
    data: PaseaData,
    onNewEmployee: () -> Unit,
    onEditEmployee: (Employee) -> Unit,
    onToggleEmployee: (Employee) -> Unit,
    onViewWalkerWalks: (Employee) -> Unit,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BannerStrip(
            title = "Trabajadores y rutas",
            subtitle = "${data.employees.count { it.status == "active" }} activos · ${data.employees.size} en total",
            isAdminAccent = true,
            actionLabel = "+ Nuevo",
            actionTag = "admin_new_emp_btn",
            onAction = onNewEmployee
        )

        if (data.employees.isEmpty()) {
            PaseaCard {
                Text("Sin trabajadores registrados.", style = MaterialTheme.typography.bodyMedium, color = sem.inkMuted)
            }
        } else {
            data.employees.forEach { emp ->
                val doneWalks = data.walks.count { it.walkerId == emp.id && it.status == "done" }
                val assignedWalks = data.walks.count {
                    it.walkerId == emp.id && (it.status == "scheduled" || it.status == "active")
                }
                PaseaCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SmartAvatar(src = emp.photo, fallbackName = emp.name, size = 48.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(emp.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${emp.city.ifBlank { "—" }} · ${emp.phone.ifBlank { "sin teléfono" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = sem.inkMuted
                            )
                            if (emp.zones.isNotEmpty()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Rutas: ${emp.zones.joinToString(" · ")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (emp.notes.isNotBlank()) {
                                Text(
                                    emp.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = sem.inkMuted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            @OptIn(ExperimentalLayoutApi::class)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                StatusBadge(
                                    if (emp.status == "active") "Activo" else "Inactivo",
                                    if (emp.status == "active") BadgeTone.OK else BadgeTone.DANGER
                                )
                                StatusBadge("${String.format(Locale("es", "CO"), "%.1f", emp.rating)}★", BadgeTone.NEUTRAL)
                                StatusBadge("$doneWalks hechos", BadgeTone.NEUTRAL)
                                if (assignedWalks > 0) {
                                    StatusBadge("$assignedWalks asignados", BadgeTone.SUN)
                                }
                                if (emp.zones.isNotEmpty()) {
                                    StatusBadge("${emp.zones.size} rutas", BadgeTone.NEUTRAL)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            WalkerTrustBadges(
                                policeVerified = emp.policeVerified,
                                canineFirstAidCertified = emp.canineFirstAidCertified,
                                compact = true
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onViewWalkerWalks(emp) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) { Text("Ver paseos") }
                        OutlinedButton(
                            onClick = { onEditEmployee(emp) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) { Text("Rutas / Editar") }
                        OutlinedButton(
                            onClick = { onToggleEmployee(emp) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(if (emp.status == "active") "Desactivar" else "Activar")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminWalksScreen(
    data: PaseaData,
    uiState: NavigationAndModalState,
    onFilterChanged: (status: String?, walker: String?) -> Unit,
    onNewWalk: () -> Unit,
    onEditWalk: (Walk) -> Unit,
    onStartWalk: (Walk) -> Unit,
    onFinishWalk: (String) -> Unit,
    onChatWalk: (Walk) -> Unit,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    val filtered = data.walks.filter { w ->
        val matchStatus = uiState.walkStatusFilter.isBlank() || w.status == uiState.walkStatusFilter
        val matchWalker = when (uiState.walkWalkerFilter) {
            "" -> true
            "__unassigned__" -> w.walkerId.isNullOrBlank()
            else -> w.walkerId == uiState.walkWalkerFilter
        }
        matchStatus && matchWalker
    }.sortedWith(compareByDescending<Walk> { it.date }.thenByDescending { it.slot })

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BannerStrip(
            title = "Paseos y rutas",
            subtitle = "${data.walks.size} total · ${data.walks.count { it.status == "active" }} en curso",
            isAdminAccent = true,
            actionLabel = "+ Asignar",
            actionTag = "admin_new_walk_btn",
            onAction = onNewWalk
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SimpleDropdownField(
                label = "Estado",
                selected = uiState.walkStatusFilter,
                options = listOf(
                    "" to "Todos",
                    "scheduled" to "Programados",
                    "active" to "En curso",
                    "done" to "Completados",
                    "cancelled" to "Cancelados"
                ),
                onSelected = { onFilterChanged(it, null) },
                modifier = Modifier.weight(1f)
            )
            SimpleDropdownField(
                label = "Paseador",
                selected = uiState.walkWalkerFilter,
                options = listOf(
                    "" to "Todos",
                    "__unassigned__" to "Sin paseador"
                ) + data.employees.map { it.id to it.name },
                onSelected = { onFilterChanged(null, it) },
                modifier = Modifier.weight(1f)
            )
        }

        if (filtered.isEmpty()) {
            PaseaCard {
                Text("Sin paseos con ese filtro.", style = MaterialTheme.typography.bodyMedium, color = sem.inkMuted)
            }
        } else {
            filtered.take(60).forEach { w ->
                val pet = data.pets.firstOrNull { it.id == w.petId }
                val walker = data.employees.firstOrNull { it.id == w.walkerId }
                PaseaCard(contentPadding = PaddingValues(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DateBadgeBox(w.date)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${pet?.name ?: "Mascota"} · ${pet?.ownerName ?: "Cliente"}",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${walker?.name ?: "Sin asignar"} · ${PaseaCatalog.slotLabel(w.slot)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = sem.inkMuted
                            )
                            if (pet?.zone?.isNotBlank() == true || w.notes.isNotBlank()) {
                                Text(
                                    listOfNotNull(
                                        pet?.zone?.takeIf { it.isNotBlank() },
                                        w.notes.takeIf { it.isNotBlank() }
                                    ).joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                when (w.status) {
                                    "active" -> StatusBadge("En curso", BadgeTone.LIVE)
                                    "done" -> StatusBadge("Completado", BadgeTone.OK)
                                    "cancelled" -> StatusBadge("Cancelado", BadgeTone.DANGER)
                                    else -> StatusBadge("Programado", BadgeTone.NEUTRAL)
                                }
                                if (walker == null && w.status != "cancelled") {
                                    StatusBadge("Sin paseador", BadgeTone.WARN)
                                }
                                if (w.rating > 0) StatusBadge("★".repeat(w.rating.toInt()), BadgeTone.SUN)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (w.status == "active" || w.status == "scheduled") {
                            OutlinedButton(
                                onClick = { onChatWalk(w) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("admin_walk_chat_${w.id}")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Chat, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Chat")
                            }
                        }
                        OutlinedButton(
                            onClick = { onEditWalk(w) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) { Text("Reasignar / Editar") }
                        when (w.status) {
                            "scheduled" -> {
                                Button(
                                    onClick = { onStartWalk(w) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) { Text("Iniciar") }
                            }
                            "active" -> {
                                Button(
                                    onClick = { onFinishWalk(w.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = sem.sun,
                                        contentColor = sem.sunInk
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) { Text("Finalizar") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminPhotosScreen(
    data: PaseaData,
    uiState: NavigationAndModalState,
    onWalkerFilterChanged: (String) -> Unit,
    onOpenPhoto: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    val items = remember(data.walks, uiState.photoWalkerFilter) {
        data.walks
            .filter { uiState.photoWalkerFilter.isBlank() || it.walkerId == uiState.photoWalkerFilter }
            .sortedByDescending { it.date }
            .flatMap { w ->
                val pet = data.pets.firstOrNull { it.id == w.petId }
                w.photos.map { p -> Triple(p.src, pet?.name ?: "Mascota", w.date) }
            }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BannerStrip(
            title = "Galería de fotos",
            subtitle = "${items.size} fotos",
            isAdminAccent = true
        )
        SimpleDropdownField(
            label = "Filtrar por paseador",
            selected = uiState.photoWalkerFilter,
            options = listOf("" to "Todos los paseadores") + data.employees.map { it.id to it.name },
            onSelected = onWalkerFilterChanged
        )
        if (items.isEmpty()) {
            PaseaCard {
                Text("Sin fotos con ese filtro.", style = MaterialTheme.typography.bodyMedium, color = sem.inkMuted)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { (src, petName, date) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, sem.line, RoundedCornerShape(12.dp))
                                    .clickable { onOpenPhoto(src) }
                            ) {
                                SmartPhotoContent(
                                    src = src,
                                    fallbackText = "📸",
                                    contentDescription = "Foto de paseo de $petName",
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                                            )
                                        )
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        "$petName · ${date.drop(5)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminStatsScreen(
    data: PaseaData,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    val st = remember(data.pets, data.employees, data.walks) { computeBusinessStats(data) }
    val doneAll = data.walks.count { it.status == "done" }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BannerStrip(
            title = "Estadísticas",
            subtitle = "Resumen general del negocio",
            isAdminAccent = true
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiTile(
                label = "Ingresos mes",
                value = PaseaFormat.cop(st.monthlyRevenue),
                sub = "planes activos",
                accentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            KpiTile(
                label = "Completados",
                value = "$doneAll",
                sub = "histórico",
                accentColor = sem.sun,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiTile(
                label = "Calificación",
                value = st.avgRatingText + if (st.avgRatingText != "—") "★" else "",
                sub = "${st.ratedCount} calificaciones",
                accentColor = sem.ok,
                modifier = Modifier.weight(1f)
            )
            KpiTile(
                label = "Clientes activos",
                value = "${st.activeClients}",
                sub = "de ${st.totalClients}",
                modifier = Modifier.weight(1f)
            )
        }

        MonthlyRevenueInteractiveChartCard(data = data)

        WalkerPerformanceInteractiveChartCard(data = data)

        PaseaCard {
            Text("Clientes por plan", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PaseaCatalog.PLANS.forEach { plan ->
                    val count = data.pets.count { it.plan == plan.id }
                    val ratio = if (st.totalClients > 0) count.toFloat() / st.totalClients else 0f
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(plan.name, style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(99.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = sem.surfaceElevated
                            )
                        }
                        Text(
                            "$count",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        PaseaCard {
            Text("Paseos últimos 7 días", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            InteractiveSevenDayBarChart(st.last7Days)
        }
    }
}

@Composable
fun AdminNoticesScreen(
    data: PaseaData,
    onMarkAllRead: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BannerStrip(
            title = "Avisos",
            subtitle = "${data.unreadCount} sin leer",
            isAdminAccent = true,
            actionLabel = if (data.unreadCount > 0) "Marcar leídas" else null,
            onAction = onMarkAllRead
        )
        if (data.notifications.isEmpty()) {
            PaseaCard {
                Text("Sin notificaciones.", style = MaterialTheme.typography.bodyMedium, color = sem.inkMuted)
            }
        } else {
            PaseaCard {
                data.notifications.forEachIndexed { idx, n ->
                    if (idx > 0) HorizontalDivider(color = sem.line)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!n.read) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(sem.sun)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                n.text,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (n.read) FontWeight.Normal else FontWeight.SemiBold
                            )
                            Text(
                                PaseaFormat.timeAgo(n.atMs),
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

@Composable
fun AdminConfigScreen(
    data: PaseaData,
    userEmail: String?,
    onSaveConfig: (brandName: String, whatsapp: String, pin: String) -> Unit,
    onSyncNow: () -> Unit,
    onExportJson: () -> Unit,
    onResetAll: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    val ws = data.workspace
    var brandName by remember(ws.brandName) { mutableStateOf(ws.brandName) }
    var whatsapp by remember(ws.whatsapp) { mutableStateOf(ws.whatsapp) }
    var adminPin by remember(ws.adminPin) { mutableStateOf(ws.adminPin) }
    var showResetConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BannerStrip(
            title = "Configuración",
            subtitle = "Personaliza tu negocio",
            isAdminAccent = true
        )

        PaseaCard {
            Text("Datos del negocio", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = brandName,
                onValueChange = { if (it.length <= 40) brandName = it },
                label = { Text("Nombre de la marca") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("cfg_brand_input")
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = whatsapp,
                onValueChange = { if (it.length <= 20) whatsapp = it },
                label = { Text("WhatsApp (con código de país, sin +)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("cfg_whatsapp_input")
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = adminPin,
                onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) adminPin = it },
                label = { Text("Contraseña del panel (mínimo 4 dígitos)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("cfg_pin_input")
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = { onSaveConfig(brandName, whatsapp, adminPin) },
                modifier = Modifier.fillMaxWidth().testTag("cfg_save_button")
            ) {
                Icon(Icons.Rounded.DoneAll, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Guardar configuración")
            }
        }

        PaseaCard {
            val (syncLabel, syncTone, syncIcon) = when (data.syncInfo.status) {
                CloudSyncStatus.SYNCED -> Triple("En línea · Tiempo real", BadgeTone.OK, Icons.Rounded.CloudDone)
                CloudSyncStatus.SYNCING -> Triple("Sincronizando cambios", BadgeTone.SUN, Icons.Rounded.CloudSync)
                CloudSyncStatus.OFFLINE_CACHE -> Triple("Caché local (sin red)", BadgeTone.NEUTRAL, Icons.Rounded.CloudOff)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(syncIcon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Conexión Firebase Firestore", style = MaterialTheme.typography.titleLarge)
                }
                StatusBadge(syncLabel, syncTone)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Cuenta conectada: ${userEmail ?: "Google"}",
                style = MaterialTheme.typography.bodySmall,
                color = sem.inkMuted
            )
            Text(
                "Sincronización activa: ${data.pets.size} mascotas y clientes · ${data.walks.size} paseos · ${data.employees.size} paseadores",
                style = MaterialTheme.typography.bodySmall,
                color = sem.inkMuted
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onSyncNow,
                modifier = Modifier.fillMaxWidth().testTag("cfg_sync_now_button")
            ) {
                Icon(Icons.Rounded.CloudSync, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Verificar sincronización en vivo")
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onExportJson,
                    modifier = Modifier.weight(1f).testTag("cfg_export_button")
                ) {
                    Icon(Icons.Rounded.FileDownload, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Exportar datos")
                }
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = sem.danger),
                    border = BorderStroke(1.dp, sem.danger.copy(alpha = 0.5f)),
                    modifier = Modifier.weight(1f).testTag("cfg_reset_button")
                ) {
                    Text("Borrar datos")
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().testTag("cfg_sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Cerrar sesión de Google")
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Borrar todos los datos") },
            text = { Text("¿Seguro que quieres reiniciar todos los datos de tu cuenta? Esta acción no se puede deshacer.") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetAll()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = sem.danger)
                ) { Text("Borrar") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancelar") }
            }
        )
    }
}
