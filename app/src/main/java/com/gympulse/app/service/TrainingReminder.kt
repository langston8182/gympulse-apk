package com.gympulse.app.service

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.gympulse.app.domain.location.SessionRecommender
import com.gympulse.app.domain.model.UserPreferences
import com.gympulse.app.domain.repository.LocationRepository
import com.gympulse.app.domain.repository.PreferencesRepository
import com.gympulse.app.domain.repository.ProgramRepository
import com.gympulse.app.domain.repository.SessionRepository
import com.gympulse.app.domain.repository.WorkoutRepository
import com.gympulse.app.domain.stats.ReminderPlanner
import com.gympulse.app.domain.stats.WeekActivity
import com.gympulse.app.domain.workout.ActiveWorkoutManager
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@EntryPoint
@InstallIn(SingletonComponent::class)
interface ReminderEntryPoint {
    fun preferences(): PreferencesRepository
    fun workouts(): WorkoutRepository
    fun sessions(): SessionRepository
    fun programs(): ProgramRepository
    fun locations(): LocationRepository
    fun activeWorkout(): ActiveWorkoutManager
    fun notifications(): WorkoutNotifications
}

/**
 * Plans the next training reminder with WorkManager (which survives reboots): one work request waiting for the
 * next chosen day and time. The worker sends the reminder if it is still useful, then plans the following one.
 */
@Singleton
class ReminderScheduler @Inject constructor(@param:ApplicationContext private val context: Context) {

    /**
     * @param fromWorker true when called by the worker that just ran: the next reminder is appended after it instead of
     * replacing it (replacing would cancel the very work that is running).
     */
    fun update(preferences: UserPreferences, now: Long = System.currentTimeMillis(), fromWorker: Boolean = false) {
        val next = if (preferences.reminderEnabled) {
            ReminderPlanner.nextTime(now, preferences.reminderDays, preferences.reminderHour, preferences.reminderMinute)
        } else {
            null
        }
        val work = WorkManager.getInstance(context)
        if (next == null) {
            work.cancelUniqueWork(WORK_NAME)
            return
        }
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(next - now, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(ReminderWorker.KEY_DUE_AT to next))
            .build()
        // Replaced on purpose when the settings change: the due time is recomputed, so the reminder never drifts.
        work.enqueueUniqueWork(WORK_NAME, if (fromWorker) ExistingWorkPolicy.APPEND_OR_REPLACE else ExistingWorkPolicy.REPLACE, request)
    }

    companion object {
        const val WORK_NAME = "training-reminder"
    }
}

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val entry = EntryPointAccessors.fromApplication(applicationContext, ReminderEntryPoint::class.java)
        val preferences = entry.preferences().preferences.first()
        if (!preferences.reminderEnabled) return Result.success()
        val now = System.currentTimeMillis()
        val dueAt = inputData.getLong(KEY_DUE_AT, now)

        // Doze can delay the work by hours: a reminder for 18:00 is no use at midnight.
        if (now - dueAt <= LATE_LIMIT_MS) {
            val history = entry.workouts().observeHistory().first()
            val week = WeekActivity.from(history.map { it.startedAt }, now)
            val message = ReminderPlanner.message(week, preferences.weeklyGoal, workoutRunning = entry.activeWorkout().active.value != null)
            if (message != null) {
                val suggestion = runCatching {
                    SessionRecommender.suggest(
                        entry.sessions().observeSessions().first(),
                        entry.programs().observePrograms().first(),
                        history,
                        entry.locations().context.value.location,
                    )
                }.getOrNull()
                entry.notifications().showTrainingReminder(message, week.streakWeeks, suggestion?.session?.id, suggestion?.session?.name)
            }
        }
        ReminderScheduler(applicationContext).update(preferences, now + 1_000, fromWorker = true)
        return Result.success()
    }

    companion object {
        const val KEY_DUE_AT = "due_at"
        private const val LATE_LIMIT_MS = 3 * 60 * 60 * 1000L
    }
}
