package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Employee
import com.example.data.PaseaCatalog
import com.example.data.PaseaFormat
import com.example.ui.PaseaData
import com.example.ui.theme.LocalPaseaColors
import java.util.Calendar
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

private enum class RevenueChartMode(val label: String) {
    CASHFLOW("Flujo 6 meses"),
    MRR("MRR mensual"),
    BY_PLAN("Por plan")
}

private enum class WalkerChartMetric(val label: String) {
    COMBINED("Paseos y ★"),
    WALKS("Solo paseos"),
    RATING("Calificación")
}

private data class MonthlyRevenuePoint(
    val monthKey: String,
    val shortLabel: String,
    val fullLabel: String,
    val billedCop: Long,
    val mrrCop: Long,
    val activeClients: Int,
    val walksCount: Int
)

private data class PlanRevenueBucket(
    val planId: String,
    val name: String,
    val clientsCount: Int,
    val monthlyCop: Long,
    val billedCop: Long
)

private data class WalkerChartPoint(
    val employee: Employee,
    val firstName: String,
    val appWalksDone: Int,
    val totalWalks: Int,
    val effectiveRating: Double
)

private fun formatCompactCop(amount: Long): String {
    return when {
        amount >= 1_000_000L -> {
            val m = amount / 1_000_000.0
            String.format(Locale("es", "CO"), "$%.1fM", m)
        }
        amount >= 1_000L -> {
            val k = (amount / 1_000.0).roundToInt()
            "$${k}K"
        }
        else -> "$$amount"
    }
}

private fun buildMonthlyRevenueSeries(data: PaseaData): List<MonthlyRevenuePoint> {
    val today = PaseaFormat.todayYmd()
    val todayCal = PaseaFormat.parseYmd(today)
    val baseYear = todayCal.get(Calendar.YEAR)
    val baseMonth = todayCal.get(Calendar.MONTH)
    val activePets = data.pets.filter { !it.plan.isNullOrBlank() }

    return (0..5).map { offset ->
        val cal = Calendar.getInstance().apply {
            clear()
            set(baseYear, baseMonth, 1)
            add(Calendar.MONTH, offset)
        }
        val y = cal.get(Calendar.YEAR)
        val mIdx = cal.get(Calendar.MONTH)
        val mk = "$y-${PaseaFormat.pad2(mIdx + 1)}"
        val shortLabel = PaseaCatalog.MONTHS[mIdx].take(3).replaceFirstChar { it.uppercaseChar() }
        val fullLabel = "${PaseaCatalog.MONTHS[mIdx].replaceFirstChar { it.uppercaseChar() }} $y"

        val mrr = activePets.sumOf { PaseaCatalog.planMonthlyPriceFor(it.plan, it.cycle) }
        val billed = activePets.sumOf { pet ->
            val plan = PaseaCatalog.getPlan(pet.plan) ?: return@sumOf 0L
            if (pet.cycle == 3L) {
                if (offset % 3 == 0) PaseaCatalog.planBilledTotal(plan, 3L) else 0L
            } else {
                PaseaCatalog.planMonthlyPrice(plan, 1L)
            }
        }
        val walksInMonth = data.walks.count {
            PaseaFormat.monthKey(it.date) == mk && it.status != "cancelled"
        }

        MonthlyRevenuePoint(
            monthKey = mk,
            shortLabel = shortLabel,
            fullLabel = fullLabel,
            billedCop = billed,
            mrrCop = mrr,
            activeClients = activePets.size,
            walksCount = walksInMonth
        )
    }
}

private fun buildPlanBuckets(data: PaseaData): List<PlanRevenueBucket> {
    return PaseaCatalog.PLANS.map { plan ->
        val matching = data.pets.filter { it.plan == plan.id }
        PlanRevenueBucket(
            planId = plan.id,
            name = plan.name,
            clientsCount = matching.size,
            monthlyCop = matching.sumOf { PaseaCatalog.planMonthlyPrice(plan, it.cycle) },
            billedCop = matching.sumOf { PaseaCatalog.planRevenueOf(it) }
        )
    }
}

