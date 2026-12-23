package com.gympulse.app.domain.stats

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** What the reminder notification says, when it is worth sending one. */
data class ReminderMessage(val remaining: Int, val streakAtRisk: Boolean)

/**
 * Decides when the training reminder fires and whether it should: it is only sent on the chosen days, at the chosen
 * time, and stays silent when it would be useless (goal reached, already trained today, workout running).
 */
object ReminderPlanner {

    /** Next time the reminder is due strictly after [now], or null when no day is selected. */
    fun nextTime(now: Long, days: Set<Int>, hour: Int, minute: Int, zone: ZoneId = ZoneId.systemDefault()): Long? {
        if (days.none { it in 1..7 }) return null
        val time = LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        val start = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        // 8 days cover "same weekday next week" when today's time has already passed.
        for (offset in 0L..7L) {
            val date: LocalDate = start.plusDays(offset)
            if (date.dayOfWeek.value !in days) continue
            val at = date.atTime(time).atZone(zone).toInstant().toEpochMilli()
            if (at > now) return at
        }
        return null
    }

    /**
     * @param week training of the current week.
     * @param workoutRunning a workout is already in progress.
     * @return the message to show, or null to stay silent.
     */
    fun message(week: WeekActivity, weeklyGoal: Int, workoutRunning: Boolean): ReminderMessage? {
        if (workoutRunning) return null
        if (week.workouts >= weeklyGoal.coerceAtLeast(1)) return null
        if (week.trainedDays.getOrNull(week.todayIndex) == true) return null
        return ReminderMessage(
            remaining = weeklyGoal.coerceAtLeast(1) - week.workouts,
            // A streak is lost when the week ends without a workout.
            streakAtRisk = week.streakWeeks > 0 && week.workouts == 0,
        )
    }
}
