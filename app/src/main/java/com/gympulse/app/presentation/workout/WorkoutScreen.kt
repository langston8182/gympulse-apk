package com.gympulse.app.presentation.workout

import android.view.View
import androidx.compose.animation.AnimatedContent
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.ui.semantics.liveRegion
import com.gympulse.app.core.designsystem.components.ConfettiBurst
import com.gympulse.app.core.designsystem.theme.GymPulsePalette
import com.gympulse.app.presentation.workout.formatRecordValue
import androidx.compose.material3.TextButton
import com.gympulse.app.core.platform.HardwareKeys
import kotlinx.coroutines.delay
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import com.gympulse.app.core.designsystem.components.Eyebrow
import com.gympulse.app.core.designsystem.components.GradientCard
import com.gympulse.app.core.designsystem.components.LiveDot
import com.gympulse.app.core.designsystem.components.SlantTag
import com.gympulse.app.core.designsystem.components.ambientGlow
import com.gympulse.app.core.designsystem.theme.GymPulseTextStyles
import com.gympulse.app.core.designsystem.theme.Motion
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gympulse.app.core.designsystem.components.BigActionButton
import com.gympulse.app.core.designsystem.components.ConfirmDialog
import com.gympulse.app.core.designsystem.components.EvoCard
import com.gympulse.app.core.designsystem.components.ExerciseImage
import com.gympulse.app.core.designsystem.components.LoadingState
import com.gympulse.app.core.designsystem.components.LocalWeightUnit
import com.gympulse.app.core.designsystem.components.Pill
import com.gympulse.app.core.designsystem.components.rememberEvoHaptics
import com.gympulse.app.core.designsystem.components.rememberTicker
import com.gympulse.app.core.designsystem.theme.GymPulseTheme
import com.gympulse.app.core.designsystem.theme.TabularNumbers
import com.gympulse.app.core.util.Formatters
import com.gympulse.app.core.util.label
import com.gympulse.app.domain.model.ExerciseStatus
import com.gympulse.app.domain.model.LoadMode
import com.gympulse.app.domain.model.WorkoutExecution
import com.gympulse.app.domain.model.RestTimer
import com.gympulse.app.domain.workout.WorkoutEvent
import kotlinx.coroutines.flow.Flow
import com.gympulse.app.presentation.common.SetFormat

@Composable
fun WorkoutScreen(
    onBack: () -> Unit,
    onFinish: (Long) -> Unit,
    onClosed: () -> Unit,
    viewModel: WorkoutViewModel = hiltViewModel(),
) {
    val execution by viewModel.execution.collectAsStateWithLifecycle()
    val restored by viewModel.restored.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.ensureServiceRunning() }
    LaunchedEffect(restored, execution == null) {
        if (restored && execution == null) onClosed()
    }
    KeepScreenOn(preferences.keepScreenOn)

    val current = execution
    if (current == null) {
        LoadingState()
        return
    }
    WorkoutContent(current, viewModel, onBack, onFinish, onClosed)
}

@Composable
private fun KeepScreenOn(enabled: Boolean) {
    val view: View = LocalView.current
    DisposableEffect(enabled) {
        view.keepScreenOn = enabled
        onDispose { view.keepScreenOn = false }
    }
}

/**
 * True once the current rest has finished. It resets for every new rest, including one that directly replaces
 * a finished rest (next set completed without tapping "C'est parti"), where [rest] never becomes null.
 */
@Composable
internal fun rememberRestJustFinished(rest: RestTimer?, events: Flow<WorkoutEvent>): Boolean {
    var finished by remember { mutableStateOf(false) }
    LaunchedEffect(events) {
        events.collect { event -> if (event == WorkoutEvent.RestFinished) finished = true }
    }
    LaunchedEffect(rest?.startedAt) { finished = false }
    return finished
}

