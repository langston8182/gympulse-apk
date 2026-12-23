package com.gympulse.app.presentation.home

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsScore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gympulse.app.core.designsystem.components.BigActionButton
import com.gympulse.app.core.designsystem.components.DemoBadge
import com.gympulse.app.core.designsystem.components.EmptyState
import com.gympulse.app.core.designsystem.components.EvoCard
import com.gympulse.app.core.designsystem.components.ExerciseImage
import com.gympulse.app.core.designsystem.components.Eyebrow
import com.gympulse.app.core.designsystem.components.GoalBadge
import com.gympulse.app.core.designsystem.components.GradientCard
import com.gympulse.app.core.designsystem.components.HeatBar
import com.gympulse.app.core.designsystem.components.HeatTag
import com.gympulse.app.core.designsystem.components.LiveDot
import com.gympulse.app.core.designsystem.components.LoadingState
import com.gympulse.app.core.designsystem.components.LocalWeightUnit
import com.gympulse.app.core.designsystem.components.SectionHeader
import com.gympulse.app.core.designsystem.components.StatTile
import com.gympulse.app.core.designsystem.components.ambientGlow
import com.gympulse.app.core.designsystem.components.rememberTicker
import com.gympulse.app.core.designsystem.theme.GymPulseTextStyles
import com.gympulse.app.core.designsystem.theme.GymPulseTheme
import com.gympulse.app.core.designsystem.theme.Motion
import com.gympulse.app.core.designsystem.theme.Spacing
import com.gympulse.app.core.designsystem.theme.TabularNumbers
import com.gympulse.app.core.util.Formatters
import com.gympulse.app.core.util.label
import com.gympulse.app.domain.location.SessionSuggestion
import com.gympulse.app.domain.model.DashboardStats
import com.gympulse.app.domain.model.WeightUnit
import com.gympulse.app.domain.model.WorkoutExecution
import com.gympulse.app.domain.stats.TrainingMath
import com.gympulse.app.domain.stats.WeekActivity
import com.gympulse.app.presentation.common.CompatibilityPill
import com.gympulse.app.presentation.common.LocationSelectorChip
import com.gympulse.app.presentation.workout.formatRecordValue

/**
 * "Today": what matters right now, in reading order. Where am I in my week, what do I train today
 * (one big button), how did the last session go, and my latest records. The detailed statistics live in
 * the Progress tab, one tap away.
 */
