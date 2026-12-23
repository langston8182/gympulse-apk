package com.gympulse.app.presentation

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gympulse.app.data.repository.LocalProgressRepository
import com.gympulse.app.data.sync.FakePreferences
import com.gympulse.app.domain.FakeSessionRepository
import com.gympulse.app.domain.FakeWorkoutRepository
import com.gympulse.app.domain.workout.ActiveWorkoutManager
import com.gympulse.app.domain.workout.WorkoutFeedback
import com.gympulse.app.presentation.workout.SetDraft
import com.gympulse.app.presentation.workout.WorkoutViewModel
import com.gympulse.app.service.WorkoutServiceController
import com.gympulse.app.domain.model.WorkoutExecution
import com.gympulse.app.testing.TestData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The weights proposed for a set come from the last workout, not from the (older) targets of the session. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class WorkoutDraftTest {

    private val base = 1_700_000_000_000L
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun lastWorkout(vararg weights: Double): WorkoutExecution {
        val sets = weights.mapIndexed { index, weight -> TestData.completedSet(index, reps = 12, weight = weight) }
        return TestData.completedWorkout(
            id = 100,
            startedAt = base - 7 * TestData.DAY,
            exercises = listOf(TestData.executedExercise(TestData.benchDumbbell, sets, key = "k0")),
        )
    }

    private suspend fun draftOfNewWorkout(history: WorkoutExecution?): SetDraft {
        val repository = FakeWorkoutRepository()
        history?.let { repository.saveExecution(it) }
        val time = { base }
        val manager = ActiveWorkoutManager(
            workoutRepository = repository,
            sessionRepository = FakeSessionRepository(listOf(TestData.session(id = 10))),
            time = time,
            feedback = object : WorkoutFeedback { override fun onRestFinished(execution: WorkoutExecution) = Unit },
            scope = scope,
        )
        manager.start(10, null)
        val viewModel = WorkoutViewModel(
            manager = manager,
            progressRepository = LocalProgressRepository(repository, time, Dispatchers.Default),
            preferencesRepository = FakePreferences(),
            workoutRepository = repository,
            serviceController = WorkoutServiceController(ApplicationProvider.getApplicationContext()),
        )
        // The history is loaded asynchronously: wait for the draft to settle on the expected load, if it ever does.
        val expected = history?.exercises?.first()?.sets?.first()?.actualWeightKg
        return withTimeoutOrNull(3_000) { viewModel.draft.first { it.weightKg == expected } } ?: viewModel.draft.value
    }

    @Test
    fun theLoadsOfTheLastWorkoutAreProposedInsteadOfTheTargetsOfTheSession() = runBlocking {
        // Template: 20 / 24 / 28 / 32 kg. Last time the user lifted more: 30 / 32 / 34 / 36 kg.
        val draft = draftOfNewWorkout(lastWorkout(30.0, 32.0, 34.0, 36.0))
        assertEquals(30.0, draft.weightKg!!, 1e-9)
    }

    @Test
    fun theTargetsOfTheSessionAreUsedWhenThereIsNoHistory() = runBlocking {
        val repository = FakeWorkoutRepository()
        val manager = ActiveWorkoutManager(
            repository, FakeSessionRepository(listOf(TestData.session(id = 10))), { base },
            object : WorkoutFeedback { override fun onRestFinished(execution: WorkoutExecution) = Unit }, scope,
        )
        manager.start(10, null)
        val viewModel = WorkoutViewModel(
            manager, LocalProgressRepository(repository, { base }, Dispatchers.Default), FakePreferences(), repository,
            WorkoutServiceController(ApplicationProvider.getApplicationContext()),
        )
        assertEquals(20.0, viewModel.draft.value.weightKg!!, 1e-9)
    }
}
