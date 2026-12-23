package com.gympulse.app.domain.stats

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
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
    val months: List<MonthBlock> = emptyList(),
) {
    fun dateAt(week: Int, day: Int): LocalDate = firstDay.plusWeeks(week.toLong()).plusDays(day.toLong())

    /**
     * One calendar month: columns of 7 days (Monday first) holding only the days of that month, so that every month
     * reads as its own block. Days outside the month and days after today are null.
     */
    data class MonthBlock(val month: YearMonth, val columns: List<List<Int?>>) {
        /** Date of the cell at [column] / [row] (0 = Monday), which may lie outside the month. */
        fun dateAt(column: Int, row: Int): LocalDate = month.atDay(1).plusDays((column * 7 + row - (month.atDay(1).dayOfWeek.value - 1)).toLong())
    }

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
            val byDate = counts
            val monthCount = 12
            val months = List(monthCount) { index ->
                val month = YearMonth.from(today).minusMonths((monthCount - 1 - index).toLong())
                val offset = month.atDay(1).dayOfWeek.value - 1
                val columns = List((offset + month.lengthOfMonth() + 6) / 7) { column ->
                    List(7) { row ->
                        val day = column * 7 + row - offset + 1
                        val date = if (day in 1..month.lengthOfMonth()) month.atDay(day) else null
                        if (date == null || date.isAfter(today)) null else byDate[date] ?: 0
                    }
                }
                MonthBlock(month, columns)
            }
            var longest = 0
            var run = 0
            weeks.forEachIndexed { index, days ->
                val trained = days.any { (it ?: 0) > 0 }
                // The current week does not break a streak before its first workout.
                if (trained) run++ else if (index != weeks.lastIndex) run = 0
                longest = maxOf(longest, run)
            }
            // The figure matches what the month blocks show: the current month and the eleven before.
            val activeDays = months.sumOf { block -> block.columns.sumOf { column -> column.count { (it ?: 0) > 0 } } }
            return ActivityCalendar(weeks, firstDay, today, activeDays, longest, months)
        }
    }
}
