package com.gympulse.app.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.gympulse.app.core.designsystem.theme.GymPulseTheme
import kotlin.random.Random

private class Piece(val x: Float, val speed: Float, val drift: Float, val spin: Float, val size: Float, val color: Color, val delay: Float)

/**
 * One-shot burst of confetti in the identity colours, drawn on a canvas (no extra layout cost) and skipped
 * when the user reduced animations.
 */
@Composable
fun ConfettiBurst(modifier: Modifier = Modifier, pieces: Int = 70, colors: List<Color> = GymPulseTheme.extendedColors.heat + GymPulseTheme.extendedColors.record + GymPulseTheme.extendedColors.rest) {
    if (GymPulseTheme.reduceMotion) return
    val progress = remember { Animatable(0f) }
    val items = remember {
        val random = Random(42)
        List(pieces) {
            Piece(
                x = random.nextFloat(),
                speed = 0.6f + random.nextFloat() * 0.6f,
                drift = (random.nextFloat() - 0.5f) * 0.3f,
                spin = (random.nextFloat() - 0.5f) * 1_080f,
                size = 5f + random.nextFloat() * 7f,
                color = colors[random.nextInt(colors.size)],
                delay = random.nextFloat() * 0.25f,
            )
        }
    }
    LaunchedEffect(Unit) { progress.animateTo(1f, tween(2_600, easing = LinearEasing)) }
    Canvas(modifier) {
        val t = progress.value
        if (t >= 1f) return@Canvas
        items.forEach { piece ->
            val local = ((t - piece.delay) / (1f - piece.delay)).coerceIn(0f, 1f)
            if (local <= 0f) return@forEach
            val y = -20f + size.height * local * piece.speed * 1.2f
            val x = size.width * (piece.x + piece.drift * local)
            val alpha = (1f - local).coerceIn(0f, 1f)
            rotate(piece.spin * local, pivot = Offset(x, y)) {
                drawRect(piece.color.copy(alpha = alpha), topLeft = Offset(x, y), size = Size(piece.size * density / 2, piece.size * density))
            }
        }
    }
}
