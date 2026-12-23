package com.gympulse.app.core.designsystem.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gympulse.app.core.designsystem.theme.GymPulseTextStyles
import com.gympulse.app.core.designsystem.theme.GymPulseTheme
import com.gympulse.app.core.designsystem.theme.Motion
import com.gympulse.app.core.designsystem.theme.SlantShape
import com.gympulse.app.core.designsystem.theme.Spacing

/** Small uppercase caption above a title. */
@Composable
fun Eyebrow(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Text(text.uppercase(), style = GymPulseTextStyles.Eyebrow, color = color, modifier = modifier, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/** Forward-leaning tag, the kinetic signature of the identity (goals, live states, highlights). */
@Composable
fun SlantTag(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
) {
    Row(
        modifier
            .clip(SlantShape(5.dp))
            .background(containerColor)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) Icon(icon, null, tint = contentColor, modifier = Modifier.size(13.dp))
        Text(text.uppercase(), style = GymPulseTextStyles.Eyebrow, color = contentColor, maxLines = 1)
    }
}

/** Tag painted with the heat gradient: "live", "suggested", "record". */
@Composable
fun HeatTag(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val extended = GymPulseTheme.extendedColors
    Row(
        modifier
            .clip(SlantShape(5.dp))
            .background(Brush.horizontalGradient(extended.heat))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) Icon(icon, null, tint = extended.onHeat, modifier = Modifier.size(13.dp))
        Text(text.uppercase(), style = GymPulseTextStyles.Eyebrow, color = extended.onHeat, maxLines = 1)
    }
}

/** Breathing dot that signals something live (running workout, detected place). */
@Composable
fun LiveDot(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary, size: Dp = 8.dp, animated: Boolean = true) {
    val reduce = GymPulseTheme.reduceMotion
    val transition = rememberInfiniteTransition(label = "live")
    val halo by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(1_400), RepeatMode.Restart), label = "live-halo")
    Box(
        modifier
            .size(size * 2.4f)
            .drawBehind {
                if (animated && !reduce) {
                    drawCircle(color.copy(alpha = 0.45f * (1f - halo)), radius = (size.toPx() / 2) * (1f + 1.4f * halo))
                }
                drawCircle(color, radius = size.toPx() / 2)
            },
    )
}

/**
 * Header of a top-level screen: caption, large condensed title and optional trailing actions.
 * The title is a heading for screen readers.
 */
@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    subtitle: String? = null,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = Spacing.gutter, end = Spacing.gutter, top = Spacing.lg, bottom = Spacing.sm),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(Modifier.weight(1f)) {
            if (eyebrow != null) {
                Eyebrow(eyebrow, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(4.dp))
            }
            Text(title, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() }, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, content = trailing)
    }
}

/**
 * Segmented control with an indicator that slides between options. Replaces tab rows on top-level
 * screens: it reads as one object and keeps the accent color for actions.
 */
@Composable
fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberEvoHaptics()
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(4.dp),
    ) {
        val segment = maxWidth / options.size.coerceAtLeast(1)
        val offset by animateDpAsState(segment * selectedIndex, Motion.snappy(), label = "segment-offset")
        Box(
            Modifier
                .offset(x = offset)
                .width(segment)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.inverseSurface),
        )
        Row(Modifier.fillMaxWidth().fillMaxHeight()) {
            options.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val alpha by animateFloatAsState(if (selected) 1f else 0.72f, label = "segment-alpha")
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .clickable(role = Role.Tab) {
                            if (!selected) haptics.tick()
                            onSelect(index)
                        }
                        .semantics {
                            this.selected = selected
                            role = Role.Tab
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp),
                    )
                }
            }
        }
    }
}

/** Thin progress bar painted with the heat gradient. */
@Composable
fun HeatBar(progress: Float, modifier: Modifier = Modifier, height: Dp = 6.dp, colors: List<Color> = GymPulseTheme.extendedColors.heat) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), Motion.gentle(), label = "heat-bar")
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
    ) {
        Box(
            Modifier
                .fillMaxWidth(animated)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(Brush.horizontalGradient(colors)),
        )
    }
}

/**
 * Soft light blobs behind a screen: warm for effort, cool for recovery. When [breathing] is on, the light
 * swells and fades at six breaths per minute (unless the user reduced animations).
 */
fun Modifier.ambientGlow(colors: List<Color>, intensity: Float = 0.5f, breathing: Boolean = false): Modifier = composed {
    val reduce = GymPulseTheme.reduceMotion
    val transition = rememberInfiniteTransition(label = "ambient")
    val breath by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(Motion.BREATH_MS / 2), RepeatMode.Reverse),
        label = "breath",
    )
    val level = if (breathing && !reduce) breath else 1f
    val animatedIntensity by animateFloatAsState(intensity, tween(Motion.LONG), label = "ambient-intensity")
    drawBehind {
        val alpha = animatedIntensity * level
        drawRect(
            Brush.radialGradient(
                listOf(colors.first().copy(alpha = 0.55f * alpha), Color.Transparent),
                center = Offset(size.width * 0.85f, -size.height * 0.02f),
                radius = size.width * (0.9f + 0.15f * level),
            ),
        )
        drawRect(
            Brush.radialGradient(
                listOf(colors.last().copy(alpha = 0.32f * alpha), Color.Transparent),
                center = Offset(size.width * 0.05f, size.height * 0.42f),
                radius = size.width * 0.8f,
            ),
        )
    }
}