private fun buildWalkerChartPoints(data: PaseaData): List<WalkerChartPoint> {
    return data.employees.map { emp ->
        val appWalksDone = data.walks.count { it.walkerId == emp.id && it.status == "done" }
        val ratedWalks = data.walks.filter { it.walkerId == emp.id && it.rating > 0 }
        val effectiveRating = if (ratedWalks.isNotEmpty()) {
            ((emp.rating * 4.0) + ratedWalks.sumOf { it.rating }.toDouble()) / (4.0 + ratedWalks.size)
        } else {
            emp.rating
        }.coerceIn(0.0, 5.0)
        val total = emp.walksDone.toInt() + appWalksDone
        WalkerChartPoint(
            employee = emp,
            firstName = emp.name.substringBefore(" ").ifBlank { emp.name },
            appWalksDone = appWalksDone,
            totalWalks = total,
            effectiveRating = effectiveRating
        )
    }.sortedByDescending { it.totalWalks }
}

@Composable
fun MonthlyRevenueInteractiveChartCard(
    data: PaseaData,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = sem.seaGradientEnd
    val sun = sem.sun

    var mode by remember { mutableStateOf(RevenueChartMode.CASHFLOW) }
    val series = remember(data.pets, data.walks) { buildMonthlyRevenueSeries(data) }
    val planBuckets = remember(data.pets) { buildPlanBuckets(data) }

    var selectedIndex by remember(mode) { mutableIntStateOf(0) }
    val safeMonthIdx = selectedIndex.coerceIn(0, (series.size - 1).coerceAtLeast(0))
    val safePlanIdx = selectedIndex.coerceIn(0, (planBuckets.size - 1).coerceAtLeast(0))

    val mrrTotal = remember(data.pets) {
        data.pets.sumOf { PaseaCatalog.planMonthlyPriceFor(it.plan, it.cycle) }
    }
    val sixMonthTotal = remember(series) { series.sumOf { it.billedCop } }

    PaseaCard(modifier = modifier.testTag("admin_revenue_chart_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoGraph,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text("Ingresos mensuales", style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    "MRR ${PaseaFormat.cop(mrrTotal)}/mes · Proyección 6m ${PaseaFormat.cop(sixMonthTotal)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = sem.inkMuted
                )
            }
            StatusBadge("Interactivo", BadgeTone.OK)
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RevenueChartMode.entries.forEach { m ->
                ChartModeChip(
                    label = m.label,
                    selected = mode == m,
                    onClick = {
                        mode = m
                        selectedIndex = 0
                    },
                    testTag = "rev_mode_${m.name.lowercase()}"
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (mrrTotal <= 0L && data.pets.none { !it.plan.isNullOrBlank() }) {
            ChartEmptyState(
                message = "Activa al menos un plan de cliente para visualizar ingresos mensuales."
            )
            return@PaseaCard
        }

        if (mode == RevenueChartMode.BY_PLAN) {
            val selectedPlan = planBuckets.getOrNull(safePlanIdx)
            if (selectedPlan != null) {
                val sharePct = if (mrrTotal > 0L) {
                    ((selectedPlan.monthlyCop.toDouble() / mrrTotal) * 100.0).roundToInt()
                } else 0
                ChartTooltipBox(
                    title = "Plan ${selectedPlan.name}",
                    accentColor = if (selectedPlan.planId == "estandar") sun else primary,
                    metrics = listOf(
                        "MRR mensual" to PaseaFormat.cop(selectedPlan.monthlyCop),
                        "Cobro por ciclo" to PaseaFormat.cop(selectedPlan.billedCop),
                        "Clientes" to "${selectedPlan.clientsCount} ($sharePct%)"
                    )
                )
                Spacer(Modifier.height(10.dp))
            }

            InteractiveBarChartCanvas(
                labels = planBuckets.map { it.name },
                values = planBuckets.map { it.monthlyCop.toFloat() },
                selectedIndex = safePlanIdx,
                onSelectIndex = { selectedIndex = it },
                valueFormatter = { formatCompactCop(it.toLong()) },
                barColors = listOf(secondary, sun, primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(186.dp)
                    .testTag("rev_by_plan_canvas")
            )
        } else {
            val activePoint = series.getOrNull(safeMonthIdx)
            val isMrrMode = mode == RevenueChartMode.MRR
            if (activePoint != null) {
                ChartTooltipBox(
                    title = activePoint.fullLabel,
                    accentColor = if (isMrrMode) secondary else primary,
                    metrics = listOf(
                        "Facturado ciclo" to PaseaFormat.cop(activePoint.billedCop),
                        "MRR normalizado" to PaseaFormat.cop(activePoint.mrrCop),
                        "Clientes / Paseos" to "${activePoint.activeClients} / ${activePoint.walksCount}"
                    )
                )
                Spacer(Modifier.height(10.dp))
            }

            InteractiveAreaLineChartCanvas(
                labels = series.map { it.shortLabel },
                values = series.map { if (isMrrMode) it.mrrCop.toFloat() else it.billedCop.toFloat() },
                secondaryValues = series.map { if (isMrrMode) it.billedCop.toFloat() else it.mrrCop.toFloat() },
                selectedIndex = safeMonthIdx,
                onSelectIndex = { selectedIndex = it },
                yFormatter = { formatCompactCop(it.toLong()) },
                primaryColor = primary,
                areaColor = secondary,
                secondaryColor = sun,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp)
                    .testTag("rev_monthly_canvas")
            )

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ChartLegendDot(
                        color = primary,
                        label = if (isMrrMode) "MRR mensual" else "Facturado por ciclo"
                    )
                    ChartLegendDot(
                        color = sun,
                        label = if (isMrrMode) "Facturado ciclo" else "MRR base"
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = null,
                        tint = sem.inkMuted,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        "Toca o desliza",
                        style = MaterialTheme.typography.labelSmall,
                        color = sem.inkMuted
                    )
                }
            }
        }
    }
}

