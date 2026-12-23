package com.gympulse.app.presentation.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gympulse.app.core.designsystem.charts.LineChart
import com.gympulse.app.core.designsystem.components.EmptyState
import com.gympulse.app.core.designsystem.components.EvoCard
import com.gympulse.app.core.designsystem.components.EvoTopBar
import com.gympulse.app.core.designsystem.components.ExerciseImage
import com.gympulse.app.core.designsystem.components.LoadingState
import com.gympulse.app.core.designsystem.components.LocalWeightUnit
import com.gympulse.app.core.designsystem.components.Pill
import com.gympulse.app.core.designsystem.components.PillSelector
import com.gympulse.app.core.designsystem.components.SectionHeader
import com.gympulse.app.core.designsystem.components.StatTile
import com.gympulse.app.core.designsystem.theme.GymPulseTheme
import com.gympulse.app.core.util.Formatters
import com.gympulse.app.core.util.label
import com.gympulse.app.domain.model.TrainingGoal
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import com.gympulse.app.core.designsystem.components.Eyebrow
import com.gympulse.app.core.designsystem.components.GradientCard
import com.gympulse.app.core.designsystem.components.HeatBar
import com.gympulse.app.core.designsystem.components.IconBadge
import com.gympulse.app.core.designsystem.components.SlantTag
import com.gympulse.app.core.designsystem.components.TrendLabel
import com.gympulse.app.core.designsystem.theme.GymPulseTextStyles
import com.gympulse.app.core.designsystem.theme.Spacing
import com.gympulse.app.core.designsystem.theme.TabularNumbers
import com.gympulse.app.domain.model.ExerciseType
import com.gympulse.app.domain.model.LoadMode
import com.gympulse.app.domain.model.PeriodComparison
import com.gympulse.app.domain.model.StatsPeriod
import com.gympulse.app.domain.model.WeightUnit
import com.gympulse.app.domain.stats.ExerciseMetric
import com.gympulse.app.presentation.common.SetFormat

private val repsTargets = listOf(1, 3, 5, 8, 10, 12)

private fun metricValue(metric: ExerciseMetric, value: Double, unit: WeightUnit): String = when (metric) {
    ExerciseMetric.ESTIMATED_ONE_REP_MAX -> "~" + Formatters.weight(value, unit)
    ExerciseMetric.MAX_WEIGHT, ExerciseMetric.WEIGHT_AT_REPS -> Formatters.weight(value, unit)
    ExerciseMetric.VOLUME -> Formatters.volume(value, unit)
    ExerciseMetric.REPETITIONS -> "${value.toInt()} reps"
    ExerciseMetric.BEST_DURATION, ExerciseMetric.TOTAL_DURATION -> Formatters.seconds(value.toInt())
}

