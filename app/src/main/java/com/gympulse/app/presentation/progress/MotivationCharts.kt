package com.gympulse.app.presentation.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.gympulse.app.core.designsystem.components.EvoCard
import com.gympulse.app.core.designsystem.components.Eyebrow
import com.gympulse.app.core.designsystem.theme.GymPulseTheme
import com.gympulse.app.core.designsystem.theme.Spacing
import com.gympulse.app.core.util.label
import com.gympulse.app.domain.model.MuscleGroup
import com.gympulse.app.domain.stats.ActivityCalendar
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val CELL = 14.dp
private val GAP = 3.dp
private val MONTH_PAD = 5.dp
private val MONTH_GAP = 8.dp
private val LABEL_HEIGHT = 26.dp
private val dayFormatter = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH)
private val monthFormatter = DateTimeFormatter.ofPattern("MMM", Locale.FRENCH)

private fun monthLabel(block: ActivityCalendar.MonthBlock, first: Boolean): String {
    val name = monthFormatter.format(block.month.atDay(1)).trimEnd('.').replaceFirstChar { it.titlecase(Locale.FRENCH) }
    // The year is given where it changes, so that "Jan" is never ambiguous.
    return if (block.month.monthValue == 1 || first) "$name ${block.month.year % 100}" else name
}

/**
 * Twelve months of training, one panel per month and one square per day: the more workouts, the warmer. Month
 * names stay pinned at the left of their panel while it scrolls. The grid opens on the current month; touching a
 * day tells what happened that day.
 */