@Composable
fun WalkerPerformanceInteractiveChartCard(
    data: PaseaData,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = sem.seaGradientEnd
    val sun = sem.sun

    var metric by remember { mutableStateOf(WalkerChartMetric.COMBINED) }
    val walkers = remember(data.employees, data.walks) { buildWalkerChartPoints(data) }
    var selectedIdx by remember { mutableIntStateOf(0) }
    val safeIdx = selectedIdx.coerceIn(0, (walkers.size - 1).coerceAtLeast(0))

    PaseaCard(modifier = modifier.testTag("admin_walker_chart_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BarChart,
                        contentDescription = null,
                        tint = sun,
                        modifier = Modifier.size(20.dp)
                    )
                    Text("Rendimiento de paseadores", style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    "Paseos completados y calificación promedio por paseador.",
                    style = MaterialTheme.typography.bodySmall,
                    color = sem.inkMuted
                )
            }
            val activeWalkersCount = walkers.count { it.employee.status == "active" }
            StatusBadge("$activeWalkersCount activos", BadgeTone.SUN)
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WalkerChartMetric.entries.forEach { m ->
                ChartModeChip(
                    label = m.label,
                    selected = metric == m,
                    onClick = { metric = m },
                    testTag = "walker_metric_${m.name.lowercase()}"
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (walkers.isEmpty()) {
            ChartEmptyState(
                message = "Registra empleados paseadores para visualizar su rendimiento."
            )
            return@PaseaCard
        }

        val activeWalker = walkers[safeIdx]
        Surface(
            modifier = Modifier.fillMaxWidth(),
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
                SmartAvatar(
                    src = activeWalker.employee.photo,
                    fallbackName = activeWalker.employee.name,
                    size = 40.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            activeWalker.employee.name,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        StatusBadge(
                            if (activeWalker.employee.status == "active") "Activo" else "Inactivo",
                            if (activeWalker.employee.status == "active") BadgeTone.OK else BadgeTone.DANGER
                        )
                    }
                    Text(
                        "${activeWalker.employee.city.ifBlank { "Colombia" }} · ${activeWalker.employee.zones.size} zonas · ${activeWalker.appWalksDone} en app",
                        style = MaterialTheme.typography.bodySmall,
                        color = sem.inkMuted
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "${activeWalker.totalWalks} paseos",
                        style = MaterialTheme.typography.titleMedium,
                        color = primary,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = sun,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            String.format(Locale("es", "CO"), "%.1f", activeWalker.effectiveRating),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        when (metric) {
            WalkerChartMetric.COMBINED -> {
                InteractiveComposedWalkerChartCanvas(
                    labels = walkers.map { it.firstName },
                    walksValues = walkers.map { it.totalWalks.toFloat() },
                    ratingValues = walkers.map { it.effectiveRating.toFloat() },
                    selectedIndex = safeIdx,
                    onSelectIndex = { selectedIdx = it },
                    barColorTop = secondary,
                    barColorBottom = primary,
                    lineColor = sun,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(198.dp)
                        .testTag("walker_composed_canvas")
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ChartLegendDot(color = primary, label = "Paseos totales")
                        ChartLegendDot(color = sun, label = "Calificación (★)")
                    }
                    Text(
                        "Toca o desliza",
                        style = MaterialTheme.typography.labelSmall,
                        color = sem.inkMuted
                    )
                }
            }
            WalkerChartMetric.WALKS -> {
                InteractiveBarChartCanvas(
                    labels = walkers.map { it.firstName },
                    values = walkers.map { it.totalWalks.toFloat() },
                    selectedIndex = safeIdx,
                    onSelectIndex = { selectedIdx = it },
                    valueFormatter = { "${it.roundToInt()}" },
                    barColors = List(walkers.size) { primary },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(186.dp)
                        .testTag("walker_walks_canvas")
                )
            }
            WalkerChartMetric.RATING -> {
                InteractiveBarChartCanvas(
                    labels = walkers.map { it.firstName },
                    values = walkers.map { it.effectiveRating.toFloat() },
                    forcedMaxValue = 5f,
                    selectedIndex = safeIdx,
                    onSelectIndex = { selectedIdx = it },
                    valueFormatter = { String.format(Locale("es", "CO"), "%.1f★", it) },
                    barColors = List(walkers.size) { sun },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(186.dp)
                        .testTag("walker_rating_canvas")
                )
            }
        }
    }
}

@Composable
fun InteractiveSevenDayBarChart(
    days: List<Pair<String, Int>>,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    val primary = MaterialTheme.colorScheme.primary
    var selectedIdx by remember { mutableIntStateOf((days.size - 1).coerceAtLeast(0)) }
    val safeIdx = selectedIdx.coerceIn(0, (days.size - 1).coerceAtLeast(0))
    val activeDay = days.getOrNull(safeIdx)

    Column(modifier = modifier.fillMaxWidth()) {
        AnimatedVisibility(visible = activeDay != null) {
            if (activeDay != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = "${activeDay.first.replaceFirstChar { it.uppercaseChar() }}: ${activeDay.second} completados",
                        tone = if (activeDay.second > 0) BadgeTone.OK else BadgeTone.NEUTRAL
                    )
                    Text(
                        "Toca un día",
                        style = MaterialTheme.typography.labelSmall,
                        color = sem.inkMuted
                    )
                }
            }
        }

        InteractiveBarChartCanvas(
            labels = days.map { it.first },
            values = days.map { it.second.toFloat() },
            selectedIndex = safeIdx,
            onSelectIndex = { selectedIdx = it },
            valueFormatter = { "${it.roundToInt()}" },
            barColors = List(days.size) { primary },
            modifier = Modifier
                .fillMaxWidth()
                .height(156.dp)
                .testTag("seven_day_interactive_canvas")
        )
    }
}

