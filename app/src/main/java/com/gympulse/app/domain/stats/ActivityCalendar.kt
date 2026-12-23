package com.gympulse.app.domain.stats

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

/**
 * Year of training at a glance: one column per week (Monday first), one cell per day holding the number of
 * workouts started that day. Days after today are absent (null).
 */
data class ActivityCalendar(
    val weeks: List<List<Int?>>,
    val firstDay: LocalDate,
    val today: LocalDate,
    val activeDays: Int,
    val longestStreakWeeks: Int,
) {
    fun dateAt(week: Int, day: Int): LocalDate = firstDay.plusWeeks(week.toLong()).plusDays(day.toLong())

    companion object {
        fun build(workoutStarts: List<Long>, now: Long, zone: ZoneId = ZoneId.systemDefault(), weekCount: Int = 53): ActivityCalendar {
            val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
            val firstDay = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).minusWeeks((weekCount - 1).toLong())
            val counts = workoutStarts
                .map { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }
                .filter { !it.isBefore(firstDay) && !it.isAfter(today) }
                .groupingBy { it }
                .eachCount()
            val weeks = List(weekCount) { week ->
                List(7) { day ->
                    val date = firstDay.plusWeeks(week.toLong()).plusDays(day.toLong())
                    if (date.isAfter(today)) null else counts[date] ?: 0
                }
            }
            var longest = 0
            var run = 0
            weeks.forEachIndexed { index, days ->
                val trained = days.any { (it ?: 0) > 0 }
                // The current week does not break a streak before its first workout.
                if (trained) run++ else if (index != weeks.lastIndex) run = 0
                longest = maxOf(longest, run)
            }
            return ActivityCalendar(weeks, firstDay, today, counts.size, longest)
        }
    }
}