@Composable
private fun WorkoutContent(
    execution: WorkoutExecution,
    viewModel: WorkoutViewModel,
    onBack: () -> Unit,
    onFinish: (Long) -> Unit,
    onClosed: () -> Unit,
) {
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val lastCompleted by viewModel.lastCompleted.collectAsStateWithLifecycle()
    val celebration by viewModel.celebration.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val previous by viewModel.previous.collectAsStateWithLifecycle()
    val time = rememberTicker(viewModel::now, intervalMs = 200L)
    val haptics = rememberEvoHaptics()
    val unit = LocalWeightUnit.current

    var showPlan by remember { mutableStateOf(false) }
    var showFinishConfirm by remember { mutableStateOf(false) }
    var showAbandonConfirm by remember { mutableStateOf(false) }
    var editSet by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    val restJustFinished = rememberRestJustFinished(execution.rest, viewModel.events)

    val exercise = execution.currentExercise
    val set = execution.currentSet
    val allDone = execution.isAllDone
    val requestFinish = {
        if (allDone) onFinish(execution.id) else showFinishConfirm = true
    }

    val extended = GymPulseTheme.extendedColors
    val reduceMotion = GymPulseTheme.reduceMotion
    val resting = execution.rest != null && !restJustFinished && !execution.rest.isFinished(time.value)
    val ambient = when {
        execution.isPaused -> listOf(MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.tertiary)
        resting -> extended.glacier
        allDone -> listOf(extended.record, extended.heat.first())
        else -> extended.heat
    }
    // Volume keys adjust the rest by 15 s, only while resting and when the user enabled it.
    val volumeKeysActive = preferences.volumeKeysControlRest && resting && !execution.isPaused
    DisposableEffect(volumeKeysActive) {
        if (volumeKeysActive) {
            HardwareKeys.volumeHandler = { up ->
                haptics.tick()
                viewModel.extendRest(if (up) 15 else -15)
            }
        }
        onDispose { if (volumeKeysActive) HardwareKeys.volumeHandler = null }
    }
    LaunchedEffect(celebration) {
        if (celebration != null) {
            haptics.celebrate()
            delay(CELEBRATION_MS)
            viewModel.dismissCelebration()
        }
    }
    LaunchedEffect(lastCompleted) {
        if (lastCompleted != null) {
            delay(UNDO_WINDOW_MS)
            viewModel.dismissUndo()
        }
    }

    // A short burst of light rises from the button every time a set is recorded.
    val flash = remember { Animatable(0f) }
    var lastCompletedCount by remember { mutableIntStateOf(execution.completedSetCount) }
    LaunchedEffect(execution.completedSetCount) {
        if (execution.completedSetCount > lastCompletedCount && !reduceMotion) {
            flash.snapTo(1f)
            flash.animateTo(0f, tween(900))
        }
        lastCompletedCount = execution.completedSetCount
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .ambientGlow(ambient, intensity = if (extended.isDark) 0.75f else 0.45f, breathing = resting),
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                WorkoutTopBar(
                    execution = execution,
                    time = time,
                    onMinimize = onBack,
                    onTogglePause = { if (execution.isPaused) viewModel.resume() else viewModel.pause() },
                    onOpenPlan = { showPlan = true },
                    onAddSet = { viewModel.addSet(execution.currentExerciseIndex) },
                    onSkipExercise = viewModel::skipExercise,
                    onFinish = requestFinish,
                    onAbandon = { showAbandonConfirm = true },
                )
            },
            bottomBar = {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.background))),
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp),
                    ) {
                        AnimatedVisibility(
                            visible = lastCompleted != null,
                            enter = slideInVertically { it } + fadeIn(),
                            exit = slideOutVertically { it } + fadeOut(),
                        ) {
                            lastCompleted?.let { undo ->
                                UndoSetBar(
                                    undo = undo,
                                    unit = unit,
                                    onUndo = {
                                        haptics.reject()
                                        viewModel.undoLastSet()
                                    },
                                    modifier = Modifier.padding(bottom = 10.dp),
                                )
                            }
                        }
                        when {
                            allDone && set?.isCompleted != false -> BigActionButton(
                                text = "Voir le récapitulatif",
                                icon = Icons.Rounded.Flag,
                                onClick = { onFinish(execution.id) },
                            )
                            set?.isCompleted == true -> BigActionButton(
                                text = "Mettre à jour la série",
                                icon = Icons.Rounded.Update,
                                onClick = { viewModel.completeSet() },
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary,
                            )
                            else -> BigActionButton(
                                text = "Terminer la série",
                                icon = Icons.Rounded.Check,
                                enabled = !execution.isPaused && exercise?.status != ExerciseStatus.SKIPPED &&
                                    execution.rest.let { it == null || it.isFinished(time.value) },
                                onClick = { viewModel.completeSet() },
                            )
                        }
                    }
                }
            },
        ) { padding ->
            // Content scrolls under the translucent bottom bar instead of being cut above it.
            Column(
                Modifier
                    .padding(top = padding.calculateTopPadding())
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ProgressHeader(execution)
                if (exercise != null) {
                    ExerciseHeader(
                        execution = execution,
                        onResumeSkipped = { viewModel.goToExercise(execution.currentExerciseIndex) },
                    )
                    SetStrip(
                        exercise = exercise,
                        currentSetIndex = execution.currentSetIndex,
                        unit = unit,
                        onSelect = { index -> viewModel.goTo(execution.currentExerciseIndex, index) },
                        onEdit = { index -> editSet = execution.currentExerciseIndex to index },
                        onAddSet = { viewModel.addSet(execution.currentExerciseIndex) },
                    )
                }
                AnimatedVisibility(
                    visible = execution.rest != null,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    execution.rest?.let { rest ->
                        RestPanel(
                            rest = rest,
                            time = time,
                            justFinished = restJustFinished,
                            nextLabel = nextEffortLabel(execution, unit),
                            breathing = preferences.guidedBreathing,
                            onToggleBreathing = { viewModel.setGuidedBreathing(!preferences.guidedBreathing) },
                            volumeKeysHint = preferences.volumeKeysControlRest,
                            onSkip = {
                                haptics.tick()
                                viewModel.skipRest()
                            },
                            onExtend = { seconds ->
                                haptics.tick()
                                viewModel.extendRest(seconds)
                            },
                        )
                    }
                }
                AnimatedContent(
                    targetState = allDone && set?.isCompleted != false,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "workout-main",
                ) { done ->
                    if (done) {
                        CompletionCard(execution, time)
                    } else if (exercise != null && set != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            TargetCard(
                                exercise = exercise,
                                set = set,
                                setIndex = execution.currentSetIndex,
                                previous = previous[exercise.key],
                                unit = unit,
                            )
                            viewModel.loadSuggestion(exercise, set, draft, unit)?.let { suggestion ->
                                LoadSuggestionCard(
                                    suggestion = suggestion,
                                    unit = unit,
                                    perImplement = exercise.loadMode == LoadMode.PER_IMPLEMENT,
                                    onApply = {
                                        haptics.confirm()
                                        viewModel.applyWeightKg(suggestion.weightKg)
                                    },
                                )
                            }
                            if (exercise.isTimed) {
                                DurationPanel(
                                    execution = execution,
                                    draft = draft,
                                    time = time,
                                    onStart = viewModel::startTimer,
                                    onPause = viewModel::pauseTimer,
                                    onReset = viewModel::resetTimer,
                                    onAdjust = viewModel::adjustDuration,
                                    onSetDuration = viewModel::setDuration,
                                )
                            } else {
                                RepetitionInputs(
                                    exercise = exercise,
                                    draft = draft,
                                    unit = unit,
                                    weightStep = viewModel.weightStep(exercise, unit),
                                    onAdjustReps = viewModel::adjustRepetitions,
                                    onSetReps = viewModel::setRepetitions,
                                    onAdjustWeight = { viewModel.adjustWeight(it, unit) },
                                    onSetWeight = { viewModel.setWeight(it, unit) },
                                )
                            }
                        }
                    }
                }
                UpNext(execution, onOpen = { viewModel.goToExercise(it) }, onOpenPlan = { showPlan = true })
                Spacer(Modifier.height(padding.calculateBottomPadding() + 8.dp))
            }
        }

        if (flash.value > 0f) {
            Box(
                Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(
                            Brush.radialGradient(
                                listOf(extended.heat.last().copy(alpha = 0.45f * flash.value), Color.Transparent),
                                center = Offset(size.width / 2, size.height),
                                radius = size.height * (0.4f + 0.6f * (1f - flash.value)),
                            ),
                        )
                    },
            )
        }

        AnimatedVisibility(
            visible = celebration != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            // Keeps showing the last record while the banner slides away.
            var shown by remember { mutableStateOf(celebration) }
            if (celebration != null) shown = celebration
            shown?.let { RecordBanner(it, unit, onDismiss = viewModel::dismissCelebration) }
        }
        celebration?.let { record ->
            androidx.compose.runtime.key(record) { ConfettiBurst(Modifier.fillMaxSize(), pieces = 90) }
        }

        if (execution.isPaused) {
            PausedOverlay(
                execution = execution,
                time = time,
                onResume = viewModel::resume,
                onFinish = requestFinish,
            )
        }
    }

    if (showPlan) {
        WorkoutPlanSheet(
            execution = execution,
            remaining = viewModel.remainingIndices(execution),
            unit = unit,
            onDismiss = { showPlan = false },
            onOpenExercise = { index ->
                viewModel.goToExercise(index)
                showPlan = false
            },
            onReorder = viewModel::reorderRemaining,
        )
    }

    editSet?.let { (exerciseIndex, setIndex) ->
        val target = execution.exercises.getOrNull(exerciseIndex)
        val targetSet = target?.sets?.getOrNull(setIndex)
        if (target != null && targetSet != null) {
            EditSetDialog(
                exercise = target,
                set = targetSet,
                setNumber = setIndex + 1,
                unit = unit,
                onDismiss = { editSet = null },
                onReopen = {
                    viewModel.reopenSet(exerciseIndex, setIndex)
                    editSet = null
                },
                onSave = { reps, weightKg, duration ->
                    viewModel.correctSet(exerciseIndex, setIndex, reps, weightKg, duration)
                    editSet = null
                },
            )
        } else {
            editSet = null
        }
    }

    if (showFinishConfirm) {
        val remainingSets = execution.totalSets - execution.completedSetCount
        ConfirmDialog(
            title = "Terminer la séance ?",
            message = "Il reste $remainingSets série(s) non réalisée(s). Elles seront marquées comme passées ; tout ce qui a été fait est conservé.",
            confirmLabel = "Terminer",
            icon = Icons.Rounded.Flag,
            onConfirm = {
                showFinishConfirm = false
                onFinish(execution.id)
            },
            onDismiss = { showFinishConfirm = false },
        )
    }
    if (showAbandonConfirm) {
        ConfirmDialog(
            title = "Abandonner la séance ?",
            message = "Les ${execution.completedSetCount} série(s) enregistrée(s) ne seront pas ajoutées à votre historique. Cette action est définitive.",
            confirmLabel = "Abandonner",
            destructive = true,
            icon = Icons.Rounded.DeleteForever,
            onConfirm = {
                showAbandonConfirm = false
                viewModel.abandon(onClosed)
            },
            onDismiss = { showAbandonConfirm = false },
        )
    }
}