@Composable
private fun InteractiveAreaLineChartCanvas(
    labels: List<String>,
    values: List<Float>,
    secondaryValues: List<Float>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    yFormatter: (Float) -> String,
    primaryColor: Color,
    areaColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    val textMeasurer = rememberTextMeasurer()
    val axisTextStyle = TextStyle(
        color = sem.inkMuted,
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium
    )
    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 550),
        label = "area_chart_reveal"
    )

    val maxRaw = max(
        1f,
        max(values.maxOrNull() ?: 1f, secondaryValues.maxOrNull() ?: 1f)
    ) * 1.15f

    Canvas(
        modifier = modifier
            .pointerInput(labels.size) {
                detectTapGestures { offset ->
                    val idx = mapXToIndex(offset.x, size.width.toFloat(), labels.size, leftPadPx = 110f, rightPadPx = 28f)
                    onSelectIndex(idx)
                }
            }
            .pointerInput(labels.size) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val idx = mapXToIndex(change.position.x, size.width.toFloat(), labels.size, leftPadPx = 110f, rightPadPx = 28f)
                    onSelectIndex(idx)
                }
            }
    ) {
        if (values.isEmpty()) return@Canvas
        val leftPad = 110f
        val rightPad = 28f
        val topPad = 20f
        val bottomPad = 48f
        val chartW = (size.width - leftPad - rightPad).coerceAtLeast(10f)
        val chartH = (size.height - topPad - bottomPad).coerceAtLeast(10f)
        val count = values.size
        val stepX = if (count > 1) chartW / (count - 1) else chartW

        // Gridlines + Y ticks
        val gridDash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
        for (step in 0..3) {
            val frac = step / 3f
            val y = topPad + chartH * (1f - frac)
            drawLine(
                color = sem.line,
                start = Offset(leftPad, y),
                end = Offset(leftPad + chartW, y),
                strokeWidth = 1.5f,
                pathEffect = if (step == 0) null else gridDash
            )
            val tickVal = maxRaw * frac
            val measured = textMeasurer.measure(yFormatter(tickVal), axisTextStyle)
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(
                    (leftPad - measured.size.width - 12f).coerceAtLeast(0f),
                    y - measured.size.height / 2f
                )
            )
        }

        val pts = values.mapIndexed { i, v ->
            val x = if (count == 1) leftPad + chartW / 2f else leftPad + i * stepX
            val ratio = (v / maxRaw).coerceIn(0f, 1f) * animProgress
            val y = topPad + chartH * (1f - ratio)
            Offset(x, y)
        }

        val secPts = secondaryValues.mapIndexed { i, v ->
            val x = if (count == 1) leftPad + chartW / 2f else leftPad + i * stepX
            val ratio = (v / maxRaw).coerceIn(0f, 1f) * animProgress
            val y = topPad + chartH * (1f - ratio)
            Offset(x, y)
        }

        // Smooth cubic path for primary area & line
        val linePath = Path().apply {
            pts.forEachIndexed { idx, p ->
                if (idx == 0) moveTo(p.x, p.y)
                else {
                    val prev = pts[idx - 1]
                    val midX = (prev.x + p.x) / 2f
                    cubicTo(midX, prev.y, midX, p.y, p.x, p.y)
                }
            }
        }

        val areaPath = Path().apply {
            addPath(linePath)
            lineTo(pts.last().x, topPad + chartH)
            lineTo(pts.first().x, topPad + chartH)
            close()
        }

        drawPath(
            path = areaPath,
            brush = Brush.verticalGradient(
                colors = listOf(areaColor.copy(alpha = 0.34f), areaColor.copy(alpha = 0.02f)),
                startY = topPad,
                endY = topPad + chartH
            )
        )

        // Secondary dashed comparison line
        if (secPts.size > 1) {
            val secPath = Path().apply {
                secPts.forEachIndexed { idx, p ->
                    if (idx == 0) moveTo(p.x, p.y)
                    else {
                        val prev = secPts[idx - 1]
                        val midX = (prev.x + p.x) / 2f
                        cubicTo(midX, prev.y, midX, p.y, p.x, p.y)
                    }
                }
            }
            drawPath(
                path = secPath,
                color = secondaryColor.copy(alpha = 0.85f),
                style = Stroke(
                    width = 4f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
            )
        }

        // Primary curve
        drawPath(
            path = linePath,
            color = primaryColor,
            style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Active crosshair cursor
        val activePt = pts[selectedIndex.coerceIn(0, pts.lastIndex)]
        drawLine(
            color = primaryColor.copy(alpha = 0.45f),
            start = Offset(activePt.x, topPad),
            end = Offset(activePt.x, topPad + chartH),
            strokeWidth = 3f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
        )

        // Dots & X labels
        pts.forEachIndexed { i, p ->
            val isSel = i == selectedIndex
            if (isSel) {
                drawCircle(
                    color = primaryColor.copy(alpha = 0.22f),
                    radius = 16f,
                    center = p
                )
            }
            drawCircle(
                color = if (isSel) primaryColor else Color.White,
                radius = if (isSel) 9f else 6f,
                center = p
            )
            drawCircle(
                color = primaryColor,
                radius = if (isSel) 9f else 6f,
                center = p,
                style = Stroke(width = 3.5f)
            )

            val labelStyle = axisTextStyle.copy(
                color = if (isSel) primaryColor else sem.inkMuted,
                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
            )
            val measured = textMeasurer.measure(labels.getOrElse(i) { "" }, labelStyle)
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(
                    (p.x - measured.size.width / 2f).coerceIn(0f, size.width - measured.size.width),
                    topPad + chartH + 10f
                )
            )
        }
    }
}

