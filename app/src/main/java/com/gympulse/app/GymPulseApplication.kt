package com.gympulse.app

import android.app.Application
import com.gympulse.app.core.coroutines.ApplicationScope
import com.gympulse.app.core.platform.AppShortcuts
import com.gympulse.app.data.sync.SyncScheduler
import com.gympulse.app.domain.repository.PreferencesRepository
import com.gympulse.app.domain.repository.WorkoutRepository
import com.gympulse.app.service.WorkoutNotifications
import com.gympulse.app.widget.WeekWidget
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import com.gympulse.app.service.ReminderScheduler
import com.gympulse.app.data.health.HealthConnectExporter
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class GymPulseApplication : Application() {

    @Inject lateinit var notifications: WorkoutNotifications
    @Inject lateinit var syncScheduler: SyncScheduler
    @Inject lateinit var shortcuts: AppShortcuts
    @Inject lateinit var reminders: ReminderScheduler
    @Inject lateinit var healthConnect: HealthConnectExporter
    @Inject lateinit var workoutRepository: WorkoutRepository
    @Inject lateinit var preferencesRepository: PreferencesRepository
    @Inject @ApplicationScope lateinit var applicationScope: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        notifications.createChannels()
        syncScheduler.requestSync(full = true)
        shortcuts.publishFixed()
        // The reminder follows its settings (enabled, days, time).
        applicationScope.launch {
            // Recomputed at every start as well: the planned time is wrong after a change of clock or time zone.
            preferencesRepository.preferences
                .distinctUntilChangedBy { listOf(it.reminderEnabled, it.reminderDays, it.reminderHour, it.reminderMinute) }
                .collect { reminders.update(it) }
        }
        // Health Connect: workouts finished since the last export are written (idempotent, see the exporter).
        applicationScope.launch {
            combine(workoutRepository.observeHistory(), preferencesRepository.preferences) { history, prefs -> history to prefs }
                .collect { (history, prefs) ->
                    if (!prefs.healthConnectEnabled) return@collect
                    val pending = history.filter { (it.endedAt ?: 0L) > prefs.healthConnectExportedUntil }
                    if (pending.isEmpty()) return@collect
                    if (healthConnect.export(pending)) {
                        preferencesRepository.setHealthConnectExportedUntil(pending.maxOf { it.endedAt ?: 0L })
                    }
                }
        }
        // The home screen widget follows the history (finished or synced workouts) and the weekly goal.
        applicationScope.launch {
            combine(workoutRepository.observeHistory(), preferencesRepository.preferences) { history, prefs ->
                Triple(history.size, history.maxOfOrNull { it.startedAt }, prefs.weeklyGoal)
            }.distinctUntilChanged().collect { WeekWidget.refresh(this@GymPulseApplication) }
        }
    }
}
