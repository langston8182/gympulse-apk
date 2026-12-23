package com.gympulse.app.presentation.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gympulse.app.domain.model.Equipment
import com.gympulse.app.domain.model.ExecutedExercise
import com.gympulse.app.domain.model.ExercisePerformance
import com.gympulse.app.domain.model.UserPreferences
import com.gympulse.app.domain.model.WeightUnit
import com.gympulse.app.domain.model.TrainingGoal
import com.gympulse.app.domain.model.WorkoutExecution
import com.gympulse.app.domain.repository.PreferencesRepository
import com.gympulse.app.domain.repository.ProgressRepository
import com.gympulse.app.domain.workout.ActiveWorkoutManager
import com.gympulse.app.domain.workout.WorkoutEngine
import com.gympulse.app.domain.workout.WorkoutEvent
import com.gympulse.app.service.WorkoutServiceController
import dagger.hilt.android.lifecycle.HiltViewModel
import com.gympulse.app.domain.model.PersonalRecord
import com.gympulse.app.domain.repository.WorkoutRepository
import com.gympulse.app.domain.stats.LiveRecords
import com.gympulse.app.domain.stats.LoadAdvisor
import com.gympulse.app.domain.stats.LoadSuggestion
import com.gympulse.app.domain.stats.TrainingMath
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.roundToInt

/** Values being entered for the current set, before it is recorded. Weight is kept in kg. */
data class SetDraft(
    val exerciseKey: String = "",
    val setIndex: Int = -1,
    val repetitions: Int = 0,
    val weightKg: Double? = null,
    val durationSeconds: Int = 0,
)

/** The set just recorded, offered for a few seconds with an "Undo" button. */
data class CompletedSetUndo(
    val exerciseIndex: Int,
    val setIndex: Int,
    val exerciseName: String,
    val timed: Boolean,
    val draft: SetDraft,
)

private data class PreviousKey(
    val executionId: Long,
    val sessionId: Long?,
    val locationId: Long?,
    val goal: TrainingGoal,
    val exercises: List<Pair<String, Long?>>,
)

