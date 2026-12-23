package com.gympulse.app.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.gympulse.app.domain.model.ThemeMode

val GymPulseShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

@Composable
fun GymPulseTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val context = LocalContext.current
    val dynamic = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = when {
        dynamic -> if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> DarkColors
        else -> LightColors
    }
    val base = if (dark) DarkExtendedColors else LightExtendedColors
    // With Material You, the signature gradients follow the wallpaper too, so that the app stays coherent.
    val extended = if (dynamic) {
        base.copy(
            heat = listOf(colorScheme.primary, colorScheme.primary, colorScheme.tertiary),
            onHeat = colorScheme.onPrimary,
            glacier = listOf(colorScheme.secondary, colorScheme.secondary, colorScheme.tertiary),
            rest = colorScheme.secondary,
        )
    } else {
        base
    }
    CompositionLocalProvider(
        LocalExtendedColors provides extended,
        LocalReduceMotion provides rememberSystemReduceMotion(),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GymPulseTypography,
            shapes = GymPulseShapes,
            content = content,
        )
    }
}

object GymPulseTheme {
    val extendedColors: GymPulseExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalExtendedColors.current

    val reduceMotion: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalReduceMotion.current
}