@Composable
private fun WorkoutTopBar(
    execution: WorkoutExecution,
    time: State<Long>,
    onMinimize: () -> Unit,
    onTogglePause: () -> Unit,
    onOpenPlan: () -> Unit,
    onAddSet: () -> Unit,
    onSkipExercise: () -> Unit,
    onFinish: () -> Unit,
    onAbandon: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    val tonal = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.8f))
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onMinimize, colors = tonal) { Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Réduire la séance") }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LiveDot(
                    color = if (execution.isPaused) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                    size = 6.dp,
                    animated = !execution.isPaused,
                )
                Eyebrow(execution.sessionName)
            }
            Text(
                Formatters.clock(execution.elapsedMs(time.value)),
                style = MaterialTheme.typography.headlineMedium.merge(TabularNumbers),
            )
        }
        IconButton(onClick = onTogglePause, colors = tonal) {
            Icon(
                if (execution.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                contentDescription = if (execution.isPaused) "Reprendre la séance" else "Mettre en pause",
            )
        }
        Spacer(Modifier.width(6.dp))
        IconButton(onClick = onOpenPlan, colors = tonal) { Icon(Icons.AutoMirrored.Rounded.ListAlt, contentDescription = "Plan de la séance") }
        Spacer(Modifier.width(6.dp))
        Box {
            IconButton(onClick = { menu = true }, colors = tonal) { Icon(Icons.Rounded.MoreVert, contentDescription = "Plus d'actions") }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, shape = RoundedCornerShape(20.dp)) {
                DropdownMenuItem(
                    text = { Text("Ajouter une série") },
                    leadingIcon = { Icon(Icons.Rounded.Add, null) },
                    onClick = { menu = false; onAddSet() },
                )
                DropdownMenuItem(
                    text = { Text("Passer l'exercice") },
                    leadingIcon = { Icon(Icons.Rounded.SkipNext, null) },
                    onClick = { menu = false; onSkipExercise() },
                )
                DropdownMenuItem(
                    text = { Text("Réorganiser / plan") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.ListAlt, null) },
                    onClick = { menu = false; onOpenPlan() },
                )
                HorizontalDivider()
                DropdownMenuItem(
                    text = { Text("Terminer la séance") },
                    leadingIcon = { Icon(Icons.Rounded.Flag, null) },
                    onClick = { menu = false; onFinish() },
                )
                DropdownMenuItem(
                    text = { Text("Abandonner la séance", color = MaterialTheme.colorScheme.error) },
                    leadingIcon = { Icon(Icons.Rounded.DeleteForever, null, tint = MaterialTheme.colorScheme.error) },
                    onClick = { menu = false; onAbandon() },
                )
            }
        }
    }
}