@Composable
fun HomeScreen(
    onStartWorkout: (Long) -> Unit,
    onResumeWorkout: () -> Unit,
    onOpenSession: (Long) -> Unit,
    onOpenSessions: () -> Unit,
    onOpenHistoryDetail: (Long) -> Unit,
    onOpenProgress: () -> Unit,
    onOpenExercise: (Long) -> Unit,
    onManageLocations: () -> Unit,
    onCreateSession: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val unit = LocalWeightUnit.current
    val extended = GymPulseTheme.extendedColors

    Scaffold { padding ->
        if (state.loading) {
            LoadingState(Modifier.padding(padding).statusBarsPadding())
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .ambientGlow(extended.heat, intensity = if (extended.isDark) 0.35f else 0.22f),
            contentPadding = PaddingValues(start = Spacing.gutter, end = Spacing.gutter, top = Spacing.lg, bottom = Spacing.xxxl),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            item(key = "header") {
                Column(Modifier.statusBarsPadding()) {
                    Eyebrow(Formatters.fullDate(System.currentTimeMillis()))
                    Spacer(Modifier.height(6.dp))
                    val name = state.preferences.userName.trim().takeIf { it.isNotBlank() }
                    Text(
                        Formatters.greeting() + if (name != null) "," else "",
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (name != null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    )
                    if (name != null) {
                        Text(
                            name,
                            style = MaterialTheme.typography.displayMedium.copy(brush = Brush.horizontalGradient(extended.heat)),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    LocationSelectorChip(onManageLocations = onManageLocations)
                }
            }

            item(key = "week") { WeekStrip(state.week, state.preferences.weeklyGoal) }

            state.activeWorkout?.let { active ->
                item(key = "active") { ActiveWorkoutCard(active, viewModel::now, onResumeWorkout) }
            }

            item(key = "suggestion") {
                when {
                    !state.hasSessions -> EvoCard {
                        EmptyState(
                            icon = Icons.Rounded.FitnessCenter,
                            title = "Créez votre première séance",
                            message = "Choisissez vos exercices, vos séries et vos temps de repos : GymPulse s'occupe du reste.",
                            actionLabel = "Créer une séance",
                            onAction = onCreateSession,
                        )
                    }
                    state.suggestions.isEmpty() && state.location.location != null -> EvoCard {
                        EmptyState(
                            icon = Icons.Rounded.FitnessCenter,
                            title = "Aucune séance pour ce lieu",
                            message = "Aucune de vos séances n'est associée à « ${state.location.location?.name} ». Associez-en une à ce lieu, ou changez de lieu.",
                            actionLabel = "Voir mes séances",
                            onAction = onOpenSessions,
                        )
                    }
                    state.suggestions.isNotEmpty() -> SuggestionCarousel(
                        state = state,
                        onStart = onStartWorkout,
                        onOpen = onOpenSession,
                        onOther = onOpenSessions,
                    )
                }
            }

            val dashboard = state.dashboard
            if (dashboard != null) {
                dashboard.lastWorkout?.let { last ->
                    item(key = "last") { LastWorkoutCard(last, unit, onClick = { onOpenHistoryDetail(last.id) }) }
                }
                item(key = "week-stats") { WeekStats(dashboard, unit) }
                if (dashboard.recentRecords.isNotEmpty()) {
                    item(key = "records-header") {
                        SectionHeader("Records récents", actionLabel = "Tout voir", onAction = onOpenProgress)
                    }
                    item(key = "records") {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(dashboard.recentRecords, key = { "${it.executionId}-${it.exerciseName}-${it.type}" }) { record ->
                                val gold = extended.record
                                EvoCard(
                                    modifier = Modifier.width(196.dp),
                                    onClick = record.exerciseId?.let { id -> { onOpenExercise(id) } },
                                    contentPadding = PaddingValues(16.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            Modifier.size(30.dp).clip(CircleShape).background(gold.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center,
                                        ) { Icon(Icons.Rounded.MilitaryTech, null, tint = gold, modifier = Modifier.size(18.dp)) }
                                        Spacer(Modifier.width(8.dp))
                                        Eyebrow(Formatters.relativeDay(record.achievedAt), color = gold)
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Text(formatRecordValue(record, unit), style = GymPulseTextStyles.Metric, color = gold, maxLines = 1)
                                    Spacer(Modifier.height(2.dp))
                                    Text(record.exerciseName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(record.type.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                            }
                        }
                    }
                }
                item(key = "progress-link") { ProgressLinkCard(onOpenProgress) }
            }
        }
    }
}

/** Monday to Sunday: trained days glow, today is outlined; the goal and the streak sit on the right. */
@Composable
private fun WeekStrip(week: WeekActivity, weeklyGoal: Int) {
    val extended = GymPulseTheme.extendedColors
    val letters = listOf("L", "M", "M", "J", "V", "S", "D")
    val reached = week.workouts >= weeklyGoal
    EvoCard(
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.semantics(mergeDescendants = true) {
            contentDescription = "Cette semaine : ${week.workouts} séance(s) sur un objectif de $weeklyGoal" +
                if (week.streakWeeks > 0) ", ${week.streakWeeks} semaine(s) d'affilée" else ""
        },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceBetween) {
                letters.forEachIndexed { index, letter ->
                    val trained = week.trainedDays.getOrElse(index) { false }
                    val today = index == week.todayIndex
                    val future = index > week.todayIndex
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            letter,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (today) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(
                            Modifier
                                .size(width = 28.dp, height = 38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .then(
                                    when {
                                        trained -> Modifier.background(Brush.verticalGradient(extended.heat.reversed()))
                                        future -> Modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f))
                                        else -> Modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                    },
                                )
                                .then(if (today && !trained) Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp)) else Modifier),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (trained) Icon(Icons.Rounded.Check, null, tint = extended.onHeat, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.width(16.dp))
            Box(Modifier.width(1.dp).height(56.dp).background(MaterialTheme.colorScheme.outlineVariant))
            Spacer(Modifier.width(16.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("${week.workouts}", style = GymPulseTextStyles.Metric, color = if (reached) extended.record else MaterialTheme.colorScheme.onSurface)
                    Text("/$weeklyGoal", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 3.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.LocalFireDepartment,
                        null,
                        Modifier.size(14.dp),
                        tint = if (week.streakWeeks > 0) extended.heat.first() else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        if (week.streakWeeks > 0) "${week.streakWeeks} sem." else "objectif",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveWorkoutCard(active: WorkoutExecution, now: () -> Long, onResume: () -> Unit) {
    val time by rememberTicker(now, intervalMs = 1_000L)
    EvoCard(
        onClick = onResume,
        color = MaterialTheme.colorScheme.inverseSurface,
        contentPadding = PaddingValues(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LiveDot(animated = !active.isPaused)
            Spacer(Modifier.width(6.dp))
            Eyebrow(if (active.isPaused) "Séance en pause" else "Séance en cours", color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.weight(1f))
            Text(
                Formatters.clock(active.elapsedMs(time)),
                style = MaterialTheme.typography.headlineSmall.merge(TabularNumbers),
                color = MaterialTheme.colorScheme.inverseOnSurface,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(active.sessionName, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.inverseOnSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            "${active.completedSetCount}/${active.totalSets} séries" + (active.currentExercise?.let { " · ${it.name}" } ?: ""),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.7f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(14.dp))
        HeatBar(active.progress)
        Spacer(Modifier.height(14.dp))
        BigActionButton("Reprendre", onClick = onResume, icon = Icons.Rounded.PlayArrow)
    }
}

/**
 * The suggestion of the day, followed by the other sessions that fit the location. The next card
 * peeks from the right edge and a capsule indicator shows the position; the "other session" button remains
 * for users who do not swipe (e.g. with a screen reader).
 */
@Composable
private fun SuggestionCarousel(state: HomeState, onStart: (Long) -> Unit, onOpen: (Long) -> Unit, onOther: () -> Unit) {
    val suggestions = state.suggestions
    val multiple = suggestions.size > 1
    val pagerState = rememberPagerState { suggestions.size }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(end = if (multiple) 32.dp else 0.dp),
            pageSpacing = 12.dp,
            verticalAlignment = Alignment.Top,
            // Every page is measured so the pager takes the tallest card's height and the cards line up.
            beyondViewportPageCount = suggestions.size,
            modifier = Modifier.semantics { if (multiple) stateDescription = "Séance ${pagerState.currentPage + 1} sur ${suggestions.size}" },
        ) { page ->
            val suggestion = suggestions[page]
            SuggestionCard(
                state = state,
                suggestion = suggestion,
                title = if (page == 0) "Séance suggérée aujourd'hui" else "Aussi possible ici",
                highlighted = page == 0,
                onStart = { onStart(suggestion.session.id) },
                onOpen = { onOpen(suggestion.session.id) },
                onOther = onOther,
                modifier = Modifier.fillMaxHeight(),
            )
        }
        if (multiple) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                repeat(suggestions.size) { index ->
                    val selected = index == pagerState.currentPage
                    val width by animateDpAsState(if (selected) 22.dp else 6.dp, Motion.snappy(), label = "indicator")
                    Box(
                        Modifier
                            .padding(horizontal = 3.dp)
                            .size(width = width, height = 6.dp)
                            .clip(CircleShape)
                            .then(
                                if (selected) Modifier.background(Brush.horizontalGradient(GymPulseTheme.extendedColors.heat))
                                else Modifier.background(MaterialTheme.colorScheme.outline),
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun SuggestionCard(
    state: HomeState,
    suggestion: SessionSuggestion,
    title: String,
    highlighted: Boolean,
    onStart: () -> Unit,
    onOpen: () -> Unit,
    onOther: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val session = suggestion.session
    GradientCard(modifier.fillMaxWidth(), onClick = onOpen) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (highlighted) HeatTag(title, icon = Icons.Rounded.Bolt) else Eyebrow(title, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.weight(1f))
            if (session.isDemo) DemoBadge()
        }
        Spacer(Modifier.height(14.dp))
        Text(session.name, style = MaterialTheme.typography.displaySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(4.dp))
        Text(
            suggestion.reason.label + (suggestion.program?.let { " « ${it.name} »" } ?: "") +
                (suggestion.lastPerformedAt?.let { " · dernière fois ${Formatters.relativeDay(it).lowercase()}" } ?: ""),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy((-12).dp)) {
                session.exercises.take(5).forEach {
                    ExerciseImage(
                        it.exercise.imageUri,
                        size = 46.dp,
                        shape = CircleShape,
                        modifier = Modifier.border(2.dp, MaterialTheme.colorScheme.surfaceContainer, CircleShape),
                    )
                }
            }
            if (session.exercises.size > 5) {
                Spacer(Modifier.width(8.dp))
                Text("+${session.exercises.size - 5}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            MetaFigure("${session.exercises.size}", "exercices")
            MetaFigure("${session.totalSets}", "séries")
            MetaFigure("~${Formatters.duration(session.estimatedDurationSeconds * 1000L)}", "durée")
        }
        Spacer(Modifier.height(14.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            GoalBadge(session.trainingGoal)
            if (state.location.location != null) CompatibilityPill(suggestion.compatibility)
        }
        Spacer(Modifier.height(20.dp))
        BigActionButton("Démarrer l'entraînement", onClick = onStart, icon = Icons.Rounded.PlayArrow)
        TextButton(onClick = onOther, modifier = Modifier.fillMaxWidth()) { Text("Choisir une autre séance") }
    }
}

@Composable
private fun MetaFigure(value: String, label: String) {
    Column {
        Text(value, style = MaterialTheme.typography.headlineSmall.merge(TabularNumbers), maxLines = 1)
        Text(label.uppercase(), style = GymPulseTextStyles.Eyebrow, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun LastWorkoutCard(last: WorkoutExecution, unit: WeightUnit, onClick: () -> Unit) {
    EvoCard(onClick = onClick, contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Rounded.SportsScore, null, tint = MaterialTheme.colorScheme.secondary) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Eyebrow("Dernière séance · ${Formatters.relativeDay(last.startedAt)}")
                Spacer(Modifier.height(2.dp))
                Text(last.sessionName, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${Formatters.duration(last.durationMs)} · ${TrainingMath.completedSets(last)} séries · ${Formatters.volume(TrainingMath.workoutVolumeKg(last), unit)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (last.isDemo) DemoBadge()
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun WeekStats(dashboard: DashboardStats, unit: WeightUnit) {
    val week = dashboard.thisWeek
    val last = dashboard.lastWeek
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader("Cette semaine", subtitle = "Semaine dernière : ${last.workouts} séance(s)")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(
                "Durée",
                Formatters.duration(week.durationMs),
                Modifier.weight(1f),
                icon = Icons.Rounded.Schedule,
                accent = MaterialTheme.colorScheme.secondary,
                trend = ratio(week.durationMs.toDouble(), last.durationMs.toDouble()),
                trendLabel = "vs sem. -1",
            )
            StatTile(
                "Volume",
                Formatters.volume(week.volumeKg, unit),
                Modifier.weight(1f),
                icon = Icons.Rounded.FitnessCenter,
                trend = ratio(week.volumeKg, last.volumeKg),
                trendLabel = "vs sem. -1",
            )
        }
    }
}

@Composable
private fun ProgressLinkCard(onOpenProgress: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(role = Role.Button, onClick = onOpenProgress)
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Insights, null, tint = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Voir toute ma progression", style = MaterialTheme.typography.titleMedium)
            Text("Volume, fréquence, records et exercices", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun ratio(current: Double, previous: Double): Double? = if (previous > 0) (current - previous) / previous else null

