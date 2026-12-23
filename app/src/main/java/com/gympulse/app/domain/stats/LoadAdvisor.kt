package com.gympulse.app.domain.stats

import com.gympulse.app.domain.model.ExercisePerformance

/** A heavier load to try, and why. */
data class LoadSuggestion(val weightKg: Double, val previousWeightKg: Double, val previousSets: Int, val repetitions: Int)

/**
 * Double progression: once every working set reached the target repetitions at a given load, the next
 * workout tries the next load step. Missed repetitions keep the load; nothing is suggested without a target
 * or without a previous loaded performance.
 */
object LoadAdvisor {

    /**
     * @param targetRepetitions repetitions aimed at by the sets of the exercise today.
     * @param stepKg smallest load increment for the exercise, in kg.
     */
    fun suggest(previous: ExercisePerformance?, targetRepetitions: Int?, stepKg: Double): LoadSuggestion? {
        if (previous == null || targetRepetitions == null || targetRepetitions <= 0 || stepKg <= 0) return null
        val top = previous.topWeightKg?.takeIf { it > 0 } ?: return null
        val working = previous.sets.filter { (it.weightKg ?: 0.0) >= top - 1e-6 }
        if (working.isEmpty()) return null
        if (working.any { (it.repetitions ?: 0) < targetRepetitions }) return null
        return LoadSuggestion(
            weightKg = top + stepKg,
            previousWeightKg = top,
            previousSets = working.size,
            repetitions = working.minOf { it.repetitions ?: 0 },
        )
    }
}
