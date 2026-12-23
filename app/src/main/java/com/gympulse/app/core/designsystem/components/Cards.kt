package com.gympulse.app.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingFlat
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gympulse.app.core.designsystem.theme.GymPulsePalette
import com.gympulse.app.core.designsystem.theme.GymPulseTextStyles
import com.gympulse.app.core.designsystem.theme.GymPulseTheme
import com.gympulse.app.core.designsystem.theme.Motion
import com.gympulse.app.core.util.label
import com.gympulse.app.domain.model.TrainingGoal

/**
 * Standard content card: flat surface outlined by a hairline (no shadow, which looks muddy on dark
 * backgrounds). Clickable cards sink slightly under the finger.
 */
@Composable
fun EvoCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    shape: Shape = RoundedCornerShape(24.dp),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.975f else 1f, Motion.snappy(), label = "card-scale")
    val clickModifier = if (onClick != null) {
        Modifier.clickable(interactionSource = interaction, indication = androidx.compose.material3.ripple(), role = Role.Button, onClick = onClick)
    } else {
        Modifier
    }
    Surface(
        modifier = modifier.scale(scale),
        shape = shape,
        color = color,
        border = border ?: BorderStroke(1.dp, GymPulseTheme.extendedColors.hairline),
    ) {
        Column(modifier = clickModifier.padding(contentPadding), content = content)
    }
}

/**
 * Hero card: a dark (or chalk) surface lit by a warm glow from its top corner, the signature of the
 * main content of a screen. Passing [colors] paints a linear gradient instead.
 */
@Composable
fun GradientCard(
    modifier: Modifier = Modifier,
    colors: List<Color>? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(24.dp),
    glow: List<Color> = GymPulseTheme.extendedColors.heat,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(30.dp)
    val extended = GymPulseTheme.extendedColors
    val base = MaterialTheme.colorScheme.surfaceContainer
    val glowAlpha = if (extended.isDark) 0.34f else 0.22f
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.98f else 1f, Motion.snappy(), label = "hero-scale")
    Box(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .then(
                if (colors != null) {
                    Modifier.background(Brush.linearGradient(colors))
                } else {
                    Modifier
                        .background(base)
                        .drawBehind {
                            drawRect(
                                Brush.radialGradient(
                                    listOf(glow.first().copy(alpha = glowAlpha), glow[glow.size / 2].copy(alpha = glowAlpha * 0.35f), Color.Transparent),
                                    center = Offset(size.width * 0.92f, size.height * 0.04f),
                                    radius = size.maxDimension * 0.85f,
                                ),
                            )
                            drawRect(
                                Brush.radialGradient(
                                    listOf(glow.last().copy(alpha = glowAlpha * 0.35f), Color.Transparent),
                                    center = Offset(0f, size.height),
                                    radius = size.maxDimension * 0.6f,
                                ),
                            )
                        }
                },
            )
            .border(1.dp, extended.hairline, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(interactionSource = interaction, indication = androidx.compose.material3.ripple(), role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            ),
    ) {
        Column(Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (actionLabel != null && onAction != null) {
            Row(
                Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onAction)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(actionLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            }
        }
    }
}

/** Small rounded label. */
@Composable
fun Pill(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (icon != null) Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(14.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = contentColor, maxLines = 1)
    }
}

@Composable
fun goalColor(goal: TrainingGoal): Color {
    val extended = GymPulseTheme.extendedColors
    return when (goal) {
        TrainingGoal.HYPERTROPHY -> MaterialTheme.colorScheme.primary
        TrainingGoal.STRENGTH_HYPERTROPHY -> extended.record
        TrainingGoal.STRENGTH -> MaterialTheme.colorScheme.tertiary
        TrainingGoal.ENDURANCE -> MaterialTheme.colorScheme.secondary
        TrainingGoal.CUSTOM -> if (extended.isDark) GymPulsePalette.Mint else GymPulsePalette.MintDeep
    }
}

@Composable
fun GoalBadge(goal: TrainingGoal, modifier: Modifier = Modifier) {
    val color = goalColor(goal)
    SlantTag(text = goal.label, modifier = modifier, containerColor = color.copy(alpha = 0.16f), contentColor = color)
}

/** Marks demonstration content, so that it is never mistaken for real user data. */
@Composable
fun DemoBadge(modifier: Modifier = Modifier) {
    Pill(
        text = "Démo",
        modifier = modifier,
        containerColor = GymPulseTheme.extendedColors.warning.copy(alpha = 0.16f),
        contentColor = GymPulseTheme.extendedColors.warning,
    )
}

/** Key figure with an optional trend compared with a previous value. */
@Composable
fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accent: Color = MaterialTheme.colorScheme.primary,
    trend: Double? = null,
    trendLabel: String? = null,
    supporting: String? = null,
) {
    EvoCard(modifier = modifier, contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(
                label.uppercase(),
                style = GymPulseTextStyles.Eyebrow,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            value,
            style = GymPulseTextStyles.Metric,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        // Accent underline: a short heat stroke that ties every metric to the identity.
        Spacer(Modifier.height(6.dp))
        Box(Modifier.width(22.dp).height(3.dp).clip(CircleShape).background(accent))
        if (trend != null || supporting != null) {
            Spacer(Modifier.height(8.dp))
            if (trend != null) TrendLabel(trend, label = trendLabel) else Text(
                supporting!!,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun TrendLabel(ratio: Double, modifier: Modifier = Modifier, label: String? = null) {
    val color = when {
        ratio > 0.005 -> GymPulseTheme.extendedColors.success
        ratio < -0.005 -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val icon = when {
        ratio > 0.005 -> Icons.AutoMirrored.Rounded.TrendingUp
        ratio < -0.005 -> Icons.AutoMirrored.Rounded.TrendingDown
        else -> Icons.AutoMirrored.Rounded.TrendingFlat
    }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier
                .clip(CircleShape)
                .background(color.copy(alpha = 0.14f))
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(3.dp))
            Text(com.gympulse.app.core.util.Formatters.percentChange(ratio), style = MaterialTheme.typography.labelMedium, color = color, maxLines = 1)
        }
        if (label != null) {
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Icon inside a tinted rounded square. */
@Composable
fun IconBadge(icon: ImageVector, modifier: Modifier = Modifier, tint: Color = MaterialTheme.colorScheme.primary, size: Dp = 40.dp) {
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(size / 3))
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.5f)) }
}

/** Selectable row used in lists of options (settings, pickers). */
@Composable
fun ListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 60.dp)
            .clip(RoundedCornerShape(18.dp))
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(16.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, content = trailing)
        }
    }
}
