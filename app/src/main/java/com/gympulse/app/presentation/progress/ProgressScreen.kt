package com.gympulse.app.presentation.progress

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Share
import android.widget.Toast
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.gympulse.app.presentation.common.shareWorkoutsCsv
import kotlinx.coroutines.launch
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.sp
import com.gympulse.app.core.designsystem.components.BigActionButton
import com.gympulse.app.core.designsystem.components.Eyebrow
import com.gympulse.app.core.designsystem.components.GradientCard
import com.gympulse.app.core.designsystem.components.HeatBar
import com.gympulse.app.core.designsystem.components.IconBadge
import com.gympulse.app.core.designsystem.components.ScreenHeader
import com.gympulse.app.core.designsystem.components.SegmentedControl
import com.gympulse.app.core.designsystem.components.SlantTag
import com.gympulse.app.core.designsystem.theme.GymPulseTextStyles
import com.gympulse.app.core.designsystem.theme.Spacing
import com.gympulse.app.core.designsystem.theme.TabularNumbers
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gympulse.app.core.designsystem.charts.BarChart
import com.gympulse.app.core.designsystem.charts.Sparkline
import com.gympulse.app.core.designsystem.components.DemoBadge
import com.gympulse.app.core.designsystem.components.EmptyState
import com.gympulse.app.core.designsystem.components.EvoCard
import com.gympulse.app.core.designsystem.components.ExerciseImage
import com.gympulse.app.core.designsystem.components.GoalBadge
import com.gympulse.app.core.designsystem.components.LoadingState
import com.gympulse.app.core.designsystem.components.LocalWeightUnit
import com.gympulse.app.core.designsystem.components.Pill
import com.gympulse.app.core.designsystem.components.PillSelector
import com.gympulse.app.core.designsystem.components.SearchField
import com.gympulse.app.core.designsystem.components.SectionHeader
import com.gympulse.app.core.designsystem.components.StatTile
import com.gympulse.app.core.designsystem.components.TrendLabel
import com.gympulse.app.core.designsystem.theme.GymPulseTheme
import com.gympulse.app.core.util.Formatters
import com.gympulse.app.core.util.label
import com.gympulse.app.core.util.longLabel
import com.gympulse.app.domain.model.DashboardStats
import com.gympulse.app.domain.model.ExerciseType
import com.gympulse.app.domain.model.Granularity
import com.gympulse.app.domain.model.StatsPeriod
import com.gympulse.app.domain.model.WeightUnit
import com.gympulse.app.domain.model.WorkoutTotals
import com.gympulse.app.presentation.common.SetFormat
import com.gympulse.app.presentation.workout.formatRecordValue
import java.time.Instant
import java.time.ZoneId

internal fun bucketDateFormatter(granularity: Granularity, period: StatsPeriod): (Long) -> String = when {
    granularity == Granularity.DAY && period == StatsPeriod.WEEK -> Formatters::shortDay
    granularity == Granularity.MONTH -> Formatters::shortMonth
    else -> Formatters::dayMonth
}

private val PROGRESS_TABS = listOf("Vue d'ensemble", "Historique", "Exercices")

private fun ratio(current: Double, previous: Double): Double? = if (previous > 0) (current - previous) / previous else null

@Composable
fun ProgressScreen(
    onOpenWorkout: (Long) -> Unit,
    onOpenExercise: (Long) -> Unit,
    onCompare: (Long, Long) -> Unit,
    viewModel: ProgressViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Scaffold { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            ScreenHeader(title = "Progression", eyebrow = "Vos performances")
            SegmentedControl(
                options = PROGRESS_TABS,
                selectedIndex = tab,
                onSelect = { tab = it },
                modifier = Modifier.padding(horizontal = Spacing.gutter, vertical = Spacing.sm),
            )
            when {
                state.loading -> LoadingState()
                state.history.isEmpty() -> EmptyState(
                    icon = Icons.Rounded.Insights,
                    title = "Pas encore de données",
                    message = "Terminez votre première séance pour voir votre progression, vos records et votre historique.",
                )
                tab == 0 -> OverviewTab(state, viewModel::setPeriod, onOpenExercise)
                tab == 1 -> HistoryTab(state, onOpenWorkout, onCompare)
                else -> ExercisesTab(state, viewModel::setQuery, onOpenExercise)
            }
        }
    }
}

