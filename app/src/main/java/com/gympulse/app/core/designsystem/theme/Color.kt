package com.gympulse.app.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * "Heat & Chalk" identity: effort is warm (Ember → Blaze → Solar), recovery is cool (Glacier).
 * Dark mode sits on Obsidian, light mode on Chalk, the white powder of the gym.
 */
object GymPulsePalette {
    val Ember = Color(0xFFFF5F2E)
    val EmberDeep = Color(0xFFC9380E)
    val Blaze = Color(0xFFFF8A2B)
    val Solar = Color(0xFFFFC23D)
    val SolarDeep = Color(0xFF9A6500)
    val Glacier = Color(0xFF55D3F5)
    val GlacierDeep = Color(0xFF00708F)
    val Ultra = Color(0xFFA594FF)
    val UltraDeep = Color(0xFF5A45D1)
    val Mint = Color(0xFF3DDC97)
    val MintDeep = Color(0xFF0B7F4F)
    val Rose = Color(0xFFFF4F6F)
    val RoseDeep = Color(0xFFBE1E3C)
    val Obsidian = Color(0xFF0C0B0E)
    val Chalk = Color(0xFFF5F3EF)
    val Ink = Color(0xFF141317)
}

val DarkColors: ColorScheme = darkColorScheme(
    primary = GymPulsePalette.Ember,
    onPrimary = Color(0xFF1C0700),
    primaryContainer = Color(0xFF3D1607),
    onPrimaryContainer = Color(0xFFFFD6C6),
    inversePrimary = GymPulsePalette.EmberDeep,
    secondary = GymPulsePalette.Glacier,
    onSecondary = Color(0xFF00212B),
    secondaryContainer = Color(0xFF0B3340),
    onSecondaryContainer = Color(0xFFBDEFFF),
    tertiary = GymPulsePalette.Ultra,
    onTertiary = Color(0xFF170D4D),
    tertiaryContainer = Color(0xFF2B2363),
    onTertiaryContainer = Color(0xFFE3DEFF),
    error = GymPulsePalette.Rose,
    onError = Color(0xFF3B0010),
    errorContainer = Color(0xFF4F1222),
    onErrorContainer = Color(0xFFFFD9DE),
    background = GymPulsePalette.Obsidian,
    onBackground = Color(0xFFF3F1EE),
    surface = GymPulsePalette.Obsidian,
    onSurface = Color(0xFFF3F1EE),
    surfaceVariant = Color(0xFF221F26),
    onSurfaceVariant = Color(0xFFA19DA8),
    surfaceTint = GymPulsePalette.Ember,
    inverseSurface = Color(0xFFF3F1EE),
    inverseOnSurface = GymPulsePalette.Ink,
    outline = Color(0xFF423E48),
    outlineVariant = Color(0xFF26232B),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF34313A),
    surfaceDim = GymPulsePalette.Obsidian,
    surfaceContainerLowest = Color(0xFF070609),
    surfaceContainerLow = Color(0xFF121115),
    surfaceContainer = Color(0xFF17161B),
    surfaceContainerHigh = Color(0xFF1F1D23),
    surfaceContainerHighest = Color(0xFF29272E),
)

val LightColors: ColorScheme = lightColorScheme(
    primary = GymPulsePalette.EmberDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDDD0),
    onPrimaryContainer = Color(0xFF3A0B00),
    inversePrimary = GymPulsePalette.Ember,
    secondary = GymPulsePalette.GlacierDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC6EEFB),
    onSecondaryContainer = Color(0xFF001F29),
    tertiary = GymPulsePalette.UltraDeep,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE4DFFF),
    onTertiaryContainer = Color(0xFF170A57),
    error = GymPulsePalette.RoseDeep,
    onError = Color.White,
    errorContainer = Color(0xFFFFD9DE),
    onErrorContainer = Color(0xFF400010),
    background = GymPulsePalette.Chalk,
    onBackground = GymPulsePalette.Ink,
    surface = GymPulsePalette.Chalk,
    onSurface = GymPulsePalette.Ink,
    surfaceVariant = Color(0xFFE8E4DE),
    onSurfaceVariant = Color(0xFF5E5A63),
    surfaceTint = GymPulsePalette.EmberDeep,
    inverseSurface = Color(0xFF242228),
    inverseOnSurface = Color(0xFFF5F3EF),
    outline = Color(0xFFBDB7AF),
    outlineVariant = Color(0xFFE2DDD6),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFE2DED8),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFBFAF8),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFEFECE7),
    surfaceContainerHighest = Color(0xFFE7E3DD),
)

/** Colors outside of the Material scheme: semantic states, signature gradients and data visualisation. */
@Immutable
data class GymPulseExtendedColors(
    val success: Color,
    val warning: Color,
    val record: Color,
    val rest: Color,
    val chart: List<Color>,
    /** Soft background of hero cards (kept for compatibility with existing callers). */
    val heroGradient: List<Color>,
    /** Signature effort gradient: buttons, progress, highlights. */
    val heat: List<Color>,
    /** Recovery gradient: rest timer and rest ambience. */
    val glacier: List<Color>,
    /** Hairline drawn around cards, the premium touch that replaces shadows on dark surfaces. */
    val hairline: Color,
    /** Text and icons drawn on top of the heat gradient. */
    val onHeat: Color,
    val isDark: Boolean,
)

val DarkExtendedColors = GymPulseExtendedColors(
    success = GymPulsePalette.Mint,
    warning = GymPulsePalette.Solar,
    record = GymPulsePalette.Solar,
    rest = GymPulsePalette.Glacier,
    chart = listOf(GymPulsePalette.Ember, GymPulsePalette.Glacier, GymPulsePalette.Solar, GymPulsePalette.Ultra, GymPulsePalette.Mint, GymPulsePalette.Rose),
    heroGradient = listOf(Color(0xFF2A1309), Color(0xFF1A1218), Color(0xFF131217)),
    heat = listOf(GymPulsePalette.Ember, GymPulsePalette.Blaze, GymPulsePalette.Solar),
    glacier = listOf(Color(0xFF3E8BFF), GymPulsePalette.Glacier, Color(0xFF8CF5E1)),
    hairline = Color(0x14FFFFFF),
    onHeat = Color(0xFF1C0700),
    isDark = true,
)

val LightExtendedColors = GymPulseExtendedColors(
    success = GymPulsePalette.MintDeep,
    warning = GymPulsePalette.SolarDeep,
    record = GymPulsePalette.SolarDeep,
    rest = GymPulsePalette.GlacierDeep,
    chart = listOf(GymPulsePalette.EmberDeep, GymPulsePalette.GlacierDeep, GymPulsePalette.SolarDeep, GymPulsePalette.UltraDeep, GymPulsePalette.MintDeep, GymPulsePalette.RoseDeep),
    heroGradient = listOf(Color(0xFFFFE6DA), Color(0xFFFFF3E6), Color(0xFFFFFFFF)),
    heat = listOf(GymPulsePalette.Ember, GymPulsePalette.Blaze, Color(0xFFFFB02E)),
    glacier = listOf(Color(0xFF2F6FE0), Color(0xFF0A8DB3), Color(0xFF12A58C)),
    hairline = Color(0x12141317),
    onHeat = Color(0xFF1C0700),
    isDark = false,
)

val LocalExtendedColors = staticCompositionLocalOf { DarkExtendedColors }
