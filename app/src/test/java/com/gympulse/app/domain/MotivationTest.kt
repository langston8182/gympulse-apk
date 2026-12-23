package com.gympulse.app.domain

import com.gympulse.app.domain.model.ExercisePerformance
import com.gympulse.app.domain.model.ExerciseType
import com.gympulse.app.domain.model.LoadMode
import com.gympulse.app.domain.model.PerformedSet
import com.gympulse.app.domain.model.RecordType
import com.gympulse.app.domain.stats.ActivityCalendar
import com.gympulse.app.domain.stats.LiveRecords
import com.gympulse.app.domain.stats.LoadAdvisor
import com.gympulse.app.domain.stats.TrainingMath
import com.gympulse.app.domain.workout.WorkoutEngine
import com.gympulse.app.testing.TestData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class MotivationTest {

    private fun performance(vararg sets: Pair<Int, Double>) = ExercisePerformance(
        executionId = 1, sessionName = "S", date = 0, exerciseId = 1, exerciseName = "Squat",
        type = ExerciseType.REPETITIONS, loadMode = LoadMode.TOTAL,
        sets = sets.map { PerformedSet(it.first, it.second, null) },
        topWeightKg = sets.maxOf { it.second }, topWeightRepetitions = null, estimatedOneRepMaxKg = null,
        volumeKg = 0.0, totalRepetitions = 0, bestDurationSeconds = null, totalDurationSeconds = 0,
    )

    @Test
    fun loadAdvisorSuggestsTheNextStepOnlyWhenEveryWorkingSetReachedTheTarget() {
        val done = LoadAdvisor.suggest(performance(12 to 30.0, 12 to 30.0, 13 to 30.0), targetRepetitions = 12, stepKg = 2.5)
        assertEquals(32.5, done!!.weightKg, 1e-9)
        assertEquals(30.0, done.previousWeightKg, 1e-9)
        assertEquals(12, done.repetitions)

        assertNull(LoadAdvisor.suggest(performance(12 to 30.0, 10 to 30.0), targetRepetitions = 12, stepKg = 2.5))
        // Warm-up sets at a lighter load do not count.
        assertEquals(32.5, LoadAdvisor.suggest(performance(6 to 20.0, 12 to 30.0), 12, 2.5)!!.weightKg, 1e-9)
        assertNull(LoadAdvisor.suggest(performance(12 to 30.0), targetRepetitions = null, stepKg = 2.5))
        assertNull(LoadAdvisor.suggest(null, 12, 2.5))
    }

    @Test
    fun liveRecordIsDetectedAsSoonAsTheSetBeatsTheHistoryAndOnlyOnce() {
        val session = TestData.session()
        val previous = WorkoutEngine.completeCurrentSet(WorkoutEngine.create(session, 0, keyFactory = TestData.keys()), 12, 20.0, null, 1_000)
            .copy(id = 1)
        val history = TrainingMath.performancesByExercise(listOf(previous))

        val today = WorkoutEngine.create(session, 10_000_000, keyFactory = TestData.keys()).copy(id = 2)
        val lighter = WorkoutEngine.completeCurrentSet(today, 12, 18.0, null, 10_001_000)
        assertTrue(LiveRecords.detect(lighter, history).isEmpty())

        val heavier = WorkoutEngine.completeCurrentSet(today, 10, 22.0, null, 10_001_000)
        val records = LiveRecords.detect(heavier, history)
        assertEquals(RecordType.MAX_WEIGHT, records.values.single().type)
        assertEquals(1, LiveRecords.newlyBeaten(records, emptyMap()).size)
        assertTrue(LiveRecords.newlyBeaten(records, records).isEmpty())
    }

    @Test
    fun activityCalendarCountsWorkoutsPerDayAndStreaks() {
        val zone = ZoneId.of("Europe/Paris")
        fun at(date: LocalDate) = LocalDateTime.of(date, java.time.LocalTime.of(18, 0)).atZone(zone).toInstant().toEpochMilli()
        val today = LocalDate.of(2026, 12, 23)
        val starts = listOf(today, today, today.minusWeeks(1), today.minusWeeks(2), today.minusWeeks(5), today.minusYears(2)).map(::at)
        val calendar = ActivityCalendar.build(starts, at(today), zone, weekCount = 53)

        assertEquals(53, calendar.weeks.size)
        assertEquals(DayOfWeekMonday, calendar.firstDay.dayOfWeek)
        val lastWeek = calendar.weeks.last()
        assertEquals(2, lastWeek[2])
        assertNull(lastWeek[3])
        assertEquals(4, calendar.activeDays)
        assertEquals(3, calendar.longestStreakWeeks)
    }

    @Test
    fun activityCalendarGroupsDaysIntoMonthBlocks() {
        val zone = ZoneId.of("Europe/Paris")
        fun at(date: LocalDate) = LocalDateTime.of(date, java.time.LocalTime.of(18, 0)).atZone(zone).toInstant().toEpochMilli()
        val today = LocalDate.of(2026, 12, 23)
        val calendar = ActivityCalendar.build(listOf(today, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 11, 30), LocalDate.of(2025, 12, 31)).map(::at), at(today), zone)

        assertEquals(12, calendar.months.size)
        assertEquals(java.time.YearMonth.of(2026, 1), calendar.months.first().month)
        assertEquals(java.time.YearMonth.of(2026, 12), calendar.months.last().month)
        // The year before is outside the 12 months shown.
        assertEquals(3, calendar.activeDays)

        val december = calendar.months.last()
        // 1 December 2026 is a Tuesday: the first column starts at row 1, and the 23rd is a Wednesday.
        assertNull(december.columns[0][0])
        assertEquals(1, december.columns[0][1])
        assertEquals(LocalDate.of(2026, 12, 1), december.dateAt(0, 1))
        assertEquals(1, december.columns[3][2])
        // Days after today and days of other months are empty.
        assertNull(december.columns[3][3])
        assertEquals(0, december.columns.flatten().filterNotNull().count { it > 0 } - 2)
        // 31 days of December starting on a Tuesday span 5 columns.
        assertEquals(5, december.columns.size)
        // November's last day (Monday 30th) lives in November, not December.
        assertEquals(1, calendar.months[10].columns.last()[0])
    }

    private val DayOfWeekMonday = java.time.DayOfWeek.MONDAY
}