@Composable
fun ExerciseDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    viewModel: ExerciseDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val unit = LocalWeightUnit.current
    val exercise = state.exercise
    Scaffold(
        topBar = {
            EvoTopBar(
                title = state.name.ifBlank { "Exercice" },
                onBack = onBack,
                actions = {
                    if (exercise != null) {
                        IconButton(onClick = { onEdit(exercise.id) }) { Icon(Icons.Rounded.Edit, contentDescription = "Modifier l'exercice") }
                    }
                },
            )
        },
    ) { padding ->
        when {
            state.loading -> LoadingState(Modifier.padding(padding))
            exercise == null && state.performances.isEmpty() -> EmptyState(
                icon = Icons.Rounded.SearchOff,
                title = "Exercice introuvable",
                message = "Il a peut-être été supprimé.",
                actionLabel = "Retour",
                onAction = onBack,
                modifier = Modifier.padding(padding),
            )
            else -> LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(start = Spacing.gutter, end = Spacing.gutter, top = Spacing.xs, bottom = Spacing.xxxl),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            ) {
                item(key = "header") { Header(state, unit) }
                if (state.goals.size > 1) {
                    item(key = "goals") { GoalFilter(state, viewModel::setGoal) }
                }
                if (state.performances.isEmpty()) {
                    item(key = "empty") {
                        EmptyState(
                            icon = Icons.Rounded.FitnessCenter,
                            title = "Aucune séance enregistrée",
                            message = "Les graphiques et records apparaîtront après votre première séance avec cet exercice.",
                        )
                    }
                } else {
                    item(key = "kpis") { KeyFigures(state, unit) }
                    item(key = "chart") { ChartSection(state, viewModel, unit) }
                    state.comparison?.let { comparison -> item(key = "comparison") { ComparisonCard(state, comparison, unit) } }
                    item(key = "records") { RecordsCard(state, unit) }
                    val repMaxes = state.progress?.repMaxes.orEmpty()
                    if (state.type == ExerciseType.REPETITIONS && repMaxes.isNotEmpty()) {
                        item(key = "repmax") { RepMaxTable(state, unit) }
                    }
                    item(key = "history-header") { SectionHeader("Historique", subtitle = "${state.performances.size} séances") }
                    items(state.performances.asReversed().take(40), key = { it.executionId }) { performance ->
                        EvoCard(contentPadding = PaddingValues(Spacing.lg)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Eyebrow(Formatters.fullDate(performance.date))
                                    Spacer(Modifier.height(2.dp))
                                    Text(performance.sessionName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        SetFormat.performedSummary(performance.sets, performance.type, unit),
                                        style = MaterialTheme.typography.bodyMedium.merge(TabularNumbers),
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                Spacer(Modifier.width(Spacing.sm))
                                Column(horizontalAlignment = Alignment.End) {
                                    performance.estimatedOneRepMaxKg?.let {
                                        Text("~${Formatters.weight(it, unit)}", style = MaterialTheme.typography.titleMedium.merge(TabularNumbers), color = MaterialTheme.colorScheme.primary)
                                        Text("1RM est.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    performance.bestDurationSeconds?.let {
                                        Text(Formatters.seconds(it), style = MaterialTheme.typography.titleMedium.merge(TabularNumbers), color = MaterialTheme.colorScheme.primary)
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

/** Loads are only comparable within one training goal (e.g. 5 reps heavy vs 12 reps hypertrophy). */
@Composable
private fun GoalFilter(state: ExerciseDetailState, onSelect: (TrainingGoal?) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Eyebrow("Objectif d'entraînement")
        PillSelector(listOf<TrainingGoal?>(null) + state.goals, state.selection.goal, onSelect, label = { it?.label ?: "Tous" })
    }
}

@Composable
private fun Header(state: ExerciseDetailState, unit: WeightUnit) {
    val exercise = state.exercise
    val progress = state.progress
    val (keyValue, keyLabel) = when {
        state.type == ExerciseType.DURATION -> progress?.maxDurationSeconds?.let { Formatters.seconds(it) } to "Meilleure durée"
        progress?.bestOneRepMaxKg != null -> "~" + Formatters.weight(progress.bestOneRepMaxKg, unit) to "1RM estimé"
        else -> progress?.maxWeightKg?.let { Formatters.weight(it, unit) } to "Charge max"
    }
    GradientCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(Spacing.md)) {
        ExerciseImage(
            imageUri = exercise?.imageUri,
            size = null,
            shape = RoundedCornerShape(22.dp),
            contentDescription = state.name,
            modifier = Modifier.fillMaxWidth().height(190.dp),
        )
        Column(Modifier.padding(start = Spacing.sm, end = Spacing.sm, top = Spacing.lg, bottom = Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Column {
                Eyebrow(
                    listOfNotNull(exercise?.type?.label, exercise?.muscleGroups?.firstOrNull()?.label).joinToString(" · ").ifBlank { "Exercice" },
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(Spacing.xs))
                Text(state.name, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
            }
            if (keyValue != null) {
                Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.semantics(mergeDescendants = true) {}) {
                    Text(
                        keyValue,
                        style = GymPulseTextStyles.Scoreboard.copy(fontSize = 56.sp, lineHeight = 56.sp),
                        maxLines = 1,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Spacer(Modifier.width(Spacing.sm))
                    Column(Modifier.padding(bottom = 6.dp)) {
                        Eyebrow(keyLabel)
                        if (keyLabel == "1RM estimé") Text("indicatif", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (exercise != null) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Pill(exercise.type.label, icon = if (exercise.isTimed) Icons.Rounded.Timer else Icons.Rounded.FitnessCenter)
                    exercise.muscleGroups.forEachIndexed { index, muscle ->
                        Pill(
                            muscle.label,
                            containerColor = if (index == 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerHighest,
                            contentColor = if (index == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    exercise.equipment.forEach { Pill(it.label) }
                }
                if (exercise.loadMode == LoadMode.PER_IMPLEMENT) {
                    InfoLine("Charge saisie par haltère : le volume compte les deux haltères.")
                }
                if (exercise.notes.isNotBlank()) {
                    Text(exercise.notes, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                InfoLine("Cet exercice a été supprimé de la bibliothèque ; son historique est conservé.")
            }
        }
    }
}

@Composable
private fun InfoLine(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.Info, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
    }
}

@Composable
private fun KeyFigures(state: ExerciseDetailState, unit: WeightUnit) {
    val progress = state.progress ?: return
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            StatTile("Séances", "${progress.performances.size}", Modifier.weight(1f), icon = Icons.Rounded.CalendarToday)
            StatTile("Séries", "${progress.totalSets}", Modifier.weight(1f), icon = Icons.Rounded.Layers, accent = MaterialTheme.colorScheme.secondary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            if (state.type == ExerciseType.DURATION) {
                StatTile("Meilleure durée", progress.maxDurationSeconds?.let { Formatters.seconds(it) } ?: "—", Modifier.weight(1f), icon = Icons.Rounded.Timer, accent = GymPulseTheme.extendedColors.record)
                StatTile("Durée totale", Formatters.seconds(progress.performances.sumOf { it.totalDurationSeconds }), Modifier.weight(1f), icon = Icons.Rounded.Timer, accent = MaterialTheme.colorScheme.tertiary)
            } else {
                StatTile("Charge max", progress.maxWeightKg?.let { Formatters.weight(it, unit) } ?: "—", Modifier.weight(1f), icon = Icons.Rounded.MilitaryTech, accent = GymPulseTheme.extendedColors.record)
                StatTile("1RM estimé", progress.bestOneRepMaxKg?.let { "~" + Formatters.weight(it, unit) } ?: "—", Modifier.weight(1f), icon = Icons.Rounded.FitnessCenter, accent = MaterialTheme.colorScheme.tertiary)
            }
        }
    }
}

@Composable
private fun ChartSection(state: ExerciseDetailState, viewModel: ExerciseDetailViewModel, unit: WeightUnit) {
    EvoCard(contentPadding = PaddingValues(Spacing.lg)) {
        CardTitle("Évolution", "Période et indicateur", Icons.AutoMirrored.Rounded.ShowChart, MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(Spacing.md))
        PillSelector(StatsPeriod.entries, state.selection.period, viewModel::setPeriod, label = { it.label })
        Spacer(Modifier.height(8.dp))
        if (state.metrics.size > 1) {
            PillSelector(state.metrics, state.metric, viewModel::setMetric, label = { it.label })
            Spacer(Modifier.height(8.dp))
        }
        if (state.metric == ExerciseMetric.WEIGHT_AT_REPS) {
            PillSelector(repsTargets, state.selection.minRepetitions, viewModel::setMinRepetitions, label = { "≥ $it reps" })
            Spacer(Modifier.height(6.dp))
            InfoLine("Compare uniquement les séries d'au moins ${state.selection.minRepetitions} répétitions, pour une progression à effort équivalent.")
        }
        if (state.metric == ExerciseMetric.ESTIMATED_ONE_REP_MAX) {
            InfoLine("1RM estimé (formule d'Epley, séries de 1 à 12 reps) : valeur indicative.")
        }
        Spacer(Modifier.height(12.dp))
        LineChart(
            points = state.series,
            valueFormatter = { metricValue(state.metric, it, unit) },
            axisFormatter = {
                if (state.metric == ExerciseMetric.VOLUME) Formatters.volumeCompact(it, unit) else metricValue(state.metric, it, unit).removePrefix("~")
            },
            dateFormatter = Formatters::dayMonth,
            contentDescription = "Évolution ${state.metric.label} de ${state.name}",
            color = when (state.metric) {
                ExerciseMetric.VOLUME -> MaterialTheme.colorScheme.tertiary
                ExerciseMetric.REPETITIONS, ExerciseMetric.TOTAL_DURATION -> MaterialTheme.colorScheme.secondary
                else -> MaterialTheme.colorScheme.primary
            },
            emptyMessage = "Aucune donnée sur cette période",
        )
        if (state.series.size >= 2) {
            val first = state.series.first().value
            val last = state.series.last().value
            if (first > 0) {
                Spacer(Modifier.height(Spacing.sm))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${metricValue(state.metric, first, unit)} → ${metricValue(state.metric, last, unit)}",
                        style = MaterialTheme.typography.bodyMedium.merge(TabularNumbers),
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    TrendLabel((last - first) / first)
                }
            }
        }
    }
}

@Composable
private fun ComparisonCard(state: ExerciseDetailState, comparison: PeriodComparison, unit: WeightUnit) {
    EvoCard(contentPadding = PaddingValues(Spacing.lg)) {
        CardTitle(
            "Comparaison de périodes",
            "Période sélectionnée vs période précédente de même durée",
            Icons.AutoMirrored.Rounded.CompareArrows,
            MaterialTheme.colorScheme.tertiary,
        )
        Spacer(Modifier.height(Spacing.md))
        Row(Modifier.fillMaxWidth().padding(bottom = Spacing.xs)) {
            Spacer(Modifier.weight(1.2f))
            Eyebrow("Avant", modifier = Modifier.weight(1f))
            Eyebrow("Après", modifier = Modifier.weight(1f))
            Spacer(Modifier.width(64.dp))
        }
        CompareLine("Séances", comparison.previousSessions.toDouble(), comparison.currentSessions.toDouble()) { it.toInt().toString() }
        if (state.type == ExerciseType.DURATION) {
            CompareLine("Meilleure durée", comparison.previousBestDuration?.toDouble(), comparison.currentBestDuration?.toDouble()) { Formatters.seconds(it.toInt()) }
        } else {
            CompareLine("1RM estimé", comparison.previousBestOneRepMax, comparison.currentBestOneRepMax) { "~" + Formatters.weight(it, unit) }
            CompareLine("Charge max", comparison.previousMaxWeight, comparison.currentMaxWeight) { Formatters.weight(it, unit) }
            CompareLine("Volume", comparison.previousVolume, comparison.currentVolume) { Formatters.volume(it, unit) }
        }
    }
}

@Composable
private fun CompareLine(label: String, before: Double?, after: Double?, format: (Double) -> String) {
    val success = GymPulseTheme.extendedColors.success
    HorizontalDivider(color = GymPulseTheme.extendedColors.hairline)
    Row(
        Modifier.fillMaxWidth().padding(vertical = Spacing.sm).semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.2f))
        Text(before?.let(format) ?: "—", style = MaterialTheme.typography.bodyMedium.merge(TabularNumbers), modifier = Modifier.weight(1f))
        Text(after?.let(format) ?: "—", style = MaterialTheme.typography.bodyMedium.merge(TabularNumbers), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        val delta = if (before != null && after != null && before > 0) (after - before) / before else null
        val color = when {
            delta == null -> Color.Unspecified
            delta > 0.005 -> success
            delta < -0.005 -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        }
        Box(Modifier.width(64.dp), contentAlignment = Alignment.CenterEnd) {
            if (delta != null) {
                Text(
                    Formatters.percentChange(delta),
                    style = MaterialTheme.typography.labelMedium.merge(TabularNumbers),
                    color = color,
                    maxLines = 1,
                    modifier = Modifier.clip(CircleShape).background(color.copy(alpha = 0.14f)).padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun RecordsCard(state: ExerciseDetailState, unit: WeightUnit) {
    val progress = state.progress ?: return
    val gold = GymPulseTheme.extendedColors.record
    val rows = buildList {
        if (state.type == ExerciseType.DURATION) {
            progress.maxDurationSeconds?.let { add("Meilleure durée" to Formatters.seconds(it)) }
        } else {
            progress.maxWeightKg?.let { max ->
                val best = progress.performances.filter { it.topWeightKg == max }.maxByOrNull { it.topWeightRepetitions ?: 0 }
                add("Charge max" to (Formatters.weight(max, unit) + (best?.topWeightRepetitions?.let { " × $it" } ?: "") + (best?.let { " · ${Formatters.dayMonth(it.date)}" } ?: "")))
            }
            progress.bestOneRepMaxKg?.let { add("1RM estimé (indicatif)" to "~" + Formatters.weight(it, unit)) }
            progress.bestSetVolumeKg?.let { add("Meilleure série (volume)" to Formatters.volume(it, unit)) }
            progress.bestSessionVolumeKg?.let { add("Meilleur volume sur une séance" to Formatters.volume(it, unit)) }
            progress.maxRepetitions?.let { add("Répétitions max sur une série" to "$it reps") }
        }
        add("Répétitions totales" to Formatters.integer(progress.totalRepetitions))
    }
    EvoCard(contentPadding = PaddingValues(Spacing.lg)) {
        CardTitle("Records personnels", null, Icons.Rounded.MilitaryTech, gold)
        Spacer(Modifier.height(Spacing.sm))
        rows.forEachIndexed { index, (label, value) ->
            if (index > 0) HorizontalDivider(color = GymPulseTheme.extendedColors.hairline)
            Row(
                Modifier.fillMaxWidth().padding(vertical = Spacing.md).semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(Spacing.sm))
                Text(
                    value,
                    style = (if (index == 0) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium).merge(TabularNumbers),
                    color = if (index == 0) gold else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun RepMaxTable(state: ExerciseDetailState, unit: WeightUnit) {
    val repMaxes = state.progress?.repMaxes.orEmpty()
    val heaviest = repMaxes.maxOfOrNull { it.weightKg }?.takeIf { it > 0 } ?: 1.0
    EvoCard(contentPadding = PaddingValues(Spacing.lg)) {
        CardTitle(
            "Records par répétitions",
            "Charge la plus lourde soulevée pour au moins N répétitions",
            Icons.Rounded.Layers,
            MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(Spacing.sm))
        repMaxes.forEachIndexed { index, repMax ->
            if (index > 0) HorizontalDivider(color = GymPulseTheme.extendedColors.hairline)
            Column(Modifier.fillMaxWidth().padding(vertical = Spacing.md).semantics(mergeDescendants = true) {}) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SlantTag(
                        "${repMax.repetitions} RM",
                        containerColor = MaterialTheme.colorScheme.inverseSurface,
                        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                        modifier = Modifier.width(64.dp),
                    )
                    Spacer(Modifier.width(Spacing.md))
                    Text(
                        Formatters.weight(repMax.weightKg, unit),
                        style = MaterialTheme.typography.titleLarge.merge(TabularNumbers),
                        modifier = Modifier.weight(1f),
                    )
                    Text(Formatters.dayMonthYear(repMax.achievedAt), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(6.dp))
                HeatBar((repMax.weightKg / heaviest).toFloat(), height = 4.dp)
            }
        }
    }
}

@Composable
private fun CardTitle(title: String, subtitle: String?, icon: ImageVector, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon, tint = accent, size = 36.dp)
        Spacer(Modifier.width(Spacing.md))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
