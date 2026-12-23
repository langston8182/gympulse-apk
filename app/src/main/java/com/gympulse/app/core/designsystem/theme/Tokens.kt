package com.gympulse.app.core.designsystem.theme

import android.provider.Settings
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** 4 dp grid. Screens use [gutter] on their sides; cards use [lg] inside. */
object Spacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp
    val huge = 48.dp
    val gutter = 20.dp

    /** Room left at the bottom of scrolling screens so that the floating dock never hides content. */
    val dockClearance = 112.dp

    /** Readable width of a column of content on tablets and unfolded foldables. */
    val maxContentWidth = 720.dp
}

/** Motion vocabulary: springs for things the finger moves, tweens for things that appear. */
object Motion {
    fun <T> snappy(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
    fun <T> bouncy(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow)
    fun <T> gentle(durationMs: Int = 420): FiniteAnimationSpec<T> = tween(durationMs, easing = FastOutSlowInEasing)

    const val SHORT = 180
    const val MEDIUM = 320
    const val LONG = 520

    /** One breath in and out at six breaths per minute, the pace used to calm down during rests. */
    const val BREATH_MS = 10_000
}

/**
 * True when the user switched animations off in the system settings. Decorative loops (breathing glow,
 * shimmer, pulses) stop; transitions that carry meaning stay but shorten.
 */
val LocalReduceMotion = staticCompositionLocalOf { false }

@Composable
fun rememberSystemReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching { Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }.getOrDefault(false)
    }
}

/**
 * Parallelogram leaning forward: the "kinetic" signature of the identity, used for tags and live badges.
 * [slant] is the horizontal offset of the top edge.
 */
class SlantShape(private val slant: androidx.compose.ui.unit.Dp = 6.dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val offset = with(density) { slant.toPx() }.coerceAtMost(size.width / 3)
        val path = Path().apply {
            moveTo(offset, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width - offset, size.height)
            lineTo(0f, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}
