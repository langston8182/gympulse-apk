package com.gympulse.app.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gympulse.app.core.designsystem.components.DemoBadge
import com.gympulse.app.core.designsystem.components.EvoCard
import com.gympulse.app.core.designsystem.components.ExerciseImage
import com.gympulse.app.core.designsystem.components.Eyebrow
import com.gympulse.app.core.designsystem.components.GoalBadge
import com.gympulse.app.core.designsystem.components.Pill
import com.gympulse.app.core.designsystem.theme.GymPulseTheme
import com.gympulse.app.core.designsystem.theme.Spacing
import com.gympulse.app.core.designsystem.theme.TabularNumbers
import com.gympulse.app.core.util.Formatters
import com.gympulse.app.core.util.label
import com.gympulse.app.domain.location.Compatibility
import com.gympulse.app.domain.model.WorkoutSession

/** Session summary card used by the sessions list, programs and the dashboard. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SessionCard(
    session: WorkoutSession,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compatibility: Compatibility? = null,
    lastPerformedAt: Long? = null,
    onStart: (() -> Unit)? = null,
    onToggleFavorite: (() -> Unit)? = null,
    leadingLabel: String? = null,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    EvoCard(modifier = modifier.fillMaxWidth(), onClick = onClick, contentPadding = PaddingValues(Spacing.lg)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ExerciseStack(session)
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                if (leadingLabel != null) {
                    Eyebrow(leadingLabel, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(2.dp))
                }
                Text(
                    session.name,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(Spacing.xs))
                Text(
                    "${session.exercises.size} exercices · ${session.totalSets} séries",
                    style = MaterialTheme.typography.bodySmall.merge(TabularNumbers),
                    color = muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (onToggleFavorite != null) {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (session.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = if (session.isFavorite) "Retirer des favoris" else "Ajouter aux favoris",
                        tint = if (session.isFavorite) GymPulseTheme.extendedColors.record else muted,
                    )
                }
            }
            if (onStart != null) {
                Spacer(Modifier.width(Spacing.xs))
                HeatPlayButton(contentDescription = "Démarrer ${session.name}", onClick = onStart)
            }
        }
        Spacer(Modifier.height(Spacing.md))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            GoalBadge(session.trainingGoal)
            if (session.isDemo) DemoBadge()
            Pill("~${Formatters.duration(session.estimatedDurationSeconds * 1000L)}", icon = Icons.Rounded.Schedule)
            if (compatibility != null && compatibility != Compatibility.UNKNOWN) CompatibilityPill(compatibility)
            if (lastPerformedAt != null) Pill(Formatters.relativeDay(lastPerformedAt), icon = Icons.Rounded.History)
        }
    }
}

@Composable
private fun ExerciseStack(session: WorkoutSession) {
    val items = session.exercises.take(3)
    Box(Modifier.width(64.dp).height(52.dp)) {
        items.forEachIndexed { index, item ->
            ExerciseImage(
                item.exercise.imageUri,
                size = 40.dp,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .offset(x = (index * 12).dp, y = (index * 6).dp)
                    .border(2.dp, MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(12.dp)),
            )
        }
    }
}

/** Circular play button filled with the heat gradient. */
@Composable
internal fun HeatPlayButton(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    enabled: Boolean = true,
) {
    val extended = GymPulseTheme.extendedColors
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .then(
                if (enabled) {
                    Modifier.background(Brush.linearGradient(extended.heat))
                } else {
                    Modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest)
                },
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Icons.Rounded.PlayArrow,
            contentDescription = null,
            tint = if (enabled) extended.onHeat else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(size * 0.55f),
        )
    }
}

@Composable
fun CompatibilityPill(compatibility: Compatibility, modifier: Modifier = Modifier) {
    val (color, icon) = when (compatibility) {
        Compatibility.LINKED, Compatibility.EQUIPMENT_MATCH -> GymPulseTheme.extendedColors.success to Icons.Rounded.CheckCircle
        Compatibility.INCOMPATIBLE -> GymPulseTheme.extendedColors.warning to Icons.Rounded.Warning
        Compatibility.UNKNOWN -> MaterialTheme.colorScheme.onSurfaceVariant to Icons.Rounded.CheckCircle
    }
    Pill(compatibility.label, modifier = modifier, icon = icon, containerColor = color.copy(alpha = 0.14f), contentColor = color)
}