class ReminderPlannerTest {
    private val zone = ZoneId.of("Europe/Paris")
    private fun at(y: Int, m: Int, d: Int, h: Int, min: Int = 0) = LocalDateTime.of(y, m, d, h, min).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun nextTimeIsTheNextSelectedDayAtTheChosenTime() {
        // Wednesday 23 December 2026, 10:00. Monday, Wednesday and Friday at 18:30.
        val days = setOf(1, 3, 5)
        assertEquals(at(2026, 12, 23, 18, 30), com.gympulse.app.domain.stats.ReminderPlanner.nextTime(at(2026, 12, 23, 10), days, 18, 30, zone))
        // Once today's time has passed, the next one is Friday.
        assertEquals(at(2026, 12, 25, 18, 30), com.gympulse.app.domain.stats.ReminderPlanner.nextTime(at(2026, 12, 23, 19), days, 18, 30, zone))
        // A single day wraps to next week; "exactly now" is not "after now".
        assertEquals(at(2026, 12, 30, 8), com.gympulse.app.domain.stats.ReminderPlanner.nextTime(at(2026, 12, 23, 8), setOf(3), 8, 0, zone))
        assertNull(com.gympulse.app.domain.stats.ReminderPlanner.nextTime(at(2026, 12, 23, 8), emptySet(), 8, 0, zone))
    }

    @Test
    fun nextTimeFollowsTheClockAcrossTheDaylightSavingChange() {
        // Saturday 28 March 2026, before the switch to summer time on the 29th: 18:00 stays 18:00 local.
        val next = com.gympulse.app.domain.stats.ReminderPlanner.nextTime(at(2026, 3, 28, 20), setOf(7), 18, 0, zone)
        assertEquals(at(2026, 3, 29, 18), next)
    }

    @Test
    fun theReminderStaysSilentWhenItWouldBeUseless() {
        val planner = com.gympulse.app.domain.stats.ReminderPlanner
        fun week(workouts: Int, today: Int, streak: Int, vararg trained: Int) =
            com.gympulse.app.domain.stats.WeekActivity(List(7) { it in trained }, today, workouts, streak)

        assertNull(planner.message(week(3, 2, 4, 0, 1, 3), weeklyGoal = 3, workoutRunning = false))
        assertNull(planner.message(week(1, 2, 0, 2), weeklyGoal = 3, workoutRunning = false))
        assertNull(planner.message(week(0, 2, 0), weeklyGoal = 3, workoutRunning = true))
        val message = planner.message(week(1, 2, 2, 0), weeklyGoal = 3, workoutRunning = false)!!
        assertEquals(2, message.remaining)
        assertEquals(false, message.streakAtRisk)
        assertEquals(true, planner.message(week(0, 4, 5), 3, false)!!.streakAtRisk)
    }
}