@HiltViewModel
class WorkoutViewModel @Inject constructor(
    private val manager: ActiveWorkoutManager,
    private val progressRepository: ProgressRepository,
    private val preferencesRepository: PreferencesRepository,
    workoutRepository: WorkoutRepository,
    private val serviceController: WorkoutServiceController,
) : ViewModel() {

    val restored: StateFlow<Boolean> = manager.restored
    val events: Flow<WorkoutEvent> = manager.events

    val preferences: StateFlow<UserPreferences> =
        preferencesRepository.preferences.stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    /** Last comparable performance of each exercise of the workout, keyed by exercise snapshot key. */
    val previous: StateFlow<Map<String, ExercisePerformance>> = manager.active
        .filterNotNull()
        .map { execution -> PreviousKey(execution.id, execution.sessionId, execution.locationId, execution.trainingGoal, execution.exercises.map { it.key to it.exerciseId }) }
        .distinctUntilChanged()
        .mapLatest { (executionId, sessionId, locationId, goal, exercises) ->
            exercises.mapNotNull { (key, exerciseId) ->
                exerciseId?.let { id ->
                    progressRepository.lastPerformance(
                        id,
                        preferredSessionId = sessionId,
                        locationIds = setOfNotNull(locationId),
                        goal = goal,
                        excludingExecutionId = executionId,
                    )?.let { key to it }
                }
            }.toMap()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    /** The active workout, with the loads of upcoming sets showing what is actually proposed. */
    val execution: StateFlow<WorkoutExecution?> = kotlinx.coroutines.flow.combine(manager.active, previous) { execution, previous ->
        execution?.let { withSuggestedTargets(it, previous) }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, manager.active.value)

    /** Finished workouts, per exercise: the bar that today's sets have to beat. */
    private val historyByExercise: StateFlow<Map<String, List<ExercisePerformance>>?> = workoutRepository.observeHistory()
        .map { TrainingMath.performancesByExercise(it) }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _celebration = MutableStateFlow<PersonalRecord?>(null)

    /** Record just beaten by the last recorded set, celebrated on screen for a few seconds. */
    val celebration: StateFlow<PersonalRecord?> = _celebration.asStateFlow()

    /** Records already celebrated; null until the first comparison, so that a resumed workout does not celebrate again. */
    private var celebrated: Map<String, PersonalRecord>? = null

    private val _draft = MutableStateFlow(SetDraft())
    val draft: StateFlow<SetDraft> = _draft.asStateFlow()

    private var lastCompletionAt = 0L

    private val _lastCompleted = MutableStateFlow<CompletedSetUndo?>(null)
    val lastCompleted: StateFlow<CompletedSetUndo?> = _lastCompleted.asStateFlow()

    /** Inputs to put back once an undone set is reopened. */
    private var pendingRestore: SetDraft? = null

    /** True once the user typed something for the current set: the proposal then no longer changes by itself. */
    private var draftEdited = false

    private fun edit(transform: (SetDraft) -> SetDraft) {
        draftEdited = true
        _draft.value = transform(_draft.value)
    }

    init {
        viewModelScope.launch {
            kotlinx.coroutines.flow.combine(manager.active.filterNotNull(), historyByExercise.filterNotNull()) { execution, history ->
                LiveRecords.detect(execution, history)
            }.flowOn(Dispatchers.Default).collect { current ->
                val before = celebrated
                celebrated = current
                if (before != null) {
                    LiveRecords.newlyBeaten(current, before).firstOrNull()?.let { _celebration.value = it }
                }
            }
        }
        viewModelScope.launch {
            kotlinx.coroutines.flow.combine(manager.active, previous) { execution, previous -> execution to previous }
                .collect { (execution, previous) -> syncDraft(execution, previous) }
        }
    }

    fun now(): Long = manager.now()

    fun ensureServiceRunning() = serviceController.ensureRunning()

    /** Resets the inputs when the current set changes, prefilling targets or the last loads. */
private fun syncDraft(execution: WorkoutExecution?, previous: Map<String, ExercisePerformance>, force: Boolean = false) {
        val exercise = execution?.currentExercise ?: return
        val set = execution.currentSet ?: return
        pendingRestore?.let { restore ->
            if (restore.exerciseKey == exercise.key && restore.setIndex == execution.currentSetIndex && !set.isCompleted) {
                _draft.value = restore
                draftEdited = true
                pendingRestore = null
                return
            }
        }
        val current = _draft.value
        val samePosition = current.exerciseKey == exercise.key && current.setIndex == execution.currentSetIndex
        if (samePosition && !force) {
            // The history can arrive after the draft was first filled (from the targets of the session): while
            // nothing was typed, the proposal follows it, so that the loads of the last workout win.
            if (!set.isCompleted && !draftEdited) {
                val fresh = newDraft(exercise, execution.currentSetIndex, set, previous)
                if (fresh != current) _draft.value = fresh
            }
            return
        }
        draftEdited = false
        _draft.value = newDraft(exercise, execution.currentSetIndex, set, previous)
    }

    private fun newDraft(exercise: ExecutedExercise, setIndex: Int, set: com.gympulse.app.domain.model.ExecutedSet, previous: Map<String, ExercisePerformance>): SetDraft {
        val last = previous[exercise.key]
        return if (set.isCompleted) {
            SetDraft(
                exerciseKey = exercise.key,
                setIndex = setIndex,
                repetitions = set.actualRepetitions ?: 0,
                weightKg = set.actualWeightKg,
                durationSeconds = set.actualDurationSeconds ?: 0,
            )
        } else {
            SetDraft(
                exerciseKey = exercise.key,
                setIndex = setIndex,
                repetitions = set.targetRepetitions
                    ?: last?.sets?.getOrNull(setIndex)?.repetitions
                    ?: last?.sets?.lastOrNull()?.repetitions
                    ?: 10,
                weightKg = suggestedWeight(exercise, setIndex, previous),
                durationSeconds = set.targetDurationSeconds ?: last?.bestDurationSeconds ?: 30,
            )
        }
    }

    /**
     * Load proposed for a set: the load of the same set last time (the user's real progression), else the
     * target of the session, else the load just used in this workout for the same exercise.
     */
    private fun suggestedWeight(exercise: ExecutedExercise, setIndex: Int, previous: Map<String, ExercisePerformance>): Double? {
        val set = exercise.sets.getOrNull(setIndex) ?: return null
        val last = previous[exercise.key]
        val lastTime = last?.sets?.getOrNull(setIndex)?.weightKg?.takeIf { it > 0 }
        // A heavier load already lifted today (an accepted progression) carries over to the next sets.
        val today = exercise.sets.take(setIndex).lastOrNull { it.isCompleted && it.actualWeightKg != null }?.actualWeightKg
        if (lastTime != null && today != null && today > lastTime) return today
        lastTime?.let { return it }
        set.targetWeightKg?.let { return it }
        exercise.sets.take(setIndex).lastOrNull { it.isCompleted && it.actualWeightKg != null }?.actualWeightKg?.let { return it }
        return last?.topWeightKg
    }

    private fun withSuggestedTargets(execution: WorkoutExecution, previous: Map<String, ExercisePerformance>): WorkoutExecution =
        execution.copy(
            exercises = execution.exercises.map { exercise ->
                exercise.copy(
                    sets = exercise.sets.mapIndexed { index, set ->
                        if (set.isCompleted) set else suggestedWeight(exercise, index, previous)?.let { set.copy(targetWeightKg = it) } ?: set
                    },
                )
            },
        )

    fun weightStep(exercise: ExecutedExercise?, unit: WeightUnit): Double {
        val heavy = exercise?.equipment?.any { it in HEAVY_EQUIPMENT } == true
        return when (unit) {
            WeightUnit.KG -> if (heavy) 2.5 else 1.0
            WeightUnit.LB -> if (heavy) 5.0 else 2.5
        }
    }

    fun adjustRepetitions(delta: Int) = edit { it.copy(repetitions = max(0, it.repetitions + delta)) }

    fun setRepetitions(value: Int) = edit { it.copy(repetitions = value.coerceIn(0, 999)) }

    fun adjustWeight(direction: Int, unit: WeightUnit) {
        val draft = _draft.value
        val exercise = execution.value?.currentExercise
        val step = weightStep(exercise, unit)
        val display = unit.fromKg(draft.weightKg ?: 0.0)
        val snapped = ((display / step).roundToInt() + direction) * step
        edit { it.copy(weightKg = unit.toKg(snapped.coerceAtLeast(0.0))) }
    }

    fun setWeight(valueInUnit: Double?, unit: WeightUnit) {
        edit { it.copy(weightKg = valueInUnit?.takeIf { value -> value >= 0 }?.let { value -> unit.toKg(value) }) }
    }

    fun adjustDuration(deltaSeconds: Int) = edit { it.copy(durationSeconds = max(0, it.durationSeconds + deltaSeconds)) }

    fun setDuration(seconds: Int) = edit { it.copy(durationSeconds = seconds.coerceIn(0, 3600)) }

    /** Records the current set. Ignores accidental double taps. */
    fun completeSet(): Boolean {
        val now = manager.now()
        if (now - lastCompletionAt < DOUBLE_TAP_GUARD_MS) return false
        val execution = execution.value ?: return false
        val exercise = execution.currentExercise ?: return false
        lastCompletionAt = now
        val draft = _draft.value
        _lastCompleted.value = CompletedSetUndo(
            exerciseIndex = execution.currentExerciseIndex,
            setIndex = execution.currentSetIndex,
            exerciseName = exercise.name,
            timed = exercise.isTimed,
            draft = draft.copy(exerciseKey = exercise.key, setIndex = execution.currentSetIndex),
        )
        if (exercise.isTimed) {
            val timer = execution.setTimer
            val measured = timer?.let { (it.elapsedMs(now) / 1000).toInt() }?.takeIf { it > 0 }
            manager.completeSet(null, draft.weightKg, measured ?: draft.durationSeconds)
        } else {
            manager.completeSet(draft.repetitions, draft.weightKg?.takeIf { it > 0 }, null)
        }
        return true
    }

    /** Reopens the set just recorded, with the values that had been entered, and drops its rest. */
    fun undoLastSet() {
        val undo = _lastCompleted.value ?: return
        _lastCompleted.value = null
        pendingRestore = undo.draft
        manager.reopenSet(undo.exerciseIndex, undo.setIndex)
    }

    fun dismissCelebration() {
        _celebration.value = null
    }

    /**
     * Heavier load to try on the current set, when every working set of last time reached today's target. Only
     * offered while the input still holds last time's load, so warm-up sets and manual choices are left alone.
     */
    fun loadSuggestion(exercise: ExecutedExercise, set: com.gympulse.app.domain.model.ExecutedSet, draft: SetDraft, unit: WeightUnit): LoadSuggestion? {
        if (exercise.isTimed || set.isCompleted) return null
        val step = weightStep(exercise, unit)
        val suggestion = LoadAdvisor.suggest(previous.value[exercise.key], set.targetRepetitions, unit.toKg(step)) ?: return null
        val current = draft.weightKg ?: return null
        if (kotlin.math.abs(current - suggestion.previousWeightKg) > 1e-3) return null
        // Snapped to the step of the unit shown, so that 5 lb steps stay round.
        val display = ((unit.fromKg(suggestion.previousWeightKg) / step).roundToInt() + 1) * step
        return suggestion.copy(weightKg = unit.toKg(display))
    }

    fun applyWeightKg(weightKg: Double) {
        edit { it.copy(weightKg = weightKg) }
    }

    fun dismissUndo() {
        _lastCompleted.value = null
    }

    fun setGuidedBreathing(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setGuidedBreathing(enabled) }
    }

    /** Cancels a set completed by mistake and goes back to it. */
    fun reopenSet(exerciseIndex: Int, setIndex: Int) = manager.reopenSet(exerciseIndex, setIndex)

    fun skipRest() = manager.skipRest()
    fun extendRest(seconds: Int) = manager.extendRest(seconds)
    fun pause() = manager.pause()
    fun resume() = manager.resume()
    fun goTo(exerciseIndex: Int, setIndex: Int) = manager.goTo(exerciseIndex, setIndex)
    fun goToExercise(exerciseIndex: Int) = manager.goToExercise(exerciseIndex)
    fun skipExercise() = manager.skipExercise()
    fun addSet(exerciseIndex: Int) = manager.addSet(exerciseIndex)
    fun reorderRemaining(keys: List<String>) = manager.reorderRemaining(keys)
    fun startTimer() = manager.startSetTimer()
    fun pauseTimer() = manager.pauseSetTimer()
    fun resetTimer() = manager.resetSetTimer()

    fun correctSet(exerciseIndex: Int, setIndex: Int, repetitions: Int?, weightKg: Double?, durationSeconds: Int?) {
        manager.updateSet(exerciseIndex, setIndex, repetitions, weightKg, durationSeconds)
        val execution = execution.value
        if (execution != null && exerciseIndex == execution.currentExerciseIndex && setIndex == execution.currentSetIndex) {
            _draft.value = _draft.value.copy(repetitions = repetitions ?: 0, weightKg = weightKg, durationSeconds = durationSeconds ?: 0)
        }
    }

    fun remainingIndices(execution: WorkoutExecution): List<Int> = WorkoutEngine.remainingExerciseIndices(execution)

    fun abandon(onDone: () -> Unit) {
        viewModelScope.launch {
            manager.cancel()
            onDone()
        }
    }

    private companion object {
        const val DOUBLE_TAP_GUARD_MS = 700L
        val HEAVY_EQUIPMENT = setOf(Equipment.BARBELL, Equipment.EZ_BAR, Equipment.SMITH_MACHINE, Equipment.CABLE, Equipment.MACHINE, Equipment.LEG_PRESS)
    }
}
