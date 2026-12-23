package com.gympulse.app.data

import androidx.health.connect.client.records.ExerciseSessionRecord
import com.gympulse.app.data.health.HealthConnectExporter
import com.gympulse.app.domain.model.WorkoutStatus
import com.gympulse.app.testing.TestData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneId

class HealthConnectRecordTest {
    private val zone = ZoneId.of("Europe/Paris")
    private val workout = TestData.completedWorkout(id = 7, startedAt = 1_700_000_000_000L, exercises = emptyList(), durationMs = 50 * TestData.MINUTE)

    @Test
    fun aFinishedWorkoutBecomesAStrengthTrainingSessionWithAStableId() {
        val record = HealthConnectExporter.toRecord(workout.copy(notes = "Bonne forme"), zone)!!
        assertEquals(ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING, record.exerciseType)
        assertEquals("Push test", record.title)
        assertEquals("Bonne forme", record.notes)
        assertEquals(workout.startedAt, record.startTime.toEpochMilli())
        assertEquals(workout.endedAt, record.endTime.toEpochMilli())
        // Writing the same workout again updates the record instead of duplicating it.
        assertEquals("gympulse-7", record.metadata.clientRecordId)
        assertNull(HealthConnectExporter.toRecord(workout, zone)!!.notes)
    }

    @Test
    fun unfinishedAbandonedAndDemoWorkoutsAreNotExported() {
        assertNull(HealthConnectExporter.toRecord(workout.copy(endedAt = null), zone))
        assertNull(HealthConnectExporter.toRecord(workout.copy(status = WorkoutStatus.CANCELLED), zone))
        assertNull(HealthConnectExporter.toRecord(workout.copy(isDemo = true), zone))
        assertNull(HealthConnectExporter.toRecord(workout.copy(endedAt = workout.startedAt), zone))
        assertNotNull(HealthConnectExporter.toRecord(workout, zone))
    }
}