@Composable
private fun InteractiveComposedWalkerChartCanvas(
    labels: List<String>,
    walksValues: List<Float>,
    ratingValues: List<Float>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    barColorTop: Color,
    barColorBottom: Color,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    val textMeasurer = rememberTextMeasurer()
    val axisTextStyle = TextStyle(color = sem.inkMuted, fontSize = 10.sp, fontWeight = FontWeight.Medium)
    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 550),
        label = "walker_composed_reveal"
    )
    val maxWalks = max(1f, (walksValues.maxOrNull() ?: 1f) * 1.15f)

    Canvas(
        modifier = modifier
            .pointerInput(labels.size) {
                detectTapGestures { offset ->
                    val idx = mapBandXToIndex(offset.x, size.width.toFloat(), labels.size, leftPadPx = 68f, rightPadPx = 64f)
                    onSelectIndex(idx)
                }
            }
            .pointerInput(labels.size) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val idx = mapBandXToIndex(change.position.x, size.width.toFloat(), labels.size, leftPadPx = 68f, rightPadPx = 64f)
                    onSelectIndex(idx)
                }
            }
    ) {
        if (labels.isEmpty()) return@Canvas
        val leftPad = 68f
        val rightPad = 64f
        val topPad = 24f
        val bottomPad = 48f
        val chartW = (size.width - leftPad - rightPad).coerceAtLeast(10f)
        val chartH = (size.height - topPad - bottomPad).coerceAtLeast(10f)
        val count = labels.size
        val bandW = chartW / count
        val barW = (bandW * 0.52f).coerceIn(18f, 68f)

        val gridDash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
        for (step in 0..3) {
            val frac = step / 3f
            val y = topPad + chartH * (1f - frac)
            drawLine(
                color = sem.line,
                start = Offset(leftPad, y),
                end = Offset(leftPad + chartW, y),
                strokeWidth = 1.5f,
                pathEffect = if (step == 0) null else gridDash
            )
            // Left axis (Walks)
            val leftLabel = "${(maxWalks * frac).roundToInt()}"
            val mLeft = textMeasurer.measure(leftLabel, axisTextStyle)
            drawText(
                textLayoutResult = mLeft,
                topLeft = Offset((leftPad - mLeft.size.width - 10f).coerceAtLeast(0f), y - mLeft.size.height / 2f)
            )
            // Right axis (Rating 0..5★)
            val rightLabel = String.format(Locale("es", "CO"), "%.1f★", 5f * frac)
            val mRight = textMeasurer.measure(rightLabel, axisTextStyle.copy(color = lineColor))
            drawText(
                textLayoutResult = mRight,
                topLeft = Offset(leftPad + chartW + 8f, y - mRight.size.height / 2f)
            )
        }

        // Highlight active column background
        val activeCenterX = leftPad + bandW * selectedIndex + bandW / 2f
        drawRoundRect(
            color = barColorBottom.copy(alpha = 0.08f),
            topLeft = Offset(leftPad + bandW * selectedIndex + bandW * 0.08f, topPad),
            size = Size(bandW * 0.84f, chartH),
            cornerRadius = CornerRadius(14f, 14f)
        )

        val linePoints = mutableListOf<Offset>()
        labels.forEachIndexed { i, label ->
            val cx = leftPad + bandW * i + bandW / 2f
            val isSel = i == selectedIndex
            val wVal = walksValues.getOrElse(i) { 0f }
            val barH = ((wVal / maxWalks).coerceIn(0.03f, 1f) * chartH) * animProgress
            val barTop = topPad + chartH - barH

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = if (isSel) {
                        listOf(barColorTop, barColorBottom)
                    } else {
                        listOf(barColorTop.copy(alpha = 0.58f), barColorBottom.copy(alpha = 0.58f))
                    },
                    startY = barTop,
                    endY = topPad + chartH
                ),
                topLeft = Offset(cx - barW / 2f, barTop),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(12f, 12f)
            )

            val rVal = ratingValues.getOrElse(i) { 0f }
            val rY = topPad + chartH * (1f - (rVal / 5f).coerceIn(0f, 1f) * animProgress)
            linePoints.add(Offset(cx, rY))

            val labelStyle = axisTextStyle.copy(
                color = if (isSel) barColorBottom else sem.inkMuted,
                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
            )
            val measured = textMeasurer.measure(label, labelStyle)
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(
                    (cx - measured.size.width / 2f).coerceIn(0f, size.width - measured.size.width),
                    topPad + chartH + 10f
                )
            )
        }

        // Overlay Rating Line
        if (linePoints.size > 1) {
            val ratingPath = Path().apply {
                linePoints.forEachIndexed { idx, p ->
                    if (idx == 0) moveTo(p.x, p.y)
                    else {
                        val prev = linePoints[idx - 1]
                        val midX = (prev.x + p.x) / 2f
                        cubicTo(midX, prev.y, midX, p.y, p.x, p.y)
                    }
                }
            }
            drawPath(
                path = ratingPath,
                color = lineColor,
                style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        linePoints.forEachIndexed { i, p ->
            val isSel = i == selectedIndex
            if (isSel) {
                drawCircle(color = lineColor.copy(alpha = 0.25f), radius = 15f, center = p)
            }
            drawCircle(color = if (isSel) lineColor else Color.White, radius = if (isSel) 8f else 6f, center = p)
            drawCircle(color = lineColor, radius = if (isSel) 8f else 6f, center = p, style = Stroke(width = 3f))
        }
        // Keep activeCenterX referenced cleanly
        if (activeCenterX < 0f) return@Canvas
    }
}

