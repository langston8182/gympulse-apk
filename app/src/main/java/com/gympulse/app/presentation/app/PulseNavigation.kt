package com.gympulse.app.presentation.app

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gympulse.app.core.designsystem.components.BigActionButton
import com.gympulse.app.core.designsystem.components.Eyebrow
import com.gympulse.app.core.designsystem.components.ExerciseImage
import com.gympulse.app.core.designsystem.components.GoalBadge
import com.gympulse.app.core.designsystem.components.HeatTag
import com.gympulse.app.core.designsystem.components.LiveDot
import com.gympulse.app.core.designsystem.components.ProgressRing
import com.gympulse.app.core.designsystem.components.rememberEvoHaptics
import com.gympulse.app.core.designsystem.components.rememberTicker
import com.gympulse.app.core.designsystem.theme.GymPulseTheme
import com.gympulse.app.core.designsystem.theme.Motion
import com.gympulse.app.core.designsystem.theme.TabularNumbers
import com.gympulse.app.core.util.Formatters
import com.gympulse.app.core.util.label
import com.gympulse.app.domain.model.WorkoutExecution

/**
 * The central "Pulse" button: starts a workout from anywhere, or brings back the running one. When a
 * workout is running, a ring shows its progress. A long press starts the suggested session directly.
 */
@Composable
fun PulseButton(
    activeWorkout: WorkoutExecution?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 62.dp,
) {
    val extended = GymPulseTheme.extendedColors
    val haptics = rememberEvoHaptics()
    val reduce = GymPulseTheme.reduceMotion
    val transition = rememberInfiniteTransition(label = "pulse-button")
    val halo by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(2_400), RepeatMode.Restart), label = "pulse-halo")
    val active = activeWorkout != null
    val description = if (active) "Reprendre la séance en cours" else "Démarrer une séance"
    Box(
        modifier
            .size(size + 14.dp)
            .drawBehind {
                if (!reduce) {
                    val base = size.toPx() / 2
                    drawCircle(extended.heat.first().copy(alpha = 0.30f * (1f - halo)), radius = base * (1f + 0.35f * halo))
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(size)
                .shadow(14.dp, CircleShape, ambientColor = extended.heat.first(), spotColor = extended.heat.first())
                .clip(CircleShape)
                .background(Brush.linearGradient(extended.heat))
                .combinedClickable(
                    role = Role.Button,
                    onClickLabel = description,
                    onLongClickLabel = if (active) null else "Démarrer la séance suggérée",
                    onClick = {
                        haptics.confirm()
                        onClick()
                    },
                    onLongClick = {
                        haptics.longPress()
                        if (active) onClick() else onLongClick()
                    },
                )
                .semantics {
                    contentDescription = description
                    if (!active) customActions = listOf(CustomAccessibilityAction("Démarrer la séance suggérée") { onLongClick(); true })
                },
            contentAlignment = Alignment.Center,
        ) {
            if (activeWorkout != null) {
                ProgressRing(
                    progress = activeWorkout.progress,
                    size = size - 8.dp,
                    strokeWidth = 3.dp,
                    color = extended.onHeat,
                    trackColor = extended.onHeat.copy(alpha = 0.18f),
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, tint = extended.onHeat, modifier = Modifier.size(28.dp))
                }
            } else {
                Icon(Icons.Rounded.Bolt, null, tint = extended.onHeat, modifier = Modifier.size(30.dp))
            }
        }
    }
}

/**
 * Floating navigation dock: four destinations around the Pulse button. Labels always stay visible (a
 * gym is no place to guess what an icon means).
 */
@Composable
fun PulseDock(
    current: TopLevelDestination?,
    onSelect: (TopLevelDestination) -> Unit,
    activeWorkout: WorkoutExecution?,
    onPulse: () -> Unit,
    onPulseLong: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = GymPulseTheme.extendedColors
    val left = TopLevelDestination.entries.take(2)
    val right = TopLevelDestination.entries.drop(2)
    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.97f),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .border(1.dp, extended.hairline, RoundedCornerShape(30.dp)),
        ) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                left.forEach { DockItem(it, current == it, onSelect, Modifier.weight(1f)) }
                Spacer(Modifier.width(80.dp))
                right.forEach { DockItem(it, current == it, onSelect, Modifier.weight(1f)) }
            }
        }
        PulseButton(activeWorkout, onPulse, onPulseLong, Modifier.padding(bottom = 22.dp))
    }
}

@Composable
private fun DockItem(destination: TopLevelDestination, selected: Boolean, onSelect: (TopLevelDestination) -> Unit, modifier: Modifier) {
    val haptics = rememberEvoHaptics()
    val extended = GymPulseTheme.extendedColors
    val indicator by animateFloatAsState(if (selected) 1f else 0f, Motion.snappy(), label = "dock-indicator")
    val tint = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(22.dp))
            .clickable(role = Role.Tab) {
                if (!selected) haptics.tick()
                onSelect(destination)
            }
            .semantics { this.selected = selected },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            if (selected) destination.selectedIcon else destination.icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(24.dp).scale(1f + 0.08f * indicator),
        )
        Spacer(Modifier.height(3.dp))
        Text(destination.label, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1)
        Spacer(Modifier.height(3.dp))
        Box(
            Modifier
                .width(18.dp * indicator)
                .height(3.dp)
                .clip(CircleShape)
                .background(Brush.horizontalGradient(extended.heat)),
        )
    }
}

