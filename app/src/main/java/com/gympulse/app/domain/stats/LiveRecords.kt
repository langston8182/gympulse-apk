package com.gympulse.app.domain.stats

import com.gympulse.app.domain.model.ExercisePerformance
import com.gympulse.app.domain.model.PersonalRecord
import com.gympulse.app.domain.model.RecordType
import com.gympulse.app.domain.model.WorkoutExecution

/**
 * Records beaten during the running workout, so that they are celebrated the moment the set is recorded.
 * Only records that one set can beat are considered (heaviest load, estimated 1RM, repetitions, duration):
 * volume records keep growing set after set and are shown in the summary instead.
 */
object LiveRecords {

    private val celebrated = listOf(
        RecordType.MAX_WEIGHT,
        RecordType.ESTIMATED_ONE_REP_MAX,
        RecordType.MAX_REPETITIONS,
        RecordType.MAX_DURATION,
    )

    /** The most meaningful record of each exercise of [execution], compared with the finished [previousByExercise]. */
    fun detect(execution: WorkoutExecution, previousByExercise: Map<String, List<ExercisePerformance>>): Map<String, PersonalRecord> =
        execution.exercises.mapNotNull { exercise ->
            val performance = TrainingMath.performance(execution, exercise) ?: return@mapNotNull null
            val key = TrainingMath.exerciseKey(performance.exerciseId, performance.exerciseName)
            RecordDetector.detect(previousByExercise[key].orEmpty(), performance)
                .filter { it.type in celebrated }
                .minByOrNull { celebrated.indexOf(it.type) }
                ?.let { key to it }
        }.toMap()

    /**
     * Records of [current] that were not already celebrated, or that improved since: a heavier set later in
     * the same workout is celebrated again.
     */
    fun newlyBeaten(current: Map<String, PersonalRecord>, alreadyCelebrated: Map<String, PersonalRecord>): List<PersonalRecord> =
        current.filter { (key, record) ->
            val before = alreadyCelebrated[key]
            before == null || record.type != before.type || record.value > before.value + 1e-6
        }.values.toList()
}
