package com.gympulse.app.domain.stats

import java.time.Instant
import java.time.ZoneId

/**
 * Training rhythm of the current week, shown on the Today screen, the profile and the home screen widget.
 *
 * @property trainedDays one entry per day from Monday to Sunday, true when at least one workout started that day.
 * @property todayIndex index of today in [trainedDays] (0 = Monday).
 * @property workouts number of workouts this week.
 * @property streakWeeks consecutive weeks with at least one workout, counting this week only once it has one.
 */
data class WeekActivity(
    val trainedDays: List<Boolean> = List(7) { false },
    val todayIndex: Int = 0,
    val workouts: Int = 0,
    val streakWeeks: Int = 0,
) {
    companion object {
        fun from(workoutStarts: List<Long>, now: Long, zone: ZoneId = ZoneId.systemDefault()): WeekActivity {
            val week = StatsCalculator.weekRange(now, zone)
            val thisWeek = workoutStarts.filter { it in week }
            val days = List(7) { false }.toMutableList()
            thisWeek.forEach { start ->
                val day = Instant.ofEpochMilli(start).atZone(zone).dayOfWeek.value - 1
                days[day] = true
            }
            var weeksAgo = if (thisWeek.isNotEmpty()) 0L else 1L
            var streak = 0
            while (true) {
                val range = StatsCalculator.weekRange(now, zone, weeksAgo)
                if (workoutStarts.none { it in range }) break
                streak++
                weeksAgo++
            }
            return WeekActivity(
                trainedDays = days,
                todayIndex = Instant.ofEpochMilli(now).atZone(zone).dayOfWeek.value - 1,
                workouts = thisWeek.size,
                streakWeeks = streak,
            )
        }
    }
}