@Composable
private fun InteractiveBarChartCanvas(
    labels: List<String>,
    values: List<Float>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    valueFormatter: (Float) -> String,
    barColors: List<Color>,
    forcedMaxValue: Float? = null,
    modifier: Modifier = Modifier
) {
    val sem = LocalPaseaColors.current
    val textMeasurer = rememberTextMeasurer()
    val axisTextStyle = TextStyle(color = sem.inkMuted, fontSize = 10.sp, fontWeight = FontWeight.Medium)
    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 500),
        label = "bar_chart_reveal"
    )
    val maxVal = forcedMaxValue ?: max(1f, (values.maxOrNull() ?: 1f) * 1.18f)

    Canvas(
        modifier = modifier
            .pointerInput(labels.size) {
                detectTapGestures { offset ->
                    val idx = mapBandXToIndex(offset.x, size.width.toFloat(), labels.size, leftPadPx = 76f, rightPadPx = 20f)
                    onSelectIndex(idx)
                }
            }
            .pointerInput(labels.size) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val idx = mapBandXToIndex(change.position.x, size.width.toFloat(), labels.size, leftPadPx = 76f, rightPadPx = 20f)
                    onSelectIndex(idx)
                }
            }
    ) {
        if (labels.isEmpty()) return@Canvas
        val leftPad = 76f
        val rightPad = 20f
        val topPad = 28f
        val bottomPad = 48f
        val chartW = (size.width - leftPad - rightPad).coerceAtLeast(10f)
        val chartH = (size.height - topPad - bottomPad).coerceAtLeast(10f)
        val count = labels.size
        val bandW = chartW / count
        val barW = (bandW * 0.54f).coerceIn(22f, 76f)

        val gridDash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
        for (step in 0..3) {
            val frac = step / 3f
            val y = topPad + chartH * (1f - frac)
            drawLine(
                color = sem.line,
                start = Offset(leftPad, y),
                end = Offset(leftPad + chartW, y),
                strokeWidth = 1.5f,
                pathEffect = if (step == 0) null else gridDash
            )
            val tickText = valueFormatter(maxVal * frac)
            val mTick = textMeasurer.measure(tickText, axisTextStyle)
            drawText(
                textLayoutResult = mTick,
                topLeft = Offset((leftPad - mTick.size.width - 10f).coerceAtLeast(0f), y - mTick.size.height / 2f)
            )
        }

        labels.forEachIndexed { i, label ->
            val cx = leftPad + bandW * i + bandW / 2f
            val isSel = i == selectedIndex
            val v = values.getOrElse(i) { 0f }
            val barColor = barColors.getOrElse(i) { barColors.firstOrNull() ?: sem.ok }
            val barH = ((v / maxVal).coerceIn(0.03f, 1f) * chartH) * animProgress
            val barTop = topPad + chartH - barH

            if (isSel) {
                drawRoundRect(
                    color = barColor.copy(alpha = 0.09f),
                    topLeft = Offset(leftPad + bandW * i + bandW * 0.08f, topPad),
                    size = Size(bandW * 0.84f, chartH),
                    cornerRadius = CornerRadius(14f, 14f)
                )
            }

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = if (isSel) {
                        listOf(barColor.copy(alpha = 0.82f), barColor)
                    } else {
                        listOf(barColor.copy(alpha = 0.5f), barColor.copy(alpha = 0.65f))
                    },
                    startY = barTop,
                    endY = topPad + chartH
                ),
                topLeft = Offset(cx - barW / 2f, barTop),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(12f, 12f)
            )

            if (isSel || v > 0f) {
                val valStyle = axisTextStyle.copy(
                    color = if (isSel) barColor else sem.inkMuted,
                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                )
                val mVal = textMeasurer.measure(valueFormatter(v), valStyle)
                drawText(
                    textLayoutResult = mVal,
                    topLeft = Offset(
                        (cx - mVal.size.width / 2f).coerceIn(0f, size.width - mVal.size.width),
                        (barTop - mVal.size.height - 4f).coerceAtLeast(0f)
                    )
                )
            }

            val labelStyle = axisTextStyle.copy(
                color = if (isSel) barColor else sem.inkMuted,
                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
            )
            val mLabel = textMeasurer.measure(label, labelStyle)
            drawText(
                textLayoutResult = mLabel,
                topLeft = Offset(
                    (cx - mLabel.size.width / 2f).coerceIn(0f, size.width - mLabel.size.width),
                    topPad + chartH + 10f
                )
            )
        }
    }
}

