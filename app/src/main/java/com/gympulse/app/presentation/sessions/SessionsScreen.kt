package com.gympulse.app.presentation.sessions

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import com.gympulse.app.core.designsystem.components.dragHandle
import com.gympulse.app.core.designsystem.components.ReorderableListState
import com.gympulse.app.core.designsystem.components.rememberReorderableListState
import com.gympulse.app.core.designsystem.components.reorderableItem
import com.gympulse.app.domain.model.WorkoutSession
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material.icons.rounded.Check
import com.gympulse.app.core.designsystem.components.Eyebrow
import com.gympulse.app.core.designsystem.theme.Spacing
import com.gympulse.app.core.designsystem.theme.TabularNumbers
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.style.TextOverflow
import com.gympulse.app.core.designsystem.components.EvoCard
import com.gympulse.app.core.designsystem.components.GoalBadge
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.rounded.FilterAltOff
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gympulse.app.core.designsystem.components.EmptyState
import com.gympulse.app.core.designsystem.components.LoadingState
import com.gympulse.app.core.designsystem.components.PillSelector
import com.gympulse.app.core.designsystem.components.SectionHeader
import com.gympulse.app.domain.location.Compatibility
import com.gympulse.app.presentation.common.LocationSelectorChip
import com.gympulse.app.presentation.common.SessionCard
import com.gympulse.app.presentation.exercises.ExerciseLibraryContent
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import com.gympulse.app.core.designsystem.components.ScreenHeader
import com.gympulse.app.core.designsystem.components.SegmentedControl
import com.gympulse.app.presentation.programs.ProgramsContent
import com.gympulse.app.presentation.programs.ProgramsViewModel
import com.gympulse.app.presentation.exercises.ExerciseLibraryViewModel

/**
 * Everything the user plans, in one place: sessions, programs (cycles of sessions) and the exercise
 * library, switched with a segmented control. The creation button follows the selected segment.
 */
@Composable
fun SessionsScreen(
    onOpenProgram: (Long) -> Unit,
    onCreateProgram: () -> Unit,
    onOpenSession: (Long) -> Unit,
    onCreateSession: () -> Unit,
    onStartWorkout: (Long) -> Unit,
    onOpenExercise: (Long) -> Unit,
    onCreateExercise: () -> Unit,
    onManageLocations: () -> Unit,
    viewModel: SessionsViewModel = hiltViewModel(),
    libraryViewModel: ExerciseLibraryViewModel = hiltViewModel(),
    programsViewModel: ProgramsViewModel = hiltViewModel(),
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val libraryState by libraryViewModel.state.collectAsStateWithLifecycle()
    val programsState by programsViewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        floatingActionButton = {
            AnimatedContent(tab, transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.9f)) togetherWith fadeOut() }, label = "fab") { current ->
                ExtendedFloatingActionButton(
                    onClick = when (current) {
                        0 -> onCreateSession
                        1 -> onCreateProgram
                        else -> onCreateExercise
                    },
                    icon = { Icon(Icons.Rounded.Add, null) },
                    text = {
                        Text(
                            when (current) {
                                0 -> "Nouvelle séance"
                                1 -> "Nouveau programme"
                                else -> "Nouvel exercice"
                            },
                        )
                    },
                    containerColor = MaterialTheme.colorScheme.inverseSurface,
                    contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                )
            }
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            ScreenHeader(
                title = "Séances",
                eyebrow = "Planifier",
                trailing = { LocationSelectorChip(onManageLocations = onManageLocations) },
            )
            SegmentedControl(
                options = listOf("Séances ${state.totalCount}", "Programmes ${programsState.items.size}", "Exercices ${libraryState.totalCount}"),
                selectedIndex = tab,
                onSelect = { tab = it },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
            Spacer(Modifier.height(8.dp))
            AnimatedContent(
                targetState = tab,
                transitionSpec = {
                    val forward = targetState > initialState
                    (fadeIn() + slideInHorizontally { if (forward) it / 10 else -it / 10 }) togetherWith fadeOut()
                },
                label = "plans-tab",
            ) { current ->
                when (current) {
                    0 -> SessionsList(
                        state = state,
                        onFilter = viewModel::setFilter,
                        onOpenSession = onOpenSession,
                        onStartWorkout = onStartWorkout,
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onCreateSession = onCreateSession,
                        onReorder = viewModel::setReordering,
                        onSaveOrder = viewModel::saveOrder,
                    )
                    1 -> ProgramsContent(
                        state = programsState,
                        onOpenProgram = onOpenProgram,
                        onCreateProgram = onCreateProgram,
                        onStartWorkout = onStartWorkout,
                    )
                    else -> ExerciseLibraryContent(
                        state = libraryState,
                        viewModel = libraryViewModel,
                        onExerciseClick = { onOpenExercise(it.id) },
                        onCreateExercise = onCreateExercise,
                    )
                }
            }
        }
    }
}