@Composable
private fun OverviewTab(state: ProgressState, onPeriod: (StatsPeriod) -> Unit, onOpenExercise: (Long) -> Unit) {
    val dashboard = state.dashboard ?: return
    val unit = LocalWeightUnit.current
    val formatter = bucketDateFormatter(dashboard.granularity, dashboard.period)
    LazyColumn(
        contentPadding = PaddingValues(start = Spacing.gutter, end = Spacing.gutter, top = Spacing.sm, bottom = Spacing.xxxl),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        item(key = "period") {
            PillSelector(StatsPeriod.entries, state.period, onPeriod, label = { it.label })
        }
        item(key = "hero") { PeriodHero(dashboard, unit) }
        item(key = "kpis") { KpiGrid(dashboard.periodTotals, dashboard.previousPeriodTotals, dashboard.frequencyPerWeek, dashboard.period, unit) }
        state.calendar?.let { calendar -> item(key = "calendar") { ActivityHeatmap(calendar) } }
        item(key = "volume") {
            ChartCard("Volume", "Charge × répétitions", Icons.Rounded.FitnessCenter, MaterialTheme.colorScheme.primary) {
                BarChart(
                    points = dashboard.volumeSeries,
                    valueFormatter = { Formatters.volume(it, unit) },
                    axisFormatter = { Formatters.volumeCompact(it, unit) },
                    dateFormatter = formatter,
                    contentDescription = "Volume total ${Formatters.volume(dashboard.periodTotals.volumeKg, unit)}",
                )
            }
        }
        item(key = "frequency") {
            ChartCard(
                "Fréquence",
                "${Formatters.number(dashboard.frequencyPerWeek)} séance(s) par semaine en moyenne",
                Icons.Rounded.CalendarToday,
                MaterialTheme.colorScheme.tertiary,
            ) {
                BarChart(
                    points = dashboard.frequencySeries,
                    valueFormatter = { "${it.toInt()} séance(s)" },
                    axisFormatter = { "${it.toInt()}" },
                    dateFormatter = bucketDateFormatter(dashboard.frequencyGranularity, dashboard.period),
                    contentDescription = "${dashboard.periodTotals.workouts} séances sur la période",
                    color = MaterialTheme.colorScheme.tertiary,
                    height = 170.dp,
                )
            }
        }
        item(key = "duration") {
            ChartCard(
                "Temps d'entraînement",
                Formatters.hours(dashboard.periodTotals.durationMs) + " au total",
                Icons.Rounded.Schedule,
                MaterialTheme.colorScheme.secondary,
            ) {
                BarChart(
                    points = dashboard.durationSeries,
                    valueFormatter = { Formatters.duration((it * 60_000).toLong()) },
                    dateFormatter = formatter,
                    contentDescription = "Durée totale ${Formatters.duration(dashboard.periodTotals.durationMs)}",
                    color = MaterialTheme.colorScheme.secondary,
                    height = 170.dp,
                )
            }
        }
        if (dashboard.muscleDistribution.isNotEmpty()) {
            item(key = "muscles") { MuscleDistribution(dashboard) }
        }
        if (dashboard.recentRecords.isNotEmpty()) {
            item(key = "records-header") { SectionHeader("Records récents", subtitle = "Meilleures performances battues") }
            items(dashboard.recentRecords, key = { "rec-${it.executionId}-${it.exerciseName}-${it.type}" }) { record ->
                val gold = GymPulseTheme.extendedColors.record
                EvoCard(onClick = record.exerciseId?.let { id -> { onOpenExercise(id) } }, contentPadding = PaddingValues(Spacing.lg)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.MilitaryTech, tint = gold, size = 44.dp)
                        Spacer(Modifier.width(Spacing.md))
                        Column(Modifier.weight(1f)) {
                            Eyebrow("${record.type.label} · ${Formatters.dayMonth(record.achievedAt)}", color = gold)
                            Text(record.exerciseName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Spacer(Modifier.width(Spacing.sm))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                formatRecordValue(record, unit),
                                style = MaterialTheme.typography.titleLarge.merge(TabularNumbers),
                                color = gold,
                                maxLines = 1,
                            )
                            record.previousValue?.let {
                                Text(
                                    "avant ${formatRecordValue(record.copy(value = it, repetitions = null), unit)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
        if (dashboard.topExercises.isNotEmpty()) {
            item(key = "top-header") {
                SectionHeader("Exercices principaux", subtitle = "Tendance sur la période (1RM estimé : indicatif)")
            }
            items(dashboard.topExercises, key = { "top-${it.exerciseId}-${it.exerciseName}" }) { trend ->
                EvoCard(onClick = trend.exerciseId?.let { id -> { onOpenExercise(id) } }, contentPadding = PaddingValues(Spacing.lg)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            Eyebrow("${trend.sessions} séances")
                            Text(trend.exerciseName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            trend.changeRatio?.let { TrendLabel(it) }
                        }
                        Spacer(Modifier.width(Spacing.md))
                        Sparkline(
                            trend.series,
                            Modifier.width(110.dp).height(48.dp),
                            color = if ((trend.changeRatio ?: 0.0) < -0.005) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiGrid(current: WorkoutTotals, previous: WorkoutTotals, frequency: Double, period: StatsPeriod, unit: WeightUnit) {
    val compare = period != StatsPeriod.ALL
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(
                "Séances", "${current.workouts}", Modifier.weight(1f), icon = Icons.Rounded.CalendarToday,
                trend = if (compare) ratio(current.workouts.toDouble(), previous.workouts.toDouble()) else null,
            )
            StatTile(
                "Durée totale", Formatters.duration(current.durationMs), Modifier.weight(1f), icon = Icons.Rounded.Schedule,
                accent = MaterialTheme.colorScheme.secondary,
                trend = if (compare) ratio(current.durationMs.toDouble(), previous.durationMs.toDouble()) else null,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(
                "Volume", Formatters.volume(current.volumeKg, unit), Modifier.weight(1f), icon = Icons.Rounded.FitnessCenter,
                accent = MaterialTheme.colorScheme.tertiary,
                trend = if (compare) ratio(current.volumeKg, previous.volumeKg) else null,
            )
            StatTile(
                "Séries", Formatters.integer(current.sets), Modifier.weight(1f), icon = Icons.Rounded.Layers,
                accent = GymPulseTheme.extendedColors.chart[3],
                trend = if (compare) ratio(current.sets.toDouble(), previous.sets.toDouble()) else null,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile("Répétitions", Formatters.integer(current.repetitions), Modifier.weight(1f), icon = Icons.Rounded.Repeat, accent = GymPulseTheme.extendedColors.chart[4])
            StatTile("Fréquence", "${Formatters.number(frequency)} /sem.", Modifier.weight(1f), icon = Icons.Rounded.Speed, accent = GymPulseTheme.extendedColors.chart[5])
        }
    }
}

@Composable
private fun ChartCard(title: String, subtitle: String, icon: ImageVector, accent: Color, content: @Composable () -> Unit) {
    EvoCard(contentPadding = PaddingValues(Spacing.lg)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon, tint = accent, size = 36.dp)
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(Spacing.sm))
        content()
    }
}

/** Hero of the overview: the period's headline figures, lit by the warm glow. */
@Composable
private fun PeriodHero(dashboard: DashboardStats, unit: WeightUnit) {
    val totals = dashboard.periodTotals
    val previous = dashboard.previousPeriodTotals
    val compare = dashboard.period != StatsPeriod.ALL
    GradientCard(Modifier.fillMaxWidth()) {
        Eyebrow(dashboard.period.longLabel, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(Spacing.sm))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                "${totals.workouts}",
                style = GymPulseTextStyles.Scoreboard.copy(fontSize = 64.sp, lineHeight = 64.sp),
                maxLines = 1,
            )
            Spacer(Modifier.width(Spacing.sm))
            Column(Modifier.padding(bottom = 8.dp)) {
                Text(if (totals.workouts > 1) "séances" else "séance", style = MaterialTheme.typography.titleLarge)
                if (compare) ratio(totals.workouts.toDouble(), previous.workouts.toDouble())?.let { TrendLabel(it, label = "vs période préc.") }
            }
        }
        Spacer(Modifier.height(Spacing.lg))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.lg)) {
            HeroFigure(Formatters.volume(totals.volumeKg, unit), "volume", Modifier.weight(1f))
            HeroFigure(Formatters.duration(totals.durationMs), "durée", Modifier.weight(1f))
            HeroFigure("${Formatters.number(dashboard.frequencyPerWeek)}/sem.", "fréquence", Modifier.weight(1f))
        }
    }
}

@Composable
private fun HeroFigure(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(value, style = MaterialTheme.typography.headlineSmall.merge(TabularNumbers), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Eyebrow(label)
    }
}

@Composable
private fun MuscleDistribution(dashboard: DashboardStats) {
    val max = dashboard.muscleDistribution.maxOf { it.second }.coerceAtLeast(1)
    val palette = GymPulseTheme.extendedColors.chart
    val heat = GymPulseTheme.extendedColors.heat
    EvoCard(contentPadding = PaddingValues(Spacing.lg)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Rounded.Layers, tint = palette[3 % palette.size], size = 36.dp)
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Text("Répartition musculaire", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                Text("Séries par muscle principal", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(Spacing.lg))
        MuscleMap(dashboard.muscleDistribution)
        Spacer(Modifier.height(Spacing.sm))
        dashboard.muscleDistribution.take(5).forEachIndexed { index, (muscle, sets) ->
            Spacer(Modifier.height(Spacing.md))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.semantics(mergeDescendants = true) {},
            ) {
                Text(
                    "${index + 1}".padStart(2, '0'),
                    style = MaterialTheme.typography.labelLarge.merge(TabularNumbers),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(28.dp),
                )
                Text(muscle.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text("$sets séries", style = MaterialTheme.typography.labelMedium.merge(TabularNumbers), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(6.dp))
            val color = palette[index % palette.size]
            HeatBar(
                progress = sets.toFloat() / max,
                modifier = Modifier.padding(start = 28.dp),
                height = 8.dp,
                colors = if (index == 0) heat else listOf(color.copy(alpha = 0.7f), color),
            )
        }
    }
}

private val EXPORT_PERIODS = listOf("Tout l'historique" to null, "30 derniers jours" to 30L, "3 derniers mois" to 90L, "12 derniers mois" to 365L)
private const val DAY_MS = 86_400_000L

@Composable
private fun HistoryTab(state: ProgressState, onOpenWorkout: (Long) -> Unit, onCompare: (Long, Long) -> Unit) {
    val unit = LocalWeightUnit.current
    var compareMode by rememberSaveable { mutableStateOf(false) }
    val selected = remember { mutableStateListOf<Long>() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var exportMenu by remember { mutableStateOf(false) }
    val grouped = remember(state.history) {
        state.history.groupBy {
            val date = Instant.ofEpochMilli(it.execution.startedAt).atZone(ZoneId.systemDefault()).toLocalDate()
            date.year * 100 + date.monthValue
        }
    }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(start = Spacing.gutter, end = Spacing.gutter, top = Spacing.sm, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            item(key = "compare-toggle") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${state.history.size}", style = GymPulseTextStyles.Metric)
                        Eyebrow("séances enregistrées")
                    }
                    Box {
                        AssistChip(
                            onClick = { exportMenu = true },
                            label = { Text("Exporter") },
                            leadingIcon = { Icon(Icons.Rounded.Share, null, Modifier.size(18.dp)) },
                            shape = CircleShape,
                            border = BorderStroke(1.dp, GymPulseTheme.extendedColors.hairline),
                        )
                        DropdownMenu(expanded = exportMenu, onDismissRequest = { exportMenu = false }) {
                            EXPORT_PERIODS.forEach { (label, days) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        exportMenu = false
                                        val since = days?.let { System.currentTimeMillis() - it * DAY_MS } ?: Long.MIN_VALUE
                                        val selection = state.history.map { it.execution }.filter { it.startedAt >= since }
                                        if (selection.isEmpty()) {
                                            Toast.makeText(context, "Aucune séance sur cette période", Toast.LENGTH_SHORT).show()
                                        } else {
                                            scope.launch { shareWorkoutsCsv(context, selection) }
                                        }
                                    },
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    FilterChip(
                        selected = compareMode,
                        onClick = {
                            compareMode = !compareMode
                            selected.clear()
                        },
                        label = { Text("Comparer") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.CompareArrows, null, Modifier.size(18.dp)) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.inverseSurface,
                            selectedLabelColor = MaterialTheme.colorScheme.inverseOnSurface,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.inverseOnSurface,
                        ),
                        border = if (compareMode) null else BorderStroke(1.dp, GymPulseTheme.extendedColors.hairline),
                    )
                }
            }
            grouped.forEach { (_, items) ->
                historyMonth(items, compareMode, selected, unit, onOpenWorkout)
            }
        }
        AnimatedVisibility(
            visible = compareMode,
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                border = BorderStroke(1.dp, GymPulseTheme.extendedColors.hairline),
            ) {
                Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = Spacing.gutter, vertical = Spacing.lg)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Eyebrow("Comparaison", color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                        Text("${selected.size}/2", style = MaterialTheme.typography.titleMedium.merge(TabularNumbers))
                    }
                    Text(
                        if (selected.size < 2) "Sélectionnez 2 séances (${selected.size}/2)" else "2 séances sélectionnées",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(Spacing.md))
                    HeatBar(selected.size / 2f, height = 4.dp)
                    Spacer(Modifier.height(Spacing.md))
                    BigActionButton(
                        text = "Comparer ces 2 séances",
                        onClick = {
                            val ordered = state.history.map { it.execution }.filter { it.id in selected }.sortedBy { it.startedAt }
                            onCompare(ordered[0].id, ordered[1].id)
                        },
                        enabled = selected.size == 2,
                        icon = Icons.AutoMirrored.Rounded.CompareArrows,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

private fun LazyListScope.historyMonth(
    items: List<HistoryItem>,
    compareMode: Boolean,
    selected: MutableList<Long>,
    unit: WeightUnit,
    onOpenWorkout: (Long) -> Unit,
) {
    val first = items.first().execution
    item(key = "month-${first.id}") {
        Row(
            Modifier.fillMaxWidth().padding(top = Spacing.md).semantics { heading() },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                Formatters.monthYear(first.startedAt).replaceFirstChar { it.titlecase() },
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
            Pill(
                "${items.size} séance" + if (items.size > 1) "s" else "",
                icon = Icons.Rounded.CalendarToday,
            )
        }
    }
    items(items, key = { it.execution.id }) { item ->
        val execution = item.execution
        val isSelected = execution.id in selected
        EvoCard(
            onClick = {
                if (compareMode) {
                    if (isSelected) selected.remove(execution.id) else if (selected.size < 2) selected.add(execution.id)
                } else {
                    onOpenWorkout(execution.id)
                }
            },
            color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceContainer,
            border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
            contentPadding = PaddingValues(Spacing.lg),
            modifier = if (compareMode) Modifier.semantics { stateDescription = if (isSelected) "Sélectionnée" else "Non sélectionnée" } else Modifier,
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Eyebrow("${Formatters.fullDate(execution.startedAt)} · ${Formatters.time(execution.startedAt)}")
                    Spacer(Modifier.height(2.dp))
                    Text(execution.sessionName, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (execution.isDemo) DemoBadge()
                if (compareMode) {
                    Checkbox(checked = isSelected, onCheckedChange = null, modifier = Modifier.padding(start = 8.dp))
                } else {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(Spacing.md))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                GoalBadge(execution.trainingGoal)
                Pill(Formatters.duration(execution.durationMs), icon = Icons.Rounded.Schedule)
                Pill(Formatters.volume(item.volumeKg, unit), icon = Icons.Rounded.FitnessCenter)
                Pill("${item.sets} séries")
            }
            Spacer(Modifier.height(8.dp))
            Text(
                item.exerciseNames.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            execution.locationName?.let {
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Place, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(4.dp))
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun ExercisesTab(state: ProgressState, onQuery: (String) -> Unit, onOpenExercise: (Long) -> Unit) {
    val unit = LocalWeightUnit.current
    Column(Modifier.fillMaxSize()) {
        SearchField(state.query, onQuery, "Rechercher un exercice", Modifier.padding(horizontal = Spacing.gutter, vertical = Spacing.sm))
        if (state.exercises.isEmpty()) {
            EmptyState(icon = Icons.Rounded.SearchOff, title = "Aucun exercice", message = "Aucun exercice réalisé ne correspond à cette recherche.")
            return
        }
        LazyColumn(
            contentPadding = PaddingValues(start = Spacing.gutter, end = Spacing.gutter, top = Spacing.xs, bottom = Spacing.xxxl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            items(state.exercises, key = { "${it.exerciseId}-${it.name}" }) { item ->
                val id = item.exerciseId
                EvoCard(onClick = id?.let { { onOpenExercise(it) } }, contentPadding = PaddingValues(Spacing.md)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ExerciseImage(item.imageUri, size = 64.dp, shape = RoundedCornerShape(18.dp), contentDescription = item.name)
                        Spacer(Modifier.width(Spacing.md))
                        Column(Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${item.sessions} séances · dernière ${Formatters.relativeDay(item.last.date).lowercase()}" + if (id == null) " · exercice supprimé" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                SetFormat.performedSummary(item.last.sets, item.type, unit),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val best = when {
                                item.type == ExerciseType.DURATION -> item.bestDurationSeconds?.let { "Meilleure durée ${Formatters.seconds(it)}" }
                                else -> item.bestOneRepMaxKg?.let { "1RM estimé ~${Formatters.weight(it, unit)}" }
                            }
                            if (best != null) {
                                Spacer(Modifier.height(Spacing.xs))
                                SlantTag(best, containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), contentColor = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Spacer(Modifier.width(Spacing.sm))
                        Sparkline(item.series, Modifier.width(72.dp).height(40.dp), color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