@Composable
fun ActivityHeatmap(calendar: ActivityCalendar, modifier: Modifier = Modifier) {
    val extended = GymPulseTheme.extendedColors
    val onSurface = MaterialTheme.colorScheme.onSurface
    val empty = onSurface.copy(alpha = 0.09f)
    val panel = onSurface.copy(alpha = 0.045f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val currentColor = MaterialTheme.colorScheme.primary
    val measurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelLarge
    val scroll = rememberScrollState()
    var selected by remember(calendar) { mutableStateOf<LocalDate?>(null) }
    val blocks = calendar.months
    val currentMonth = java.time.YearMonth.from(calendar.today)

    val step = CELL + GAP
    val blockWidths = blocks.map { step * it.columns.size + MONTH_PAD * 2 }
    val totalWidth = blockWidths.fold(0.dp) { acc, width -> acc + width } + MONTH_GAP * (blocks.size - 1).coerceAtLeast(0)
    LaunchedEffect(scroll.maxValue) { scroll.scrollTo(scroll.maxValue) }

    EvoCard(
        modifier = modifier,
        contentPadding = PaddingValues(Spacing.lg),
    ) {
        Text("Votre année", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        Text(
            "${calendar.activeDays} jour(s) d'entraînement sur 12 mois",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Spacing.md))
        Row(
            Modifier.semantics {
                contentDescription = "Calendrier d'activité : ${calendar.activeDays} jours d'entraînement sur les 12 derniers mois, " +
                    "plus longue série de ${calendar.longestStreakWeeks} semaines"
            },
        ) {
            // Day initials stay visible while the months scroll.
            Column(Modifier.padding(top = LABEL_HEIGHT + MONTH_PAD), verticalArrangement = Arrangement.spacedBy(GAP)) {
                listOf("L", "M", "M", "J", "V", "S", "D").forEach {
                    Box(Modifier.size(width = 14.dp, height = CELL), contentAlignment = Alignment.CenterStart) {
                        Text(it, style = MaterialTheme.typography.labelSmall, color = labelColor)
                    }
                }
            }
            Box(Modifier.weight(1f).horizontalScroll(scroll)) {
                Canvas(
                    Modifier
                        .width(totalWidth)
                        .height(LABEL_HEIGHT + MONTH_PAD * 2 + step * 7)
                        .pointerInput(calendar) {
                            detectTapGestures { offset ->
                                var x = 0f
                                blocks.forEachIndexed { index, block ->
                                    val width = blockWidths[index].toPx()
                                    if (offset.x in x..(x + width)) {
                                        val column = ((offset.x - x - MONTH_PAD.toPx()) / step.toPx()).toInt()
                                        val row = ((offset.y - LABEL_HEIGHT.toPx() - MONTH_PAD.toPx()) / step.toPx()).toInt()
                                        if (column in block.columns.indices && row in 0..6 && block.columns[column][row] != null) {
                                            selected = block.dateAt(column, row)
                                        }
                                    }
                                    x += width + MONTH_GAP.toPx()
                                }
                            }
                        },
                ) {
                    val cell = CELL.toPx()
                    val stride = step.toPx()
                    val pad = MONTH_PAD.toPx()
                    val top = LABEL_HEIGHT.toPx()
                    var x = 0f
                    blocks.forEachIndexed { index, block ->
                        val width = blockWidths[index].toPx()
                        drawRoundRect(panel, Offset(x, top), Size(width, size.height - top), CornerRadius(10.dp.toPx()))
                        // The name is pinned to the visible left edge of its panel while that panel scrolls by.
                        val current = block.month == currentMonth
                        val label = measurer.measure(
                            monthLabel(block, index == 0),
                            labelStyle.copy(color = if (current) currentColor else labelColor, fontWeight = FontWeight.Bold),
                        )
                        val labelX = scroll.value.toFloat().coerceIn(x, (x + width - label.size.width).coerceAtLeast(x)) + if (x + pad < scroll.value) 0f else pad
                        drawText(label, topLeft = Offset(labelX.coerceAtMost(x + width - label.size.width), 2.dp.toPx()))
                        block.columns.forEachIndexed { column, days ->
                            days.forEachIndexed { row, count ->
                                if (count == null) return@forEachIndexed
                                val origin = Offset(x + pad + column * stride, top + pad + row * stride)
                                val date = block.dateAt(column, row)
                                val brush = when {
                                    count >= 2 -> Brush.linearGradient(extended.heat, start = origin, end = origin + Offset(cell, cell))
                                    count == 1 -> Brush.linearGradient(listOf(extended.heat.first().copy(alpha = 0.6f), extended.heat[1].copy(alpha = 0.6f)))
                                    else -> Brush.linearGradient(listOf(empty, empty))
                                }
                                drawRoundRect(brush, origin, Size(cell, cell), CornerRadius(3.5.dp.toPx()))
                                if (date == calendar.today || date == selected) {
                                    drawRoundRect(onSurface, origin, Size(cell, cell), CornerRadius(3.5.dp.toPx()), style = Stroke(1.5.dp.toPx()))
                                }
                            }
                        }
                        x += width + MONTH_GAP.toPx()
                    }
                }
            }
        }
        Spacer(Modifier.height(Spacing.md))
        Row(verticalAlignment = Alignment.CenterVertically) {
            val day = selected
            if (day != null) {
                val block = blocks.firstOrNull { it.month == java.time.YearMonth.from(day) }
                val count = block?.columns?.getOrNull((day.dayOfMonth - 1 + block.month.atDay(1).dayOfWeek.value - 1) / 7)
                    ?.getOrNull(day.dayOfWeek.value - 1) ?: 0
                Text(
                    dayFormatter.format(day).replaceFirstChar { it.titlecase(Locale.FRENCH) } + " · " +
                        if (count == 0) "repos" else "$count séance(s)",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
            } else {
                Icon(Icons.Rounded.LocalFireDepartment, null, Modifier.size(16.dp), tint = extended.heat.first())
                Spacer(Modifier.width(4.dp))
                Text(
                    "Plus longue série : ${calendar.longestStreakWeeks} semaine(s) d'affilée",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
            }
            HeatLegend(empty)
        }
    }
}

@Composable
private fun HeatLegend(empty: Color) {
    val extended = GymPulseTheme.extendedColors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Text("0", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box(Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(empty))
        Box(Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(extended.heat.first().copy(alpha = 0.6f)))
        Box(Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(Brush.linearGradient(extended.heat)))
        Text("2+", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** A region of the body silhouette, in a 100 × 200 box. */
private sealed interface Region {
    val muscle: MuscleGroup?

    data class Oval(override val muscle: MuscleGroup?, val cx: Float, val cy: Float, val rx: Float, val ry: Float) : Region
    data class Rect(override val muscle: MuscleGroup?, val left: Float, val top: Float, val right: Float, val bottom: Float, val radius: Float = 6f) : Region
}

private fun mirrored(muscle: MuscleGroup?, left: Float, top: Float, right: Float, bottom: Float, radius: Float = 6f) =
    listOf(Region.Rect(muscle, left, top, right, bottom, radius), Region.Rect(muscle, 100 - right, top, 100 - left, bottom, radius))

private fun mirroredOval(muscle: MuscleGroup?, cx: Float, cy: Float, rx: Float, ry: Float) =
    listOf(Region.Oval(muscle, cx, cy, rx, ry), Region.Oval(muscle, 100 - cx, cy, rx, ry))

private val silhouette: List<Region> = buildList {
    add(Region.Oval(null, 50f, 15f, 11f, 12f))
    add(Region.Rect(null, 44f, 24f, 56f, 34f, 3f))
    add(Region.Rect(null, 29f, 32f, 71f, 100f, 16f))
    addAll(mirrored(null, 11f, 36f, 29f, 104f, 9f))
    addAll(mirroredOval(null, 15f, 106f, 5f, 6f))
    addAll(mirrored(null, 31f, 96f, 49.5f, 194f, 9f))
}

private val frontRegions: List<Region> = buildList {
    add(Region.Rect(MuscleGroup.TRAPS, 38f, 29f, 62f, 36f, 4f))
    addAll(mirroredOval(MuscleGroup.SHOULDERS, 26f, 42f, 9f, 8f))
    addAll(mirrored(MuscleGroup.CHEST, 33f, 38f, 49f, 58f, 7f))
    add(Region.Rect(MuscleGroup.ABS, 42f, 61f, 58f, 93f, 5f))
    addAll(mirrored(MuscleGroup.OBLIQUES, 33f, 62f, 40.5f, 91f, 4f))
    addAll(mirroredOval(MuscleGroup.BICEPS, 20f, 59f, 6f, 12f))
    addAll(mirroredOval(MuscleGroup.FOREARMS, 17f, 86f, 5f, 12f))
    addAll(mirrored(MuscleGroup.QUADRICEPS, 33f, 101f, 46.5f, 146f, 7f))
    add(Region.Rect(MuscleGroup.ADDUCTORS, 47f, 101f, 53f, 126f, 3f))
    addAll(mirroredOval(MuscleGroup.CALVES, 40f, 168f, 5.5f, 16f))
}

private val backRegions: List<Region> = buildList {
    add(Region.Rect(MuscleGroup.TRAPS, 37f, 28f, 63f, 46f, 8f))
    addAll(mirroredOval(MuscleGroup.SHOULDERS, 26f, 42f, 9f, 8f))
    addAll(mirrored(MuscleGroup.BACK, 32f, 46f, 49f, 76f, 8f))
    add(Region.Rect(MuscleGroup.LOWER_BACK, 41f, 77f, 59f, 93f, 5f))
    addAll(mirroredOval(MuscleGroup.TRICEPS, 20f, 59f, 6f, 12f))
    addAll(mirroredOval(MuscleGroup.FOREARMS, 17f, 86f, 5f, 12f))
    addAll(mirrored(MuscleGroup.GLUTES, 33f, 95f, 49f, 117f, 9f))
    addAll(mirrored(MuscleGroup.HAMSTRINGS, 33f, 119f, 46.5f, 148f, 7f))
    addAll(mirroredOval(MuscleGroup.CALVES, 40f, 166f, 6.5f, 17f))
}

/**
 * Front and back silhouettes painted with the sets of the period: cold where nothing was trained, ember where
 * the work went. Imbalances (all push, no pull) jump out at a glance.
 */
@Composable
fun MuscleMap(distribution: List<Pair<MuscleGroup, Int>>, modifier: Modifier = Modifier) {
    val extended = GymPulseTheme.extendedColors
    val base = MaterialTheme.colorScheme.surfaceContainerHighest
    val untrained = lerp(base, MaterialTheme.colorScheme.onSurface, 0.06f)
    val counts = distribution.toMap()
    val max = counts.values.maxOrNull()?.coerceAtLeast(1) ?: 1
    val low = extended.heat.last().copy(alpha = 0.45f)
    val high = extended.heat.first()
    fun colorOf(muscle: MuscleGroup?): Color {
        val sets = muscle?.let { counts[it] } ?: return base
        if (sets <= 0) return untrained
        return lerp(low, high, (sets.toFloat() / max).coerceIn(0f, 1f))
    }
    val untouched = MuscleGroup.entries.filter { it != MuscleGroup.FULL_BODY && (counts[it] ?: 0) == 0 }
    Column(
        modifier.semantics(mergeDescendants = true) {
            contentDescription = "Carte musculaire. Plus travaillés : " +
                distribution.take(3).joinToString { "${it.first.label} (${it.second} séries)" } +
                if (untouched.isNotEmpty()) ". Non travaillés : " + untouched.joinToString { it.label } else ""
        },
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            BodyView("Face", frontRegions, ::colorOf) { it != null && it != MuscleGroup.FULL_BODY && (counts[it] ?: 0) == 0 }
            BodyView("Dos", backRegions, ::colorOf) { it != null && it != MuscleGroup.FULL_BODY && (counts[it] ?: 0) == 0 }
        }
        Spacer(Modifier.height(Spacing.sm))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Peu", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(low, high))),
            )
            Spacer(Modifier.width(6.dp))
            Text("Beaucoup", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (untouched.isNotEmpty() && distribution.isNotEmpty()) {
            Spacer(Modifier.height(Spacing.sm))
            Text(
                "Non travaillés sur la période : " + untouched.joinToString { it.label.lowercase() },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BodyView(label: String, regions: List<Region>, colorOf: (MuscleGroup?) -> Color, untrained: (MuscleGroup?) -> Boolean) {
    val base = MaterialTheme.colorScheme.surfaceContainerHighest
    val outline = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.size(width = 110.dp, height = 220.dp)) {
            silhouette.forEach { draw(it, base) }
            regions.forEach { region ->
                draw(region, colorOf(region.muscle))
                // Untrained muscles stay visible as outlines: the gaps of the programme show at a glance.
                if (untrained(region.muscle)) draw(region, outline, Stroke(1.2.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(4f, 4f))))
            }
        }
        Eyebrow(label)
    }
}

private fun DrawScope.draw(region: Region, color: Color, style: androidx.compose.ui.graphics.drawscope.DrawStyle = androidx.compose.ui.graphics.drawscope.Fill) {
    val sx = size.width / 100f
    val sy = size.height / 200f
    when (region) {
        is Region.Oval -> drawOval(color, Offset((region.cx - region.rx) * sx, (region.cy - region.ry) * sy), Size(region.rx * 2 * sx, region.ry * 2 * sy), style = style)
        is Region.Rect -> drawRoundRect(
            color,
            Offset(region.left * sx, region.top * sy),
            Size((region.right - region.left) * sx, (region.bottom - region.top) * sy),
            CornerRadius(region.radius * sx, region.radius * sx),
            style = style,
        )
    }
}