/** Navigation for wide screens (tablets, unfolded foldables, landscape): a rail with the Pulse button on top. */
@Composable
fun PulseRail(
    current: TopLevelDestination?,
    onSelect: (TopLevelDestination) -> Unit,
    activeWorkout: WorkoutExecution?,
    onPulse: () -> Unit,
    onPulseLong: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxHeight()
            .width(96.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PulseButton(activeWorkout, onPulse, onPulseLong, size = 56.dp)
        Spacer(Modifier.height(16.dp))
        TopLevelDestination.entries.forEach { destination ->
            DockItem(destination, current == destination, onSelect, Modifier.height(64.dp).width(80.dp))
        }
    }
}

/**
 * Running workout reminder shown above the dock: name, live status (rest countdown) and elapsed time.
 * Tapping it goes back to the workout.
 */
@Composable
fun LiveWorkoutCapsule(execution: WorkoutExecution, now: () -> Long, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val time by rememberTicker(now, intervalMs = 500L)
    val extended = GymPulseTheme.extendedColors
    val rest = execution.rest
    val resting = rest != null && !rest.isFinished(time)
    val accent = when {
        execution.isPaused -> MaterialTheme.colorScheme.tertiary
        resting -> extended.rest
        else -> MaterialTheme.colorScheme.primary
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .semantics(mergeDescendants = true) { role = Role.Button },
    ) {
        Column {
            Row(Modifier.padding(start = 10.dp, end = 14.dp, top = 10.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                LiveDot(color = accent, animated = !execution.isPaused)
                Spacer(Modifier.width(6.dp))
                Column(Modifier.weight(1f)) {
                    Text(execution.sessionName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val status = when {
                        execution.isPaused -> "En pause"
                        resting -> "Repos ${Formatters.countdown(rest!!.remainingMs(time))}"
                        rest != null -> "Série suivante prête"
                        else -> execution.currentExercise?.name ?: "En cours"
                    }
                    Text(status, style = MaterialTheme.typography.bodySmall, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(
                    Formatters.clock(execution.elapsedMs(time)),
                    style = MaterialTheme.typography.titleLarge.merge(TabularNumbers),
                )
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Ouvrir la séance")
            }
            Box(
                Modifier
                    .fillMaxWidth(execution.progress.coerceIn(0f, 1f))
                    .height(3.dp)
                    .background(Brush.horizontalGradient(extended.heat)),
            )
        }
    }
}

/**
 * "What do we train?" sheet, opened by the Pulse button: the suggestion of the day as a hero, then the
 * other sessions that fit the place, each one a tap away from starting.
 */
@Composable
fun QuickStartSheet(
    state: QuickStartState,
    onDismiss: () -> Unit,
    onStart: (Long) -> Unit,
    onOpenSession: (Long) -> Unit,
    onBrowse: () -> Unit,
    onCreateSession: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.navigationBarsPadding(),
        ) {
            item(key = "title") {
                Column(Modifier.padding(bottom = 6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Eyebrow("Démarrage rapide", color = MaterialTheme.colorScheme.primary)
                        if (state.locationName != null) {
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Rounded.Place, null, Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(2.dp))
                            Eyebrow(state.locationName)
                        }
                    }
                    Text("On s'entraîne ?", style = MaterialTheme.typography.headlineMedium)
                }
            }
            val main = state.suggestions.firstOrNull()
            if (main == null) {
                item(key = "empty") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            if (state.hasSessions) "Aucune séance ne correspond à ce lieu. Parcourez vos séances ou changez de lieu."
                            else "Créez votre première séance : exercices, séries et temps de repos.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (state.hasSessions) {
                            BigActionButton("Parcourir mes séances", onClick = onBrowse, icon = Icons.AutoMirrored.Rounded.ArrowForward)
                        } else {
                            BigActionButton("Créer une séance", onClick = onCreateSession, icon = Icons.Rounded.Add)
                        }
                    }
                }
            } else {
                item(key = "hero") {
                    Surface(
                        onClick = { onOpenSession(main.session.id) },
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ) {
                        Column(Modifier.padding(18.dp)) {
                            HeatTag("Suggérée", icon = Icons.Rounded.Bolt)
                            Spacer(Modifier.height(10.dp))
                            Text(main.session.name, style = MaterialTheme.typography.headlineSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${main.reason.label} · ${main.session.exercises.size} exercices · ~${Formatters.duration(main.session.estimatedDurationSeconds * 1000L)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(14.dp))
                            BigActionButton("Démarrer", onClick = { onStart(main.session.id) }, icon = Icons.Rounded.PlayArrow)
                        }
                    }
                }
                val others = state.suggestions.drop(1)
                if (others.isNotEmpty()) {
                    item(key = "others-title") { Eyebrow("Aussi possible ici", Modifier.padding(top = 8.dp)) }
                    itemsIndexed(others, key = { _, it -> "qs-${it.session.id}" }) { _, suggestion ->
                        QuickStartRow(suggestion.session, onOpen = { onOpenSession(suggestion.session.id) }, onStart = { onStart(suggestion.session.id) })
                    }
                }
                item(key = "browse") {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(role = Role.Button, onClick = onBrowse)
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Toutes mes séances", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                }
                item(key = "tip") {
                    Text(
                        "Astuce : un appui long sur le bouton ⚡ lance directement la séance suggérée.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickStartRow(session: com.gympulse.app.domain.model.WorkoutSession, onOpen: () -> Unit, onStart: () -> Unit) {
    val extended = GymPulseTheme.extendedColors
    Surface(onClick = onOpen, shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ExerciseImage(session.exercises.firstOrNull()?.exercise?.imageUri, size = 44.dp, shape = RoundedCornerShape(14.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(session.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                GoalBadge(session.trainingGoal)
            }
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(extended.heat))
                    .clickable(role = Role.Button, onClickLabel = "Démarrer ${session.name}", onClick = onStart)
                    .semantics { contentDescription = "Démarrer ${session.name}" },
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Rounded.PlayArrow, null, tint = extended.onHeat) }
        }
    }
}