/** One segment per exercise, filled with its completed sets: the shape of the whole workout at a glance. */
@Composable
private fun ProgressHeader(execution: WorkoutExecution) {
    val extended = GymPulseTheme.extendedColors
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Exercice ${execution.currentExerciseIndex + 1}/${execution.exercises.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.weight(1f))
            Text(
                "${execution.completedSetCount}/${execution.totalSets} séries",
                style = MaterialTheme.typography.labelLarge.merge(TabularNumbers),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth().height(6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            execution.exercises.forEachIndexed { index, exercise ->
                val fraction by animateFloatAsState(
                    exercise.completedSets.size.toFloat() / exercise.sets.size.coerceAtLeast(1),
                    Motion.gentle(),
                    label = "segment-$index",
                )
                val current = index == execution.currentExerciseIndex
                Box(
                    Modifier
                        .weight(exercise.sets.size.coerceAtLeast(1).toFloat())
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            if (current) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)
                            else MaterialTheme.colorScheme.surfaceContainerHighest,
                        ),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(fraction)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(
                                if (exercise.status == ExerciseStatus.SKIPPED) Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.outline, MaterialTheme.colorScheme.outline))
                                else Brush.horizontalGradient(extended.heat),
                            ),
                    )
                }
            }
        }
    }
}

/** The stage: the exercise artwork, its name in large type and the set being performed. */
@Composable
private fun ExerciseHeader(execution: WorkoutExecution, onResumeSkipped: () -> Unit) {
    val exercise = execution.currentExercise ?: return
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ExerciseImage(
                exercise.imageUri,
                size = 92.dp,
                shape = RoundedCornerShape(28.dp),
                contentDescription = exercise.name,
                modifier = Modifier.border(1.dp, GymPulseTheme.extendedColors.hairline, RoundedCornerShape(28.dp)),
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                SlantTag(
                    "Série ${execution.currentSetIndex + 1}/${exercise.sets.size}",
                    containerColor = MaterialTheme.colorScheme.inverseSurface,
                    contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                )
                Spacer(Modifier.height(6.dp))
                AnimatedContent(
                    exercise.name,
                    transitionSpec = { (fadeIn() + slideInVertically { it / 3 }) togetherWith (fadeOut() + slideOutVertically { -it / 3 }) },
                    label = "exercise-name",
                ) { name ->
                    Text(name, style = MaterialTheme.typography.headlineMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                exercise.muscleGroups.takeIf { it.isNotEmpty() }?.let { muscles ->
                    Text(
                        muscles.take(3).joinToString(" · ") { it.label },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (exercise.loadMode == LoadMode.PER_IMPLEMENT) {
                    Spacer(Modifier.height(6.dp))
                    Pill("Charge par haltère")
                }
            }
        }
        if (exercise.notes.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                exercise.notes,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.7f))
                    .padding(12.dp),
            )
        }
        if (exercise.status == ExerciseStatus.SKIPPED) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onResumeSkipped, modifier = Modifier.fillMaxWidth()) { Text("Exercice passé · le reprendre") }
        }
    }
}

