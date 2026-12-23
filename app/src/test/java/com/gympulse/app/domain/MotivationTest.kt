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

    private val DayOfWeekMonday = java.time.DayOfWeek.MONDAY
}
