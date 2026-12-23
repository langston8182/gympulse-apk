package com.gympulse.app.presentation.programs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.sp
import com.gympulse.app.core.designsystem.components.Eyebrow
import com.gympulse.app.core.designsystem.theme.GymPulseTextStyles
import com.gympulse.app.core.designsystem.theme.GymPulseTheme
import com.gympulse.app.core.designsystem.theme.Spacing
import com.gympulse.app.presentation.common.HeatPlayButton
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gympulse.app.core.designsystem.components.BigActionButton
import com.gympulse.app.core.designsystem.components.ConfirmDialog
import com.gympulse.app.core.designsystem.components.DemoBadge
import com.gympulse.app.core.designsystem.components.EmptyState
import com.gympulse.app.core.designsystem.components.EvoCard
import com.gympulse.app.core.designsystem.components.EvoTopBar
import com.gympulse.app.core.designsystem.components.GoalBadge
import com.gympulse.app.core.designsystem.components.GradientCard
import com.gympulse.app.core.designsystem.components.LoadingState
import com.gympulse.app.core.designsystem.components.Pill
import com.gympulse.app.core.designsystem.components.SectionHeader
import com.gympulse.app.core.util.Formatters
import com.gympulse.app.presentation.common.SessionCard

/** Programs segment of the plans screen: cycles of sessions, each with its next session ready to start. */
@Composable
fun ProgramsContent(
    state: ProgramsState,
    onOpenProgram: (Long) -> Unit,
    onCreateProgram: () -> Unit,
    onStartWorkout: (Long) -> Unit,
) {
    when {
        state.loading -> LoadingState()
        state.items.isEmpty() -> EmptyState(
            icon = Icons.Rounded.CalendarMonth,
            title = "Aucun programme",
            message = "Regroupez plusieurs séances (par exemple Push, Pull, Legs) dans un programme : GymPulse propose toujours la suivante.",
            actionLabel = "Créer un programme",
            onAction = onCreateProgram,
        )
        else -> LazyColumn(
            contentPadding = PaddingValues(start = Spacing.gutter, end = Spacing.gutter, top = Spacing.xs, bottom = Spacing.dockClearance),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            item(key = "intro") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Autorenew, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(Spacing.sm))
                    Text(
                        "Enchaînez vos séances selon un cycle : GymPulse propose toujours la suivante.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(state.items, key = { it.program.id }) { item ->
                ProgramCard(item, onOpen = { onOpenProgram(item.program.id) }, onStart = onStartWorkout, modifier = Modifier.animateItem())
            }
        }
    }
}

