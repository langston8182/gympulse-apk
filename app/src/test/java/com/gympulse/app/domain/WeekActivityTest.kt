package com.gympulse.app.domain

import com.gympulse.app.domain.stats.WeekActivity
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class WeekActivityTest {

    private val zone = ZoneId.of("Europe/Paris")
    private fun at(year: Int, month: Int, day: Int, hour: Int = 18) =
        LocalDateTime.of(year, month, day, hour, 0).atZone(zone).toInstant().toEpochMilli()

    // Wednesday 23 December 2026.
    private val now = at(2026, 12, 23, 10)

    @Test
    fun marksTrainedDaysOfTheCurrentWeekAndToday() {
        val activity = WeekActivity.from(listOf(at(2026, 12, 21), at(2026, 12, 21, 20), at(2026, 12, 23, 7), at(2026, 12, 18)), now, zone)
        assertEquals(listOf(true, false, true, false, false, false, false), activity.trainedDays)
        assertEquals(2, activity.todayIndex)
        assertEquals(3, activity.workouts)
    }

    @Test
    fun streakCountsConsecutiveWeeksAndKeepsRunningBeforeTheFirstWorkoutOfTheWeek() {
        val lastWeeks = listOf(at(2026, 12, 16), at(2026, 12, 9), at(2026, 12, 2), at(2026, 11, 18))
        assertEquals(3, WeekActivity.from(lastWeeks, now, zone).streakWeeks)
        assertEquals(4, WeekActivity.from(lastWeeks + at(2026, 12, 22), now, zone).streakWeeks)
        assertEquals(0, WeekActivity.from(listOf(at(2026, 12, 2)), now, zone).streakWeeks)
    }
}
