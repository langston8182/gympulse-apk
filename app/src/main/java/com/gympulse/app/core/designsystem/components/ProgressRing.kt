package com.gympulse.app.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gympulse.app.core.designsystem.theme.GymPulseTheme
import kotlin.math.cos
import kotlin.math.sin

/**
 * Circular progress with content in the middle (rest countdown, workout progress, weekly goal).
 * Without an explicit [color] the arc is painted with the signature heat gradient; [gradient] paints any
 * other sweep. A bright dot marks the tip of the arc, like the hand of a stopwatch.
 */
@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 220.dp,
    strokeWidth: Dp = 14.dp,
    color: Color = Color.Unspecified,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    animate: Boolean = true,
    gradient: List<Color>? = null,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(if (animate) 600 else 0),
        label = "ring",
    )
    val colors = when {
        gradient != null -> gradient
        color != Color.Unspecified -> listOf(color, color)
        else -> GymPulseTheme.extendedColors.heat
    }
    val tip = colors.last()
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            val topLeft = Offset(inset, inset)
            drawArc(trackColor, startAngle = 0f, sweepAngle = 360f, useCenter = false, topLeft = topLeft, size = arcSize, style = Stroke(stroke))
            if (animated <= 0f) return@Canvas
            // The sweep gradient starts at 3 o'clock: rotate the canvas so that it starts at 12 o'clock.
            rotate(-90f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        0f to colors.first(),
                        (animated * 0.5f) to colors[colors.size / 2],
                        animated to colors.last(),
                        1f to colors.last(),
                    ),
                    startAngle = 0f,
                    sweepAngle = 360f * animated,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
                val radius = arcSize.width / 2
                val angle = Math.toRadians(360.0 * animated)
                val tipCenter = Offset(center.x + (radius * cos(angle)).toFloat(), center.y + (radius * sin(angle)).toFloat())
                drawCircle(tip.copy(alpha = 0.28f), radius = stroke * 0.95f, center = tipCenter)
                drawCircle(Color.White.copy(alpha = 0.9f), radius = stroke * 0.22f, center = tipCenter)
            }
        }
        content()
    }
}