@Composable
private fun ProgramCard(item: ProgramItem, onOpen: () -> Unit, onStart: (Long) -> Unit, modifier: Modifier) {
    val program = item.program
    val nextIndex = item.nextSession?.let { next -> program.sessions.indexOfFirst { it.id == next.id } } ?: -1
    EvoCard(modifier = modifier.fillMaxWidth(), onClick = onOpen, contentPadding = PaddingValues(Spacing.xl)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            GoalBadge(program.goal)
            if (program.isDemo) DemoBadge()
            Spacer(Modifier.weight(1f))
            Eyebrow("${program.sessions.size} séance(s)")
        }
        Spacer(Modifier.height(Spacing.md))
        Text(program.name, style = MaterialTheme.typography.headlineSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
        if (program.description.isNotBlank()) {
            Spacer(Modifier.height(Spacing.xs))
            Text(program.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        if (program.sessions.isNotEmpty()) {
            Spacer(Modifier.height(Spacing.lg))
            CycleStrip(count = program.sessions.size, nextIndex = nextIndex)
            Spacer(Modifier.height(Spacing.sm))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                program.sessions.forEachIndexed { index, session ->
                    if (index == nextIndex) {
                        Pill(
                            "${index + 1}. ${session.name}",
                            containerColor = MaterialTheme.colorScheme.inverseSurface,
                            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                        )
                    } else {
                        Pill("${index + 1}. ${session.name}")
                    }
                }
                item.locationNames.forEach { Pill(it, icon = Icons.Rounded.Place) }
            }
        } else if (item.locationNames.isNotEmpty()) {
            Spacer(Modifier.height(Spacing.md))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                item.locationNames.forEach { Pill(it, icon = Icons.Rounded.Place) }
            }
        }
        item.nextSession?.let { next ->
            Spacer(Modifier.height(Spacing.lg))
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                Row(Modifier.fillMaxWidth().padding(start = Spacing.lg, end = Spacing.md, top = Spacing.md, bottom = Spacing.md), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Eyebrow("Prochaine séance", color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(2.dp))
                        Text(next.name, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        item.lastPerformedAt?.let {
                            Text("Dernière séance ${Formatters.relativeDay(it).lowercase()}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.width(Spacing.md))
                    HeatPlayButton(
                        contentDescription = "Démarrer ${next.name}",
                        onClick = { onStart(next.id) },
                        enabled = next.exercises.isNotEmpty(),
                        size = 52.dp,
                    )
                }
            }
        }
    }
}

/** One segment per session of the cycle; the next session to train glows with the heat gradient. */
@Composable
private fun CycleStrip(count: Int, nextIndex: Int, modifier: Modifier = Modifier) {
    val heat = GymPulseTheme.extendedColors.heat
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(count) { index ->
            Box(
                Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .then(
                        if (index == nextIndex) {
                            Modifier.background(Brush.horizontalGradient(heat))
                        } else {
                            Modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        },
                    ),
            )
        }
    }
}

@Composable
fun ProgramDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onOpenSession: (Long) -> Unit,
    onStartWorkout: (Long) -> Unit,
    viewModel: ProgramDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }
    val program = state.program
    val listState = rememberLazyListState()
    val heroVisible by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }
    Scaffold(
        topBar = {
            EvoTopBar(
                title = if (heroVisible) "Programme" else program?.name ?: "Programme",
                onBack = onBack,
                actions = {
                    if (program != null) {
                        IconButton(onClick = { onEdit(program.id) }) { Icon(Icons.Rounded.Edit, contentDescription = "Modifier le programme") }
                        IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Rounded.Delete, contentDescription = "Supprimer le programme") }
                    }
                },
            )
        },
        bottomBar = {
            val next = state.nextSession
            AnimatedVisibility(
                visible = next != null && next.exercises.isNotEmpty() && !heroVisible,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
            ) {
                if (next != null) {
                    Surface(color = MaterialTheme.colorScheme.background) {
                        Box(Modifier.navigationBarsPadding().padding(horizontal = Spacing.gutter, vertical = Spacing.md)) {
                            BigActionButton("Démarrer · ${next.name}", onClick = { onStartWorkout(next.id) }, icon = Icons.Rounded.PlayArrow)
                        }
                    }
                }
            }
        },
    ) { padding ->
        when {
            state.loading -> LoadingState(Modifier.padding(padding))
            program == null -> EmptyState(
                icon = Icons.Rounded.CalendarMonth,
                title = "Programme introuvable",
                message = "Il a peut-être été supprimé.",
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
                item(key = "header") {
                    val next = state.nextSession
                    val nextIndex = next?.let { n -> program.sessions.indexOfFirst { it.id == n.id } } ?: -1
                    GradientCard(Modifier.fillMaxWidth()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GoalBadge(program.goal)
                            if (program.isDemo) DemoBadge()
                        }
                        Spacer(Modifier.height(Spacing.lg))
                        Eyebrow("Programme")
                        Spacer(Modifier.height(Spacing.xs))
                        Text(program.name, style = MaterialTheme.typography.displaySmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        if (program.description.isNotBlank()) {
                            Spacer(Modifier.height(Spacing.sm))
                            Text(program.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(Spacing.xl))
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            HeroFigure("${program.sessions.size}", "Séances", Modifier.weight(1f))
                            Box(Modifier.width(1.dp).height(32.dp).background(GymPulseTheme.extendedColors.hairline))
                            HeroFigure(
                                Formatters.duration(program.sessions.sumOf { it.estimatedDurationSeconds } * 1000L),
                                "Par cycle",
                                Modifier.weight(1.4f),
                            )
                            if (nextIndex >= 0) {
                                Box(Modifier.width(1.dp).height(32.dp).background(GymPulseTheme.extendedColors.hairline))
                                HeroFigure("J${nextIndex + 1}", "Prochain", Modifier.weight(1f))
                            }
                        }
                        if (program.sessions.isNotEmpty()) {
                            Spacer(Modifier.height(Spacing.lg))
                            CycleStrip(count = program.sessions.size, nextIndex = nextIndex)
                        }
                        if (state.locations.isNotEmpty()) {
                            Spacer(Modifier.height(Spacing.lg))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                state.locations.forEach { Pill(it.name, icon = Icons.Rounded.Place) }
                            }
                        }
                        if (next != null && next.exercises.isNotEmpty()) {
                            Spacer(Modifier.height(Spacing.xl))
                            BigActionButton("Démarrer · ${next.name}", onClick = { onStartWorkout(next.id) }, icon = Icons.Rounded.PlayArrow)
                        }
                    }
                }
                item(key = "sessions-header") {
                    SectionHeader("Séances du cycle", subtitle = "Dans l'ordre d'enchaînement", modifier = Modifier.padding(top = Spacing.md))
                }
                if (program.sessions.isEmpty()) {
                    item(key = "empty") {
                        EmptyState(
                            icon = Icons.Rounded.Schedule,
                            title = "Programme vide",
                            message = "Ajoutez des séances à ce programme.",
                            actionLabel = "Modifier",
                            onAction = { onEdit(program.id) },
                        )
                    }
                }
                itemsIndexed(program.sessions, key = { _, session -> session.id }) { index, session ->
                    val isNext = state.nextSession?.id == session.id
                    SessionCard(
                        session = session,
                        onClick = { onOpenSession(session.id) },
                        lastPerformedAt = state.lastPerformed[session.id],
                        onStart = { onStartWorkout(session.id) },
                        leadingLabel = "Jour ${index + 1}" + if (isNext) " · prochaine séance" else "",
                    )
                }
                item(key = "hint") {
                    Row(Modifier.padding(top = Spacing.xs, start = Spacing.xs, end = Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.History, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "La prochaine séance suit la dernière séance du programme que vous avez réalisée.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
    if (confirmDelete && program != null) {
        ConfirmDialog(
            title = "Supprimer « ${program.name} » ?",
            message = "Le programme sera supprimé. Ses séances et votre historique sont conservés.",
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
private fun HeroFigure(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = GymPulseTextStyles.Metric.copy(fontSize = 26.sp, lineHeight = 28.sp), maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Eyebrow(label)
    }
}