private fun mapXToIndex(
    touchX: Float,
    totalWidth: Float,
    count: Int,
    leftPadPx: Float,
    rightPadPx: Float
): Int {
    if (count <= 1) return 0
    val chartW = (totalWidth - leftPadPx - rightPadPx).coerceAtLeast(1f)
    val rel = ((touchX - leftPadPx) / chartW).coerceIn(0f, 1f)
    return (rel * (count - 1)).roundToInt().coerceIn(0, count - 1)
}

private fun mapBandXToIndex(
    touchX: Float,
    totalWidth: Float,
    count: Int,
    leftPadPx: Float,
    rightPadPx: Float
): Int {
    if (count <= 1) return 0
    val chartW = (totalWidth - leftPadPx - rightPadPx).coerceAtLeast(1f)
    val rel = ((touchX - leftPadPx) / chartW).coerceIn(0f, 0.9999f)
    return (rel * count).toInt().coerceIn(0, count - 1)
}

@Composable
private fun ChartModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val sem = LocalPaseaColors.current
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(99.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(99.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else sem.surfaceElevated,
        border = if (selected) null else BorderStroke(1.dp, sem.line)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun ChartTooltipBox(
    title: String,
    accentColor: Color,
    metrics: List<Pair<String, String>>
) {
    val sem = LocalPaseaColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = sem.surfaceElevated,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                metrics.forEach { (k, v) ->
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            k,
                            style = MaterialTheme.typography.labelSmall,
                            color = sem.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            v,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartLegendDot(color: Color, label: String) {
    val sem = LocalPaseaColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = sem.inkMuted)
    }
}

@Composable
private fun ChartEmptyState(message: String) {
    val sem = LocalPaseaColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = sem.surfaceElevated,
        border = BorderStroke(1.dp, sem.line)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.BarChart,
                contentDescription = null,
                tint = sem.inkMuted,
                modifier = Modifier.size(28.dp)
            )
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                color = sem.inkMuted
            )
        }
    }
}