@Composable
private fun SessionsList(
    state: SessionsState,
    onFilter: (SessionFilter) -> Unit,
    onOpenSession: (Long) -> Unit,
    onStartWorkout: (Long) -> Unit,
    onToggleFavorite: (com.gympulse.app.domain.model.WorkoutSession) -> Unit,
    onCreateSession: () -> Unit,
    onReorder: (Boolean) -> Unit,
    onSaveOrder: (List<Long>) -> Unit,
) {
    when {
        state.loading -> LoadingState()
        state.reordering -> ReorderList(state, onDone = { onReorder(false) }, onSaveOrder = onSaveOrder)
        state.totalCount == 0 -> EmptyState(
            icon = Icons.AutoMirrored.Rounded.EventNote,
            title = "Aucune séance",
            message = "Composez votre première séance : exercices, séries, charges et temps de repos.",
            actionLabel = "Créer une séance",
            onAction = onCreateSession,
        )
        else -> LazyColumn(
            contentPadding = PaddingValues(start = Spacing.gutter, end = Spacing.gutter, top = Spacing.xs, bottom = Spacing.dockClearance),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            item(key = "filters") {
                PillSelector(options = SessionFilter.entries, selected = state.filter, onSelect = onFilter, label = { it.label })
            }
            if (state.totalCount > 1) {
                item(key = "reorder") {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Eyebrow(
                            "${state.groups.sumOf { it.sessions.size }} séance(s) affichée(s)",
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { onReorder(true) }) {
                            Icon(Icons.Rounded.SwapVert, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Réorganiser mes séances")
                        }
                    }
                }
            }
            if (state.groups.isEmpty()) {
                item(key = "empty-filter") {
                    EmptyState(
                        icon = Icons.Rounded.FilterAltOff,
                        title = "Aucune séance pour ce filtre",
                        message = "Essayez un autre filtre.",
                        actionLabel = "Toutes les séances",
                        onAction = { onFilter(SessionFilter.ALL) },
                    )
                }
            }
            state.groups.forEach { group ->
                item(key = "header-${group.key}") {
                    SectionHeader(
                        group.title,
                        subtitle = if (group.isCurrent) "Lieu actuel · ${group.sessions.size} séance(s)" else "${group.sessions.size} séance(s)",
                        modifier = Modifier.padding(top = Spacing.sm),
                    )
                }
                items(group.sessions, key = { "${group.key}-${it.id}" }) { session ->
                    SessionCard(
                        session = session,
                        onClick = { onOpenSession(session.id) },
                        lastPerformedAt = state.lastPerformed[session.id],
                        onStart = { onStartWorkout(session.id) },
                        onToggleFavorite = { onToggleFavorite(session) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
            item(key = "spacer") { Spacer(Modifier.fillMaxWidth().height(Spacing.sm)) }
        }
    }
}

/** A row of the reorder screen: a place header, or a session of that place. */
private sealed interface ReorderRow {
    val key: String

    data class Header(val group: SessionGroup) : ReorderRow {
        override val key = "order-header-${group.key}"
    }

    data class Item(val groupKey: String, val session: WorkoutSession) : ReorderRow {
        override val key = "order-${groupKey}-${session.id}"
    }
}

private fun rowsOf(groups: List<SessionGroup>): List<ReorderRow> =
    groups.flatMap { group -> listOf<ReorderRow>(ReorderRow.Header(group)) + group.sessions.map { ReorderRow.Item(group.key, it) } }

/**
 * Every session, grouped by place, in the user's order. Drag the handle to move a session within its
 * place; the new order is saved when the finger is released (the sessions of the other places keep their
 * slots). Screen readers get "move up / down" actions.
 */
@Composable
private fun ReorderList(state: SessionsState, onDone: () -> Unit, onSaveOrder: (List<Long>) -> Unit) {
    val rows = remember(state.reorderGroups) { mutableStateListOf<ReorderRow>().apply { addAll(rowsOf(state.reorderGroups)) } }
    val listState = rememberLazyListState()
    val holder = remember { arrayOfNulls<ReorderableListState>(1) }

    fun groupKeyOf(key: Any?): String? = (rows.firstOrNull { it.key == key } as? ReorderRow.Item)?.groupKey

    fun save(groupKey: String) {
        val groupOrder = rows.filterIsInstance<ReorderRow.Item>().filter { it.groupKey == groupKey }.map { it.session.id }
        onSaveOrder(mergeGroupOrder(state.ordered.map { it.id }, groupOrder))
    }

    fun swap(from: Int, to: Int) {
        if (from in rows.indices && to in rows.indices) rows.add(to, rows.removeAt(from))
    }

    // Index 0 of the lazy list is the screen header.
    val reorder = rememberReorderableListState(
        listState,
        onMove = { from, to -> swap(from - 1, to - 1) },
        // A session only moves among the sessions of its own place.
        canMoveOver = { key -> groupKeyOf(key) != null && groupKeyOf(key) == groupKeyOf(holder[0]?.draggingKey) },
        onDragFinished = { },
    )
    holder[0] = reorder
    var draggedGroup by remember { mutableStateOf<String?>(null) }
    // Saved when the drag ends: the dragged key is cleared by then, so it is remembered here.
    val currentDragKey = reorder.draggingKey
    if (currentDragKey != null) draggedGroup = groupKeyOf(currentDragKey)
    LaunchedEffect(currentDragKey) {
        if (currentDragKey == null) draggedGroup?.let { save(it); draggedGroup = null }
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = Spacing.gutter, end = Spacing.gutter, top = Spacing.xs, bottom = Spacing.dockClearance),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        item(key = HEADER_KEY) {
            EvoCard(color = MaterialTheme.colorScheme.surfaceContainerHigh, contentPadding = PaddingValues(Spacing.lg)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Eyebrow("Mode réorganisation", color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(2.dp))
                        Text("Ordre des séances", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "Maintenez la poignée et glissez, lieu par lieu. Cet ordre est repris sur l'accueil.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(Spacing.md))
                    Button(
                        onClick = onDone,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.inverseSurface,
                            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                        ),
                    ) {
                        Icon(Icons.Rounded.Check, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Terminé")
                    }
                }
            }
        }
        items(rows, key = { it.key }) { row ->
            when (row) {
                is ReorderRow.Header -> SectionHeader(
                    row.group.title,
                    subtitle = if (row.group.isCurrent) "Lieu actuel" else null,
                    modifier = Modifier.padding(top = Spacing.md),
                )
                is ReorderRow.Item -> {
                    val siblings = rows.filterIsInstance<ReorderRow.Item>().filter { it.groupKey == row.groupKey }
                    val index = siblings.indexOf(row)
                    EvoCard(
                        modifier = Modifier
                            .reorderableItem(reorder, row.key)
                            .semantics {
                                customActions = listOf(
                                    CustomAccessibilityAction("Monter") {
                                        val at = rows.indexOf(row)
                                        if (index > 0) { swap(at, rows.indexOf(siblings[index - 1])); save(row.groupKey) }
                                        index > 0
                                    },
                                    CustomAccessibilityAction("Descendre") {
                                        val at = rows.indexOf(row)
                                        if (index < siblings.lastIndex) { swap(at, rows.indexOf(siblings[index + 1])); save(row.groupKey) }
                                        index < siblings.lastIndex
                                    },
                                )
                            },
                        contentPadding = PaddingValues(start = Spacing.lg, top = Spacing.md, end = Spacing.xs, bottom = Spacing.md),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                (index + 1).toString().padStart(2, '0'),
                                style = MaterialTheme.typography.titleLarge.merge(TabularNumbers),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.width(36.dp),
                            )
                            Column(Modifier.weight(1f)) {
                                Text(row.session.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(Spacing.xs))
                                GoalBadge(row.session.trainingGoal)
                            }
                            Icon(
                                Icons.Rounded.DragHandle,
                                contentDescription = "Déplacer ${row.session.name}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(48.dp).padding(12.dp).dragHandle(reorder, row.key),
                            )
                        }
                    }
                }
            }
        }
    }
}

private const val HEADER_KEY = "reorder-header"
