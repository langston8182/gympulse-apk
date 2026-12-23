package com.gympulse.app.presentation.sessions

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp
import com.gympulse.app.core.designsystem.components.Eyebrow
import com.gympulse.app.core.designsystem.theme.GymPulseTextStyles
import com.gympulse.app.core.designsystem.theme.Spacing
import com.gympulse.app.core.designsystem.theme.TabularNumbers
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.gympulse.app.core.designsystem.components.BigActionButton
import com.gympulse.app.core.designsystem.components.ConfirmDialog
import com.gympulse.app.core.designsystem.components.DemoBadge
import com.gympulse.app.core.designsystem.components.EmptyState
import com.gympulse.app.core.designsystem.components.EvoCard
import com.gympulse.app.core.designsystem.components.EvoTopBar
import com.gympulse.app.core.designsystem.components.ExerciseImage
import com.gympulse.app.core.designsystem.components.GoalBadge
import com.gympulse.app.core.designsystem.components.GradientCard
import com.gympulse.app.core.designsystem.components.LoadingState
import com.gympulse.app.core.designsystem.components.LocalWeightUnit
import com.gympulse.app.core.designsystem.components.Pill
import com.gympulse.app.core.designsystem.components.SectionHeader
import com.gympulse.app.core.designsystem.theme.GymPulseTheme
import com.gympulse.app.core.navigation.SessionDetailRoute
import com.gympulse.app.core.util.Formatters
import com.gympulse.app.core.util.label
import com.gympulse.app.domain.location.SessionCompatibility
import com.gympulse.app.domain.location.SessionRecommender
import com.gympulse.app.domain.model.ExercisePerformance
import com.gympulse.app.domain.model.TrainingLocation
import com.gympulse.app.domain.model.TrainingProgram
import com.gympulse.app.domain.model.WorkoutSession
import com.gympulse.app.domain.repository.LocationRepository
import com.gympulse.app.domain.repository.ProgramRepository
import com.gympulse.app.domain.repository.ProgressRepository
import com.gympulse.app.domain.repository.SessionRepository
import com.gympulse.app.domain.repository.WorkoutRepository
import com.gympulse.app.presentation.common.CompatibilityPill
import com.gympulse.app.presentation.common.SetFormat
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SessionDetailState(
    val loading: Boolean = true,
    val session: WorkoutSession? = null,
    val lastPerformances: Map<Long, ExercisePerformance> = emptyMap(),
    val lastPerformedAt: Long? = null,
    val timesPerformed: Int = 0,
    val programs: List<TrainingProgram> = emptyList(),
    val locations: List<TrainingLocation> = emptyList(),
    val compatibility: SessionCompatibility? = null,
)

@HiltViewModel
class SessionDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val sessionRepository: SessionRepository,
    progressRepository: ProgressRepository,
    workoutRepository: WorkoutRepository,
    programRepository: ProgramRepository,
    locationRepository: LocationRepository,
) : ViewModel() {
    private val sessionId = savedStateHandle.toRoute<SessionDetailRoute>().sessionId

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<SessionDetailState> = combine(
        sessionRepository.observeSession(sessionId),
        sessionRepository.observeSession(sessionId).map { it?.let { s -> s.compatibleLocationIds to s.trainingGoal } }.distinctUntilChanged()
            .flatMapLatest { scope ->
                progressRepository.observeLastPerformances(scope?.first.orEmpty(), sessionId, scope?.second).onStart { emit(emptyMap()) }
            },
        workoutRepository.observeHistory().onStart { emit(emptyList()) },
        combine(programRepository.observePrograms(), locationRepository.observeLocations(), ::Pair),
        locationRepository.context,
    ) { session, last, history, (programs, locations), context ->
        val performed = history.filter { it.sessionId == sessionId }
        SessionDetailState(
            loading = false,
            session = session,
            lastPerformances = last,
            lastPerformedAt = performed.maxOfOrNull { it.startedAt },
            timesPerformed = performed.size,
            programs = programs.filter { program -> program.sessions.any { it.id == sessionId } },
            locations = locations.filter { session != null && it.id in session.compatibleLocationIds },
            compatibility = session?.let { s -> context.location?.let { SessionRecommender.compatibility(s, it) } },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SessionDetailState())

    fun toggleFavorite() {
        val session = state.value.session ?: return
        viewModelScope.launch { sessionRepository.setFavorite(session.id, !session.isFavorite) }
    }

    fun delete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            sessionRepository.deleteSession(sessionId)
            onDeleted()
        }
    }
}