@Composable
private fun CompletionCard(execution: WorkoutExecution, time: State<Long>) {
    val record = GymPulseTheme.extendedColors.record
    val scale = remember { Animatable(0.5f) }
    LaunchedEffect(Unit) { scale.animateTo(1f, Motion.bouncy()) }
    GradientCard(contentPadding = PaddingValues(24.dp), glow = listOf(record, record, GymPulseTheme.extendedColors.heat.first())) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .scale(scale.value)
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(record, GymPulseTheme.extendedColors.heat.first()))),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Rounded.EmojiEvents, null, tint = GymPulseTheme.extendedColors.onHeat, modifier = Modifier.size(44.dp)) }
            Spacer(Modifier.height(16.dp))
            Text("Toutes les séries sont terminées !", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(
                "${execution.completedSetCount} séries en ${Formatters.duration(execution.elapsedMs(time.value))}. " +
                    "Ajoutez une série si besoin, ou consultez le récapitulatif.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun PausedOverlay(execution: WorkoutExecution, time: State<Long>, onResume: () -> Unit, onFinish: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.92f))
            .ambientGlow(listOf(MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.secondary), intensity = 0.6f, breathing = true)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .padding(32.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SlantTag("Pause", icon = Icons.Rounded.Pause, containerColor = MaterialTheme.colorScheme.tertiary, contentColor = MaterialTheme.colorScheme.onTertiary)
            Spacer(Modifier.height(16.dp))
            Text("Séance en pause", style = MaterialTheme.typography.headlineMedium)
            Text(
                Formatters.clock(execution.elapsedMs(time.value)),
                style = GymPulseTextStyles.Scoreboard,
            )
            Text(
                "Le chronomètre et le repos sont figés.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(32.dp))
            BigActionButton("Reprendre", onClick = onResume, icon = Icons.Rounded.PlayArrow)
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onFinish, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(20.dp)) { Text("Terminer la séance") }
        }
    }
}

private const val UNDO_WINDOW_MS = 5_000L

/** "Set 2 recorded · 12 × 30 kg — Undo", for the few seconds after a set is validated. */
@Composable
internal fun UndoSetBar(undo: CompletedSetUndo, unit: com.gympulse.app.domain.model.WeightUnit, onUndo: () -> Unit, modifier: Modifier = Modifier) {
    val draft = undo.draft
    val detail = if (undo.timed) {
        Formatters.seconds(draft.durationSeconds)
    } else {
        draft.weightKg?.takeIf { it > 0 }?.let { "${draft.repetitions} × ${Formatters.weight(it, unit)}" } ?: "${draft.repetitions} reps"
    }
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.inverseSurface)
            .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Check, null, tint = GymPulseTheme.extendedColors.success, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            "Série ${undo.setIndex + 1} validée · $detail",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.inverseOnSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onUndo) {
            Text("Annuler", color = MaterialTheme.colorScheme.inversePrimary, style = MaterialTheme.typography.labelLarge)
        }
    }
}

private const val CELEBRATION_MS = 4_500L

/** Gold banner dropped from the top the moment a set beats a personal record. */
@Composable
internal fun RecordBanner(record: com.gympulse.app.domain.model.PersonalRecord, unit: com.gympulse.app.domain.model.WeightUnit, onDismiss: () -> Unit) {
    val gold = GymPulseTheme.extendedColors.record
    val extended = GymPulseTheme.extendedColors
    val scale = remember { Animatable(0.6f) }
    LaunchedEffect(record) { scale.snapTo(0.6f); scale.animateTo(1f, Motion.bouncy()) }
    Row(
        Modifier
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 64.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(GymPulsePalette.Solar, extended.heat.last(), extended.heat[1])))
            .clickable(onClickLabel = "Fermer", onClick = onDismiss)
            .padding(16.dp)
            .semantics(mergeDescendants = true) {
                liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .scale(scale.value)
                .size(56.dp)
                .clip(CircleShape)
                .background(extended.onHeat.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Rounded.EmojiEvents, null, tint = extended.onHeat, modifier = Modifier.size(34.dp)) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Eyebrow("Nouveau record · ${record.type.label}", color = extended.onHeat)
            Text(formatRecordValue(record, unit), style = MaterialTheme.typography.headlineMedium.merge(TabularNumbers), color = extended.onHeat, maxLines = 1)
            Text(
                record.exerciseName + (record.previousValue?.let { " · avant ${formatRecordValue(record.copy(value = it, repetitions = null), unit)}" } ?: ""),
                style = MaterialTheme.typography.bodySmall,
                color = extended.onHeat.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** "Last time 3 × 12 at 30 kg: try 32.5 kg", with a one-tap apply. */
@Composable
internal fun LoadSuggestionCard(
    suggestion: com.gympulse.app.domain.stats.LoadSuggestion,
    unit: com.gympulse.app.domain.model.WeightUnit,
    perImplement: Boolean,
    onApply: () -> Unit,
) {
    val success = GymPulseTheme.extendedColors.success
    val suffix = if (perImplement) " / haltère" else ""
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(success.copy(alpha = 0.12f))
            .border(1.dp, success.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.AutoMirrored.Rounded.TrendingUp, null, tint = success)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "Tentez ${Formatters.weight(suggestion.weightKg, unit)}$suffix",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                "${suggestion.previousSets} × ${suggestion.repetitions} réussies à ${Formatters.weight(suggestion.previousWeightKg, unit)} la dernière fois",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TextButton(onClick = onApply) { Text("Appliquer", color = success, style = MaterialTheme.typography.labelLarge) }
    }
}