@Composable
fun SessionDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onDuplicate: (Long) -> Unit,
    onStartWorkout: (Long) -> Unit,
    onOpenExercise: (Long) -> Unit,
    viewModel: SessionDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val unit = LocalWeightUnit.current
    var menu by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    val session = state.session
    val listState = rememberLazyListState()
    val heroVisible by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }

    Scaffold(
        topBar = {
            EvoTopBar(
                title = if (heroVisible) "Séance" else session?.name ?: "Séance",
                onBack = onBack,
                actions = {
                    if (session != null) {
                        IconButton(onClick = viewModel::toggleFavorite) {
                            Icon(
                                if (session.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = if (session.isFavorite) "Retirer des favoris" else "Ajouter aux favoris",
                                tint = if (session.isFavorite) GymPulseTheme.extendedColors.record else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        IconButton(onClick = { onEdit(session.id) }) { Icon(Icons.Rounded.Edit, contentDescription = "Modifier la séance") }
                        Box {
                            IconButton(onClick = { menu = true }) { Icon(Icons.Rounded.MoreVert, contentDescription = "Plus d'actions") }
                            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                DropdownMenuItem(
                                    text = { Text("Dupliquer") },
                                    leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) },
                                    onClick = { menu = false; onDuplicate(session.id) },
                                )
                                DropdownMenuItem(
                                    text = { Text("Supprimer", color = MaterialTheme.colorScheme.error) },
                                    leadingIcon = { Icon(Icons.Rounded.Delete, null, tint = MaterialTheme.colorScheme.error) },
                                    onClick = { menu = false; confirmDelete = true },
                                )
                            }
                        }
                    }
                },
            )
        },
        bottomBar = {
            AnimatedVisibility(
                visible = session != null && session.exercises.isNotEmpty() && !heroVisible,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
            ) {
                if (session != null) {
                    Surface(color = MaterialTheme.colorScheme.background) {
                        Box(Modifier.navigationBarsPadding().padding(horizontal = Spacing.gutter, vertical = Spacing.md)) {
                            BigActionButton("Démarrer la séance", onClick = { onStartWorkout(session.id) }, icon = Icons.Rounded.PlayArrow)
                        }
                    }
                }
            }
        },
    ) { padding ->
        when {
            state.loading -> LoadingState(Modifier.padding(padding))
            session == null -> EmptyState(
                icon = Icons.AutoMirrored.Rounded.EventNote,
                title = "Séance introuvable",
                message = "Elle a peut-être été supprimée.",
                actionLabel = "Retour",
                onAction = onBack,
                modifier = Modifier.padding(padding),
            )
            else -> LazyColumn(
                state = listState,
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(start = Spacing.gutter, end = Spacing.gutter, top = Spacing.sm, bottom = Spacing.xxxl),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                item(key = "header") { SessionHeader(state, session, onStart = { onStartWorkout(session.id) }) }
                item(key = "exercises-header") {
                    SectionHeader("Exercices", subtitle = "${session.exercises.size} exercices · ${session.totalSets} séries", modifier = Modifier.padding(top = Spacing.md))
                }
                if (session.exercises.isEmpty()) {
                    item(key = "empty") {
                        EmptyState(
                            icon = Icons.Rounded.Edit,
                            title = "Séance vide",
                            message = "Ajoutez des exercices pour pouvoir la démarrer.",
                            actionLabel = "Ajouter des exercices",
                            onAction = { onEdit(session.id) },
                        )
                    }
                }
                itemsIndexed(session.exercises, key = { _, item -> item.id.takeIf { it != 0L } ?: item.order }) { index, item ->
                    val last = state.lastPerformances[item.exerciseId]
                    ExerciseRowCard(
                        index = index,
                        imageUri = item.exercise.imageUri,
                        name = item.exercise.name,
                        targets = SetFormat.targetsSummary(item.sets, item.exercise.type, unit) +
                            SetFormat.loadSuffix(item.exercise.loadMode).takeIf { item.sets.any { it.targetWeightKg != null } }.orEmpty(),
                        rest = "Repos ${Formatters.seconds(item.restDurationSeconds)}",
                        notes = item.notes,
                        last = last?.let {
                            "Dernière fois (${Formatters.relativeDay(it.date).lowercase()}) : ${SetFormat.performedSummary(it.sets, it.type, unit)}"
                        },
                        onClick = { onOpenExercise(item.exerciseId) },
                    )
                }
            }
        }
    }

    if (confirmDelete && session != null) {
        ConfirmDialog(
            title = "Supprimer « ${session.name} » ?",
            message = "La séance sera retirée de vos programmes. Les entraînements déjà réalisés restent dans votre historique.",
            confirmLabel = "Supprimer",
            destructive = true,
            onConfirm = {
                confirmDelete = false
                viewModel.delete(onBack)
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
private fun SessionHeader(state: SessionDetailState, session: WorkoutSession, onStart: () -> Unit) {
    GradientCard(Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            GoalBadge(session.trainingGoal)
            if (session.isDemo) DemoBadge()
            Spacer(Modifier.weight(1f))
            state.compatibility?.let { CompatibilityPill(it.compatibility) }
        }
        Spacer(Modifier.height(Spacing.lg))
        Eyebrow("Séance")
        Spacer(Modifier.height(Spacing.xs))
        Text(session.name, style = MaterialTheme.typography.displaySmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
        if (session.description.isNotBlank()) {
            Spacer(Modifier.height(Spacing.sm))
            Text(session.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(Spacing.xl))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            HeaderStat("${session.exercises.size}", "Exercices", Modifier.weight(1f))
            HeaderDivider()
            HeaderStat("${session.totalSets}", "Séries", Modifier.weight(1f))
            HeaderDivider()
            HeaderStat("~${Formatters.duration(session.estimatedDurationSeconds * 1000L)}", "Durée", Modifier.weight(1.3f))
            HeaderDivider()
            HeaderStat("${state.timesPerformed}", "Fois", Modifier.weight(1f))
        }
        if (state.lastPerformedAt != null || state.locations.isNotEmpty() || state.programs.isNotEmpty()) {
            Spacer(Modifier.height(Spacing.lg))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                state.lastPerformedAt?.let { Pill("Dernière : ${Formatters.relativeDay(it).lowercase()}", icon = Icons.Rounded.History) }
                state.locations.forEach { Pill(it.name, icon = Icons.Rounded.Place) }
                state.programs.forEach { Pill(it.name, icon = Icons.AutoMirrored.Rounded.EventNote) }
            }
        }
        state.compatibility?.missingEquipment?.takeIf { it.isNotEmpty() }?.let { missing ->
            Spacer(Modifier.height(Spacing.sm))
            Text(
                "Matériel manquant ici : ${missing.joinToString { it.label }}",
                style = MaterialTheme.typography.bodySmall,
                color = GymPulseTheme.extendedColors.warning,
            )
        }
        if (session.exercises.isNotEmpty()) {
            Spacer(Modifier.height(Spacing.xl))
            BigActionButton("Démarrer la séance", onClick = onStart, icon = Icons.Rounded.PlayArrow)
        }
    }
}

@Composable
private fun HeaderStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = GymPulseTextStyles.Metric.copy(fontSize = 26.sp, lineHeight = 28.sp), maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(label.uppercase(), style = GymPulseTextStyles.Eyebrow, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}

@Composable
private fun HeaderDivider() {
    Box(Modifier.width(1.dp).height(32.dp).background(GymPulseTheme.extendedColors.hairline))
}

@Composable
private fun ExerciseRowCard(
    index: Int,
    imageUri: String?,
    name: String,
    targets: String,
    rest: String,
    notes: String,
    last: String?,
    onClick: () -> Unit,
) {
    EvoCard(onClick = onClick, contentPadding = PaddingValues(Spacing.lg)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                (index + 1).toString().padStart(2, '0'),
                style = MaterialTheme.typography.titleLarge.merge(TabularNumbers),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.width(34.dp),
            )
            ExerciseImage(imageUri, size = 52.dp)
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(targets, style = MaterialTheme.typography.bodyMedium.merge(TabularNumbers), fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Timer, null, Modifier.size(14.dp), tint = GymPulseTheme.extendedColors.rest)
                    Spacer(Modifier.width(Spacing.xs))
                    Text(rest, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (notes.isNotBlank()) {
            Spacer(Modifier.height(Spacing.sm))
            Text(notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (last != null) {
            Spacer(Modifier.height(Spacing.md))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.History, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(Spacing.sm))
                Text(last, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
